package UI.interfaces;

import domain.combat.Hitbox;
import java.awt.Graphics2D;

/**
 * Renders a hitbox to the screen. One implementation per visual style
 * (arrow, magic bolt, swinging sword, etc.).
 *
 * Renderers are stateless — every piece of information they need comes
 * from the Hitbox they're given. This means the same renderer instance
 * is safely shared across all hitboxes of its kind.
 *
 * To add a new hitbox visual:
 * 1. Implement this interface in a new class.
 * 2. Register the class against its kind string(s) in
 * HitboxRenderers.installDefaults() (or wherever you do startup
 * registration).
 *
 * The combat system identifies hitboxes by a kind string set at
 * construction (e.g. "projectile:bow", "melee_arc:sword"). The
 * HitboxRendererRegistry does the kind-string → renderer dispatch;
 * renderers themselves don't need to know their kind string.
 */
public interface HitboxRenderer {
    void draw(Graphics2D g2, Hitbox hitbox);
}