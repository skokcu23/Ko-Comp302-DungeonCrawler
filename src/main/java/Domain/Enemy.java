package Domain;

import Technical.GameConfig;

public class Enemy extends Character {

    private String type;

    public Enemy() {
        this.setSpeed(GameConfig.ENEMY_SPEED);  // ADD THIS LINE
    }

    public String getType() {
        return type; // was: return null;
    }

    public void setType(String type) {
        this.type = type; // was: empty body
    }
}
