package com.ascension.shadow.client;

import com.ascension.shadow.HunterData;
import com.ascension.shadow.Progression;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public final class HunterHud {
    private HunterHud() {}

    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen()) return;

        HunterData d = ClientHunter.data;
        int x = 6, y = 6, w = 130;
        g.fill(x, y, x + w, y + 28, 0xB0050B1A);
        g.renderOutline(x, y, w, 28, 0xFF3FA9FF);
        g.drawString(mc.font, Component.translatable("hud.shadowascension.level",
                d.level(), Progression.rank(d.level())), x + 6, y + 5, 0xFFE8F6FF, true);

        float progress = d.level() >= Progression.MAX_LEVEL
                ? 1.0F : (float) d.xp() / Progression.xpToNext(d.level());
        int barWidth = w - 12;
        g.fill(x + 6, y + 18, x + 6 + barWidth, y + 22, 0xFF102038);
        g.fillGradient(x + 6, y + 18, x + 6 + (int) (barWidth * progress), y + 22, 0xFF7FDBFF, 0xFF2B6BFF);
        if (d.points() > 0) g.drawString(mc.font, "+" + d.points(), x + w - 24, y + 5, 0xFFFFD75E, true);
    }
}
