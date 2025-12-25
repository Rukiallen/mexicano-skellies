package com.ruki.mexican_skeletons.entity;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.EnumSet;

public class SmartZombieShieldGoal extends Goal {

    private final SmartZombieEntity zombie;
    private int blockTime;

    public SmartZombieShieldGoal(SmartZombieEntity zombie) {
        this.zombie = zombie;
        this.setFlags(EnumSet.of(Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        ItemStack offhand = zombie.getOffhandItem();
        LivingEntity target = zombie.getTarget();

        if (offhand.isEmpty() || !offhand.is(Items.SHIELD)) return false;
        if (target == null || !target.isAlive()) return false;

        double distSq = zombie.distanceToSqr(target);
        if (distSq > 6.0D * 6.0D) return false;

        // Only block if he was just hurt
        return zombie.hurtTime > 0;
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity target = zombie.getTarget();
        return blockTime > 0 && target != null && target.isAlive();
    }

    @Override
    public void start() {
        // Very short “guard” window
        blockTime = 8; // ~0.4 seconds at 20 TPS
        zombie.startUsingItem(InteractionHand.OFF_HAND);
    }

    @Override
    public void stop() {
        zombie.stopUsingItem();
        blockTime = 0;
    }

    @Override
    public void tick() {
        LivingEntity target = zombie.getTarget();
        if (target != null) {
            zombie.getLookControl().setLookAt(target, 30.0F, 30.0F);

            double distSq = zombie.distanceToSqr(target);

            // When block is about to end and target is in melee range,
            // drop shield and immediately counter-swing.
            if (blockTime == 1 && distSq < 2.5D * 2.5D) {
                zombie.stopUsingItem();                          // drop shield
                zombie.swing(InteractionHand.MAIN_HAND);         // play attack animation
                zombie.doHurtTarget(target);                     // actually deal damage
                blockTime = 0;                                   // goal will end next tick
                return;
            }
        }

        if (blockTime > 0) {
            blockTime--;
        }
    }
}