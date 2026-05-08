package domain.character.enemy.ai;

import java.util.Random;

import config.GameConfig;
import domain.character.Character;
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

        if (target != null) {
            double moveX = target.getX() - self.getX();
            double moveY = target.getY() - self.getY();
            double length = Math.sqrt(moveX * moveX + moveY * moveY);
            if (length > 0) {
                self.setVx((moveX / length) * self.getSpeed());
                self.setVy((moveY / length) * self.getSpeed());
            }
        } else {
            if (Math.random() < 0.01 || self.getVx() == 0 && self.getVy() == 0) {
                pickRandomDirection(self);
            } else if (counter == 2) {
                pickRandomDirection(self);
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
}