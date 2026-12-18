package com.holysweet.questshop.integrations.ftbteams;

import com.holysweet.questshop.api.coins.CoinsProvider;
import com.holysweet.questshop.network.Net;
import dev.ftb.mods.ftbteams.api.event.PlayerJoinedPartyTeamEvent;
import dev.ftb.mods.ftbteams.api.event.PlayerLeftPartyTeamEvent;
import dev.ftb.mods.ftbteams.api.property.IntProperty;
import dev.ftb.mods.ftbteams.api.Team;
import dev.ftb.mods.ftbteams.data.PartyTeam;
import dev.ftb.mods.ftbteams.data.PlayerTeam;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;


public final class TeamCoins {
    public static final IntProperty COINS = new IntProperty(
            ResourceLocation.fromNamespaceAndPath("questshop", "coins"), 0
    );

    static int get(Team team) {
        return Math.max(0, team.getProperty(COINS));
    }

    static void set(Team team, int value) {
        team.setProperty(COINS, Math.max(0, value));
    }

    static void add(Team team, int delta) {
        set(team, CoinsProvider.saturatingAdd(get(team), delta));
    }

    private TeamCoins() {}

    public static void PlayerLeftPartyTeamEvent(PlayerLeftPartyTeamEvent e) {
        Team prev = e.getTeam();
        Team current = e.getPlayerTeam();
        if (!(prev instanceof PartyTeam && current instanceof PlayerTeam)) {
            return;
        }
        // If the player leaves the team AND the team is deleted (last player), move the coins with.
        if (e.getTeamDeleted()) {
            add(current, get(prev));
            set(prev, 0);
            current.markDirty();
            prev.markDirty();
        }
        ServerPlayer leaving = e.getPlayer();
        if (leaving != null) {
            Net.syncBalance(leaving);
        }
    }

    public static void PlayerJoinedPartyTeamEvent(PlayerJoinedPartyTeamEvent e) {
        Team prev = e.getPreviousTeam();
        Team current = e.getTeam();
        // If the player joins a team, add their coins
        if (!(prev instanceof PlayerTeam && current instanceof PartyTeam)) {
            return;
        }
        add(current, get(prev));
        set(prev, 0);
        current.markDirty();
        prev.markDirty();
        for (ServerPlayer member : current.getOnlineMembers()) {
            Net.syncBalance(member);
        }
    }
}
