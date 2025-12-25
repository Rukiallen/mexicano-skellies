package com.ruki.mexican_skeletons.client;

import com.ruki.mexican_skeletons.menu.SmartZombieMenu;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;

public class SmartZombieScreen extends AbstractContainerScreen<SmartZombieMenu> {

    private static final ResourceLocation BG =
            new ResourceLocation("mexican_skeletons:textures/gui/death_knight_inventory.png");

    public SmartZombieScreen(SmartZombieMenu menu, Inventory playerInv, Component title) {
        super(menu, playerInv, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTicks, int mouseX, int mouseY) {
        RenderSystem.enableBlend();
        graphics.blit(BG, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
        RenderSystem.disableBlend();
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {


    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTicks);

        // ---- Render the zombie in the big black rectangle ----
        int x = this.leftPos + 30;  // center X of the black box (tweak)
        int y = this.topPos + 70;   // center Y (tweak)
        int scale = 30;             // how big he is

        // Use vanilla helper from InventoryScreen
        InventoryScreen.renderEntityInInventoryFollowsMouse(
                graphics,
                x,
                y,
                scale,
                (float)x - mouseX,
                (float)y - mouseY,
                this.menu.getZombie()
        );

        this.renderTooltip(graphics, mouseX, mouseY);
    }
}
