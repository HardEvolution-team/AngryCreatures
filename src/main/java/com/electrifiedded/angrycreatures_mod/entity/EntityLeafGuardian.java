package com.electrifiedded.angrycreatures_mod.entity;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.EntityGolem;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

/** Leaf guardian ("Guardian"), summoned by the creature stick: a golem that shoots shard arrows at monsters. */
public class EntityLeafGuardian extends EntityGolem implements IRangedAttackMob {
    public EntityLeafGuardian(World world) {
        super(world);
        setSize(0.4F, 1.8F);
        setPathPriority(PathNodeType.WATER, -1.0F);
        tasks.addTask(1, new EntityAIAttackRanged(this, 1.0, 20, 10.0F));
        tasks.addTask(2, new EntityAIWander(this, 0.8));
        tasks.addTask(3, new EntityAIWatchClosest(this, EntityPlayer.class, 6.0F));
        tasks.addTask(4, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAINearestAttackableTarget<>(this, EntityLiving.class, 10, true, false, IMob.MOB_SELECTOR));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(20);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.25);
        getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(16.0);
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    protected ResourceLocation getLootTable() {
        return null;
    }

    @Override
    protected void dropFewItems(boolean hitByPlayer, int looting) {
        entityDropItem(new ItemStack(Item.getItemFromBlock(Blocks.LOG), 9), 0.0F);
    }

    @Override
    public void attackEntityWithRangedAttack(EntityLivingBase target, float distanceFactor) {
        EntityEntLord.shootShard(this, target, distanceFactor, 1.11F);
    }

    @Override
    public void setSwingingArms(boolean swinging) {}
}
