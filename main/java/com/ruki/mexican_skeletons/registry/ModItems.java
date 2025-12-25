package com.ruki.mexican_skeletons.registry;

import com.ruki.mexican_skeletons.RukisNecromancyMod;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.common.ForgeSpawnEggItem;


public class ModItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, RukisNecromancyMod.MODID);

    public static final RegistryObject<Item> SMART_ZOMBIE_SPAWN_EGG =
            ITEMS.register("smart_zombie_spawn_egg",
                    () -> new ForgeSpawnEggItem(
                            ModEntities.SMART_ZOMBIE,   // ⬅ no .get() here
                            0x3f7643,                   // main color
                            0x1c1c1c,                   // spots color
                            new Item.Properties()
                    )
            );


    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }

    @Mod.EventBusSubscriber(modid = RukisNecromancyMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class CreativeTabEvents {
        @SubscribeEvent
        public static void buildContents(BuildCreativeModeTabContentsEvent event) {
            if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
                event.accept(SMART_ZOMBIE_SPAWN_EGG);
            }
        }
    }
}
