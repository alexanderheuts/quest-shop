package com.holysweet.questshop.service;

import com.holysweet.questshop.api.categories.CategoriesProvider;
import com.holysweet.questshop.api.categories.CategorySetting;
import com.holysweet.questshop.registry.ModAttachments;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class VanillaCategoriesProvider implements CategoriesProvider {
    @Override
    public @NotNull String id() {
        return "vanilla";
    }

    @Override
    public CategorySetting getSetting(ServerPlayer player, ResourceLocation categoryId) {
        return player.getExistingData(ModAttachments.CATEGORY_SETTINGS)
                .map(map -> map.getOrDefault(categoryId, CategorySetting.DEFAULT))
                .orElse(CategorySetting.DEFAULT);
    }

    @Override
    public boolean setSetting(ServerPlayer player, ResourceLocation categoryId, CategorySetting setting) {
        Map<ResourceLocation, CategorySetting> current =
                player.getExistingData(ModAttachments.CATEGORY_SETTINGS).orElse(Map.of());
        Map<ResourceLocation, CategorySetting> updated = new HashMap<>(current);

        boolean changed;
        if (setting == CategorySetting.DEFAULT) {
            changed = (updated.remove(categoryId) != null);
        } else {
            CategorySetting prev = updated.put(categoryId, setting);
            changed = !Objects.equals(prev, setting);
        }

        if (changed) {
            if (updated.isEmpty()) {
                player.removeData(ModAttachments.CATEGORY_SETTINGS);
            } else {
                player.setData(ModAttachments.CATEGORY_SETTINGS, Map.copyOf(updated));
            }
        }
        return changed;
    }
}
