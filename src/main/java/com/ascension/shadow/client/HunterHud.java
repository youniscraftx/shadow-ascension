package com.ascension.shadow.client;

import com.ascension.shadow.HunterData;
import com.ascension.shadow.Monsters;
import com.ascension.shadow.Network;
import com.ascension.shadow.Skill;
import com.ascension.shadow.Progression;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.Locale;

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

        Network.CombatPayload c = ClientHunter.combat;
        g.fill(x, y + 30, x + w, y + 42, 0xB0050B1A);
        g.fill(x + 6, y + 34, x + 6 + barWidth, y + 38, 0xFF102038);
        int mana = (int) (barWidth * Math.min(1.0F, (float) c.mana() / Math.max(1, c.maxMana())));
        g.fillGradient(x + 6, y + 34, x + 6 + mana, y + 38, 0xFFC38BFF, 0xFF6A2BD9);

        int[] cooldowns = {c.dash(), c.slash(), c.burst()};
        for (Skill skill : Skill.values()) {
            int sy = y + 46 + skill.ordinal() * 12;
            int cooldown = cooldowns[skill.ordinal()];
            Component name = Component.translatable("key.shadowascension." + skill.name().toLowerCase(Locale.ROOT));
            Component key = ShadowAscensionClient.SKILL_KEYS[skill.ordinal()].getTranslatedKeyMessage();
            String state = d.level() < skill.level ? "Lv." + skill.level
                    : cooldown > 0 ? (cooldown + 19) / 20 + "s" : "READY";
            int color = d.level() < skill.level ? 0xFF6F7C8C : cooldown > 0 ? 0xFFFFB45E : 0xFF7FFFC4;
            g.drawString(mc.font, "[" + key.getString() + "] " + name.getString(), x + 2, sy, 0xFFE8F6FF, true);
            g.drawString(mc.font, state, x + 100, sy, color, true);
        }
        g.drawString(mc.font, Component.translatable("hud.shadowascension.quest", c.quest(), Monsters.QUEST_GOAL),
                x + 2, y + 84, 0xFFFFD75E, true);
    }
}
