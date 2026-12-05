package com.electrifiedded.angrycreatures_mod.entity;

import com.electrifiedded.archaiclib.legacy.world.LegacyParticles;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.World;

/**
 * Shared shape of the 1.5 Angry Creatures monsters: fixed health/damage/armour/speed (1.5 getMaxHealth,
 * getAttackStrength, getTotalArmour, moveSpeed), the usual task list, fixed drops and an on-hit effect.
 * 1.5 AI speeds were absolute; here the attribute is that speed and the task multipliers are 1.
 */
public abstract class AngryMob extends EntityMob {

    protected AngryMob(World world) {
        super(world);
    }

    protected abstract double legacyHealth();
    protected abstract double legacyDamage();
    protected double legacyArmor() { return 0; }
    protected double legacySpeed() { return 0.7; }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(legacyHealth());
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(legacyDamage());
        getEntityAttribute(SharedMonsterAttributes.ARMOR).setBaseValue(legacyArmor());
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(legacySpeed());
        getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(50.0);
    }

    /** the standard 1.5 melee task set of this mod */
    protected void meleeTasks() {
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(2, new EntityAIAttackMelee(this, 1.0, false));
        tasks.addTask(4, new EntityAIMoveTowardsRestriction(this, 1.0));
        tasks.addTask(6, new EntityAIWander(this, 1.0));
        tasks.addTask(7, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(7, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, true));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget<>(this, EntityPlayer.class, true));
    }

    @Override
    protected ResourceLocation getLootTable() {
        return null;
    }

    /** 1.5 dropItem(id, n): one stack of n */
    protected void drop(Item item, int count) {
        if (item != null) entityDropItem(new ItemStack(item, count), 0.0F);
    }

    protected void drop(Block block, int count) {
        drop(Item.getItemFromBlock(block), count);
    }

    /** 1.5 EntityLiving.dropFewItems default: 0..2 (+looting) of getDropItemId */
    protected void dropDefault(Item item, int looting) {
        if (item == null) return;
        int n = rand.nextInt(3);
        if (looting > 0) n += rand.nextInt(looting + 1);
        for (int i = 0; i < n; i++) dropItem(item, 1);
    }

    /** the on-hit effect of the original attackEntityAsMob: one of two outcomes, 50/50 */
    protected void onHit(EntityLivingBase target, boolean firstCase) {}

    @Override
    public boolean attackEntityAsMob(Entity target) {
        if (super.attackEntityAsMob(target)) {
            if (target instanceof EntityLivingBase) onHit((EntityLivingBase) target, rand.nextInt(2) == 0);
            return true;
        }
        return false;
    }

    static PotionEffect effect(Potion p, int ticks, int amp) {
        return new PotionEffect(p, ticks, amp);
    }

    protected void particle(String name, double x, double y, double z, double vx, double vy, double vz) {
        LegacyParticles.spawn(world, name, x, y, z, vx, vy, vz);
    }

    protected SoundEvent sound(String legacy) {
        return com.electrifiedded.archaiclib.legacy.sound.LegacySounds.get(legacy);
    }
}
