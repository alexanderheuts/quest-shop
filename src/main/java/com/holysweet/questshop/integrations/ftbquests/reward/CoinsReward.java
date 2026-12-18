package com.holysweet.questshop.integrations.ftbquests.reward;

import com.holysweet.questshop.service.CoinsService;
import com.mojang.logging.LogUtils;
import dev.ftb.mods.ftblibrary.config.ConfigGroup;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.icon.Icons;
import dev.ftb.mods.ftbquests.quest.Quest;
import dev.ftb.mods.ftbquests.quest.reward.Reward;
import dev.ftb.mods.ftbquests.quest.reward.RewardType;
import dev.ftb.mods.ftbquests.quest.reward.RewardTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;

public class CoinsReward extends Reward {
    private static final Logger LOGGER = LogUtils.getLogger();
    private int amount = 10;

    public static final RewardType TYPE = RewardTypes.register(
            ResourceLocation.fromNamespaceAndPath("questshop", "coins"),
            CoinsReward::new,
            () -> Icons.MONEY_BAG
    );

    public CoinsReward(long id, Quest quest) { super(id, quest); }
    @Override public RewardType getType() { return TYPE; }

    // --- persistence (quests file)
    @Override public void writeData(CompoundTag nbt, HolderLookup.Provider provider) {
        super.writeData(nbt, provider);
        if (amount != 10) nbt.putInt("amount", amount);
    }
    @Override public void readData(CompoundTag nbt, HolderLookup.Provider provider) {
        super.readData(nbt, provider);
        if (nbt.contains("amount")) amount = Math.max(0, nbt.getInt("amount"));
    }

    // --- network (editor/client sync)
    @Override public void writeNetData(RegistryFriendlyByteBuf buf) {
        super.writeNetData(buf);
        buf.writeVarInt(amount);
    }
    @Override public void readNetData(RegistryFriendlyByteBuf buf) {
        super.readNetData(buf);
        amount = buf.readVarInt();
    }

    // --- editor UI
    @Override public void fillConfigGroup(ConfigGroup group) {
        super.fillConfigGroup(group);
        group.addInt("amount", amount, v -> amount = Math.max(0, v), 10, 0, Integer.MAX_VALUE)
                .setNameKey("reward.questshop.coins.amount");
    }

    // --- claim (server)
    @Override public boolean claim(ServerPlayer player, boolean notify) {
        try {
            if (amount > 0) {
                CoinsService.add(player.serverLevel(), player, amount);
            } else {
                CoinsService.handleFor(player);
            }
            return true;
        } catch (IllegalStateException e) {
            LOGGER.warn("Failed to claim coin reward for {}: {}", player.getGameProfile().getName(), e.getMessage());
            return false;
        }
    }

    // --- client-facing labels/icons (called client-side by FTBQ)
    @Override public Component getAltTitle() { return Component.translatable("reward.questshop.coins.title", amount); }
    @Override public Icon getAltIcon() { return Icons.MONEY_BAG; }

    public static void bootstrap() {} // touching TYPE ensures registration
}
