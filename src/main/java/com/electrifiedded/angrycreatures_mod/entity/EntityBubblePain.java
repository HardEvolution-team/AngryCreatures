package com.electrifiedded.angrycreatures_mod.entity;

import com.electrifiedded.angrycreatures_mod.item.AngryItems;
import com.electrifiedded.archaiclib.legacy.world.LegacyParticles;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

/** Bubble pain: a jellyfish that stings and steals your air. */
public class EntityBubblePain extends AngryFish {
    private int deoxidise = 50;

    public EntityBubblePain(World world) {
        super(world, 0.95F, 0.95F);
    }

    @Override protected double legacyHealth() { return 10; }

    @Override
    public void onCollideWithPlayer(EntityPlayer p) {
        if (world.isRemote) {
            for (int i = 0; i < 10; i++) LegacyParticles.spawn(world, "magicCrit", posX, posY, posZ, 0, 0, 0);
            return;
        }
        p.attackEntityFrom(DamageSource.causeMobDamage(this), 1.0F);
        if (deoxidise > p.getAir()) deoxidise = p.getAir();
        p.setAir(p.getAir() - deoxidise);
    }

    @Override
    protected void dropFewItems(boolean hitByPlayer, int looting) {
        int n = rand.nextInt(3 + looting) + 1;
        for (int k = 0; k < n; k++) drop(new ItemStack(AngryItems.painJellyBall, 1));
    }
}
