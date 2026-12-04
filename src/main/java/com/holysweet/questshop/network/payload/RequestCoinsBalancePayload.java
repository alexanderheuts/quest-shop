package com.holysweet.questshop.network.payload;

import com.holysweet.questshop.QuestShop;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record RequestCoinsBalancePayload() implements CustomPacketPayload {
    public static final Type<RequestCoinsBalancePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(QuestShop.MODID, "request_coins_balance"));
    public static final RequestCoinsBalancePayload INSTANCE = new RequestCoinsBalancePayload();
    public static final StreamCodec<FriendlyByteBuf, RequestCoinsBalancePayload> CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public @NotNull Type<RequestCoinsBalancePayload> type() {
        return TYPE;
    }
}
