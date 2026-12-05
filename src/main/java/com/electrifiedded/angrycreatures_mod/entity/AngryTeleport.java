package com.electrifiedded.angrycreatures_mod.entity;

import com.electrifiedded.archaiclib.legacy.sound.LegacySounds;
import com.electrifiedded.archaiclib.legacy.world.LegacyParticles;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.EnderTeleportEvent;

/** The 1.5 enderman teleport (as copied into the lizard): drop to the floor, need free space, particle trail. */
final class AngryTeleport {
    private AngryTeleport() {}

    static boolean teleportToEntity(EntityLivingBase self, Entity e, String particle) {
        Vec3d v = new Vec3d(self.posX - e.posX, self.getEntityBoundingBox().minY + self.height / 2.0F - e.posY + e.getEyeHeight(), self.posZ - e.posZ).normalize();
        double d = 16.0;
        return teleportTo(self, self.posX + (self.getRNG().nextDouble() - 0.5) * 8.0 - v.x * d, self.posY + (self.getRNG().nextInt(16) - 8) - v.y * d,
                self.posZ + (self.getRNG().nextDouble() - 0.5) * 8.0 - v.z * d, particle);
    }

    static boolean teleportTo(EntityLivingBase self, double x, double y, double z, String particle) {
        EnderTeleportEvent event = new EnderTeleportEvent(self, x, y, z, 0);
        if (MinecraftForge.EVENT_BUS.post(event)) return false;
        double ox = self.posX, oy = self.posY, oz = self.posZ;
        self.posX = event.getTargetX();
        self.posY = event.getTargetY();
        self.posZ = event.getTargetZ();
        boolean ok = false;
        BlockPos pos = new BlockPos(self);
        if (self.world.isBlockLoaded(pos)) {
            boolean floor = false;
            while (!floor && pos.getY() > 0) {
                BlockPos below = pos.down();
                if (self.world.getBlockState(below).getMaterial().blocksMovement()) floor = true;
                else { self.posY--; pos = below; }
            }
            if (floor) {
                self.setPosition(self.posX, self.posY, self.posZ);
                if (self.world.getCollisionBoxes(self, self.getEntityBoundingBox()).isEmpty() && !self.world.containsAnyLiquid(self.getEntityBoundingBox())) ok = true;
            }
        }
        if (!ok) {
            self.setPosition(ox, oy, oz);
            return false;
        }
        for (int l = 0; l < 128; l++) {
            double f = l / 127.0;
            LegacyParticles.spawn(self.world, particle,
                    ox + (self.posX - ox) * f + (self.getRNG().nextDouble() - 0.5) * self.width * 2.0,
                    oy + (self.posY - oy) * f + self.getRNG().nextDouble() * self.height,
                    oz + (self.posZ - oz) * f + (self.getRNG().nextDouble() - 0.5) * self.width * 2.0,
                    (self.getRNG().nextFloat() - 0.5F) * 0.2F, (self.getRNG().nextFloat() - 0.5F) * 0.2F, (self.getRNG().nextFloat() - 0.5F) * 0.2F);
        }
        LegacySounds.playSoundEffect(self.world, ox, oy, oz, "mob.endermen.portal", 1.0F, 1.0F);
        LegacySounds.playSoundAtEntity(self.world, self, "mob.endermen.portal", 1.0F, 1.0F);
        return true;
    }
}
