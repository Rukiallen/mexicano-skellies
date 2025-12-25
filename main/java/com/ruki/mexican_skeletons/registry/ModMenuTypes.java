package com.ruki.mexican_skeletons.registry;

import com.ruki.mexican_skeletons.RukisNecromancyMod;
import com.ruki.mexican_skeletons.menu.SmartZombieMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModMenuTypes {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, RukisNecromancyMod.MODID);

    public static final RegistryObject<MenuType<SmartZombieMenu>> SMART_ZOMBIE =
            MENUS.register("smart_zombie",
                    () -> IForgeMenuType.create(SmartZombieMenu::new));
}