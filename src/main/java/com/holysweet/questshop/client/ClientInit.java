package com.holysweet.questshop.client;

import com.holysweet.questshop.QuestShop;
import com.holysweet.questshop.client.screen.InventoryCoinsButton;
import com.holysweet.questshop.client.screen.ShopMenuScreen;
import com.holysweet.questshop.integrations.ftblibrary.FTBLibraryClientIntegration;
import com.holysweet.questshop.network.payload.OpenShopPayload;
import com.holysweet.questshop.network.payload.RequestCoinsBalancePayload;
import com.holysweet.questshop.registry.ModMenuTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = QuestShop.MODID, value = Dist.CLIENT)
public class ClientInit {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        if (ModList.get().isLoaded("ftblibrary")) {
            event.enqueueWork(FTBLibraryClientIntegration::register);
        }
    }

    @SubscribeEvent
    public static void onRegisterScreens(RegisterMenuScreensEvent e) {
        e.register(ModMenuTypes.SHOP_MENU.get(), ShopMenuScreen::new);
    }

    public static void requestOpenShop() {
        if (Minecraft.getInstance().getConnection() != null) {
            PacketDistributor.sendToServer(OpenShopPayload.INSTANCE);
        }
    }

    @SubscribeEvent
    public static void onInventoryInit(ScreenEvent.Init.Post event) {
        if (event.getScreen() instanceof InventoryScreen inventory && Minecraft.getInstance().getConnection() != null) {
            event.addListener(new InventoryCoinsButton(inventory));
            PacketDistributor.sendToServer(RequestCoinsBalancePayload.INSTANCE);
        }
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientCoins.clear();
        ClientShopData.clear();
        ClientCategories.clear();
    }
}
