package com.electrifiedded.angrycreatures_mod.entity;

import com.electrifiedded.angrycreatures_mod.item.AngryItems;
import com.electrifiedded.archaiclib.legacy.world.LegacyParticles;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

/** Sponge fish: touching it hurts, poisons and makes you very hungry. */
public class EntitySpongeFish extends AngryFish {
    public EntitySpongeFish(World world) {
        super(world, 1.9F, 0.95F);
    }

    @Override protected double legacyHealth() { return 46; }

    @Override
    public void onCollideWithPlayer(EntityPlayer p) {
        if (!world.isRemote) {
            p.attackEntityFrom(DamageSource.causeMobDamage(this), 4.0F);
            p.addPotionEffect(new PotionEffect(MobEffects.POISON, 40, 2));
            p.addExhaustion(95.0F);
        }
        LegacyParticles.spawn(world, "bubble", p.posX, p.posY, p.posZ, 0, 0, 0);
        LegacyParticles.spawn(world, "splash", p.posX, p.posY, p.posZ, 0, 0, 0);
    }

    @Override
    protected void dropFewItems(boolean hitByPlayer, int looting) {
        drop(new ItemStack(Blocks.SPONGE, 8));
        drop(new ItemStack(Items.FISH, 1));
        drop(new ItemStack(AngryItems.painJellyBall, 1));
    }
}
