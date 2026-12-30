package atomicstryker.infernalmobs.client;

import java.lang.reflect.Field;

import cpw.mods.fml.common.Loader;

/**
 * Keeps the Infernal Mobs health bar from drawing on top of the Waila tooltip. Waila is an optional mod and this
 * class talks to it purely through reflection on its public behaviour (the tooltip it is currently showing), so
 * Infernal Mobs compiles and runs unchanged whether Waila is installed or not, and on any Waila version whose
 * overlay classes keep their names. Anything unexpected simply disables the compatibility shift.
 */
final class WailaHudCompat {

    private static final int MARGIN = 4;

    /**
     * The Infernal bar normally occupies roughly y=1..60 in scaled GUI coordinates (name, bar and up to three
     * modifier lines). A Waila box entirely below this zone cannot collide with it.
     */
    private static final int BAR_ZONE_BOTTOM = 64;

    private static boolean resolveAttempted;
    private static boolean available;
    private static Field tooltipField;
    private static Field tooltipXField;
    private static Field tooltipYField;
    private static Field tooltipWField;
    private static Field tooltipHField;
    private static Field scaleField;

    private WailaHudCompat() {}

    /**
     * @return how far down (in scaled GUI pixels) the Infernal bar should be shifted so that its top sits below the
     *         Waila tooltip, or 0 when Waila is absent, shows nothing, or its box would not overlap the bar
     */
    static int verticalShift(int screenWidth, int barWidth) {
        Object tooltip = currentWailaTooltip();
        if (tooltip == null) {
            return 0;
        }
        try {
            float scale = scaleField.getFloat(null);
            if (scale <= 0F) {
                scale = 1F;
            }
            int x = tooltipXField.getInt(tooltip);
            int y = tooltipYField.getInt(tooltip);
            int left = Math.round(x * scale);
            int top = Math.round(y * scale);
            int right = Math.round((x + tooltipWField.getInt(tooltip)) * scale);
            int bottom = Math.round((y + tooltipHField.getInt(tooltip) + 1) * scale);

            int barLeft = screenWidth / 2 - barWidth / 2;
            int barRight = barLeft + barWidth;
            if (right < barLeft || left > barRight || top >= BAR_ZONE_BOTTOM || bottom < 0) {
                return 0;
            }
            // The Infernal bar normally starts at y=1; place its top just below the Waila box.
            return Math.max(0, bottom + MARGIN - 1);
        } catch (Exception e) {
            return 0;
        }
    }

    private static Object currentWailaTooltip() {
        if (!resolveAttempted) {
            resolve();
        }
        if (!available) {
            return null;
        }
        try {
            return tooltipField.get(null);
        } catch (Exception e) {
            return null;
        }
    }

    private static void resolve() {
        resolveAttempted = true;
        try {
            if (!Loader.isModLoaded("Waila")) {
                return;
            }
            Class<?> tickHandler = Class.forName("mcp.mobius.waila.overlay.WailaTickHandler");
            tooltipField = tickHandler.getDeclaredField("tooltip");
            tooltipField.setAccessible(true);

            Class<?> tooltipClass = Class.forName("mcp.mobius.waila.overlay.Tooltip");
            tooltipXField = tooltipClass.getDeclaredField("x");
            tooltipYField = tooltipClass.getDeclaredField("y");
            tooltipWField = tooltipClass.getDeclaredField("w");
            tooltipHField = tooltipClass.getDeclaredField("h");
            tooltipXField.setAccessible(true);
            tooltipYField.setAccessible(true);
            tooltipWField.setAccessible(true);
            tooltipHField.setAccessible(true);

            scaleField = Class.forName("mcp.mobius.waila.overlay.OverlayConfig")
                .getField("scale");

            available = true;
        } catch (Throwable t) {
            // Waila present but its internals differ from the versions this was written against: no shift, no error.
            available = false;
        }
    }
}
