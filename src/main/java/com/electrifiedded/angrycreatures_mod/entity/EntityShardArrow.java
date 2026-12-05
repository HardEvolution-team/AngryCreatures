package com.electrifiedded.angrycreatures_mod.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** "Arrow With A Shard": the vanilla arrow with base damage 7, shot by the ent lord, dark lord and leaf guardian. */
public class EntityShardArrow extends EntityArrow {
    public EntityShardArrow(World world) {
        super(world);
        setDamage(7.0);
    }

    public EntityShardArrow(World world, EntityLivingBase shooter) {
        super(world, shooter);
        setDamage(7.0);
    }

    /** 1.5 EntityArrow(world, shooter, target, velocity, inaccuracy) */
    public static EntityShardArrow aimed(EntityLivingBase shooter, EntityLivingBase target, float velocity, float inaccuracy) {
        EntityShardArrow a = new EntityShardArrow(shooter.world, shooter);
        double dx = target.posX - shooter.posX;
        double dy = target.getEntityBoundingBox().minY + target.height / 3.0F - a.posY;
        double dz = target.posZ - shooter.posZ;
        double h = Math.sqrt(dx * dx + dz * dz);
        a.shoot(dx, dy + h * 0.2, dz, velocity, inaccuracy);
        return a;
    }

    @Override
    protected ItemStack getArrowStack() {
        return new ItemStack(Items.ARROW);
    }
}
