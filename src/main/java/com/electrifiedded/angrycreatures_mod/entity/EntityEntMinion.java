package com.electrifiedded.angrycreatures_mod.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemAxe;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

/** Ent minion ("WIP_MOB_MINION"), spawned by the Ent Lord. */
public class EntityEntMinion extends AngryMob {
    public EntityEntMinion(World world) {
        super(world);
        setSize(0.4F, 0.4F);
        meleeTasks();
        experienceValue = 4;
        stepHeight = 3.0F;
    }

    @Override protected double legacyHealth() { return 20; }
    @Override protected double legacyDamage() { return 3; }
    @Override protected double legacySpeed() { return 0.5; }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (source.getTrueSource() instanceof EntityPlayer
                && ((EntityPlayer) source.getTrueSource()).getHeldItemMainhand().getItem() instanceof ItemAxe) {
            amount = (int) (amount * 1.7);
        }
        return super.attackEntityFrom(source, amount);
    }

    @Override
    public void onLivingUpdate() {
        particle("splash", posX, posY, posZ, 0, 0, 0);
        super.onLivingUpdate();
    }

    @Override
    protected void dropFewItems(boolean hitByPlayer, int looting) {
        drop(Blocks.SAPLING, 1);
    }

    @Override
    protected void onHit(EntityLivingBase target, boolean first) {
        target.addPotionEffect(first ? effect(MobEffects.SLOWNESS, 100, 5) : effect(MobEffects.SLOWNESS, 60, 3));
    }
}
