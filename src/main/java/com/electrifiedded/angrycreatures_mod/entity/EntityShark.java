package com.electrifiedded.angrycreatures_mod.entity;

import net.minecraft.entity.ai.EntityAIAttackMelee;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

/** Shark: hunts players, crawls like in cobweb when out of water. */
public class EntityShark extends AngryMob {
    public EntityShark(World world) {
        super(world);
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(2, new EntityAIAttackMelee(this, 1.0, false));
        tasks.addTask(6, new EntityAIWander(this, 1.0));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget<>(this, EntityPlayer.class, true));
        stepHeight = 0.0F;
        experienceValue = 48;
    }

    @Override protected double legacyHealth() { return 60; }
    @Override protected double legacyDamage() { return 8; }

    @Override
    public void onLivingUpdate() {
        isInWeb = !isWet();
        super.onLivingUpdate();
    }

    @Override
    protected void dropFewItems(boolean hitByPlayer, int looting) {
        drop(Blocks.LAPIS_BLOCK, 8);
    }
}
