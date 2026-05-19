package domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import domain.character.StatType;
import domain.character.Stats;

/**
 * Tests for {@link Stats#modifyBy(StatType, int)}.
 *
 * Method specification (from Stats.java):
 *   REQUIRES: type != null; delta is any integer.
 *   MODIFIES: the single stat field identified by type; no other fields.
 *   EFFECTS:  new_value = max(0, old_value + delta)
 *             – Result is clamped to 0 (never goes negative).
 *             – No upper-bound clamp is enforced here.
 *             – All other stat fields are unchanged.
 *
 * Test strategy:
 *   We partition the input space along three axes and pick
 *   representative values from each partition:
 *
 *   1. Sign of delta:    positive (+), zero (0), negative (-)
 *   2. Clamping:         result above 0, result exactly 0, result below 0
 *   3. Stat field:       HP, MANA, STR, DEF, ENERGY
 *
 *   Additional concern: isolation — modifyBy must not touch sibling fields.
 */
public class StatsModifyByTest {

    private Stats stats;

    /**
     * Fresh Stats object before every test.
     * All fields start at 0 by default (Java initialises int fields to 0).
     */
    @BeforeEach
    public void setUp() {
        stats = new Stats();
    }

    // -----------------------------------------------------------------------
    // Test 1: Positive delta increases the stat (HP example)
    // Partition: delta > 0, result > 0  (no clamping triggered)
    // -----------------------------------------------------------------------
    @Test
    public void testPositiveDeltaIncreasesHp() {
        // Arrange
        stats.set(StatType.HP, 10);

        // Act
        stats.modifyBy(StatType.HP, 5);

        // Assert
        assertEquals(15, stats.get(StatType.HP),
                "HP should increase by the positive delta");
    }

    // -----------------------------------------------------------------------
    // Test 2: Negative delta decreases the stat without going below 0 (ENERGY)
    // Partition: delta < 0, result > 0  (no clamping triggered)
    // -----------------------------------------------------------------------
    @Test
    public void testNegativeDeltaDecreasesEnergy() {
        // Arrange
        stats.set(StatType.ENERGY, 100);

        // Act
        stats.modifyBy(StatType.ENERGY, -30);

        // Assert
        assertEquals(70, stats.get(StatType.ENERGY),
                "ENERGY should decrease by the magnitude of the negative delta");
    }

    // -----------------------------------------------------------------------
    // Test 3: Result exactly zero — delta brings stat precisely to 0 (MANA)
    // Partition: delta < 0, result == 0  (boundary of clamping)
    // -----------------------------------------------------------------------
    @Test
    public void testDeltaBringsManaExactlyToZero() {
        // Arrange
        stats.set(StatType.MANA, 20);

        // Act
        stats.modifyBy(StatType.MANA, -20);

        // Assert
        assertEquals(0, stats.get(StatType.MANA),
                "MANA should be exactly 0 when delta perfectly cancels the current value");
    }

    // -----------------------------------------------------------------------
    // Test 4: Over-drain is clamped to 0 — stat cannot go negative (STR)
    // Partition: delta < 0, old + delta < 0  (clamping IS triggered)
    // -----------------------------------------------------------------------
    @Test
    public void testClampingPreventsNegativeStat() {
        // Arrange
        stats.set(StatType.STR, 5);

        // Act — subtract more than the current value
        stats.modifyBy(StatType.STR, -50);

        // Assert
        assertEquals(0, stats.get(StatType.STR),
                "STR must be clamped to 0 when delta would make it negative");
    }

    // -----------------------------------------------------------------------
    // Test 5: Zero delta leaves the stat unchanged (DEF)
    // Partition: delta == 0  (identity operation)
    // -----------------------------------------------------------------------
    @Test
    public void testZeroDeltaLeavesStatUnchanged() {
        // Arrange
        stats.set(StatType.DEF, 8);

        // Act
        stats.modifyBy(StatType.DEF, 0);

        // Assert
        assertEquals(8, stats.get(StatType.DEF),
                "DEF should remain unchanged when delta is 0");
    }

    // -----------------------------------------------------------------------
    // Test 6: No upper-bound clamp — large positive delta is stored as-is (HP)
    // Partition: delta > 0, result >> 0  (verifies absence of upper cap)
    // -----------------------------------------------------------------------
    @Test
    public void testNoUpperBoundClampOnLargePositiveDelta() {
        // Arrange
        stats.set(StatType.HP, 100);

        // Act
        stats.modifyBy(StatType.HP, 9_999);

        // Assert
        assertEquals(10_099, stats.get(StatType.HP),
                "HP should not be capped; modifyBy has no upper-bound clamp");
    }

    // -----------------------------------------------------------------------
    // Test 7: Isolation — modifying one stat must not affect sibling fields
    // Partition: side-effect correctness across all five StatType values
    // -----------------------------------------------------------------------
    @Test
    public void testModifyByDoesNotAffectOtherStats() {
        // Arrange — give every stat a distinct non-zero value
        stats.set(StatType.HP,     10);
        stats.set(StatType.MANA,   20);
        stats.set(StatType.STR,    30);
        stats.set(StatType.DEF,    40);
        stats.set(StatType.ENERGY, 50);

        // Act — only modify ENERGY
        stats.modifyBy(StatType.ENERGY, -10);

        // Assert — ENERGY changed, all others unchanged
        assertEquals(10, stats.get(StatType.HP),
                "HP must not be affected by a change to ENERGY");
        assertEquals(20, stats.get(StatType.MANA),
                "MANA must not be affected by a change to ENERGY");
        assertEquals(30, stats.get(StatType.STR),
                "STR must not be affected by a change to ENERGY");
        assertEquals(40, stats.get(StatType.DEF),
                "DEF must not be affected by a change to ENERGY");
        assertEquals(40, stats.get(StatType.ENERGY),
                "ENERGY should now be 40 (50 - 10)");
    }
}