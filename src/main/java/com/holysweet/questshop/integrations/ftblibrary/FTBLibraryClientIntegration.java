package com.holysweet.questshop.integrations.ftblibrary;

import com.holysweet.questshop.client.ClientInit;
import com.holysweet.questshop.network.payload.OpenShopPayload;
import dev.architectury.event.EventResult;
import dev.ftb.mods.ftblibrary.ui.CustomClickEvent;

public final class FTBLibraryClientIntegration {
    private FTBLibraryClientIntegration() {}

    public static void register() {
        CustomClickEvent.EVENT.register(event -> {
            if (OpenShopPayload.TYPE.id().equals(event.id())) {
                ClientInit.requestOpenShop();
                return EventResult.interruptTrue();
            }
            return EventResult.pass();
        });
    }
}
