package domain.action.effects;

import config.GameConfig;
import domain.action.ActionContext;
import domain.character.Hero;
import domain.character.StatType;
import domain.combat.Hitbox;
import domain.combat.motion.StaticMotion;
import domain.combat.policy.HitEachOncePolicy;
import domain.combat.shape.ArcShape;
import domain.gameobjects.Weapon;
import domain.status.AttackCooldownStatus;

/**
 * The unified attack effect for hero attacks. Polymorphic over weapon
 * type: the equipped weapon decides what kind of hitbox to spawn (arc,
 * projectile, etc.). This effect orchestrates the universal pieces:
 * precondition checks, cooldown application, energy cost, and hitbox
 * dispatch.
 *
 * Preconditions (canApply):
 * - Source exists and is a Hero (this effect is hero-specific).
 * - Source is not on attack cooldown.
 * - Source has enough energy.
 * - Click coordinates are provided in the context.
 *
 * State changes (apply):
 * - Cooldown status added to source (duration from equipped weapon,
 * or unarmed default).
 * - Source energy reduced.
 * - A hitbox is spawned in the world. The weapon's
 * createAttackHitbox decides shape/motion/policy; this effect
 * doesn't care.
 *
 * There is no Knight-equivalent effect — knight AI invokes a parallel
 * helper method on its strategy to spawn knight hitboxes. The system
 * doesn't need an action wrapper for AI-driven attacks.
 */
public class AttackEffect implements Effect {

    @Override
    public boolean canApply(ActionContext ctx) {
        if (!(ctx.getSource() instanceof Hero hero))
            return false;
        if (!ctx.hasClickPosition())
            return false;
        if (hero.getStatusContainer().hasStatus(AttackCooldownStatus.class))
            return false;

        Weapon equipped = hero.getEquippedWeapon();
        if (isMagicStaff(equipped)) {
            return hero.getStats().getMana() >= GameConfig.MAGIC_STAFF_MANA_COST;
        }
        if (equipped != null) {
            return hero.getStats().getEnergy() >= GameConfig.ATTACK_ENERGY_COST;
        }
        return true; // unarmed costs nothing
    }

    @Override
    public void apply(ActionContext ctx) {
        Hero hero = (Hero) ctx.getSource();
        Weapon equipped = hero.getEquippedWeapon();

        Hitbox hitbox;
        double cooldownSec;

        if (equipped != null) {
            hitbox = equipped.createAttackHitbox(hero, ctx.getClickX(), ctx.getClickY());
            cooldownSec = equipped.getCooldownSeconds();
            if (isMagicStaff(equipped)) {
                hero.getStats().modifyBy(StatType.MANA, -GameConfig.MAGIC_STAFF_MANA_COST);
            } else {
                hero.getStats().modifyBy(StatType.ENERGY, -GameConfig.ATTACK_ENERGY_COST);
            }
        } else {
            hitbox = createUnarmedHitbox(hero, ctx.getClickX(), ctx.getClickY());
            cooldownSec = GameConfig.UNARMED_COOLDOWN_SECONDS;
        }

        hero.getStatusContainer().add(new AttackCooldownStatus(cooldownSec));
        ctx.getWorld().spawnHitbox(hitbox);
    }

    private boolean isMagicStaff(Weapon weapon) {
        return weapon != null && "magic_staff".equals(weapon.getType());
    }

    /**
     * Unarmed attack: small arc with weak damage. Defined here rather
     * than as a "FakeWeapon" because there's no inventory item involved.
     */
    private Hitbox createUnarmedHitbox(Hero hero, double clickX, double clickY) {
        double angle = Math.atan2(clickY - hero.getY(), clickX - hero.getX());
        return new Hitbox(
                hero,
                GameConfig.UNARMED_ATK,
                new ArcShape(
                        GameConfig.UNARMED_ARC_RADIUS,
                        Math.toRadians(GameConfig.MELEE_ARC_HALF_ANGLE_DEG)),
                new StaticMotion(),
                new HitEachOncePolicy(),
                "unarmed",
                hero.getX(),
                hero.getY(),
                angle,
                GameConfig.MELEE_HITBOX_LIFETIME_SECONDS,
                true); // blocked by walls
    }
}