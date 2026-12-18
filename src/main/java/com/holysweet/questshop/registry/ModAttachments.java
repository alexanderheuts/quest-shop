package com.holysweet.questshop.registry;

import com.holysweet.questshop.QuestShop;
import com.holysweet.questshop.api.categories.CategorySetting;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public final class ModAttachments {
    private static final String VALUE_UNLOCKED = "unlocked";
    private static final String VALUE_LOCKED = "locked";

    private static final String LEGACY_COINS_KEY = QuestShop.MODID + ":coins";
    private static final String LEGACY_CATEGORY_SETTINGS_KEY = QuestShop.MODID + ":category_settings";
    private static final String LEGACY_UNLOCKED = "U";
    private static final String LEGACY_LOCKED = "L";

    private static final Codec<Integer> COINS_CODEC = Codec.INT.xmap(
            value -> Math.max(0, value),
            value -> Math.max(0, value)
    );

    private static final Codec<CategorySetting> CATEGORY_SETTING_CODEC = Codec.STRING.flatXmap(
            raw -> switch (raw) {
                case VALUE_UNLOCKED -> DataResult.success(CategorySetting.UNLOCKED);
                case VALUE_LOCKED -> DataResult.success(CategorySetting.LOCKED);
                default -> DataResult.error(() -> "Invalid category setting: " + raw);
            },
            setting -> switch (setting) {
                case UNLOCKED -> DataResult.success(VALUE_UNLOCKED);
                case LOCKED -> DataResult.success(VALUE_LOCKED);
                case DEFAULT -> DataResult.error(() -> "DEFAULT category setting must not be serialized");
            }
    );

    private static final Codec<Map<ResourceLocation, CategorySetting>> CATEGORY_SETTINGS_CODEC =
            Codec.unboundedMap(ResourceLocation.CODEC, CATEGORY_SETTING_CODEC)
                    .xmap(Map::copyOf, Function.identity());

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, QuestShop.MODID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> COINS =
            ATTACHMENT_TYPES.register("coins", () -> AttachmentType.builder(() -> 0)
                    .serialize(COINS_CODEC, value -> value > 0)
                    .copyOnDeath()
                    .copyHandler((value, holder, provider) -> value > 0 ? value : null)
                    .build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Map<ResourceLocation, CategorySetting>>> CATEGORY_SETTINGS =
            ATTACHMENT_TYPES.register("category_settings", () -> AttachmentType.<Map<ResourceLocation, CategorySetting>>builder(Map::of)
                    .serialize(CATEGORY_SETTINGS_CODEC, settings -> !settings.isEmpty())
                    .copyOnDeath()
                    .copyHandler((value, holder, provider) -> value.isEmpty() ? null : value)
                    .build());

    private ModAttachments() {}

    /** Migrates standalone data stored in legacy persistentData into death-persistent attachments. */
    public static void migrateLegacyData(ServerPlayer player) {
        CompoundTag persistent = player.getPersistentData();
        migrateLegacyCoins(player, persistent);
        migrateLegacyCategories(player, persistent);
    }

    private static void migrateLegacyCoins(ServerPlayer player, CompoundTag persistent) {
        if (!persistent.contains(LEGACY_COINS_KEY)) {
            return;
        }
        if (persistent.contains(LEGACY_COINS_KEY, Tag.TAG_ANY_NUMERIC) && !player.hasData(COINS)) {
            int coins = Math.max(0, persistent.getInt(LEGACY_COINS_KEY));
            if (coins > 0) {
                player.setData(COINS, coins);
            }
        }
        persistent.remove(LEGACY_COINS_KEY);
    }

    private static void migrateLegacyCategories(ServerPlayer player, CompoundTag persistent) {
        if (!persistent.contains(LEGACY_CATEGORY_SETTINGS_KEY)) {
            return;
        }
        if (persistent.contains(LEGACY_CATEGORY_SETTINGS_KEY, Tag.TAG_COMPOUND) && !player.hasData(CATEGORY_SETTINGS)) {
            CompoundTag legacy = persistent.getCompound(LEGACY_CATEGORY_SETTINGS_KEY);
            Map<ResourceLocation, CategorySetting> migrated = new HashMap<>(legacy.getAllKeys().size());
            for (String key : legacy.getAllKeys()) {
                ResourceLocation id = ResourceLocation.tryParse(key);
                if (id == null) {
                    continue;
                }
                String value = legacy.getString(key);
                if (LEGACY_UNLOCKED.equals(value)) {
                    migrated.put(id, CategorySetting.UNLOCKED);
                } else if (LEGACY_LOCKED.equals(value)) {
                    migrated.put(id, CategorySetting.LOCKED);
                }
            }
            if (!migrated.isEmpty()) {
                player.setData(CATEGORY_SETTINGS, Map.copyOf(migrated));
            }
        }
        persistent.remove(LEGACY_CATEGORY_SETTINGS_KEY);
    }
}
