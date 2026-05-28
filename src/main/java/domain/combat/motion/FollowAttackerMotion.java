package domain.combat.motion;

import domain.character.Character;
import domain.combat.Hitbox;

/**
 * Keeps the hitbox glued to its attacker's position each frame. Use for
 * melee swings that should track the attacker if they move during the
 * swing window — the arc stays in front of you as you reposition.
 *
 * Offset from attacker (relative to attacker's facing) is fixed at
 * construction; useful for hitboxes that should appear slightly ahead
 * of the attacker rather than centered on them.
 */
public class FollowAttackerMotion implements HitboxMotion {

    private final Character attacker;
    private final double offsetForward;

    public FollowAttackerMotion(Character attacker, double offsetForward) {
        this.attacker = attacker;
        this.offsetForward = offsetForward;
    }

    @Override
    public void tick(double deltaTime, Hitbox hitbox) {
        double cos = Math.cos(hitbox.getAngleRad());
        double sin = Math.sin(hitbox.getAngleRad());
        hitbox.setX(attacker.getX() + cos * offsetForward);
        hitbox.setY(attacker.getY() + sin * offsetForward);
    }
}