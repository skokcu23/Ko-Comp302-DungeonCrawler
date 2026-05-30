package UI.registeries;

import domain.combat.Hitbox;
import java.awt.Graphics2D;
import java.util.HashMap;
import java.util.Map;

import UI.interfaces.HitboxRenderer;

/**
 * Maps hitbox kind strings to the renderer responsible for drawing them.
 * The registry is populated once at startup (typically right after sprite
 * loading) via register(...).
 *
 * Multiple kinds can share a renderer instance — register the same
 * renderer object under each kind string. Renderers are stateless, so
 * sharing is safe.
 *
 * Two dispatch strategies are supported:
 * - Exact match: register("projectile:bow", arrowRenderer)
 * - Prefix match: registerPrefix("projectile:", arrowRenderer)
 *
 * Exact match takes priority over prefix match. This lets you register
 * a generic prefix fallback ("projectile:" → arrow) and then override
 * specific kinds ("projectile:sorcerer" → magic bolt) without ordering
 * concerns.
 *
 * If no renderer is registered for a hitbox's kind, draw is a silent
 * no-op. This is intentional — a missing renderer should not crash the
 * game, just fail to display.
 */
public final class HitboxRendererRegistry {

    private static final Map<String, HitboxRenderer> EXACT = new HashMap<>();
    private static final Map<String, HitboxRenderer> PREFIX = new HashMap<>();

    public static void register(String kind, HitboxRenderer renderer) {
        EXACT.put(kind, renderer);
    }

    public static void registerPrefix(String kindPrefix, HitboxRenderer renderer) {
        PREFIX.put(kindPrefix, renderer);
    }

    /**
     * Renders a hitbox using the registered renderer for its kind. No-op
     * if no renderer matches. Exact matches win over prefix matches; if
     * multiple prefixes match, the longest wins.
     */
    public static void draw(Graphics2D g2, Hitbox hitbox) {
        HitboxRenderer renderer = lookup(hitbox.getKind());
        if (renderer != null) {
            renderer.draw(g2, hitbox);
        }
    }

    /** Visible for testing. */
    static HitboxRenderer lookup(String kind) {
        if (kind == null)
            return null;

        HitboxRenderer exact = EXACT.get(kind);
        if (exact != null)
            return exact;

        // Pick the longest matching prefix so more-specific prefixes win.
        HitboxRenderer best = null;
        int bestLen = -1;
        for (Map.Entry<String, HitboxRenderer> e : PREFIX.entrySet()) {
            if (kind.startsWith(e.getKey()) && e.getKey().length() > bestLen) {
                best = e.getValue();
                bestLen = e.getKey().length();
            }
        }
        return best;
    }

    /** Drops every registration. Use only in tests. */
    static void clearForTesting() {
        EXACT.clear();
        PREFIX.clear();
    }

    private HitboxRendererRegistry() {
    }
}