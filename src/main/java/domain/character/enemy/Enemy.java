package domain.character.enemy;

import config.GameConfig;
import domain.character.enemy.ai.AIStrategy;
import domain.world.World;
import domain.character.Character;

public class Enemy extends Character {

    private String type;
    private AIStrategy aiStrategy;

    public Enemy() {
        this.setSpeed(GameConfig.ENEMY_SPEED);
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public AIStrategy getAIStrategy() {
        return aiStrategy;
    }

    public void setAIStrategy(AIStrategy strategy) {
        this.aiStrategy = strategy;
    }

    /**
     * Called every tick by EnemyUpdateManager. Delegates to the assigned
     * AI strategy. If no strategy is set, the enemy is inert (no AI) —
     * this happens to a freshly-constructed enemy until the factory wires
     * its strategy.
     */
    public void updateAI(World world) {
        if (aiStrategy != null) {
            aiStrategy.updateAI(this, world);
        }
    }
}