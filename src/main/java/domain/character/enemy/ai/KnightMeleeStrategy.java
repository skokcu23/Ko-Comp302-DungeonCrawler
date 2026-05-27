package domain.character.enemy.ai;

import java.util.List;
import java.util.Random;

import config.GameConfig;
import domain.action.Action;
import domain.action.ActionContext;
import domain.action.CompositeAction;
import domain.action.effects.MeleeAttackEffect;
import domain.character.Character;
import domain.character.ShadowClone;
import domain.character.enemy.Enemy;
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

            // Adjacent to target → attack instead of moving.
            int dx = Math.abs(self.getTileX() - target.getTileX());
            int dy = Math.abs(self.getTileY() - target.getTileY());
            if (Math.max(dx, dy) <= 1) {
                self.setVx(0);
                self.setVy(0);
                if (!(target instanceof ShadowClone)) {
                    attackTarget(self, target, world);
                }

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
        ActionContext ctx = new ActionContext(target, self, world);
        if (KNIGHT_ATTACK_ACTION.canExecute(ctx)) {
            KNIGHT_ATTACK_ACTION.execute(ctx);
        }
    }

    // Action attached to all knights — shared instance.
    private static final Action KNIGHT_ATTACK_ACTION = new CompositeAction(
            "attack",
            List.of(new MeleeAttackEffect(
                    GameConfig.KNIGHT_BASE_ATK,
                    GameConfig.KNIGHT_ATTACK_COOLDOWN_SECONDS)));
}