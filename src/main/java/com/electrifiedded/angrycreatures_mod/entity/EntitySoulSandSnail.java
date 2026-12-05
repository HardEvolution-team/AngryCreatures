package com.electrifiedded.angrycreatures_mod.entity;

import com.electrifiedded.angrycreatures_mod.item.AngryItems;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.init.MobEffects;
import net.minecraft.world.World;

public class EntitySoulSandSnail extends AngryMob {
    public EntitySoulSandSnail(World world) {
        super(world);
        meleeTasks();
        stepHeight = 3.0F;
        isImmuneToFire = true;
        experienceValue = 150;
    }

    @Override protected double legacyHealth() { return 100; }
    @Override protected double legacyDamage() { return 1; }
    @Override protected double legacyArmor() { return 8; }
    @Override protected double legacySpeed() { return 0.2; }

    @Override
    protected void dropFewItems(boolean hitByPlayer, int looting) {
        drop(Blocks.SOUL_SAND, 2);
        drop(Blocks.GLOWSTONE, 2);
        drop(AngryItems.snailShell, 1);
    }

    @Override
    protected void onHit(EntityLivingBase target, boolean first) {
        target.addPotionEffect(effect(first ? MobEffects.SLOWNESS : MobEffects.BLINDNESS, 40, 2));
    }
}
