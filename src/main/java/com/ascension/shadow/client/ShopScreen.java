package com.ascension.shadow.client;

import com.ascension.shadow.ModItems;
import com.ascension.shadow.Network;
import com.ascension.shadow.Shop;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

public class ShopScreen extends Screen {
    private static final int WIDTH = 260;
    private static final int HEIGHT = 214;
    private static final int PER_PAGE = 6;
    private static final int ROW = 24;

    private int page;
    private int left;
    private int top;
    private final Button[] buy = new Button[PER_PAGE];

    public ShopScreen() {
        super(Component.translatable("screen.shadowascension.shop"));
    }

    private int pages() {
        return (Shop.OFFERS.size() + PER_PAGE - 1) / PER_PAGE;
    }

    @Override
    protected void init() {
        left = (width - WIDTH) / 2;
        top = (height - HEIGHT) / 2;
        for (int i = 0; i < PER_PAGE; i++) {
            int row = i;
            buy[i] = addRenderableWidget(Button.builder(Component.translatable("screen.shadowascension.buy"),
                            button -> PacketDistributor.sendToServer(new Network.BuyPayload(page * PER_PAGE + row)))
                    .bounds(left + WIDTH - 52, top + 34 + i * ROW, 40, 18)
                    .build());
        }
        addRenderableWidget(Button.builder(Component.literal("<"), b -> page = (page + pages() - 1) % pages())
                .bounds(left + 12, top + HEIGHT - 26, 20, 18).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> page = (page + 1) % pages())
                .bounds(left + 36, top + HEIGHT - 26, 20, 18).build());
        addRenderableWidget(Button.builder(Component.translatable("screen.shadowascension.back"),
                        b -> minecraft.setScreen(new StatusScreen()))
                .bounds(left + WIDTH - 62, top + HEIGHT - 26, 50, 18).build());
        update();
    }

    private int crystals() {
        return minecraft.player == null ? 0 : minecraft.player.getInventory().countItem(ModItems.MANA_CRYSTAL.get());
    }

    private void update() {
        for (int i = 0; i < PER_PAGE; i++) {
            int index = page * PER_PAGE + i;
            buy[i].visible = index < Shop.OFFERS.size();
            if (!buy[i].visible) continue;
            Shop.Offer offer = Shop.OFFERS.get(index);
            buy[i].active = ClientHunter.data.level() >= offer.level() && crystals() >= offer.price();
        }
    }

    @Override
    public void tick() {
        update();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(g, mouseX, mouseY, partialTick);
        g.fill(left - 3, top - 3, left + WIDTH + 3, top + HEIGHT + 3, 0x503FA9FF);
        g.fillGradient(left, top, left + WIDTH, top + HEIGHT, 0xF00A1730, 0xF0030712);
        g.renderOutline(left, top, WIDTH, HEIGHT, 0xFF7FDBFF);
        g.fill(left + 12, top + 26, left + WIDTH - 12, top + 27, 0xFF3FA9FF);
        for (int i = 0; i < PER_PAGE && page * PER_PAGE + i < Shop.OFFERS.size(); i++) {
            g.fill(left + 10, top + 32 + i * ROW, left + WIDTH - 10, top + 54 + i * ROW, 0x401D4E80);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        g.drawString(font, title, left + 14, top + 11, 0xFF7FDBFF);
        Component money = Component.translatable("screen.shadowascension.crystals", crystals());
        g.drawString(font, money, left + WIDTH - 14 - font.width(money), top + 11, 0xFFD9CCFF);

        ItemStack hovered = ItemStack.EMPTY;
        for (int i = 0; i < PER_PAGE && page * PER_PAGE + i < Shop.OFFERS.size(); i++) {
            Shop.Offer offer = Shop.OFFERS.get(page * PER_PAGE + i);
            ItemStack stack = offer.stack().get();
            int y = top + 35 + i * ROW;
            g.renderItem(stack, left + 14, y);
            g.renderItemDecorations(font, stack, left + 14, y);
            g.drawString(font, stack.getHoverName(), left + 36, y, 0xFFE8F6FF);
            boolean locked = ClientHunter.data.level() < offer.level();
            Component info = locked
                    ? Component.translatable("screen.shadowascension.needs_level", offer.level())
                    : Component.translatable("screen.shadowascension.price", offer.price());
            g.drawString(font, info, left + 36, y + 10, locked ? 0xFFFF7A7A : 0xFFB98BFF);
            if (mouseX >= left + 14 && mouseX < left + 30 && mouseY >= y && mouseY < y + 16) hovered = stack;
        }
        g.drawString(font, (page + 1) + " / " + pages(), left + 66, top + HEIGHT - 21, 0xFF6F8BAA);
        if (!hovered.isEmpty()) g.renderTooltip(font, hovered, mouseX, mouseY);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
