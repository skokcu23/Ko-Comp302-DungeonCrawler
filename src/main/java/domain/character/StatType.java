package domain.character;

/**
 * The five character stats tracked by the game.
 * Used by ModifyStatEffect and other effects/systems that need to
 * refer to a specific stat dynamically.
 */
public enum StatType {
    HP,
    MANA,
    STR,
    DEF,
    ENERGY
}