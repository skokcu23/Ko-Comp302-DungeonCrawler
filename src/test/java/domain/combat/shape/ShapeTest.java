package domain.combat.shape;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import domain.character.Stats;
import domain.character.enemy.Knight;

class ShapeTest {

    private Knight target;

    @BeforeEach
    void setUp() {
        target = new Knight();
        target.setStats(new Stats());
    }

    // ============================================================
    // CircleShape
    // ============================================================

    @Test
    void circle_overlapsTargetInsideRadius() {
        CircleShape c = new CircleShape(30);
        target.setX(10);
        target.setY(0);
        assertTrue(c.overlaps(0, 0, 0, target));
    }

    @Test
    void circle_doesNotOverlapTargetOutsideRadius() {
        CircleShape c = new CircleShape(30);
        target.setX(100);
        target.setY(0);
        assertFalse(c.overlaps(0, 0, 0, target));
    }

    @Test
    void circle_ignoresAngle() {
        CircleShape c = new CircleShape(30);
        target.setX(10);
        target.setY(0);
        assertTrue(c.overlaps(0, 0, 0, target));
        assertTrue(c.overlaps(0, 0, Math.PI, target));
        assertTrue(c.overlaps(0, 0, Math.PI / 2, target));
    }

    // ============================================================
    // ArcShape — this is the critical shape for melee
    // ============================================================

    @Test
    void arc_overlapsTargetInFront() {
        // 90-degree wide arc pointing east (angle 0).
        ArcShape arc = new ArcShape(50, Math.toRadians(45));

        target.setX(40); // directly east, within radius
        target.setY(0);
        assertTrue(arc.overlaps(0, 0, 0, target),
                "Target directly in front should be hit");
    }

    @Test
    void arc_doesNotOverlapTargetBehind() {
        ArcShape arc = new ArcShape(50, Math.toRadians(45));

        target.setX(-40); // directly west — behind for an east-facing arc
        target.setY(0);
        assertFalse(arc.overlaps(0, 0, 0, target),
                "Target behind attacker should not be hit");
    }

    @Test
    void arc_doesNotOverlapTargetOutsideAngle() {
        // 45-degree wide arc (half-angle 22.5).
        // Target at 60 degrees up is outside the cone.
        ArcShape arc = new ArcShape(100, Math.toRadians(22.5));

        target.setX(50);
        target.setY(86.6); // ~60 degrees
        assertFalse(arc.overlaps(0, 0, 0, target),
                "Target outside angular range should not be hit");
    }

    @Test
    void arc_orientationFollowsAngle() {
        // Same target position, different arc orientations.
        ArcShape arc = new ArcShape(50, Math.toRadians(20));
        target.setX(0);
        target.setY(40); // due north

        // Arc facing east — should NOT hit.
        assertFalse(arc.overlaps(0, 0, 0, target),
                "East-facing arc should not hit due-north target");

        // Arc facing north — SHOULD hit.
        assertTrue(arc.overlaps(0, 0, Math.PI / 2, target),
                "North-facing arc should hit due-north target");
    }
}