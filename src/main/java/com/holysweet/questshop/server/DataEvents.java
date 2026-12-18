package com.holysweet.questshop.server;

import com.holysweet.questshop.data.ShopReloader;
import com.holysweet.questshop.network.Net;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;

@EventBusSubscriber
public final class DataEvents {
    @SubscribeEvent
    public static void onAddReloadListeners(AddReloadListenerEvent e) {
        e.addListener(ShopReloader.INSTANCE);
    }

    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent e) {
        if (e.getPlayer() != null) {
            return;
        }
        for (ServerPlayer player : e.getPlayerList().getPlayers()) {
            Net.sendShopData(player);
            Net.sendCategoriesSnapshot(player);
        }
    }
}
