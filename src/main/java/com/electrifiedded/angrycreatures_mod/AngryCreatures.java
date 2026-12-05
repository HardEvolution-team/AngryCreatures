package com.electrifiedded.angrycreatures_mod;

import com.electrifiedded.angrycreatures_mod.entity.*;
import com.electrifiedded.angrycreatures_mod.item.AngryItems;
import com.electrifiedded.archaiclib.legacy.registry.LegacyGameRegistry;
import com.electrifiedded.archaiclib.legacy.world.LegacySpawns;
import com.electrifiedded.archaiclib.original.OriginalModAssets;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Biomes;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

/**
 * Angry Creatures (1.5.2, mod id AngryCreatures_Mod) for 1.12.2. Behaviour re-implemented from the original;
 * textures come from the player's own copy of the original zip in archaic_originals/ (pre-1.6 layout, no assets/).
 */
@Mod(modid = Reference.MOD_ID, name = Reference.MOD_NAME, version = Reference.VERSION, dependencies = "required-after:archaiclib@[1.48.0,)")
public class AngryCreatures {
    public static final String ORIGINAL_NAME = "AngryCreatures1.6.0V.zip (Angry Creatures 1.6.0 for 1.5.2)";
    public static final String ORIGINAL_URL = "https://www.curseforge.com/minecraft/mc-mods/angry-creatures";
    /** folder of the textures inside the original zip */
    public static final String ORIGINAL_ROOT = "mods/AdvancedGlowStone Mod/";

    @Mod.Instance(Reference.MOD_ID)
    public static AngryCreatures instance;

    @SidedProxy(clientSide = "com.electrifiedded.angrycreatures_mod.client.ClientProxy", serverSide = "com.electrifiedded.angrycreatures_mod.CommonProxy")
    public static CommonProxy proxy;

    public AngryCreatures() {
        OriginalModAssets.legacyRoot(Reference.MOD_ID, ORIGINAL_ROOT);
        String[][] al = {
                // blocks
                {"textures/blocks/blue_glowstone.png", "textures/blocks/BlueGlowStoneBlock.png"},
                {"textures/blocks/black_glowstone.png", "textures/blocks/BlakcGlowStoneBlock.png"},
                {"textures/blocks/red_glowstone.png", "textures/blocks/RedGlowStoneBlock.png"},
                {"textures/blocks/green_glowstone.png", "textures/blocks/GreenGlowStoneBlock.png"},
                {"textures/blocks/brown_glowstone.png", "textures/blocks/BrownGlowStoneBlock.png"},
                {"textures/blocks/purple_glowstone.png", "textures/blocks/PurpleGlowStoneBlock.png"},
                // items
                {"textures/items/spike.png", "textures/items/item.Spike.png"},
                {"textures/items/snail_shell.png", "textures/items/item.Snail Shell.png"},
                {"textures/items/snail_shell_shard.png", "textures/items/item.Snail Shells shard.png"},
                {"textures/items/obsidian_shard.png", "textures/items/item.Obsidian Shard.png"},
                {"textures/items/obsidian_blade.png", "textures/items/item.Obsidian blade.png"},
                {"textures/items/fire_staff.png", "textures/items/item.Fire staff.png"},
                {"textures/items/pain_jelly_ball.png", "textures/items/item.Pain Jelly Ball.png"},
                {"textures/items/magical_stick.png", "textures/items/item.Magical Stick.png"},
                {"textures/items/weather_stick.png", "textures/items/item.Weather stick.png"},
                {"textures/items/creature_stick.png", "textures/items/item.Creature Stick.png"},
                {"textures/items/lightning_staff.png", "textures/items/item.Lightning Staff.png"},
                {"textures/items/magic_ball.png", "textures/items/item.Magic Ball.png"},
                // mobs and projectiles (the original kept them all in textures/blocks)
                {"textures/entity/glowstone_mob.png", "textures/blocks/CustomGlowstoneMob.png"},
                {"textures/entity/cactus.png", "textures/blocks/TheNewForMutatingThePNGNOOOONMutant.png"},
                {"textures/entity/cactus_mutated.png", "textures/blocks/TheNewForMutatingThePNGMutant.png"},
                {"textures/entity/obsidian_lizard.png", "textures/blocks/LizardObsidian.png"},
                {"textures/entity/jungle_lizard.png", "textures/blocks/JungleLizard.png"},
                {"textures/entity/soul_sand_snail.png", "textures/blocks/SouldSandSnail.png"},
                {"textures/entity/ent_lord.png", "textures/blocks/EntLordTexture.png"},
                {"textures/entity/ent_minion.png", "textures/blocks/WoodMonsterMinion.png"},
                {"textures/entity/leaf_guardian.png", "textures/blocks/LeafManTexture.png"},
                {"textures/entity/golden_fish.png", "textures/blocks/Gold Fish.png"},
                {"textures/entity/hell_fish.png", "textures/blocks/Hell Fish.png"},
                {"textures/entity/sponge_fish.png", "textures/blocks/Sponge Fish.png"},
                {"textures/entity/bubble_pain.png", "textures/blocks/BubblePain.png"},
                {"textures/entity/shark.png", "textures/blocks/Shark.png"},
                {"textures/entity/spike.png", "textures/blocks/Spike.png"},
                {"textures/entity/snail_shell.png", "textures/blocks/GlowStoneShellThrown.png"},
                {"textures/entity/shard_arrow.png", "textures/blocks/GlowStoneArrowB1tch.png"},
        };
        for (String[] a : al) OriginalModAssets.alias(Reference.MOD_ID, a[0], a[1]);
        OriginalModAssets.hide(Reference.MOD_ID, "lang/en_us.lang");
    }

    private void entity(Class<? extends Entity> cls, String name, int id, int range, int freq, int egg1, int egg2) {
        if (egg1 < 0) LegacyGameRegistry.registerModEntity(cls, name, id, this, range, freq, true);
        else LegacyGameRegistry.registerModEntity(cls, name, id, this, range, freq, true, egg1, egg2);
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        OriginalModAssets.require(Reference.MOD_ID, Reference.MOD_ID, ORIGINAL_NAME, ORIGINAL_URL, Reference.MOD_ID);

        // names and ids as in the original (lower-cased); eggs only for the mobs that had one
        entity(EntityCactusMob.class, "cactus_mob", 1, 80, 3, 6476116, 0);
        entity(EntityGlowstoneMob.class, "glowstone_mob", 2, 80, 3, 16118358, 15921901);
        entity(EntityObsidianLizard.class, "lizard_mob", 3, 80, 3, 0, 3606346);
        entity(EntityJungleLizard.class, "junglelizard_mob", 4, 80, 3, 6533938, 3762459);
        entity(EntitySoulSandSnail.class, "soulsandsnail_mob", 5, 80, 3, 3877406, 14269273);
        entity(EntityEntLord.class, "wip_mob", 7, 80, 3, 4533770, 2978582);
        entity(EntityEntMinion.class, "wip_mob_minion", 8, 80, 3, -1, 0);
        entity(EntityLeafGuardian.class, "guardian", 9, 80, 3, -1, 0);
        entity(EntityBubblePain.class, "bubblepain", 23, 80, 3, 7977704, 10932461);
        entity(EntityGoldenFish.class, "goldenfish", 24, 80, 3, 15262073, 13616723);
        entity(EntitySpongeFish.class, "spongefish", 25, 80, 3, 16249930, 10262800);
        entity(EntityShark.class, "shark", 26, 80, 3, 6061757, 14406618);
        entity(EntityHellFish.class, "hellfish", 27, 80, 3, 14563127, 7870231);
        entity(EntityDarkLord.class, "darklord", 28, 80, 3, -1, 0);
        entity(EntitySpike.class, "spike", 5001, 64, 10, -1, 0);
        entity(EntitySnailShell.class, "snailshell", 5002, 64, 10, -1, 0);
        entity(EntityShardArrow.class, "arrow_with_a_shard", 5003, 128, 1, -1, 0);

        // spawns 1:1 with the original (weights and group sizes included)
        LegacySpawns.addSpawn(EntityGlowstoneMob.class, 10, 2, 6, EnumCreatureType.MONSTER, Biomes.HELL);
        LegacySpawns.addSpawn(EntityCactusMob.class, 10, 2, 6, EnumCreatureType.MONSTER, Biomes.DESERT, Biomes.DESERT_HILLS);
        LegacySpawns.addSpawn(EntityObsidianLizard.class, 10, 2, 6, EnumCreatureType.MONSTER,
                Biomes.DESERT, Biomes.DESERT_HILLS, Biomes.EXTREME_HILLS, Biomes.FOREST, Biomes.FOREST_HILLS, Biomes.FROZEN_OCEAN,
                Biomes.FROZEN_RIVER, Biomes.OCEAN, Biomes.PLAINS, Biomes.ICE_PLAINS, Biomes.SWAMPLAND, Biomes.TAIGA, Biomes.TAIGA_HILLS);
        LegacySpawns.addSpawn(EntityJungleLizard.class, 100, 20, 50, EnumCreatureType.MONSTER, Biomes.JUNGLE_HILLS, Biomes.JUNGLE);
        LegacySpawns.addSpawn(EntityEntLord.class, 1, 1, 1, EnumCreatureType.MONSTER, Biomes.FOREST, Biomes.FOREST_HILLS, Biomes.SWAMPLAND);
        LegacySpawns.addSpawn(EntityBubblePain.class, 10000, 500, 800, EnumCreatureType.WATER_CREATURE, Biomes.OCEAN);
        LegacySpawns.addSpawn(EntityGoldenFish.class, 10000, 200, 400, EnumCreatureType.WATER_CREATURE, Biomes.OCEAN);
        LegacySpawns.addSpawn(EntitySpongeFish.class, 10000, 200, 400, EnumCreatureType.WATER_CREATURE, Biomes.OCEAN);
        // the original registered the shark twice (the second line was meant for the hell fish, which never spawned)
        LegacySpawns.addSpawn(EntityShark.class, 10000, 20, 40, EnumCreatureType.WATER_CREATURE, Biomes.OCEAN);
        LegacySpawns.addSpawn(EntitySoulSandSnail.class, 100000, 500, 800, EnumCreatureType.MONSTER, Biomes.HELL);

        proxy.preInit();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent e) {
        AngryItems.recipes();
    }
}
