package domain;

import technical.GameConfig;

public class ShadowClone extends Character {
    private final long duration;
    private final long creationTime;

    public ShadowClone(long duration) {
        this.duration = duration;
        this.creationTime = System.currentTimeMillis();
        this.setSpeed(GameConfig.HERO_SPEED);
    }

    public boolean isExpired() {
        return System.currentTimeMillis() - creationTime >= duration;
    }
}
