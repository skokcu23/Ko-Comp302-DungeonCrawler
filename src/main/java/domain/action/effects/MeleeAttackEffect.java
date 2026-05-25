package domain.action.effects;

import config.GameConfig;
import domain.action.ActionContext;
import domain.character.Character;
import domain.character.Hero;
import domain.character.StatType;
import domain.character.combat.DamageCalculator;
import domain.gameobjects.Weapon;
import domain.status.AttackCooldownStatus;

/**
 * Applies a melee attack from the source character to the target
 * character. Reads the source's effective ATK (from equipped weapon
 * for the hero, from a fixed fallback otherwise), runs damage
 * calculation, reduces target HP, applies attack cooldown, removes
 * target if dead.
 *
 * Preconditions (canApply):
 * - Target is a Character (not an item or wall).
 * - Source exists.
 * - Source is not on attack cooldown.
 * - Source has enough energy for the attack.
 * - Target is adjacent (3x3 grid around source).
 *
 * State changes (apply):
 * - Target HP reduced by computed damage.
 * - If target HP reaches 0, target removed from world.
 * - AttackCooldownStatus added to source (duration from config).
 * - Source energy reduced by attack cost.
 *
 * Note: the cooldown duration is taken from the configured attack
 * cooldown for the *attacker type*. For the hero, this should come
 * from the equipped weapon's getCooldownSeconds(). For knights, from
 * KNIGHT_ATTACK_COOLDOWN_SECONDS. Currently the effect is constructed
 * with a fixed cooldown — the action wires choose the value at
 * attach time.
 */
public class MeleeAttackEffect implements Effect {

    private final DamageCalculator damageCalculator = new DamageCalculator();

    private final int fallbackAtk;
    private final double cooldownSeconds;

    public MeleeAttackEffect(int fallbackAtk, double cooldownSeconds) {
        this.fallbackAtk = fallbackAtk;
        this.cooldownSeconds = cooldownSeconds;
    }

    @Override
    public boolean canApply(ActionContext ctx) {
        if (!(ctx.getTarget() instanceof Character))
            return false;
        Character source = ctx.getSource();
        if (source == null)
            return false;

        if (source.getStatusContainer().hasStatus(AttackCooldownStatus.class)) {
            return false;
        }
        if (source.getStats().getEnergy() < GameConfig.ATTACK_ENERGY_COST && source instanceof Hero) {
            return false;
        }

        Character target = (Character) ctx.getTarget();
        int dx = Math.abs(source.getTileX() - target.getTileX());
        int dy = Math.abs(source.getTileY() - target.getTileY());
        if (Math.max(dx, dy) > 2)
            return false;

        return true;
    }

    @Override
    public void apply(ActionContext ctx) {
        Character source = ctx.getSource();
        Character target = (Character) ctx.getTarget();

        int atk = resolveAtk(source);
        int damage = damageCalculator.calculateDamage(source, atk, target);

        target.getStats().modifyBy(StatType.HP, -damage);
        source.getStats().modifyBy(StatType.ENERGY, -GameConfig.ATTACK_ENERGY_COST);
        double effectiveCooldown = resolveCooldown(source);
        source.getStatusContainer().add(new AttackCooldownStatus(effectiveCooldown));
        if (target.getStats().getHp() <= 0) {
            ctx.getWorld().removeEntity(target);
        }
    }

    /**
     * Determines the attacker's ATK contribution. Hero with weapon uses
     * the weapon's ATK; otherwise the fallback configured at construction.
     */
    private int resolveAtk(Character source) {
        if (source instanceof Hero hero) {
            Weapon w = hero.getEquippedWeapon();
            if (w != null) {
                return w.getAtk();
            }
            return GameConfig.UNARMED_ATK;
        }
        return fallbackAtk;
    }

    private double resolveCooldown(Character source) {
        if (source instanceof Hero hero) {
            Weapon w = hero.getEquippedWeapon();
            if (w != null) {
                return w.getCooldownSeconds();
            }
            return GameConfig.UNARMED_COOLDOWN_SECONDS;
        }
        return cooldownSeconds;
    }
}