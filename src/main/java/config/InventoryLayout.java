package config;

/**
 * Fixed pixel geometry for the inventory bag rendered in the HUD.
 *
 * This is the SINGLE SOURCE OF TRUTH for inventory layout. Both
 * GameScreen.drawInventory and GameScreen's click handler read from
 * here. Do not duplicate any of these numbers elsewhere — if you need
 * a position, derive it from these constants.
 *
 * The geometry is based on a fixed 4x4 bag sprite (16 slots) drawn at
 * a fixed location in the HUD. Slot indexing is row-major:
 * index = row * COLS + col
 *
 * To move the bag or change its size, edit only this file.
 */
public final class InventoryLayout {

    /** Number of slot rows visible in the bag sprite. */
    public static final int ROWS = 4;

    /** Number of slot columns visible in the bag sprite. */
    public static final int COLS = 4;

    /** Total slot count (= ROWS * COLS = INVENTORY_MAX_SIZE). */
    public static final int SLOT_COUNT = ROWS * COLS;

    /** X offset of the bag sprite relative to the HUD's left edge. */
    public static final int BAG_X_OFFSET = 5;

    /** Y position of the bag sprite (absolute, from top of screen). */
    public static final int BAG_Y = 168;

    /** Width of the bag sprite in pixels. */
    public static final int BAG_WIDTH = 180;

    /** Height of the bag sprite in pixels. */
    public static final int BAG_HEIGHT = 180;

    /**
     * Inset from the bag sprite edge to where the slot grid begins,
     * as a fraction of bag size. The bag sprite has decorative border
     * art around the slot grid; this skips past it.
     */
    public static final double GRID_INSET_X_RATIO = 0.17;
    public static final double GRID_INSET_Y_RATIO = 0.17;

    /** Slot grid size relative to bag size (after insets). */
    public static final double GRID_WIDTH_RATIO = 0.7;
    public static final double GRID_HEIGHT_RATIO = 0.8;

    // === Derived absolute positions (computed from HUD origin) ===

    /** Absolute X of the bag sprite's left edge. */
    public static int bagX(int hudOriginX) {
        return hudOriginX + BAG_X_OFFSET;
    }

    /** Absolute Y of the bag sprite's top edge. */
    public static int bagY() {
        return BAG_Y;
    }

    /** Absolute X of the slot grid's left edge. */
    public static int gridX(int hudOriginX) {
        return bagX(hudOriginX) + (int) (BAG_WIDTH * GRID_INSET_X_RATIO);
    }

    /** Absolute Y of the slot grid's top edge. */
    public static int gridY() {
        return BAG_Y + (int) (BAG_HEIGHT * GRID_INSET_Y_RATIO);
    }

    /** Width of one slot cell. */
    public static int cellWidth() {
        return (int) (BAG_WIDTH * GRID_WIDTH_RATIO) / COLS;
    }

    /** Height of one slot cell. */
    public static int cellHeight() {
        return (int) (BAG_HEIGHT * GRID_HEIGHT_RATIO) / ROWS;
    }

    /**
     * Returns the slot index (0..SLOT_COUNT-1) at the given absolute
     * pixel position, or -1 if the position is outside the slot grid.
     *
     * Use this in click handlers. Do not roll your own pixel-to-slot
     * math anywhere else.
     */
    public static int slotAt(int pixelX, int pixelY, int hudOriginX) {
        int gx0 = gridX(hudOriginX);
        int gy0 = gridY();
        int cw = cellWidth();
        int ch = cellHeight();
        int gx1 = gx0 + cw * COLS;
        int gy1 = gy0 + ch * ROWS;

        if (pixelX < gx0 || pixelX >= gx1 || pixelY < gy0 || pixelY >= gy1) {
            return -1;
        }

        int col = (pixelX - gx0) / cw;
        int row = (pixelY - gy0) / ch;

        // Defensive clamp in case of any rounding edge case.
        if (col < 0 || col >= COLS || row < 0 || row >= ROWS) {
            return -1;
        }

        return row * COLS + col;
    }

    /**
     * Returns the top-left pixel coordinate of the slot at the given
     * row and column. Used by rendering code.
     */
    public static int slotPixelX(int col, int hudOriginX) {
        return gridX(hudOriginX) + col * cellWidth();
    }

    public static int slotPixelY(int row) {
        return gridY() + row * cellHeight();
    }

    private InventoryLayout() {
        // utility class — no instances
    }
}