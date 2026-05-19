package domain.character;

public class Stats {

    private int hp;
    private int mana;
    private int str;
    private int def;
    private int energy;

    public Stats() {
    }

    /**
     * Reads the current value of the given stat.
     */
    public int get(StatType type) {
        switch (type) {
            case HP:
                return hp;
            case MANA:
                return mana;
            case STR:
                return str;
            case DEF:
                return def;
            case ENERGY:
                return energy;
            default:
                throw new IllegalArgumentException("Unknown stat: " + type);
        }
    }

    /**
     * Writes the given stat. Negative values are clamped to zero.
     * Use this for general writes; use modifyBy() for relative changes.
     */
    public void set(StatType type, int value) {
        int clamped = Math.max(0, value);
        switch (type) {
            case HP:
                hp = clamped;
                break;
            case MANA:
                mana = clamped;
                break;
            case STR:
                str = clamped;
                break;
            case DEF:
                def = clamped;
                break;
            case ENERGY:
                energy = clamped;
                break;
            default:
                throw new IllegalArgumentException("Unknown stat: " + type);
        }
    }

    /**
     * Adjusts the specified stat by the given delta (positive or negative)
     * relative to its current value.
     *
     * REQUIRES:
     *   - type != null; passing null causes an IllegalArgumentException
     *     (propagated from the underlying get/set calls).
     *   - delta may be any integer (positive, negative, or zero).
     *     There is no restriction on how large or small delta can be.
     *
     * MODIFIES:
     *   - The stat field identified by type in this Stats object.
     *   - No other stat fields are changed.
     *   - No other object is modified.
     *
     * EFFECTS:
     *   - Let old = get(type) before the call.
     *   - The new value stored for type is max(0, old + delta).
     *   - In other words, the result is clamped to a minimum of 0;
     *     stats can never go below zero.
     *   - There is NO upper-bound clamp: if old + delta exceeds any
     *     logical maximum (e.g. max HP), the caller is responsible for
     *     enforcing that constraint before calling modifyBy.
     *   - If delta == 0 the stat is unchanged (value stays at old).
     *   - If old + delta < 0 the stat is set to 0, not to a negative value.
     *   - All other stat fields remain exactly as they were before the call.
     */
    public void modifyBy(StatType type, int delta) {
        set(type, get(type) + delta);
    }

    public int getHp() {
        return hp;
    }

    public void setHp(int hp) {
        this.hp = hp;
    }

    public int getMana() {
        return mana;
    }

    public void setMana(int mana) {
        this.mana = mana;
    }

    public int getStr() {
        return str;
    }

    public void setStr(int str) {
        this.str = str;
    }

    public int getDef() {
        return def;
    }

    public void setDef(int def) {
        this.def = def;
    }

    public int getEnergy() {
        return energy;
    }

    public void setEnergy(int energy) {
        this.energy = energy;
    }
}
