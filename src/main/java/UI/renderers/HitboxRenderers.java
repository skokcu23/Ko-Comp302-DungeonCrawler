package UI.renderers;

import UI.hitboxrenderers.GlowOrbRenderer;
import UI.hitboxrenderers.MagicStaffRenderer;
import UI.hitboxrenderers.ProjectileRenderer;
import UI.hitboxrenderers.SwingingMeleeRenderer;
import UI.hitboxrenderers.ThrustRenderer;
import UI.registeries.HitboxRendererRegistry;
import UI.registeries.SpriteRegistry;

import java.awt.Color;

/**
 * One-time wiring of the default hitbox renderers. Call
 * installDefaults() once at startup, after SpriteRegistry.init() (since
 * some renderers reference sprite fields).
 *
 * This is the place to define which kind strings map to which visuals.
 * Adding a new hitbox visual:
 * 1. Implement HitboxRenderer (or reuse an existing implementation
 * with different parameters).
 * 2. Add a register(...) line here.
 *
 * The combat system stays unchanged — it just emits a kind string when
 * spawning the hitbox, and the registry handles the rest.
 */
public final class HitboxRenderers {

    /** Render size for arrow sprites in pixels. */
    private static final int ARROW_SIZE_PX = 24;

    /** Sorcerer magic bolt visual parameters. */
    private static final Color MAGIC_BOLT_COLOR = new Color(60, 100, 255);
    private static final int MAGIC_BOLT_RADIUS = 7;

    public static void installDefaults() {
        SwingingMeleeRenderer melee = new SwingingMeleeRenderer();
        HitboxRendererRegistry.registerPrefix("melee_arc:", melee);
        HitboxRendererRegistry.register("knight_swing", melee);
        HitboxRendererRegistry.register("unarmed", melee);

        // All projectile:* kinds render as an arrow by default.
        ProjectileRenderer arrow = new ProjectileRenderer(
                SpriteRegistry.ARROW, ARROW_SIZE_PX);
        HitboxRendererRegistry.registerPrefix("projectile:", arrow);

        // Sorcerer bolt is a projectile but rendered as a glowing orb.
        // Exact match overrides the prefix above.
        HitboxRendererRegistry.register("projectile:sorcerer",
                new GlowOrbRenderer(MAGIC_BOLT_COLOR, MAGIC_BOLT_RADIUS));

        // Magic staff orb with particle trail.
        HitboxRendererRegistry.register("projectile:magic_staff",
                new MagicStaffRenderer());

        // Dagger and spear thrust animation.
        HitboxRendererRegistry.registerPrefix("thrust:", new ThrustRenderer());
    }

    private HitboxRenderers() {
    }
}