package domain.character.combat;

import config.GameConfig;
import domain.character.Character;

/**
 * Computes melee damage from attacker stats and weapon ATK against
 * target defense. Stateless utility — every call computes fresh from
 * current values, no caching.
 *
 * Formula (placeholder — spec says "more sophisticated than summing"):
 * raw = attacker.STR + atk
 * final = max(1, raw - target.DEF)
 *
 * Floor at 1 so attacks always do *something*. A sufficiently armored
 * target shouldn't be invincible against a weak attacker; chip damage
 * is more fun than zero damage.
 *
 * The atk parameter is the attacker's effective ATK contribution:
 * - Hero with sword: weapon.getAtk()
 * - Hero unarmed: GameConfig.UNARMED_ATK
 * - Knight (NPC): GameConfig.KNIGHT_BASE_ATK
 * - Future Sorcerer: spell base power, etc.
 *
 * Callers determine the right atk value before calling; the calculator
 * doesn't introspect the attacker's equipped weapon. This keeps the
 * function pure and the responsibility for "what's my ATK" with the
 * code that knows the answer.
 */
public class DamageCalculator {

    public int calculateDamage(Character attacker, int atk, Character target) {
        int str = attacker.getStats().getStr();
        int def = target.getStats().getDef();
        int raw = str + atk;
        int reduced = raw - def;
        return Math.max(1, reduced);
    }
}