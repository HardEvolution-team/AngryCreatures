package com.electrifiedded.angrycreatures_mod.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.world.World;

public class EntityJungleLizard extends AngryMob {
    public EntityJungleLizard(World world) {
        super(world);
        setSize(1.4F, 0.9F);
        meleeTasks();
        experienceValue = 7;
        stepHeight = 3.0F;
    }

    @Override protected double legacyHealth() { return 25; }
    @Override protected double legacyDamage() { return 3; }
    @Override protected double legacySpeed() { return 0.5; }

    @Override
    protected void dropFewItems(boolean hitByPlayer, int looting) {
        drop(Items.FERMENTED_SPIDER_EYE, 2);
        drop(Items.SPIDER_EYE, 2);
    }

    @Override
    protected void onHit(EntityLivingBase target, boolean first) {
        if (first) target.addPotionEffect(effect(MobEffects.HUNGER, 100, 5));
        else target.addPotionEffect(effect(MobEffects.POISON, 40, 2));
    }
}
