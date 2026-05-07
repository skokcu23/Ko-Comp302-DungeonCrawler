package domain.motion;

/**
 * Subscribers to a Hero's motion updates. Notified each frame with the
 * hero's intended velocity — i.e., the velocity before collision
 * processing, so observers can react to hero intent rather than to
 * realized motion.
 *
 * Used by ShadowClone to mirror the hero's motion (inverted), but
 * intentionally generic so future entities (escort NPCs, magic familiars,
 * etc.) can also subscribe.
 */
public interface MotionObserver {

    /**
     * Called once per frame, after the hero's input has been translated
     * into velocity but before collision processing.
     *
     * @param Vx        hero's intended X velocity this frame
     * @param Vy        hero's intended Y velocity this frame
     * @param deltaTime frame duration in seconds
     */
    void onHeroMotion(double Vx, double Vy, double deltaTime);
}
