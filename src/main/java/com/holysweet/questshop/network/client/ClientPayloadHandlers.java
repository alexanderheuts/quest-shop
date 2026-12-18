package com.holysweet.questshop.network.client;

import com.holysweet.questshop.client.ClientCategories;
import com.holysweet.questshop.client.ClientCoins;
import com.holysweet.questshop.client.ClientShopData;
import com.holysweet.questshop.client.screen.ShopMenuScreen;
import com.holysweet.questshop.network.payload.BuyOkToastPayload;
import com.holysweet.questshop.network.payload.BuyResultPayload;
import com.holysweet.questshop.network.payload.CategoriesSnapshotPayload;
import com.holysweet.questshop.network.payload.CoinsBalancePayload;
import com.holysweet.questshop.network.payload.ShopDataPayload;
import net.minecraft.client.Minecraft;

import java.util.function.Consumer;

public final class ClientPayloadHandlers {
    private ClientPayloadHandlers() {}

    public static void handleCoinsBalance(CoinsBalancePayload payload) {
        ClientCoins.set(payload.balance(), payload.isTeam());
        withShopScreen(ShopMenuScreen::updateButtonState);
    }

    public static void handleBuyResult(BuyResultPayload payload) {
        withShopScreen(screen -> screen.onPurchaseResult(payload.code()));
    }

    public static void handleCategoriesSnapshot(CategoriesSnapshotPayload payload) {
        ClientCategories.applySnapshot(payload.categories(), payload.unlocked());
        withShopScreen(ShopMenuScreen::refreshEntries);
    }

    public static void handleShopData(ShopDataPayload payload) {
        ClientShopData.set(payload.entries());
        withShopScreen(ShopMenuScreen::refreshEntries);
    }

    public static void handleBuyOkToast(BuyOkToastPayload payload) {
        withShopScreen(screen -> screen.onPurchaseOk(payload.itemId(), payload.amount(), payload.cost()));
    }

    private static void withShopScreen(Consumer<ShopMenuScreen> action) {
        if (Minecraft.getInstance().screen instanceof ShopMenuScreen screen) {
            action.accept(screen);
        }
    }
}
