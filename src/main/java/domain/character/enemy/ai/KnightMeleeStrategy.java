package domain.character.enemy.ai;

import java.util.List;
import java.util.Random;

import config.GameConfig;
import domain.action.Action;
import domain.action.ActionContext;
import domain.action.CompositeAction;
import domain.character.Character;
import domain.character.ShadowClone;
import domain.character.enemy.Enemy;
import domain.combat.Hitbox;
import domain.combat.motion.StaticMotion;
import domain.combat.policy.HitEachOncePolicy;
import domain.combat.shape.ArcShape;
import domain.status.AttackCooldownStatus;
import domain.world.World;

/**
 * Standard knight behavior: locate the nearest pursue target within
 * vision range, walk toward it. If no target is visible, wander
 * randomly.
 *
 * Combat (auto-attack when adjacent) will be added in a later step;
 * for now this strategy only handles movement.
 */
public class KnightMeleeStrategy implements AIStrategy {

    private int counter = 0;

    @Override
    public void updateAI(Enemy self, World world) {
        Character target = pickTarget(self, world);

        if (target == null) {
            if (Math.random() < 0.01 || self.getVx() == 0 && self.getVy() == 0) {
                pickRandomDirection(self);
            } else if (counter == 2) {
                pickRandomDirection(self);
            } else {
                return;
            }
        } else {
            double moveX = target.getX() - self.getX();
            double moveY = target.getY() - self.getY();
            double length = Math.sqrt(moveX * moveX + moveY * moveY);

            // Stop and attack when within the arc's effective reach.
            // We subtract a small buffer (4px) so the knight stops slightly
            // inside its arc rather than at the very edge, where rounding
            // could leave the hero just outside.
            double attackRange = GameConfig.KNIGHT_ARC_RADIUS - GameConfig.ATTACK_RANGE_BUFFER_PX;
            if (length <= attackRange) {
                self.setVx(0);
                self.setVy(0);
                attackTarget(self, target, world);
                return;
            }

            // Otherwise, move toward target.
            if (length > 0) {
                self.setVx((moveX / length) * self.getSpeed());
                self.setVy((moveY / length) * self.getSpeed());
            }
        }
    }

    private Character pickTarget(Enemy self, World world) {
        Character best = null;
        double bestDist = Double.MAX_VALUE;

        for (Character c : world.getPursueTargets()) {
            int dx = Math.abs(self.getTileX() - c.getTileX());
            int dy = Math.abs(self.getTileY() - c.getTileY());
            int distance = Math.max(dx, dy);

            if (distance <= GameConfig.KNIGHT_VISION_RANGE && distance < bestDist) {
                best = c;
                bestDist = distance;
            }
        }
        return best;
    }

    private void pickRandomDirection(Enemy self) {
        int random = new Random().nextInt(4);

        switch (random) {
            case 0 -> {
                self.setVx(0);
                self.setVy(-self.getSpeed());
            }
            case 1 -> {
                self.setVx(0);
                self.setVy(self.getSpeed());
            }
            case 2 -> {
                self.setVx(-self.getSpeed());
                self.setVy(0);
            }
            case 3 -> {
                self.setVx(self.getSpeed());
                self.setVy(0);
            }
        }
    }

    private void attackTarget(Enemy self, Character target, World world) {
        // Cooldown check at the entity level — same shape as AttackEffect
        // but on AI side, no action ceremony needed.
        if (self.getStatusContainer().hasStatus(AttackCooldownStatus.class))
            return;

        double angle = Math.atan2(target.getY() - self.getY(),
                target.getX() - self.getX());

        Hitbox hitbox = new Hitbox(
                self,
                GameConfig.KNIGHT_BASE_ATK,
                new ArcShape(
                        GameConfig.KNIGHT_ARC_RADIUS,
                        Math.toRadians(GameConfig.MELEE_ARC_HALF_ANGLE_DEG)),
                new StaticMotion(),
                new HitEachOncePolicy(),
                "knight_swing",
                self.getX(),
                self.getY(),
                angle,
                GameConfig.MELEE_HITBOX_LIFETIME_SECONDS,
                true);

        self.getStatusContainer().add(
                new AttackCooldownStatus(GameConfig.KNIGHT_ATTACK_COOLDOWN_SECONDS));
        world.spawnHitbox(hitbox);
    }

}