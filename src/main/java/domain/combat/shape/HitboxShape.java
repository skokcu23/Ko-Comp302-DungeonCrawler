package domain.combat.shape;

import domain.character.Character;

/**
 * Geometry of an attack hitbox. Implementations define the spatial
 * footprint of an attack: circle for projectiles, arc for sword swings,
 * rectangle for spear thrusts, and so on.
 *
 * Shapes are positioned at the hitbox's current (x, y) coordinates and
 * may have orientation (encoded as an angle in radians) for shapes that
 * care about direction.
 *
 * Pure geometry — no game state, no damage logic. The collision system
 * uses overlaps() to decide who to hit; the hitbox handles damage.
 */
public interface HitboxShape {

    /**
     * Returns true if the given character's position falls within this
     * shape, given the shape's anchor coordinates and orientation.
     *
     * @param anchorX  shape's center x in pixels
     * @param anchorY  shape's center y in pixels
     * @param angleRad shape's orientation; ignored by direction-agnostic shapes
     * @param target   character to test against
     */
    boolean overlaps(double anchorX, double anchorY, double angleRad, Character target);
}