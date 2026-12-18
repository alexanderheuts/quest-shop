package com.holysweet.questshop.server;

import com.holysweet.questshop.network.Net;
import com.holysweet.questshop.registry.ModAttachments;
import com.holysweet.questshop.server.commands.HqsCommands;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber
public class ServerEvents {
    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent e) {
        HqsCommands.register(e.getDispatcher(), e.getBuildContext());
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer player) {
            ModAttachments.migrateLegacyData(player);
            Net.sendCategoriesSnapshot(player);
        }
    }
}