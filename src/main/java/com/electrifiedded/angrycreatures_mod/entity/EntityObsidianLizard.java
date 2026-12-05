package com.electrifiedded.angrycreatures_mod.entity;

import com.electrifiedded.angrycreatures_mod.item.AngryItems;
import com.electrifiedded.archaiclib.legacy.entity.LegacyStare;
import com.electrifiedded.archaiclib.legacy.entity.ai.EntityAILegacyCreature;
import com.electrifiedded.archaiclib.legacy.entity.ai.ILegacyCreature;
import com.electrifiedded.archaiclib.legacy.sound.LegacySounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

import java.util.Calendar;

/**
 * Obsidian lizard: a 1.5 old-AI mob copied from the enderman - provoked by being looked at, teleports away from
 * stares, water and fire, burns its target, takes double damage from pickaxes.
 */
public class EntityObsidianLizard extends AngryMob implements ILegacyCreature {
    private Entity entityToAttack;
    private int teleportDelay;
    private int stareTimer;

    public EntityObsidianLizard(World world) {
        super(world);
        setSize(1.4F, 0.9F);
        stepHeight = 3.0F;
        isImmuneToFire = true;
        experienceValue = 250;
        tasks.addTask(1, new EntityAILegacyCreature(this, 1.0));
    }

    // old AI moved with the 1.5 land factor 0.1 whatever moveSpeed said (6.5 only set the direction)
    @Override protected double legacyHealth() { return 180; }
    @Override protected double legacyDamage() { return 7; }
    @Override protected double legacySpeed() { return 0.1; }

    @Override public Entity getEntityToAttack() { return entityToAttack; }
    @Override public void setEntityToAttack(Entity target) { entityToAttack = target; if (target == null) setAttackTarget(null); }

    @Override
    public Entity findPlayerToAttack() {
        EntityPlayer p = world.getNearestAttackablePlayer(this, 64.0, 64.0);
        if (p != null) {
            if (LegacyStare.isStaredAtNoPumpkin(p, this, 0.025)) {
                if (stareTimer == 0) LegacySounds.playSoundAtEntity(world, p, "mob.endermen.stare", 1.0F, 1.0F);
                if (stareTimer++ == 5) {
                    stareTimer = 0;
                    return p;
                }
            } else {
                stareTimer = 0;
            }
        }
        return null;
    }

    /** 1.5 EntityMob.attackEntity: melee when close */
    @Override
    public void attackEntity(Entity target, float distance) {
        if (attackTime() <= 0 && distance < 2.0F && target.getEntityBoundingBox().maxY > getEntityBoundingBox().minY
                && target.getEntityBoundingBox().minY < getEntityBoundingBox().maxY) {
            attackTimer = 20;
            attackEntityAsMob(target);
        }
    }

    private int attackTimer;

    private int attackTime() { return attackTimer; }

    @Override
    public void onLivingUpdate() {
        if (attackTimer > 0) attackTimer--;
        if (isWet()) attackEntityFrom(DamageSource.DROWN, 1.0F);
        for (int i = 0; i < 2; i++) {
            particle("enchantmenttable", posX + (rand.nextDouble() - 0.5) * width, posY + rand.nextDouble() * height - 0.25,
                    posZ + (rand.nextDouble() - 0.5) * width, (rand.nextDouble() - 0.5) * 2.0, -rand.nextDouble(), (rand.nextDouble() - 0.5) * 2.0);
        }
        if (!world.isRemote && (isWet() || isBurning())) {
            setEntityToAttack(null);
            teleportRandomly();
        }
        isJumping = false;
        if (entityToAttack != null) faceEntity(entityToAttack, 100.0F, 100.0F);
        if (!world.isRemote && isEntityAlive()) {
            if (entityToAttack != null) {
                if (entityToAttack instanceof EntityPlayer && LegacyStare.isStaredAtNoPumpkin((EntityPlayer) entityToAttack, this, 0.025)) {
                    moveStrafing = moveForward = 0.0F;
                    getNavigator().clearPath();
                    if (entityToAttack.getDistanceSq(this) < 16.0) teleportRandomly();
                    teleportDelay = 0;
                } else if (entityToAttack.getDistanceSq(this) > 256.0 && teleportDelay++ >= 30 && teleportToEntity(entityToAttack)) {
                    teleportDelay = 0;
                }
            } else {
                teleportDelay = 0;
            }
        }
        super.onLivingUpdate();
    }

    protected boolean teleportRandomly() {
        return AngryTeleport.teleportTo(this, posX + (rand.nextDouble() - 0.5) * 16.0, posY + (rand.nextInt(16) - 8),
                posZ + (rand.nextDouble() - 0.5) * 16.0, "enchantmenttable");
    }

    protected boolean teleportToEntity(Entity e) {
        return AngryTeleport.teleportToEntity(this, e, "enchantmenttable");
    }

    @Override
    protected void dropFewItems(boolean hitByPlayer, int looting) {
        drop(Blocks.OBSIDIAN, 16);
        // the 1.5 original also dropped a nether portal block, which has no item any more
        drop(AngryItems.obsidianShard, 3);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (source.getTrueSource() instanceof EntityPlayer
                && ((EntityPlayer) source.getTrueSource()).getHeldItemMainhand().getItem() instanceof ItemPickaxe) {
            amount = (int) (amount * 2.1);
        }
        return super.attackEntityFrom(source, amount);
    }

    @Override
    public boolean getCanSpawnHere() {
        int y = MathHelper.floor(getEntityBoundingBox().minY);
        if (y >= 63) return false;
        int light = world.getLightFromNeighbors(getPosition());
        int max = 4;
        Calendar c = world.getCurrentDate();
        if ((c.get(Calendar.MONTH) + 1 != 10 || c.get(Calendar.DAY_OF_MONTH) < 20) && (c.get(Calendar.MONTH) + 1 != 11 || c.get(Calendar.DAY_OF_MONTH) > 3)) {
            if (rand.nextBoolean()) return false;
        } else {
            max = 7;
        }
        return light <= rand.nextInt(max) && super.getCanSpawnHere();
    }

    @Override
    protected void onHit(EntityLivingBase target, boolean first) {
        if (!first) target.setFire(7);
    }
}
