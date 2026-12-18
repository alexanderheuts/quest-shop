package com.holysweet.questshop;

import com.holysweet.questshop.integrations.IntegrationBootstrap;
import com.holysweet.questshop.item.ModItems;
import com.holysweet.questshop.loot.LootConditions;
import com.holysweet.questshop.loot.ModLootModifiers;
import com.holysweet.questshop.registry.ModAttachments;
import com.holysweet.questshop.registry.ModMenuTypes;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

@Mod(QuestShop.MODID)
public class QuestShop {
    public static final String MODID = "questshop";

    public QuestShop(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::addCreative);

        ModAttachments.ATTACHMENT_TYPES.register(modEventBus);
        ModMenuTypes.MENU_TYPES.register(modEventBus);
        ModItems.register(modEventBus);

        LootConditions.CONDITIONS.register(modEventBus);
        ModLootModifiers.register(modEventBus);

        IntegrationBootstrap.bootstrap();

        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModItems.COIN);
        }
    }
}
