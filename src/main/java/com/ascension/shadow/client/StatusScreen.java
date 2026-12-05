package com.ascension.shadow.client;

import com.ascension.shadow.HunterData;
import com.ascension.shadow.Network;
import com.ascension.shadow.Progression;
import com.ascension.shadow.Stat;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/** The "System" window. Drawn entirely with code, so it needs no texture files. */
public class StatusScreen extends Screen {
    private static final int WIDTH = 240;
    private static final int HEIGHT = 214;
    private static final int ROW = 20;

    private final Button[] plus = new Button[Stat.values().length];
    private int left;
    private int top;

    public StatusScreen() {
        super(Component.translatable("screen.shadowascension.status"));
    }

    @Override
    protected void init() {
        left = (width - WIDTH) / 2;
        top = (height - HEIGHT) / 2;
        for (Stat stat : Stat.values()) {
            int i = stat.ordinal();
            plus[i] = addRenderableWidget(Button.builder(Component.literal("+"), button ->
                            PacketDistributor.sendToServer(
                                    new Network.SpendPayload(i, hasShiftDown() ? 10 : 1)))
                    .bounds(left + WIDTH - 36, top + 82 + i * ROW, 20, 18)
                    .build());
        }
        addRenderableWidget(Button.builder(Component.translatable("screen.shadowascension.shop_button"),
                        button -> minecraft.setScreen(new ShopScreen()))
                .bounds(left + WIDTH - 60, top + 30, 46, 16)
                .build());
        updateButtons();
    }

    private void updateButtons() {
        HunterData d = ClientHunter.data;
        for (Stat stat : Stat.values()) {
            plus[stat.ordinal()].active = d.points() > 0 && d.stat(stat) < Progression.MAX_STAT;
        }
    }

    @Override
    public void tick() {
        updateButtons();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(g, mouseX, mouseY, partialTick);
        // Pulsing blue border.
        double pulse = (Math.sin(Util.getMillis() / 350.0) + 1) / 2;
        int glow = (int) (60 + 100 * pulse);
        for (int i = 4; i >= 1; i--) {
            g.renderOutline(left - i, top - i, WIDTH + i * 2, HEIGHT + i * 2,
                    ((glow / i) << 24) | 0x3FA9FF);
        }
        g.fillGradient(left, top, left + WIDTH, top + HEIGHT, 0xF00A1730, 0xF0030712);
        g.renderOutline(left, top, WIDTH, HEIGHT, 0xFF7FDBFF);
        g.fill(left + 12, top + 24, left + WIDTH - 12, top + 25, 0xFF3FA9FF);
        g.fill(left + 12, top + 74, left + WIDTH - 12, top + 75, 0xFF1D4E80);

        // Slowly moving scan line.
        int scan = top + 2 + (int) (Util.getMillis() / 20 % (HEIGHT - 4));
        g.fill(left + 1, scan, left + WIDTH - 1, scan + 1, 0x303FA9FF);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        HunterData d = ClientHunter.data;

        g.drawCenteredString(font, title, left + WIDTH / 2, top + 10, 0xFF7FDBFF);
        g.drawString(font, Component.translatable("hud.shadowascension.level",
                d.level(), Progression.rank(d.level())), left + 16, top + 34, 0xFFFFFFFF);

        boolean max = d.level() >= Progression.MAX_LEVEL;
        int need = Progression.xpToNext(d.level());
        float progress = max ? 1.0F : (float) d.xp() / need;
        int barWidth = WIDTH - 32;
        g.drawString(font, max ? "XP  MAX" : "XP  " + d.xp() + " / " + need,
                left + 16, top + 48, 0xFFA9C8E8);
        g.fill(left + 16, top + 61, left + 16 + barWidth, top + 67, 0xFF102038);
        g.fillGradient(left + 16, top + 61, left + 16 + (int) (barWidth * progress), top + 67,
                0xFF7FDBFF, 0xFF2B6BFF);

        for (Stat stat : Stat.values()) {
            int y = top + 87 + stat.ordinal() * ROW;
            g.drawString(font, Component.translatable(stat.translationKey()), left + 16, y, 0xFFE8F6FF);
            g.drawString(font, Integer.toString(d.stat(stat)), left + 150, y, 0xFF7FDBFF);
            if (mouseX >= left + 12 && mouseX < left + 175 && mouseY >= y - 5 && mouseY < y + 13) {
                g.renderTooltip(font, Component.translatable(stat.translationKey() + ".desc"), mouseX, mouseY);
            }
        }

        g.drawString(font, Component.translatable("screen.shadowascension.points", d.points()),
                left + 16, top + 188, 0xFFFFD75E);
        g.drawString(font, Component.translatable("screen.shadowascension.hint"),
                left + 16, top + 200, 0xFF6F8BAA);
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (ShadowAscensionClient.OPEN_STATUS.matches(key, scanCode)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
