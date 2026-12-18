package com.holysweet.questshop.service;

import com.holysweet.questshop.api.coins.AccountRef;
import com.holysweet.questshop.api.coins.CoinsProvider;
import com.holysweet.questshop.registry.ModAttachments;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

public final class VanillaCoinsProvider implements CoinsProvider {
    public VanillaCoinsProvider() {}

    @Override
    public String id() {
        return "vanilla";
    }

    @Override
    public AccountRef handleFor(ServerPlayer player) {
        return new AccountRef.Player(player.getUUID());
    }

    @Override
    public int get(ServerLevel level, AccountRef handle) {
        ServerPlayer p = player(level.getServer(), ((AccountRef.Player) handle).playerId());
        if (p == null) {
            return 0;
        }
        return Math.max(0, p.getExistingData(ModAttachments.COINS).orElse(0));
    }

    @Override
    public int set(ServerLevel level, AccountRef handle, int value) {
        ServerPlayer p = player(level.getServer(), ((AccountRef.Player) handle).playerId());
        if (p == null) {
            return 0;
        }
        int v = Math.max(0, value);
        if (v == 0) {
            p.removeData(ModAttachments.COINS);
        } else {
            p.setData(ModAttachments.COINS, v);
        }
        return v;
    }

    private static ServerPlayer player(MinecraftServer server, UUID id) {
        return server.getPlayerList().getPlayer(id);
    }
}
