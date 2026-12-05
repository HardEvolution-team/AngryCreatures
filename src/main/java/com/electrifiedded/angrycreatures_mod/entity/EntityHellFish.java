package com.electrifiedded.angrycreatures_mod.entity;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** Hell fish: only obtainable from its spawn egg (the original never added its natural spawn). */
public class EntityHellFish extends AngryFish {
    public EntityHellFish(World world) {
        super(world, 0.95F, 0.95F);
    }

    @Override protected double legacyHealth() { return 12; }

    @Override
    protected void dropFewItems(boolean hitByPlayer, int looting) {
        drop(new ItemStack(Items.COOKED_FISH, 1));
        // the original also "dropped" two fire blocks, which have no item
    }
}
