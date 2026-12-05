package com.ascension.shadow.client;

import com.ascension.shadow.Network;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/** The animated System window that slides in at the top of the screen. */
public final class SystemPopup {
    private static final long DURATION = 3500;
    private static Network.PopupPayload current;
    private static long started;

    private SystemPopup() {}

    public static void clear() {
        current = null;
        ClientHunter.popups.clear();
    }

    public static void render(GuiGraphics g, Font font) {
        long now = Util.getMillis();
        if (current == null || now - started > DURATION) {
            current = ClientHunter.popups.poll();
            started = now;
            if (current == null) return;
        }
        long age = now - started;
        // Opens from a thin line, stays, then closes again.
        float open = Math.min(1.0F, Math.min(age / 250.0F, (DURATION - age) / 250.0F));
        if (open <= 0) return;

        int w = Math.max(170, Math.max(font.width(current.title()), font.width(current.text())) + 30);
        int h = 46;
        int cx = g.guiWidth() / 2;
        int cy = 36;
        int hw = (int) (w / 2 * Math.min(1.0F, open * 2));
        int hh = Math.max(1, (int) (h / 2 * Math.max(0.05F, open * 2 - 1)));

        g.fill(cx - hw - 2, cy - hh - 2, cx + hw + 2, cy + hh + 2, 0x403FA9FF);
        g.fillGradient(cx - hw, cy - hh, cx + hw, cy + hh, 0xE00A1B3D, 0xE0030712);
        g.fill(cx - hw, cy - hh, cx + hw, cy - hh + 1, 0xFF9BE4FF);
        g.fill(cx - hw, cy + hh - 1, cx + hw, cy + hh, 0xFF9BE4FF);
        if (open < 1.0F) return;

        g.drawCenteredString(font, current.title(), cx, cy - 14, 0xFF9BE4FF);
        g.fill(cx - w / 2 + 10, cy - 2, cx + w / 2 - 10, cy - 1, 0xFF2B6BFF);
        g.drawCenteredString(font, current.text(), cx, cy + 6, 0xFFFFFFFF);
    }
}
