package UI;

import config.GameConfig;
import controller.GameManager;
import domain.action.Action;
import domain.action.ActionContext;
import domain.character.Hero;
import domain.character.StatType;
import domain.character.enemy.Enemy;
import domain.gameobjects.Weapon;
import domain.status.AttackCooldownStatus;
import domain.world.Targetable;
import domain.world.World;
import domain.action.Actions;

import java.util.List;

/**
 * Handles all combat logic triggered from GameScreen:
 * - click-to-attack (melee swing or bow shot)
 * - per-frame projectile hit detection against all enemies
 * - autoExecuteFirstAction for action-menu targets
 */
public class CombatHandler {

    /** Called by CombatHandler to ask GameScreen to repaint after an async hit. */
    public interface RepaintCallback {
        void repaint();
    }

    private final GameManager gameManager;
    private final AnimationManager anim;
    private final RepaintCallback repaint;

    public CombatHandler(GameManager gameManager, AnimationManager anim, RepaintCallback repaint) {
        this.gameManager = gameManager;
        this.anim = anim;
        this.repaint = repaint;
    }

    // ── Action-menu auto-execute ───────────────────────────────────────────────

    /**
     * For Character targets clicked via the action menu — executes the first
     * available action and triggers visual feedback.
     */
    public void autoExecuteFirstAction(Targetable target, List<Action> actions) {
        if (actions == null || actions.isEmpty())
            return;
        Action action = actions.get(0);
        World world = gameManager.getPlayManager();
        Hero hero = gameManager.getPlayManager().getHero();
        ActionContext ctx = new ActionContext(target, hero, world);

        if (!action.canExecute(ctx))
            return;

        int hpBefore = (target instanceof domain.character.Character c) ? c.getStats().getHp() : 0;
        action.execute(ctx);

        if (target instanceof Enemy enemy) {
            int damage = hpBefore - Math.max(0, enemy.getStats().getHp());
            anim.registerHit(enemy);
            if (damage > 0) {
                anim.spawnDamageNumber(
                        (int) enemy.getX(),
                        (int) enemy.getY() - GameConfig.TILE_SIZE / 2,
                        "-" + damage);
            }

            Weapon equipped = hero.getEquippedWeapon();
            boolean isBow = equipped != null && "bow".equals(equipped.getType());

            if (isBow) {
                anim.spawnProjectile(
                        hero.getX(), hero.getY(),
                        enemy.getX(), enemy.getY(),
                        520, 800, 8 * GameConfig.TILE_SIZE,
                        SpriteRegistry.ARROW, null, 18);
            } else {
                anim.startAttack(hero.getX(), hero.getY(), enemy.getX(), enemy.getY());
            }
        }

        repaint.repaint();
    }
}
