package com.ruki.mexican_skeletons.registry;

import com.ruki.mexican_skeletons.RukisNecromancyMod;
import com.ruki.mexican_skeletons.entity.SmartZombieEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, RukisNecromancyMod.MODID);

    public static final RegistryObject<EntityType<SmartZombieEntity>> SMART_ZOMBIE =
            ENTITY_TYPES.register("smart_zombie",
                    () -> EntityType.Builder
                            .of(SmartZombieEntity::new, MobCategory.MONSTER)
                            .sized(0.6F, 1.95F) // normal zombie size
                            .build(new ResourceLocation(RukisNecromancyMod.MODID, "smart_zombie").toString())
            );

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}
