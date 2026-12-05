package com.electrifiedded.angrycreatures_mod.client;

import static com.electrifiedded.archaiclib.legacy.client.LegacyRenderLiving.register;

import com.electrifiedded.angrycreatures_mod.CommonProxy;
import com.electrifiedded.angrycreatures_mod.Reference;
import com.electrifiedded.angrycreatures_mod.entity.*;
import com.electrifiedded.archaiclib.legacy.client.LegacySpriteRenderer;
import com.electrifiedded.archaiclib.legacy.client.LegacyTechneModel;
import net.minecraft.client.renderer.entity.RenderArrow;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.client.registry.RenderingRegistry;

public class ClientProxy extends CommonProxy {
    private static final String T = Reference.MOD_ID + ":textures/entity/";
    private static final float PI = (float) Math.PI;

    @Override
    public void preInit() {
        register(EntityGlowstoneMob.class, () -> AngryModels.glowMob().animate(ClientProxy::glowMobLegs), 0.5F, T + "glowstone_mob.png");
        register(EntityCactusMob.class, AngryModels::notMutated, 0.5F,
                (EntityCactusMob e) -> new ResourceLocation(T + (e.isMutated() ? "cactus_mutated.png" : "cactus.png")));
        register(EntityObsidianLizard.class, () -> AngryModels.lizard().animate(ClientProxy::lizardLegs), 0.5F, T + "obsidian_lizard.png");
        register(EntityJungleLizard.class, () -> AngryModels.jungleLizard().animate(ClientProxy::lizardLegs), 0.5F, T + "jungle_lizard.png");
        register(EntitySoulSandSnail.class, AngryModels::souldSandSnail, 0.5F, T + "soul_sand_snail.png");
        register(EntityEntLord.class, () -> AngryModels.leagMan().animate(ClientProxy::bipedLegs), 0.5F, T + "ent_lord.png");
        // the dark lord had no renderer of its own in the original; it shares the ent lord's looks
        register(EntityDarkLord.class, () -> AngryModels.leagMan().animate(ClientProxy::bipedLegs), 0.5F, T + "ent_lord.png");
        register(EntityEntMinion.class, AngryModels::woodMonsterMinion, 0.5F, T + "ent_minion.png");
        register(EntityLeafGuardian.class, () -> AngryModels.guardian().animate(ClientProxy::bipedLegs), 0.5F, T + "leaf_guardian.png");
        register(EntityBubblePain.class, AngryModels::bubblePain, 0.5F, T + "bubble_pain.png");
        register(EntityGoldenFish.class, AngryModels::goldenFish, 0.5F, T + "golden_fish.png");
        register(EntityHellFish.class, AngryModels::goldenFish, 0.5F, T + "hell_fish.png");
        register(EntitySpongeFish.class, AngryModels::spongeFish, 0.5F, T + "sponge_fish.png");
        register(EntityShark.class, AngryModels::shark, 0.5F, T + "shark.png");

        ResourceLocation spike = new ResourceLocation(T + "spike.png");
        ResourceLocation shell = new ResourceLocation(T + "snail_shell.png");
        ResourceLocation arrow = new ResourceLocation(T + "shard_arrow.png");
        RenderingRegistry.registerEntityRenderingHandler(EntitySpike.class, m -> new LegacySpriteRenderer<>(m, spike, 0.1F));
        RenderingRegistry.registerEntityRenderingHandler(EntitySnailShell.class, m -> new LegacySpriteRenderer<>(m, shell, 0.5F));
        RenderingRegistry.registerEntityRenderingHandler(EntityShardArrow.class, m -> new RenderArrow<EntityShardArrow>(m) {
            @Override
            protected ResourceLocation getEntityTexture(EntityShardArrow e) { return arrow; }
        });
    }

    private static void glowMobLegs(LegacyTechneModel m, float swing, float amount, float age, float yaw, float pitch, float s, net.minecraft.entity.Entity e) {
        m.part("Legt1Bot").rotateAngleX = MathHelper.cos(swing * 0.6662F) * 0.9F * amount;
        m.part("Legt1Top").rotateAngleX = MathHelper.cos(swing * 0.6662F) * 0.7F * amount;
        m.part("Legt2Bot").rotateAngleX = MathHelper.cos(swing * 0.6662F + PI) * 0.9F * amount;
        m.part("Legt2Top").rotateAngleX = MathHelper.cos(swing * 0.6662F + PI) * 0.7F * amount;
    }

    private static void bipedLegs(LegacyTechneModel m, float swing, float amount, float age, float yaw, float pitch, float s, net.minecraft.entity.Entity e) {
        m.part("LeftLeg").rotateAngleX = MathHelper.cos(swing * 0.6662F) * 1.4F * amount;
        m.part("RightLeg").rotateAngleX = MathHelper.cos(swing * 0.6662F + PI) * 1.4F * amount;
    }

    /** spider-style leg swing of both lizard models (legs only rotate around Y/Z) */
    private static void lizardLegs(LegacyTechneModel m, float swing, float amount, float age, float yaw, float pitch, float s, net.minecraft.entity.Entity e) {
        float q = PI / 4;
        float e8 = PI / 8;
        float f13 = Math.abs(MathHelper.sin(swing * 0.6662F) * 0.4F) * amount;
        float f16 = Math.abs(MathHelper.sin(swing * 0.6662F + PI * 3.0F / 2.0F) * 0.4F) * amount;
        m.part("Leg1").rotateAngleZ = -q + f13;
        m.part("Leg4").rotateAngleZ = q - f13;
        m.part("Leg2").rotateAngleZ = q - f16;
        m.part("Leg3").rotateAngleZ = -q + f16;
        m.part("Leg1").rotateAngleY = e8 * 2.0F;
        m.part("Leg4").rotateAngleY = e8 * 2.0F;
        m.part("Leg3").rotateAngleY = -e8 * 2.0F;
        m.part("Leg2").rotateAngleY = -e8 * 2.0F;
    }
}
