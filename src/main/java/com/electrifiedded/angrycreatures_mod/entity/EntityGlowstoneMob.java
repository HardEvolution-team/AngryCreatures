package com.electrifiedded.angrycreatures_mod.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.init.MobEffects;
import net.minecraft.world.World;

/** Glowstone monster of the Nether: very fast, slows or blinds, drops 32 glowstone. */
public class EntityGlowstoneMob extends AngryMob {
    public EntityGlowstoneMob(World world) {
        super(world);
        meleeTasks();
        isImmuneToFire = true;
        experienceValue = 575;
    }

    @Override protected double legacyHealth() { return 145; }
    @Override protected double legacyDamage() { return 8; }
    @Override protected double legacyArmor() { return 4; }
    @Override protected double legacySpeed() { return 1.5; }

    @Override
    protected void dropFewItems(boolean hitByPlayer, int looting) {
        drop(Blocks.GLOWSTONE, 32);
    }

    @Override
    protected void onHit(EntityLivingBase target, boolean first) {
        if (first) {
            target.addPotionEffect(effect(MobEffects.SLOWNESS, 140, 20));
            addPotionEffect(effect(MobEffects.SPEED, 140, 20));
        } else {
            target.addPotionEffect(effect(MobEffects.BLINDNESS, 140, 20));
        }
    }
}
