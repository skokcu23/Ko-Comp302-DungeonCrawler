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
     * Adjusts a stat by the given delta (positive or negative).
     * Result is clamped to zero — stats never go negative.
     *
     * Note: this method does NOT clamp to a maximum. The spec talks about
     * HP being capped (a health potion can't take you above max HP), but
     * we don't track max values in Stats yet. When max-tracking is added,
     * this is the place to enforce the upper bound.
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
