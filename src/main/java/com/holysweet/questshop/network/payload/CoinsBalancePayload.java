package com.holysweet.questshop.network.payload;

import com.holysweet.questshop.QuestShop;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record CoinsBalancePayload(int balance, boolean isTeam) implements CustomPacketPayload {
    public static final Type<CoinsBalancePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(QuestShop.MODID, "coins_balance"));

    public static final StreamCodec<FriendlyByteBuf, CoinsBalancePayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, CoinsBalancePayload::balance,
                    ByteBufCodecs.BOOL, CoinsBalancePayload::isTeam,
                    CoinsBalancePayload::new);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() { return TYPE; }
}
