package com.holysweet.questshop.api.categories;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.List;

public interface CategoriesProvider {
    String id();

    /** Return the stored setting (DEFAULT if no explicit setting exists). */
    CategorySetting getSetting(ServerPlayer player, ResourceLocation categoryId);

    /**
     * Persist a setting. Use DEFAULT to clear and fall back to datapack default.
     * @return true if the stored value changed
     */
    boolean setSetting(ServerPlayer player, ResourceLocation categoryId, CategorySetting setting);

    /** Online players whose effective category state changes when {@code player}'s setting is mutated. */
    default Collection<ServerPlayer> affectedOnlinePlayers(ServerPlayer player) {
        return List.of(player);
    }
}
