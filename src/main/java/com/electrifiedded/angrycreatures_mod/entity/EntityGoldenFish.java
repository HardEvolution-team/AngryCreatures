package com.electrifiedded.angrycreatures_mod.entity;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class EntityGoldenFish extends AngryFish {
    public EntityGoldenFish(World world) {
        super(world, 0.95F, 0.95F);
    }

    @Override protected double legacyHealth() { return 4; }

    @Override
    protected void dropFewItems(boolean hitByPlayer, int looting) {
        drop(new ItemStack(Items.FISH, 1));
        drop(new ItemStack(Items.GOLD_NUGGET, 2));
    }
}
