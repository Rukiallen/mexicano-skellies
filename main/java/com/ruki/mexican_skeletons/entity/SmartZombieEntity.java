package com.ruki.mexican_skeletons.entity;

import com.ruki.mexican_skeletons.menu.SmartZombieMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.ai.goal.ZombieAttackGoal;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.entity.EquipmentSlot.Type;
import net.minecraftforge.network.NetworkHooks;
import net.minecraft.world.MenuProvider;


public class SmartZombieEntity extends Zombie implements MenuProvider, RangedAttackMob {

    // Order: 4 armor, 27 main inventory, 9 hotbar
    private static final int SLOT_ARMOR_HEAD   = 0;
    private static final int SLOT_ARMOR_CHEST  = 1;
    private static final int SLOT_ARMOR_LEGS   = 2;
    private static final int SLOT_ARMOR_FEET   = 3;

    private static final int SLOT_INV_START    = 4;          // 27 slots: 4..30
    private static final int SLOT_INV_END      = SLOT_INV_START + 27 - 1; // 30

    private static final int SLOT_HOTBAR_START = SLOT_INV_END + 1;        // 31
    private static final int SLOT_HOTBAR_END   = SLOT_HOTBAR_START + 9 - 1; // 39

    // Use first two hotbar slots as "real" main/offhand
    private static final int SLOT_MAINHAND     = SLOT_HOTBAR_START;     // 31
    private static final int SLOT_OFFHAND      = SLOT_HOTBAR_START + 1; // 32;

    // 40-slot internal inventory
    private final SimpleContainer inventory = new SimpleContainer(40);

    // We’ll init these in registerGoals()
    private RangedBowAttackGoal<SmartZombieEntity> bowGoal;
    private ZombieAttackGoal meleeGoal;

    public SmartZombieEntity(EntityType<? extends Zombie> type, Level level) {
        super(type, level);
    }

    public Container getInternalInventory() {
        return inventory;
    }

    // ===== GOALS =====

    @Override
    protected void registerGoals() {
        super.registerGoals();

        // Basic combat goals
        this.meleeGoal = new ZombieAttackGoal(this, 1.0D, false);
        this.bowGoal = new RangedBowAttackGoal<>(this, 1.0D, 20, 15.0F);

        // Shield blocking
        this.goalSelector.addGoal(1, new SmartZombieShieldGoal(this));

        // Ranged when holding bow, melee otherwise
        this.goalSelector.addGoal(2, bowGoal);
        this.goalSelector.addGoal(3, meleeGoal);

        // Flavor goals
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomStrollGoal(this, 1.0D));
    }

    // ===== EQUIPMENT SYNC =====

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide) {
            // Slot 0 -> main hand
            ItemStack main = inventory.getItem(SLOT_MAINHAND);
            this.setItemSlot(EquipmentSlot.MAINHAND, main);

            // Slot 1 -> offhand (shield, etc.)
            ItemStack off = inventory.getItem(SLOT_OFFHAND);
            this.setItemSlot(EquipmentSlot.OFFHAND, off);

            // Armor slots -> equipment
            this.setItemSlot(EquipmentSlot.HEAD,  inventory.getItem(SLOT_ARMOR_HEAD));
            this.setItemSlot(EquipmentSlot.CHEST, inventory.getItem(SLOT_ARMOR_CHEST));
            this.setItemSlot(EquipmentSlot.LEGS,  inventory.getItem(SLOT_ARMOR_LEGS));
            this.setItemSlot(EquipmentSlot.FEET,  inventory.getItem(SLOT_ARMOR_FEET));
        }
    }

    @Override
    public boolean canPickUpLoot() {
        return false;
    }

    @Override
    public boolean canHoldItem(ItemStack stack) {
        // Let us force whatever we want into hands
        return true;
    }

    @Override
    protected boolean isSunSensitive() {
        // Our minion doesn’t burn
        return false;
    }
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInventory, Player player) {
        return new SmartZombieMenu(id, playerInventory, this);
    }
    // ===== RIGHT-CLICK INTERACTION / INVENTORY GUI =====

    @Override
    public Component getDisplayName() {
        return this.getName();
    }
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!this.level().isClientSide && player instanceof ServerPlayer serverPlayer) {
            if (player.isShiftKeyDown()) {
                NetworkHooks.openScreen(
                        serverPlayer,
                        new SimpleMenuProvider(
                                (id, playerInv, p) -> new SmartZombieMenu(id, playerInv, this),
                                Component.translatable("container.mexican_skeletons.smart_zombie")
                        ),
                        buf -> buf.writeVarInt(this.getId()) // 🔹 send zombie ID to client
                );
                return InteractionResult.CONSUME;
            }
        }
        return super.mobInteract(player, hand);
    }
    // ===== SAVE / LOAD INVENTORY =====

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);

        ListTag list = new ListTag();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.isEmpty()) {
                CompoundTag itemTag = new CompoundTag();
                itemTag.putInt("Slot", i);
                stack.save(itemTag);
                list.add(itemTag);
            }
        }
        tag.put("SmartInv", list);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);

        if (tag.contains("SmartInv", Tag.TAG_LIST)) {
            ListTag list = tag.getList("SmartInv", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                CompoundTag itemTag = list.getCompound(i);
                int slot = itemTag.getInt("Slot");
                if (slot >= 0 && slot < inventory.getContainerSize()) {
                    inventory.setItem(slot, ItemStack.of(itemTag));
                }
            }
        }
    }
    // ===== DEATH LOOT =====
    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean hitByPlayer) {
        // Server-only grave logic
        if (!this.level().isClientSide) {

            // 1) Cache ALL equipment, then clear ALL of it so vanilla doesn't drop it
            ItemStack[] equipmentCopy = new ItemStack[EquipmentSlot.values().length];
            int idx = 0;
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                ItemStack eq = this.getItemBySlot(slot);
                equipmentCopy[idx++] = eq.copy();
                this.setItemSlot(slot, ItemStack.EMPTY); // prevents normal drops
            }

            // 2) Decide chest position
            BlockPos chestPos = this.blockPosition();
            if (!this.level().getBlockState(chestPos).isAir()) {
                chestPos = chestPos.above();
            }

            // 3) Place chest
            this.level().setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 3);
            BlockEntity be = this.level().getBlockEntity(chestPos);

            if (be instanceof ChestBlockEntity chest) {
                int chestSlot = 0;

                // 3a) Internal inventory -> chest
                for (int i = 0; i < inventory.getContainerSize() && chestSlot < chest.getContainerSize(); i++) {
                    ItemStack stack = inventory.getItem(i);
                    if (!stack.isEmpty()) {
                        chest.setItem(chestSlot++, stack.copy());
                    }
                }
                inventory.clearContent();

                // 3b) Armor only -> chest (NO main/offhand, to avoid duplicates)
                idx = 0;
                for (EquipmentSlot slot : EquipmentSlot.values()) {
                    ItemStack eq = equipmentCopy[idx++];
                    if (slot.getType() == Type.ARMOR && !eq.isEmpty() && chestSlot < chest.getContainerSize()) {
                        chest.setItem(chestSlot++, eq.copy());
                    }
                }
            }
        }

        // 4) Let vanilla handle XP & mob drops (gear was already cleared)
        super.dropCustomDeathLoot(source, looting, hitByPlayer);
    }

    // ===== RANGED ATTACK MOB IMPLEMENTATION =====

    @Override
    public void performRangedAttack(LivingEntity target, float velocity) {
        // Only shoot if holding a bow
        if (!(this.getMainHandItem().getItem() instanceof BowItem)) {
            return;
        }

        ArrowItem arrowItem = (ArrowItem) Items.ARROW;
        AbstractArrow arrow = arrowItem.createArrow(this.level(), new ItemStack(Items.ARROW), this);

        double dx = target.getX() - this.getX();
        double dy = target.getEyeY() - this.getEyeY() - 0.1D;
        double dz = target.getZ() - this.getZ();

        double dist = Math.sqrt(dx * dx + dz * dz);

        // Less arc, more direct aim
        arrow.shoot(
                dx,
                dy + dist * 0.1D,   // was 0.2D – halve the arc
                dz,
                1.4F,               // a bit slower than 1.6F
                4.0F                // less inaccuracy (tighter shots)
        );

        this.level().addFreshEntity(arrow);
    }
}
