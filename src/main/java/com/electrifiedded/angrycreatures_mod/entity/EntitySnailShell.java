package com.electrifiedded.angrycreatures_mod.entity;

import com.electrifiedded.archaiclib.legacy.world.LegacyParticles;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

/** thrown glowing snail shell: 1 damage and 10 s of fire */
public class EntitySnailShell extends EntitySpike {
    public EntitySnailShell(World world) { super(world); }
    public EntitySnailShell(World world, EntityLivingBase thrower) { super(world, thrower); }

    @Override
    protected void hitEffect(RayTraceResult r) {
        if (r.entityHit != null) {
            r.entityHit.attackEntityFrom(DamageSource.causeThrownDamage(this, getThrower()), 1.0F);
            r.entityHit.setFire(10);
        }
    }

    @Override
    protected void impactParticles() {
        for (int i = 0; i < 8; i++) {
            LegacyParticles.spawn(world, "smoke", posX, posY, posZ, 0, 0, 0);
            LegacyParticles.spawn(world, "lava", posX, posY, posZ, 0.1, 0.1, 0.1);
            LegacyParticles.spawn(world, "flame", posX, posY, posZ, 0, 0, 0);
            LegacyParticles.spawn(world, "hugeexplosion", posX, posY, posZ, 0, 0, 0);
        }
    }
}
