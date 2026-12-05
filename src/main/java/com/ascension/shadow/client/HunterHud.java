package com.ascension.shadow.client;

import com.ascension.shadow.HunterData;
import com.ascension.shadow.Monsters;
import com.ascension.shadow.Network;
import com.ascension.shadow.Progression;
import com.ascension.shadow.Skill;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.Locale;

public final class HunterHud {
    private static final int SLOT = 30;

    private HunterHud() {}

    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen()) return;

        HunterData d = ClientHunter.data;
        Network.CombatPayload c = ClientHunter.combat;
        int x = 6, y = 6, w = 140;
        g.fillGradient(x, y, x + w, y + 52, 0xC00A1B3D, 0xC0030712);
        g.renderOutline(x, y, w, 52, 0xFF3FA9FF);
        g.drawString(mc.font, Component.translatable("hud.shadowascension.level",
                d.level(), Progression.rank(d.level())), x + 6, y + 5, 0xFFE8F6FF, true);
        if (d.points() > 0) g.drawString(mc.font, "+" + d.points(), x + w - 24, y + 5, 0xFFFFD75E, true);

        float xp = d.level() >= Progression.MAX_LEVEL
                ? 1.0F : (float) d.xp() / Progression.xpToNext(d.level());
        bar(g, x + 6, y + 18, w - 12, xp, 0xFF7FDBFF, 0xFF2B6BFF);
        bar(g, x + 6, y + 27, w - 12, Math.min(1.0F, (float) c.mana() / Math.max(1, c.maxMana())),
                0xFFC38BFF, 0xFF6A2BD9);
        g.drawString(mc.font, Component.translatable("hud.shadowascension.quest", c.quest(), Monsters.QUEST_GOAL),
                x + 6, y + 37, 0xFFFFD75E, true);

        // Skill bar in the bottom right corner.
        int[] cooldowns = {c.dash(), c.slash(), c.burst(), c.arise()};
        Skill[] skills = Skill.values();
        int left = g.guiWidth() - skills.length * (SLOT + 4) - 4;
        int top = g.guiHeight() - SLOT - 36;
        for (Skill skill : skills) {
            int i = skill.ordinal();
            int sx = left + i * (SLOT + 4);
            boolean locked = d.level() < skill.level;
            boolean ready = !locked && cooldowns[i] == 0 && c.mana() >= skill.mana;
            g.fillGradient(sx, top, sx + SLOT, top + SLOT, 0xD0141038, 0xD0050310);
            g.renderOutline(sx, top, SLOT, SLOT, ready ? 0xFFB98BFF : 0xFF45405F);
            String key = ShadowAscensionClient.SKILL_KEYS[i].getTranslatedKeyMessage().getString();
            g.drawCenteredString(mc.font, key, sx + SLOT / 2, top + 5, ready ? 0xFFFFFFFF : 0xFF8A86A6);
            Component name = Component.translatable("key.shadowascension." + skill.name().toLowerCase(Locale.ROOT));
            g.drawCenteredString(mc.font, name, sx + SLOT / 2, top + SLOT + 3, 0xFFD9CCFF);
            if (locked) {
                g.drawCenteredString(mc.font, "Lv" + skill.level, sx + SLOT / 2, top + 18, 0xFF8A86A6);
            } else if (cooldowns[i] > 0) {
                int shade = (SLOT - 2) * cooldowns[i] / skill.cooldown;
                g.fill(sx + 1, top + SLOT - 1 - shade, sx + SLOT - 1, top + SLOT - 1, 0x90000000);
                g.drawCenteredString(mc.font, (cooldowns[i] + 19) / 20 + "s", sx + SLOT / 2, top + 18, 0xFFFFB45E);
            }
        }
        SystemPopup.render(g, mc.font);
    }

    private static void bar(GuiGraphics g, int x, int y, int width, float progress, int from, int to) {
        g.fill(x, y, x + width, y + 5, 0xFF102038);
        g.fillGradient(x, y, x + (int) (width * progress), y + 5, from, to);
    }
}
