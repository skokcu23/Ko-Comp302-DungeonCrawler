package domain.combat;

import domain.character.Character;
import domain.combat.motion.HitboxMotion;
import domain.combat.policy.HitPolicy;
import domain.combat.shape.HitboxShape;

/**
 * A temporary damaging entity in the world, composed from three
 * orthogonal strategies: a shape (where it hits), a motion (how it
 * moves), and a hit policy (what happens after hitting).
 *
 * Hitboxes carry their attacker so collision can exclude friendly fire,
 * and an atk value used by DamageCalculator at impact time. The actual
 * damage formula lives in the calculator — the hitbox just carries the
 * inputs.
 *
 * Hitboxes are NOT characters and NOT GameObjects. They live in their
 * own world list, ticked by HitboxCollisionSystem each frame.
 */
public class Hitbox {

    private final Character attacker;
    private final int atk;
    private final HitboxShape shape;
    private final HitboxMotion motion;
    private final HitPolicy policy;
    private final String kind; // logical identifier for UI rendering ("arrow", "sword_arc")

    private double x;
    private double y;
    private double angleRad;
    private final double initialLifetimeSeconds;
    private double remainingSeconds;
    private final boolean blockedByWalls;

    private boolean expired = false;

    public Hitbox(Character attacker, int atk, HitboxShape shape,
            HitboxMotion motion, HitPolicy policy, String kind,
            double x, double y, double angleRad, double lifetimeSeconds,
            boolean blockedByWalls) {
        this.attacker = attacker;
        this.atk = atk;
        this.shape = shape;
        this.motion = motion;
        this.policy = policy;
        this.kind = kind;
        this.x = x;
        this.y = y;
        this.angleRad = angleRad;
        this.initialLifetimeSeconds = lifetimeSeconds;
        this.remainingSeconds = lifetimeSeconds;
        this.blockedByWalls = blockedByWalls;
    }

    // Keep the old constructor for backward compat — defaults to not blocked.
    public Hitbox(Character attacker, int atk, HitboxShape shape,
            HitboxMotion motion, HitPolicy policy, String kind,
            double x, double y, double angleRad, double lifetimeSeconds) {
        this(attacker, atk, shape, motion, policy, kind,
                x, y, angleRad, lifetimeSeconds, false);
    }

    /** 0.0 just spawned → 1.0 about to expire. */
    public double getProgress() {
        if (initialLifetimeSeconds <= 0)
            return 1.0;
        return 1.0 - (remainingSeconds / initialLifetimeSeconds);
    }

    /** Advances motion and decrements lifetime. */
    public void tick(double deltaTime) {
        motion.tick(deltaTime, this);
        remainingSeconds -= deltaTime;
        if (remainingSeconds <= 0) {
            expired = true;
        }
    }

    public boolean canHit(Character target) {
        // Universal exclusions: don't damage yourself, don't damage clones.
        if (target == attacker)
            return false;
        if (target instanceof domain.character.ShadowClone)
            return false;
        return shape.overlaps(x, y, angleRad, target) && policy.shouldDamage(this, target);
    }

    /** Called by the collision system after a successful hit. */
    public void registerHit(Character target) {
        if (policy.expireAfterHit(this, target)) {
            expired = true;
        }
    }

    public boolean isBlockedByWalls() {
        return blockedByWalls;
    }

    public boolean isExpired() {
        return expired;
    }

    public void markExpired() {
        this.expired = true;
    }

    public Character getAttacker() {
        return attacker;
    }

    public int getAtk() {
        return atk;
    }

    public String getKind() {
        return kind;
    }

    public HitboxShape getShape() {
        return shape;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getAngleRad() {
        return angleRad;
    }

    public void setX(double x) {
        this.x = x;
    }

    public void setY(double y) {
        this.y = y;
    }

    public void setAngleRad(double a) {
        this.angleRad = a;
    }

}