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
 *  - click-to-attack (melee swing or bow shot)
 *  - per-frame projectile hit detection against all enemies
 *  - autoExecuteFirstAction for action-menu targets
 */
public class CombatHandler {

    /** Called by CombatHandler to ask GameScreen to repaint after an async hit. */
    public interface RepaintCallback {
        void repaint();
    }

    private final GameManager      gameManager;
    private final AnimationManager anim;
    private final RepaintCallback  repaint;

    public CombatHandler(GameManager gameManager, AnimationManager anim, RepaintCallback repaint) {
        this.gameManager = gameManager;
        this.anim        = anim;
        this.repaint     = repaint;
    }

    // ── Per-frame projectile → enemy collision ─────────────────────────────────

    /**
     * Called every paint tick (after anim.tick()).
     * Tests every live projectile against every live enemy; the first enemy
     * within hit radius takes damage and the projectile dies.
     * Any enemy that walks into the arrow's path will be hit.
     */
    public void checkProjectileHits() {
        World world = gameManager.getPlayManager();
        Hero  hero  = gameManager.getPlayManager().getHero();
        if (hero == null) return;

        double hitRadius = GameConfig.TILE_SIZE * 0.6;

        for (AnimationManager.Projectile p : anim.getProjectiles()) {
            if (p.dead) continue;

            for (Enemy enemy : world.getEnemies()) {
                if (enemy.getStats().getHp() <= 0) continue;

                double dx = p.x - enemy.getX();
                double dy = p.y - enemy.getY();
                if (dx * dx + dy * dy <= hitRadius * hitRadius) {
                    p.dead = true;

                    Weapon equipped = hero.getEquippedWeapon();
                    int atk    = (equipped != null) ? equipped.getAtk() : GameConfig.UNARMED_ATK;
                    int def    = Math.max(0, enemy.getStats().getDef());
                    int damage = Math.max(1, atk - def);

                    enemy.getStats().modifyBy(StatType.HP, -damage);
                    anim.registerHit(enemy);
                    anim.spawnDamageNumber(
                            (int) enemy.getX(),
                            (int) enemy.getY() - GameConfig.TILE_SIZE / 2,
                            "-" + damage);
                    if (enemy.getStats().getHp() <= 0) world.removeEntity(enemy);
                    break; // arrow hits one enemy then dies
                }
            }
        }
    }

    // ── Click-to-attack ────────────────────────────────────────────────────────

    /**
     * Fires when the player clicks on the map.
     * Melee: instant damage if an enemy is within 2 tiles in the clicked direction.
     * Bow:   spawns a projectile; checkProjectileHits() handles damage on arrival.
     */
    public void attackToward(int mx, int my) {
        World world = gameManager.getPlayManager();
        Hero  hero  = gameManager.getPlayManager().getHero();
        if (hero == null) return;

        double hx = hero.getX();
        double hy = hero.getY();

        Weapon  equipped = hero.getEquippedWeapon();
        boolean isBow    = equipped != null && "bow".equals(equipped.getType());
        double  rangePx  = (isBow ? 8 : 2) * GameConfig.TILE_SIZE;

        // Closest enemy in the clicked direction (within 90° cone)
        Enemy  best     = null;
        double bestDist = Double.MAX_VALUE;
        for (Enemy enemy : world.getEnemies()) {
            double ex   = enemy.getX();
            double ey   = enemy.getY();
            double dist = Math.sqrt((ex - hx) * (ex - hx) + (ey - hy) * (ey - hy));
            if (dist > rangePx) continue;

            double toEnemy   = Math.atan2(ey - hy, ex - hx);
            double toClick   = Math.atan2(my - hy, mx - hx);
            double angleDiff = Math.abs(toEnemy - toClick);
            if (angleDiff > Math.PI) angleDiff = 2 * Math.PI - angleDiff;
            if (angleDiff > Math.PI / 2) continue;

            if (dist < bestDist) { best = enemy; bestDist = dist; }
        }

        if (isBow) {
            // Spawn arrow — always fires along the click direction regardless of enemies.
            // checkProjectileHits() deals damage to any enemy that crosses the path.
            boolean onCooldown = hero.getStatusContainer().hasStatus(AttackCooldownStatus.class);
            boolean hasEnergy  = hero.getStats().getEnergy() >= GameConfig.ATTACK_ENERGY_COST;

            if (!onCooldown && hasEnergy) {
                hero.getStats().modifyBy(StatType.ENERGY, -GameConfig.ATTACK_ENERGY_COST);
                hero.getStatusContainer().add(new AttackCooldownStatus(equipped.getCooldownSeconds()));
            }

            // Project the click direction out to max range to get a far target point —
            // this gives the arrow a straight flight path, not a snap-to-enemy trajectory.
            double maxRange = 8 * GameConfig.TILE_SIZE;
            double dx = mx - hx, dy = my - hy;
            double len = Math.sqrt(dx * dx + dy * dy);
            if (len < 1) len = 1;
            double farX = hx + dx / len * maxRange;
            double farY = hy + dy / len * maxRange;

            anim.getProjectiles().add(new AnimationManager.Projectile(
                    hx, hy, farX, farY,
                    520, 1200, maxRange,
                    SpriteRegistry.ARROW, null, 18));

        } else {
            // Melee swing
            anim.startAttack(hx, hy, mx, my);
            if (best != null) {
                Action        attackAction = Actions.HERO_ATTACK;
                ActionContext ctx          = new ActionContext(best, hero, world);
                if (attackAction.canExecute(ctx)) {
                    int hpBefore = best.getStats().getHp();
                    attackAction.execute(ctx);
                    int damage = hpBefore - Math.max(0, best.getStats().getHp());
                    anim.registerHit(best);
                    if (damage > 0) {
                        anim.spawnDamageNumber(
                                (int) best.getX(),
                                (int) best.getY() - GameConfig.TILE_SIZE / 2,
                                "-" + damage);
                    }
                }
            }
        }

        repaint.repaint();
    }

    // ── Action-menu auto-execute ───────────────────────────────────────────────

    /**
     * For Character targets clicked via the action menu — executes the first
     * available action and triggers visual feedback.
     */
    public void autoExecuteFirstAction(Targetable target, List<Action> actions) {
        if (actions == null || actions.isEmpty()) return;
        Action        action = actions.get(0);
        World         world  = gameManager.getPlayManager();
        Hero          hero   = gameManager.getPlayManager().getHero();
        ActionContext ctx    = new ActionContext(target, hero, world);

        if (!action.canExecute(ctx)) return;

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

            Weapon  equipped = hero.getEquippedWeapon();
            boolean isBow    = equipped != null && "bow".equals(equipped.getType());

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
