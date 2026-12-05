package com.electrifiedded.angrycreatures_mod.entity;

import com.electrifiedded.angrycreatures_mod.item.AngryItems;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

/**
 * Dark Lord (egg-less, only by command in the original): ent-lord-like archer that drains the player who hurt it
 * (10 damage bursts when close) and fires volleys of shard arrows.
 */
public class EntityDarkLord extends AngryMob implements IRangedAttackMob {
    private int bloodDrain = 200;
    private int arrowTimer = 25;

    public EntityDarkLord(World world) {
        super(world);
        stepHeight = 3.0F;
        setSize(0.72F, 2.34F);
        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(4, new EntityAIAttackRanged(this, 1.0, 20, 60, 15.0F));
        tasks.addTask(5, new EntityAIWander(this, 0.5));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(6, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget<>(this, EntityPlayer.class, true));
        experienceValue = 500;
    }

    @Override protected double legacyHealth() { return 250; }
    @Override protected double legacyDamage() { return 4; }
    @Override protected double legacySpeed() { return 0.25; }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(16.0);
    }

    @Override
    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.UNDEAD;
    }

    @Override
    public void onLivingUpdate() {
        if (!world.isRemote) {
            EntityLivingBase target = getAttackTarget();
            EntityPlayer player = getRevengeTarget() instanceof EntityPlayer ? (EntityPlayer) getRevengeTarget() : null;
            if (target != null && player != null) {
                // the original checked 20/15/10/5/0 in a row: up to five drains in the last 20 ticks of the cycle
                for (int at : new int[]{20, 15, 10, 5, 0}) {
                    if (bloodDrain <= at) {
                        particle("hugeexplosion", posX, posY, posZ, 0, 0, 0);
                        if (target.getDistanceSq(this) < 16.0) {
                            drain(player);
                            if (at == 0) bloodDrain = 200;
                        }
                    }
                }
                if (bloodDrain <= 0) {
                    for (int at : new int[]{20, 15, 10, 5}) {
                        if (arrowTimer <= at) {
                            EntityEntLord.shootShard(this, player, 0.25F, 5.11F);
                            if (at == 5) arrowTimer = 25;
                        }
                    }
                }
            }
            if (bloodDrain >= 1 && target != null) bloodDrain--;
            if (arrowTimer >= 1 && target != null) arrowTimer--;
        }
        super.onLivingUpdate();
    }

    private void drain(EntityPlayer p) {
        p.attackEntityFrom(DamageSource.causeMobDamage(this), 10.0F);
    }

    @Override
    protected void dropFewItems(boolean hitByPlayer, int looting) {
        drop(Blocks.LOG, 15);
        drop(Blocks.LEAVES, 4);
        drop(Items.APPLE, 3);
        drop(AngryItems.magicalStick, 2);
        if (hitByPlayer && rand.nextInt(Math.max(1, 40 - looting * 2)) == 0) drop(Items.GOLDEN_APPLE, 1);
    }

    @Override
    protected void onDeathUpdate() {
        setDead();
    }

    @Override
    protected void onHit(EntityLivingBase target, boolean first) {
        if (first) target.addPotionEffect(effect(MobEffects.SLOWNESS, 1400, 2));
    }

    @Override
    public void attackEntityWithRangedAttack(EntityLivingBase target, float distanceFactor) {
        EntityEntLord.shootShard(this, target, distanceFactor, 1.11F);
    }

    @Override
    public void setSwingingArms(boolean swinging) {}
}
