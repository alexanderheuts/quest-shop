package com.holysweet.questshop.api.coins;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public interface CoinsProvider {
    String id();

    AccountRef handleFor(ServerPlayer player);

    default boolean isTeam(ServerLevel level, AccountRef handle) {
        return handle instanceof AccountRef.Team;
    }

    int get(ServerLevel level, AccountRef handle);

    int set(ServerLevel level, AccountRef handle, int value);

    static int saturatingAdd(int current, int delta) {
        return Math.clamp((long) Math.max(0, current) + delta, 0, Integer.MAX_VALUE);
    }

    default int add(ServerLevel level, AccountRef handle, int delta) {
        return set(level, handle, saturatingAdd(get(level, handle), delta));
    }
}
