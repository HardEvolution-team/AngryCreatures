package com.electrifiedded.angrycreatures_mod.entity;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.World;

/**
 * The sea creatures of the mod were copies of the 1.5 squid (same swim logic, silent, own drops),
 * so they are squids here with their own size, health and drops.
 */
public abstract class AngryFish extends EntitySquid {
    protected AngryFish(World world, float w, float h) {
        super(world);
        setSize(w, h);
    }

    protected abstract double legacyHealth();

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(legacyHealth());
    }

    @Override
    protected ResourceLocation getLootTable() {
        return null;
    }

    @Override protected SoundEvent getAmbientSound() { return null; }
    @Override protected SoundEvent getHurtSound(net.minecraft.util.DamageSource s) { return null; }
    @Override protected SoundEvent getDeathSound() { return null; }

    protected void drop(ItemStack s) {
        entityDropItem(s, 0.0F);
    }
}
