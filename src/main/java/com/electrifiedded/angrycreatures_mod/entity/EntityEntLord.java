package com.electrifiedded.angrycreatures_mod.entity;

import com.electrifiedded.angrycreatures_mod.item.AngryItems;
import com.electrifiedded.archaiclib.legacy.sound.LegacySounds;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemAxe;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

/**
 * Ent Lord (registered as "WIP_MOB"): a 250 HP forest boss that shoots shard arrows, calls rain and lightning
 * on its target, and at 200/150/100/50 HP explodes and spawns two ent minions each time.
 */
public class EntityEntLord extends AngryMob implements IRangedAttackMob {
    private int strength = 4;
    private int magicDelay = 350;
    private int ragedDelay = 550;
    private int stage = 0;

    public EntityEntLord(World world) {
        super(world);
        stepHeight = 3.0F;
        setSize(0.72F, 2.34F);
        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(4, new EntityAIAttackRanged(this, 1.0, 20, 60, 15.0F));
        tasks.addTask(5, new EntityAIWander(this, 0.5));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(6, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget<>(this, EntityPlayer.class, true));
        experienceValue = 500;
    }

    @Override protected double legacyHealth() { return 250; }
    @Override protected double legacyDamage() { return 4; }
    @Override protected double legacySpeed() { return 0.25; }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(net.minecraft.entity.SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(16.0);
    }

    @Override
    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.UNDEAD;
    }

    @Override
    public void onLivingUpdate() {
        if (!world.isRemote) {
            float hp = getHealth();
            if (hp <= 200 && stage == 0) spawnExplosionAndCreature();
            if (hp <= 150 && stage == 1) spawnExplosionAndCreature();
            if (hp <= 100 && stage == 2) spawnExplosionAndCreature();
            if (hp <= 50 && stage == 3) {
                spawnExplosionAndCreature();
                strength = 8;
                getEntityAttribute(net.minecraft.entity.SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(8);
                isImmuneToFire = true;
            }
            EntityLivingBase target = getAttackTarget();
            if (target != null && magicDelay <= 0) {
                useMagic(target, false);
                magicDelay = 350;
            }
            if (magicDelay >= 1) magicDelay--;
            if (target == null && world.isRaining()) world.getWorldInfo().setRainTime(1);
            if (target != null && ragedDelay <= 0) {
                useMagic(target, true);
                ragedDelay = 550;
            }
            if (ragedDelay >= 1) ragedDelay--;
        }
        super.onLivingUpdate();
    }

    private void useMagic(EntityLivingBase target, boolean raged) {
        particle("hugeexplosion", posX, posY, posZ, 0, 0, 0);
        if (!world.isRaining()) {
            world.getWorldInfo().setRainTime(1);
            LegacySounds.playSoundAtEntity(world, this, "mob.zombiepig.zpig", 2.0F, 8.0F);
            if (getDeathSound() != null) playSound(getDeathSound(), 50.15F, 50.0F);
        }
        if (!world.isRaining()) return;
        if (!raged) {
            world.addWeatherEffect(new EntityLightningBolt(world, target.posX, target.posY, target.posZ, false));
        } else if (target.getDistanceSq(this) > 8.0) {
            world.addWeatherEffect(new EntityLightningBolt(world, target.posX, target.posY, target.posZ, false));
            LegacySounds.playSoundAtEntity(world, this, "mob.zombiepig.zpig", 10.0F, 50.0F);
            world.createExplosion(this, target.posX, target.posY, target.posZ, 1.0F, net.minecraftforge.event.ForgeEventFactory.getMobGriefingEvent(world, this));
            world.addWeatherEffect(new EntityLightningBolt(world, target.posX + 4.0, target.posY, target.posZ, false));
            world.addWeatherEffect(new EntityLightningBolt(world, target.posX - 4.0, target.posY, target.posZ, false));
            world.addWeatherEffect(new EntityLightningBolt(world, target.posX, target.posY, target.posZ + 4.0, false));
            world.addWeatherEffect(new EntityLightningBolt(world, target.posX, target.posY, target.posZ - 4.0, false));
        }
    }

    private void spawnExplosionAndCreature() {
        world.createExplosion(this, posX, posY, posZ, 3, net.minecraftforge.event.ForgeEventFactory.getMobGriefingEvent(world, this));
        for (int k = 0; k < 2; k++) {
            EntityEntMinion m = new EntityEntMinion(world);
            m.setLocationAndAngles(posX, posY + 0.5, posZ, rand.nextFloat() * 360.0F, 0.0F);
            world.spawnEntity(m);
        }
        stage++;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (source.getTrueSource() instanceof EntityPlayer
                && ((EntityPlayer) source.getTrueSource()).getHeldItemMainhand().getItem() instanceof ItemAxe) {
            amount = (int) (amount * 1.7);
        }
        return super.attackEntityFrom(source, amount);
    }

    @Override
    protected void dropFewItems(boolean hitByPlayer, int looting) {
        drop(Blocks.LOG, 15);
        drop(Blocks.LEAVES, 4);
        drop(Items.APPLE, 3);
        drop(AngryItems.magicalStick, 2);
        if (hitByPlayer && rand.nextInt(Math.max(1, 40 - looting * 2)) == 0) drop(Items.GOLDEN_APPLE, 1); // 1.5 rare drop chance
    }

    /** 1.5 onDeathUpdate: smoke/splash column, removed at once (no fall-over animation) */
    @Override
    protected void onDeathUpdate() {
        for (int i = 0; i < 8; i++) {
            for (int s = 0; s <= 8; s++) particle("smoke", posX, posY + s * 0.2, posZ, 0, 0, 0);
            for (int s = 0; s <= 8; s++) particle("splash", posX, posY + s * 0.2, posZ, 0, 0, 0);
            particle("smoke", posX + 0.2, posY + 1.8, posZ, 0, 0, 0);
            particle("smoke", posX - 0.2, posY + 1.8, posZ, 0, 0, 0);
            for (double y : new double[]{1.8, 1.0, 0.8, 0.6}) {
                particle("smoke", posX + 0.4, posY + y, posZ, 0, 0, 0);
                particle("smoke", posX - 0.4, posY + y, posZ, 0, 0, 0);
            }
        }
        setDead();
    }

    @Override
    protected void onHit(EntityLivingBase target, boolean first) {
        if (first) target.addPotionEffect(effect(MobEffects.SLOWNESS, 1400, 2));
    }

    @Override
    public void attackEntityWithRangedAttack(EntityLivingBase target, float distanceFactor) {
        shootShard(this, target, distanceFactor, 1.11F);
    }

    /** shared ranged attack of the ent lord, dark lord and leaf guardian (1.5 skeleton formula, power/punch/flame) */
    static void shootShard(EntityLivingBase self, EntityLivingBase target, float f, float diffFactor) {
        int diff = self.world.getDifficulty().getId();
        EntityShardArrow a = EntityShardArrow.aimed(self, target, 1.6F, 14 - diff * 4);
        int power = EnchantmentHelper.getMaxEnchantmentLevel(Enchantments.POWER, self);
        int punch = EnchantmentHelper.getMaxEnchantmentLevel(Enchantments.PUNCH, self);
        a.setDamage(f * 2.0F + self.getRNG().nextGaussian() * 0.25 + diff * diffFactor);
        if (power > 0) a.setDamage(a.getDamage() + power * 0.5 + 0.5);
        if (punch > 0) a.setKnockbackStrength(punch);
        if (EnchantmentHelper.getMaxEnchantmentLevel(Enchantments.FLAME, self) > 0) a.setFire(100);
        LegacySounds.playSoundAtEntity(self.world, self, "random.bow", 1.0F, 1.0F / (self.getRNG().nextFloat() * 0.4F + 0.8F));
        self.world.spawnEntity(a);
    }

    @Override
    public void setSwingingArms(boolean swinging) {}

    @Override
    public boolean attackEntityAsMob(Entity target) {
        return super.attackEntityAsMob(target);
    }
}
