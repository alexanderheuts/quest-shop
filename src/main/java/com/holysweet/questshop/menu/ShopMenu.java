package com.holysweet.questshop.menu;

import com.holysweet.questshop.registry.ModMenuTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ShopMenu extends AbstractContainerMenu {
    public ShopMenu(int windowId) {
        super(ModMenuTypes.SHOP_MENU.get(), windowId);
        // No slots yet. Later: add coin slot(s) or property sync for balance/stock.
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int i) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return true; // You may gate by distance/block/etc. later.
    }
}
