package com.holysweet.questshop.server.commands.util;

import com.holysweet.questshop.QuestShop;
import com.holysweet.questshop.data.ShopCatalog;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.resources.ResourceLocation;

public final class CategoriesCommandUtil {
    private CategoriesCommandUtil() {}

    /** Tab-complete canonical ids (filtering by namespace or path). */
    public static final SuggestionProvider<CommandSourceStack> CATEGORY_SUGGESTIONS = (ctx, b) ->
            SharedSuggestionProvider.suggestResource(ShopCatalog.INSTANCE.categories().keySet(), b);

    /** Coerce bare 'path' (parsed as 'minecraft:path') to 'questshop:path' unless an exact match exists. */
    public static ResourceLocation coerceToQS(ResourceLocation raw) {
        if (ShopCatalog.INSTANCE.categories().containsKey(raw)) {
            return raw;
        }
        if (ResourceLocation.DEFAULT_NAMESPACE.equals(raw.getNamespace())) {
            return ResourceLocation.fromNamespaceAndPath(QuestShop.MODID, raw.getPath());
        }
        return raw;
    }
}
