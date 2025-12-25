package com.ruki.mexican_skeletons.client;

import com.ruki.mexican_skeletons.RukisNecromancyMod;
import com.ruki.mexican_skeletons.registry.ModEntities;
import com.ruki.mexican_skeletons.registry.ModMenuTypes;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(
        modid = RukisNecromancyMod.MODID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public class ModClientEvents {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(ModMenuTypes.SMART_ZOMBIE.get(), SmartZombieScreen::new);
        });
    }

    // 🔹 NEW: register renderer for Smart Zombie
    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(
                ModEntities.SMART_ZOMBIE.get(),
                ZombieRenderer::new // reuse vanilla zombie renderer
        );
    }
}