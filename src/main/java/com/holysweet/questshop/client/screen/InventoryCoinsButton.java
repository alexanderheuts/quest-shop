package com.holysweet.questshop.client.screen;

import com.holysweet.questshop.client.ClientCoins;
import com.holysweet.questshop.item.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class InventoryCoinsButton extends AbstractButton {
    private static final int HEIGHT = 24;
    private static final int TEXT_OFFSET = 23;
    private static final ResourceLocation BACKGROUND =
            ResourceLocation.withDefaultNamespace("container/inventory/effect_background_small");
    private static final Component OPEN_SHOP = Component.translatable("questshop.shop.open");

    private final InventoryScreen inventory;
    private final ItemStack coin = new ItemStack(ModItems.COIN.get());

    public InventoryCoinsButton(InventoryScreen inventory) {
        super(inventory.getGuiLeft(), Math.max(0, inventory.getGuiTop() - HEIGHT - 2),
                32, HEIGHT, OPEN_SHOP);
        this.inventory = inventory;
        setTooltip(Tooltip.create(OPEN_SHOP));
    }

    @Override
    public void onPress() {
        var connection = Minecraft.getInstance().getConnection();
        if (connection != null) {
            connection.sendCommand("hqs shop");
        }
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        var font = Minecraft.getInstance().font;
        String amount = Integer.toString(ClientCoins.get());
        int x = inventory.getGuiLeft();
        int y = Math.max(0, inventory.getGuiTop() - HEIGHT - 2);
        setPosition(x, y);
        setWidth(Math.max(32, TEXT_OFFSET + font.width(amount) + 6));

        graphics.blitSprite(BACKGROUND, x, y, getWidth(), HEIGHT);
        graphics.renderItem(coin, x + 4, y + 4);
        graphics.drawString(font, amount, x + TEXT_OFFSET, y + (HEIGHT - font.lineHeight) / 2 + 2,
                ClientCoins.TEXT_COLOR, false);
    }

    @Override
    protected void updateWidgetNarration(@NotNull NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
