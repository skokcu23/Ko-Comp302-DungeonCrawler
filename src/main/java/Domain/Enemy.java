package Domain;

import Technical.GameConfig;

public class Enemy extends Character {

    private String type;

    public Enemy() {
        this.setSpeed(GameConfig.ENEMY_SPEED); // ADD THIS LINE
    }

    public String getType() {
        return type; // was: return null;
    }

    public void setType(String type) {
        this.type = type; // was: empty body
    }

    public void updateAI(Character target) {
        int dx = Math.abs(this.getTileX() - target.getTileX());
        int dy = Math.abs(this.getTileY() - target.getTileY());
        int distance = Math.max(dx, dy);
        if (distance <= GameConfig.KNIGHT_VISION_RANGE) {
            double moveX = target.getX() - this.getX();
            double moveY = target.getY() - this.getY();
            double length = Math.sqrt(moveX * moveX + moveY * moveY);
            if (length > 0) {
                this.setVx((moveX / length) * this.getSpeed());
                this.setVy((moveY / length) * this.getSpeed());
            }
        } else {
            if (this.getVx() == 0 && this.getVy() == 0) {
                pickRandomDirection();
            }
        }

    }

    private void pickRandomDirection() {
        int dir = new java.util.Random().nextInt(4);
        switch (dir) {
            case 0 -> {
                setVx(0);
                setVy(-getSpeed());
            } // up
            case 1 -> {
                setVx(0);
                setVy(getSpeed());
            } // down
            case 2 -> {
                setVx(-getSpeed());
                setVy(0);
            } // left
            case 3 -> {
                setVx(getSpeed());
                setVy(0);
            } // right
        }
    }
}
