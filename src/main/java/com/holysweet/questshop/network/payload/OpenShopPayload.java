package com.holysweet.questshop.network.payload;

import com.holysweet.questshop.QuestShop;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record OpenShopPayload() implements CustomPacketPayload {
    public static final Type<OpenShopPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(QuestShop.MODID, "open_shop"));
    public static final OpenShopPayload INSTANCE = new OpenShopPayload();
    public static final StreamCodec<FriendlyByteBuf, OpenShopPayload> CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public @NotNull Type<OpenShopPayload> type() {
        return TYPE;
    }
}
