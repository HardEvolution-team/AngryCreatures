package com.electrifiedded.angrycreatures_mod.entity;

import com.electrifiedded.archaiclib.legacy.world.LegacyParticles;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

/** thrown cactus spike: 2 damage */
public class EntitySpike extends EntityThrowable {
    public EntitySpike(World world) { super(world); }
    public EntitySpike(World world, EntityLivingBase thrower) {
        super(world, thrower);
        shoot(thrower, thrower.rotationPitch, thrower.rotationYaw, 0.0F, 1.5F, 1.0F);
    }

    protected void hitEffect(RayTraceResult r) {
        if (r.entityHit != null) r.entityHit.attackEntityFrom(DamageSource.causeThrownDamage(this, getThrower()), 2.0F);
    }

    protected void impactParticles() {
        for (int i = 0; i < 8; i++) {
            LegacyParticles.spawn(world, "smoke", posX, posY, posZ, 0, 0, 0);
            LegacyParticles.spawn(world, "magicCrit", posX, posY, posZ, 0, 0, 0);
        }
    }

    @Override
    protected void onImpact(RayTraceResult r) {
        hitEffect(r);
        impactParticles();
        if (!world.isRemote) setDead();
    }
}
