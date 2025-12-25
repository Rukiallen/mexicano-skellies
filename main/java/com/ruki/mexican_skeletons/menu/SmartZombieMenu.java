package com.ruki.mexican_skeletons.menu;

import com.ruki.mexican_skeletons.entity.SmartZombieEntity;
import com.ruki.mexican_skeletons.registry.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

public class SmartZombieMenu extends AbstractContainerMenu {

    private final Container zombieInventory;
    private final SmartZombieEntity zombie;

    // ==== SERVER-SIDE CONSTRUCTOR ====
    public SmartZombieMenu(int id, Inventory playerInv, SmartZombieEntity zombie) {
        super(ModMenuTypes.SMART_ZOMBIE.get(), id);
        this.zombie = zombie;
        this.zombieInventory = zombie.getInternalInventory();

        this.zombieInventory.startOpen(playerInv.player);

        // ---- Armor column (slots 0..3) ----
        int armorX = 7;
        int armorY = 7;
        for (int i = 0; i < 4; i++) {
            this.addSlot(new Slot(zombieInventory, i,
                    armorX,
                    armorY + i * 18));
        }

        // ---- Main inventory 3x9 (slots 4..30) ----
        int startIndex = 4;
        int invX = 8;
        int invY = 84;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                int index = startIndex + row * 9 + col;
                this.addSlot(new Slot(zombieInventory, index,
                        invX + col * 18,
                        invY + row * 18));
            }
        }

        // ---- Hotbar 9 slots (slots 31..39) ----
        int hotbarStart = 31;
        int hotbarY = 142;
        int hotbarX = 8;

// Offhand visual position (the little square next to the model)
        int offhandIndex = 32;    // must match your SmartZombieEntity SLOT_OFFHAND
        int offhandX = 62;        // tweak to match your texture
        int offhandY = 43;

        for (int col = 0; col < 9; col++) {
            int index = hotbarStart + col;

            int x = hotbarX + col * 18;
            int y = hotbarY;

            // If this is the offhand slot, move it up next to the model instead
            if (index == offhandIndex) {
                x = offhandX;
                y = offhandY;
            }

            this.addSlot(new Slot(zombieInventory, index, x, y));
        }
        // ---- Player inventory 3x9 (under zombie stuff) ----
        int playerInvX = 8;
        int playerInvY = 166; // This is *below* your current texture; works fine but looks "floating" until you extend the PNG

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                int index = col + row * 9 + 9;
                this.addSlot(new Slot(playerInv, index,
                        playerInvX + col * 18,
                        playerInvY + row * 18));
            }
        }

// ---- Player hotbar (9) ----
        int playerHotbarY = playerInvY + 58;
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInv, col,
                    playerInvX + col * 18,
                    playerHotbarY));
        }
    }

    // ==== ENTITY RENDER ====
    public SmartZombieEntity getZombie() {
        return this.zombie;
    }

    // ==== CLIENT-SIDE CONSTRUCTOR ====
    public SmartZombieMenu(int id, Inventory playerInv, FriendlyByteBuf buf) {
        this(
                id,
                playerInv,
                (SmartZombieEntity) playerInv.player.level().getEntity(buf.readVarInt())
        );
    }

    @Override
    public boolean stillValid(Player player) {
        return this.zombie.isAlive() && player.distanceTo(this.zombie) < 8.0F;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.zombieInventory.stopOpen(player);
    }

    @Override
    public net.minecraft.world.item.ItemStack quickMoveStack(Player player, int index) {
        return net.minecraft.world.item.ItemStack.EMPTY;
    }
}