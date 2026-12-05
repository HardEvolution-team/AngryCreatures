package com.electrifiedded.angrycreatures_mod.entity;

import com.electrifiedded.angrycreatures_mod.item.AngryItems;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.init.Blocks;
import net.minecraft.init.MobEffects;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.world.World;

/** Cactus monster: mutates for good once it gets wet (100 max health, regeneration, 10 damage, more drops). */
public class EntityCactusMob extends AngryMob {
    private static final DataParameter<Boolean> MUTATED = EntityDataManager.createKey(EntityCactusMob.class, DataSerializers.BOOLEAN);

    public EntityCactusMob(World world) {
        super(world);
        meleeTasks();
        experienceValue = 30;
    }

    @Override protected double legacyHealth() { return 20; }
    @Override protected double legacyDamage() { return 1; }
    @Override protected double legacyArmor() { return 4; }
    @Override protected double legacySpeed() { return 0.4; }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataManager.register(MUTATED, false);
    }

    public boolean isMutated() {
        return dataManager.get(MUTATED);
    }

    @Override
    public void onLivingUpdate() {
        if (!world.isRemote && isWet()) {
            if (!isMutated()) {
                dataManager.set(MUTATED, true);
                getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(100);
                getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(10);
            }
            addPotionEffect(effect(MobEffects.REGENERATION, 50, 50));
        }
        if (isMutated()) experienceValue = 300;
        super.onLivingUpdate();
    }

    @Override
    protected void dropFewItems(boolean hitByPlayer, int looting) {
        dropDefault(AngryItems.spike, looting);
        if (isMutated()) { drop(Blocks.CACTUS, 8); drop(AngryItems.spike, 30); }
        else { drop(Blocks.CACTUS, 2); drop(AngryItems.spike, 5); }
    }

    @Override
    protected void onHit(EntityLivingBase target, boolean first) {
        if (first) target.addPotionEffect(effect(MobEffects.SLOWNESS, 140, 2));
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setBoolean("Mutated", isMutated());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        if (tag.getBoolean("Mutated")) dataManager.set(MUTATED, true);
    }
}
