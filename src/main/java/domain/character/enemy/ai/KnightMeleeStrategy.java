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

            // 1. Is it within vision range and closer than current best?
            if (distance <= GameConfig.KNIGHT_VISION_RANGE && distance < bestDist) {

                // 2. Can the knight actually SEE it?
                if (hasLineOfSight(world.getMap(), self, c)) {
                    best = c;
                    bestDist = distance;
                }
            }
        }
        return best;
    }

    /**
     * Walks from the source character to the target character along a straight
     * line,
     * sampling tiles along the way. Returns false if any sampled tile is a wall.
     */
    private boolean hasLineOfSight(domain.world.Map map, Character source, Character target) {
        if (map == null)
            return true;

        double sx = source.getX();
        double sy = source.getY();
        double tx = target.getX();
        double ty = target.getY();

        double dx = tx - sx;
        double dy = ty - sy;
        double dist = Math.sqrt(dx * dx + dy * dy);

        if (dist < 1)
            return true;

        // Sample every quarter-tile
        double step = GameConfig.TILE_SIZE / 4.0;
        int samples = Math.max(1, (int) (dist / step));
        double stepX = dx / samples;
        double stepY = dy / samples;

        for (int i = 1; i < samples; i++) {
            double px = sx + stepX * i;
            double py = sy + stepY * i;
            int tileX = (int) (px / GameConfig.TILE_SIZE);
            int tileY = (int) (py / GameConfig.TILE_SIZE);

            if (!map.isWalkable(tileX, tileY)) {
                return false; // Vision is blocked by a wall!
            }
        }
        return true;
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