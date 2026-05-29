package domain.combat.policy;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import domain.character.Hero;
import domain.character.Stats;
import domain.character.enemy.Knight;
import domain.combat.Hitbox;
import domain.combat.motion.StaticMotion;
import domain.combat.shape.CircleShape;

/**
 * Direct unit tests for hit policies. These don't need a World — they
 * just exercise the policy logic against a stub hitbox and stub targets.
 */
class HitPolicyTest {

    private Hitbox dummyHitbox;
    private Knight target1;
    private Knight target2;

    @BeforeEach
    void setUp() {
        Hero stubAttacker = new Hero();
        Stats heroStats = new Stats();
        stubAttacker.setStats(heroStats);

        dummyHitbox = new Hitbox(
                stubAttacker, 5,
                new CircleShape(10),
                new StaticMotion(),
                new SingleHitPolicy(), // overridden in each test
                "test", 0, 0, 0, 1.0);

        target1 = new Knight();
        target1.setStats(new Stats());
        target2 = new Knight();
        target2.setStats(new Stats());
    }

    // ============================================================
    // SingleHitPolicy
    // ============================================================

    @Test
    void singleHit_damagesFirstTarget() {
        SingleHitPolicy p = new SingleHitPolicy();
        assertTrue(p.shouldDamage(dummyHitbox, target1),
                "First target should always take damage");
    }

    @Test
    void singleHit_expiresAfterDamaging() {
        SingleHitPolicy p = new SingleHitPolicy();
        assertTrue(p.expireAfterHit(dummyHitbox, target1),
                "SingleHitPolicy must expire after the first hit");
    }

    // ============================================================
    // HitEachOncePolicy — the policy involved in the suspected bug
    // ============================================================

    @Test
    void hitEachOnce_damagesNewTarget() {
        HitEachOncePolicy p = new HitEachOncePolicy();
        assertTrue(p.shouldDamage(dummyHitbox, target1),
                "New target should be damaged");
    }

    @Test
    void hitEachOnce_doesNotDamageSameTargetTwice() {
        // This is the critical test. If this fails, the policy is
        // broken and explains the one-shot bug.
        HitEachOncePolicy p = new HitEachOncePolicy();

        assertTrue(p.shouldDamage(dummyHitbox, target1));
        p.expireAfterHit(dummyHitbox, target1); // marks as hit

        assertFalse(p.shouldDamage(dummyHitbox, target1),
                "Target already hit must not be hit again");
    }

    @Test
    void hitEachOnce_allowsDifferentTargets() {
        // After hitting target1, target2 should still be hittable.
        HitEachOncePolicy p = new HitEachOncePolicy();

        p.expireAfterHit(dummyHitbox, target1);

        assertTrue(p.shouldDamage(dummyHitbox, target2),
                "Different target should still be hittable");
    }

    @Test
    void hitEachOnce_neverExpiresHitbox() {
        // The policy is "hit each once" — the hitbox keeps living
        // even after damaging targets, until lifetime runs out.
        HitEachOncePolicy p = new HitEachOncePolicy();

        assertFalse(p.expireAfterHit(dummyHitbox, target1),
                "HitEachOncePolicy should NOT expire the hitbox after a hit");
    }

    // ============================================================
    // Piercing policy
    // ============================================================

    @Test
    void piercing_damagesSameTargetRepeatedly() {
        PiercingPolicy p = new PiercingPolicy();

        assertTrue(p.shouldDamage(dummyHitbox, target1));
        p.expireAfterHit(dummyHitbox, target1);
        assertTrue(p.shouldDamage(dummyHitbox, target1),
                "PiercingPolicy hits the same target repeatedly");
    }

    @Test
    void piercing_neverExpires() {
        PiercingPolicy p = new PiercingPolicy();
        assertFalse(p.expireAfterHit(dummyHitbox, target1));
    }
}