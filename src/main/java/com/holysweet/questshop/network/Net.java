package com.holysweet.questshop.network;

import com.holysweet.questshop.QuestShop;
import com.holysweet.questshop.api.ShopEntry;
import com.holysweet.questshop.data.ShopCatalog;
import com.holysweet.questshop.menu.ShopMenu;
import com.holysweet.questshop.network.client.ClientPayloadHandlers;
import com.holysweet.questshop.network.payload.*;
import com.holysweet.questshop.service.CategoriesService;
import com.holysweet.questshop.service.CoinsService;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadHandler;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

@EventBusSubscriber(modid = QuestShop.MODID)
public final class Net {
    private static final Component SHOP_TITLE = Component.literal("Quest Shop");
    private static final SimpleMenuProvider SHOP_PROVIDER = new SimpleMenuProvider(
            (windowId, inv, player) -> new ShopMenu(windowId),
            SHOP_TITLE
    );

    private Net() {}

    // ---------- registration ----------

    @SubscribeEvent
    public static void register(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar reg = event.registrar(QuestShop.MODID).versioned("4");

        // C2S: balance request
        reg.playToServer(RequestCoinsBalancePayload.TYPE, RequestCoinsBalancePayload.CODEC, (payload, ctx) -> {
            if (ctx.player() instanceof ServerPlayer player) {
                syncBalance(player);
            }
        });

        // S2C: balance cache (used by the UI)
        registerClientbound(reg, CoinsBalancePayload.TYPE, CoinsBalancePayload.CODEC,
                () -> ClientPayloadHandlers::handleCoinsBalance);

        // S2C: buy result feedback
        registerClientbound(reg, BuyResultPayload.TYPE, BuyResultPayload.CODEC,
                () -> ClientPayloadHandlers::handleBuyResult);

        // S2C: Category data
        registerClientbound(reg, CategoriesSnapshotPayload.TYPE, CategoriesSnapshotPayload.CODEC,
                () -> ClientPayloadHandlers::handleCategoriesSnapshot);

        // S2C: shop data
        registerClientbound(reg, ShopDataPayload.TYPE, ShopDataPayload.CODEC,
                () -> ClientPayloadHandlers::handleShopData);

        // S2C: purchase OK
        registerClientbound(reg, BuyOkToastPayload.TYPE, BuyOkToastPayload.CODEC,
                () -> ClientPayloadHandlers::handleBuyOkToast);

        // C2S: open shop UI
        reg.playToServer(OpenShopPayload.TYPE, OpenShopPayload.CODEC, (payload, ctx) -> {
            if (ctx.player() instanceof ServerPlayer player) {
                openShop(player);
            }
        });

        // C2S: buy request
        reg.playToServer(BuyEntryPayload.TYPE, BuyEntryPayload.CODEC, (payload, ctx) ->
                handleBuy(ctx.player(), payload)
        );
    }

    private static <T extends CustomPacketPayload> void registerClientbound(
            PayloadRegistrar reg,
            CustomPacketPayload.Type<T> type,
            StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
            Supplier<Consumer<T>> clientHandler
    ) {
        // Defer referencing ClientPayloadHandlers to the client dist so dedicated servers never load it.
        IPayloadHandler<T> handler;
        if (FMLEnvironment.dist.isClient()) {
            Consumer<T> consumer = clientHandler.get();
            handler = (payload, ctx) -> consumer.accept(payload);
        } else {
            handler = (payload, ctx) -> {};
        }
        reg.playToClient(type, codec, handler);
    }

    // ---------- public send helpers ----------

    public static boolean openShop(ServerPlayer player) {
        if (player.isRemoved() || !player.isAlive() || player.containerMenu instanceof ShopMenu) {
            return false;
        }
        player.openMenu(SHOP_PROVIDER);
        syncBalance(player);
        sendShopData(player);
        sendCategoriesSnapshot(player);
        return true;
    }

    public static void syncBalance(ServerPlayer player) {
        var provider = CoinsService.provider();
        var account = provider.handleFor(player);
        var level = player.serverLevel();
        int balance = provider.get(level, account);
        boolean isTeam = provider.isTeam(level, account);
        PacketDistributor.sendToPlayer(player, new CoinsBalancePayload(balance, isTeam));
    }

    public static void sendBuyResult(ServerPlayer player, BuyResultPayload.Code code) {
        PacketDistributor.sendToPlayer(player, new BuyResultPayload(code));
    }

    public static void sendShopData(ServerPlayer player) {
        // Build from authoritative server catalog
        var list = ShopCatalog.INSTANCE.allEntries();
        PacketDistributor.sendToPlayer(player, new ShopDataPayload(list));
    }

    public static void sendCategoriesSnapshot(ServerPlayer player) {
        var cats = CategoriesService.categories();
        var unlocked = CategoriesService.effectiveUnlocked(player);
        PacketDistributor.sendToPlayer(player, new CategoriesSnapshotPayload(cats, unlocked));
    }

    // ---------- server buy logic (compact + readable) ----------

    private static void handleBuy(Player player, BuyEntryPayload p) {
        // Defensive: playToServer should always give us a ServerPlayer, but guard anyway.
        if (!(player instanceof ServerPlayer sp)) {
            return;
        }
        ServerLevel level = sp.serverLevel();

        // 1) Resolve item id
        Optional<Item> item = BuiltInRegistries.ITEM.getOptional(p.itemId());
        if (item.isEmpty()) {
            sendBuyResult(sp, BuyResultPayload.Code.INVALID_ENTRY);
            return;
        }

        // 2) Validate against authoritative catalog
        Optional<ShopEntry> match = ShopCatalog.INSTANCE.allEntries().stream()
                .filter(e -> e.itemId().equals(p.itemId())
                        && e.amount() == p.amount()
                        && e.cost() == p.cost()
                        && e.category().equals(p.category()))
                .findFirst();
        if (match.isEmpty()) {
            sendBuyResult(sp, BuyResultPayload.Code.INVALID_ENTRY);
            return;
        }

        // 3) Check if the category is unlocked
        if (!CategoriesService.isUnlocked(sp, p.category())) {
            sendBuyResult(sp, BuyResultPayload.Code.LOCKED_CATEGORY);
            return;
        }

        // 4) Check coins
        int balance = CoinsService.get(level, sp);
        if (balance < p.cost()) {
            sendBuyResult(sp, BuyResultPayload.Code.NOT_ENOUGH_COINS);
            return;
        }

        // 5) Deduct coins and sync
        int coinDelta = Math.clamp(-(long) p.cost(), Integer.MIN_VALUE, Integer.MAX_VALUE);
        CoinsService.add(level, sp, coinDelta);    // auto-sync via CoinsService

        // 6) Give all items: split into legal stack sizes, fill inventory first, then drop any leftover
        int totalAmount = Math.max(1, p.amount());
        giveOrDrop(sp, item.get(), totalAmount);

        PacketDistributor.sendToPlayer(sp,
                new BuyOkToastPayload(p.itemId(), totalAmount, p.cost()));
        Net.sendBuyResult(sp, BuyResultPayload.Code.OK);
    }

    private static void giveOrDrop(ServerPlayer sp, Item item, int totalAmount) {
        int maxStackSize = Math.max(1, new ItemStack(item, 1).getMaxStackSize());
        int remaining = totalAmount;
        while (remaining > 0) {
            int batch = Math.min(remaining, maxStackSize);
            ItemStack stack = new ItemStack(item, batch);
            // Try to insert as much as possible; 'stack' becomes the remainder
            boolean fullyAdded = sp.getInventory().add(stack);
            if (!fullyAdded && !stack.isEmpty()) {
                // Drop the exact leftover on the ground (not random scatter)
                sp.drop(stack, false);
            }
            remaining -= batch;
        }
    }
}
