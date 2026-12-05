package com.electrifiedded.angrycreatures_mod.item;

import com.electrifiedded.angrycreatures_mod.Reference;
import com.electrifiedded.angrycreatures_mod.entity.EntityLeafGuardian;
import com.electrifiedded.angrycreatures_mod.entity.EntitySnailShell;
import com.electrifiedded.angrycreatures_mod.entity.EntitySpike;
import com.electrifiedded.archaiclib.legacy.registry.LegacyRecipes;
import com.electrifiedded.archaiclib.legacy.sound.LegacySounds;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import com.google.common.collect.Multimap;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

/** Blocks, items and recipes of Angry Creatures 1.6.0 (1.5.2). */
@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
public final class AngryItems {
    private AngryItems() {}

    static final List<Item> ITEMS = new ArrayList<>();
    static final List<Block> BLOCKS = new ArrayList<>();

    public static Block blueGlowstone, blackGlowstone, redGlowstone, greenGlowstone, brownGlowstone, purpleGlowstone;
    public static Item spike, arrowWithAShard, magicBall, snailShell, obsidianShard, snailShellShard, fireStaff, obsidianBlade,
            painJellyBall, magicalStick, weatherStick, creatureStick, lightningStaff;

    static {
        blueGlowstone = glow("blue_glowstone", "BlueGlowStoneBlock");
        blackGlowstone = glow("black_glowstone", "BlakcGlowStoneBlock");
        redGlowstone = glow("red_glowstone", "RedGlowStoneBlock");
        greenGlowstone = glow("green_glowstone", "GreenGlowStoneBlock");
        brownGlowstone = glow("brown_glowstone", "BrownGlowStoneBlock");
        purpleGlowstone = glow("purple_glowstone", "PurpleGlowStoneBlock");

        spike = item(new Thrower(32, EntitySpike::new), "spike", "Spike", CreativeTabs.MATERIALS);
        arrowWithAShard = item(new Item(), "arrow_with_a_shard", "ArrowWithAShard", CreativeTabs.COMBAT);
        magicBall = item(new Item(), "magic_ball", "MagicBall", null);
        snailShell = item(new Thrower(64, EntitySnailShell::new), "snail_shell", "SnailShell", CreativeTabs.MATERIALS);
        obsidianShard = item(new Item(), "obsidian_shard", "ObsidianShard", CreativeTabs.MISC);
        snailShellShard = item(new Item(), "snail_shell_shard", "SnailShellsShard", CreativeTabs.MISC);
        // 1.5 weapon damage = 4 + material damage (FireStick 1, ObsidianbladeMat 7); durability 32 / 256
        fireStaff = item(new Blade(32, 5, 12), "fire_staff", "FireStaff", CreativeTabs.COMBAT);
        obsidianBlade = item(new Blade(256, 11, 5), "obsidian_blade", "ObsidianBlade", CreativeTabs.COMBAT);
        painJellyBall = item(new PainJelly(), "pain_jelly_ball", "PainJellyBall", CreativeTabs.MATERIALS);
        magicalStick = item(new Shiny(64), "magical_stick", "MagicalStick", CreativeTabs.MATERIALS);
        weatherStick = item(new WeatherStick(), "weather_stick", "WeatherStick", CreativeTabs.TOOLS);
        creatureStick = item(new CreatureStick(), "creature_stick", "CreatureStick", CreativeTabs.TOOLS);
        lightningStaff = item(new LightningStaff(), "lightning_staff", "LightningStaff", CreativeTabs.TOOLS);
    }

    private static Block glow(String id, String key) {
        // 1.5: Material.glass, hardness 0.4, resistance 0.1 (x3 in 1.5 = 0.3 blast), light 1.0
        Block b = new Block(Material.GLASS) {{ setSoundType(SoundType.STONE); }};
        b.setHardness(0.4F).setResistance(0.1F).setLightLevel(1.0F);
        b.setRegistryName(Reference.MOD_ID, id).setTranslationKey(Reference.MOD_ID + "." + key).setCreativeTab(CreativeTabs.BUILDING_BLOCKS);
        BLOCKS.add(b);
        ITEMS.add(new ItemBlock(b).setRegistryName(b.getRegistryName()));
        return b;
    }

    private static Item item(Item i, String id, String key, CreativeTabs tab) {
        i.setRegistryName(Reference.MOD_ID, id).setTranslationKey(Reference.MOD_ID + "." + key);
        if (tab != null) i.setCreativeTab(tab);
        ITEMS.add(i);
        return i;
    }

    public static void recipes() {
        int[] dyes = {4, 0, 1, 2, 3, 5};
        Block[] glows = {blueGlowstone, blackGlowstone, redGlowstone, greenGlowstone, brownGlowstone, purpleGlowstone};
        for (int i = 0; i < glows.length; i++)
            LegacyRecipes.addShapelessRecipe(new ItemStack(glows[i]), Blocks.GLOWSTONE, new ItemStack(Items.DYE, 1, dyes[i]));
        LegacyRecipes.addShapelessRecipe(new ItemStack(spike, 5), Blocks.CACTUS);
        LegacyRecipes.addShapelessRecipe(new ItemStack(snailShellShard, 4), snailShell);
        LegacyRecipes.addShapelessRecipe(new ItemStack(snailShell), snailShellShard, snailShellShard, snailShellShard, snailShellShard);
        LegacyRecipes.addShapelessRecipe(new ItemStack(Blocks.GLOWSTONE, 2), snailShell, snailShell, snailShell, snailShell);
        LegacyRecipes.addRecipe(new ItemStack(fireStaff), "X", "A", "A", 'X', snailShellShard, 'A', Items.STICK);
        LegacyRecipes.addRecipe(new ItemStack(obsidianBlade), "Z", "Z", "K", 'Z', obsidianShard, 'K', Items.BLAZE_ROD);
        LegacyRecipes.addRecipe(new ItemStack(weatherStick), "X", "A", "A", 'X', new ItemStack(Items.DYE, 1, 4), 'A', magicalStick);
        LegacyRecipes.addRecipe(new ItemStack(creatureStick), " X ", "XAX", " A ", 'X', new ItemStack(Items.DYE, 1, 4), 'A', magicalStick);
        LegacyRecipes.addRecipe(new ItemStack(lightningStaff), "X", "A", "A", 'X', Blocks.GOLD_BLOCK, 'A', magicalStick);
    }

    /** spike / snail shell: thrown on right click, bow sound */
    static class Thrower extends Item {
        private final BiFunction<World, EntityLivingBase, EntityThrowable> factory;

        Thrower(int stack, BiFunction<World, EntityLivingBase, EntityThrowable> factory) {
            this.factory = factory;
            setMaxStackSize(stack);
        }

        @Override
        public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
            ItemStack stack = player.getHeldItem(hand);
            if (!player.capabilities.isCreativeMode) stack.shrink(1);
            LegacySounds.playSoundAtEntity(world, player, "random.bow", 0.5F, 0.4F / (itemRand.nextFloat() * 0.4F + 0.8F));
            if (!world.isRemote) world.spawnEntity(factory.apply(world, player));
            return new ActionResult<>(EnumActionResult.SUCCESS, stack);
        }
    }

    /** fire staff / obsidian blade: sword-like weapon that sets the target on fire */
    static class Blade extends Item {
        private final float damage;
        private final int fire;

        Blade(int uses, float damage, int fire) {
            this.damage = damage;
            this.fire = fire;
            setMaxStackSize(1);
            setMaxDamage(uses);
            setFull3D();
        }

        @Override
        public float getDestroySpeed(ItemStack stack, net.minecraft.block.state.IBlockState state) {
            if (state.getBlock() == Blocks.WEB) return 15.0F;
            Material m = state.getMaterial();
            return m == Material.PLANTS || m == Material.VINE || m == Material.CORAL || m == Material.LEAVES || m == Material.GOURD ? 1.5F : 1.0F;
        }

        @Override
        public boolean canHarvestBlock(net.minecraft.block.state.IBlockState state) {
            return state.getBlock() == Blocks.WEB;
        }

        @Override
        public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
            target.setFire(fire);
            stack.damageItem(1, attacker);
            return true;
        }

        @Override
        public boolean onBlockDestroyed(ItemStack stack, World world, net.minecraft.block.state.IBlockState state, net.minecraft.util.math.BlockPos pos, EntityLivingBase living) {
            if (state.getBlockHardness(world, pos) != 0.0F) stack.damageItem(2, living);
            return true;
        }

        @Override
        public int getItemEnchantability() {
            return 15;
        }

        @Override
        public Multimap<String, AttributeModifier> getItemAttributeModifiers(EntityEquipmentSlot slot) {
            Multimap<String, AttributeModifier> map = super.getItemAttributeModifiers(slot);
            if (slot == EntityEquipmentSlot.MAINHAND) {
                map.put(SharedMonsterAttributes.ATTACK_DAMAGE.getName(), new AttributeModifier(ATTACK_DAMAGE_MODIFIER, "Weapon modifier", damage - 1.0F, 0));
                map.put(SharedMonsterAttributes.ATTACK_SPEED.getName(), new AttributeModifier(ATTACK_SPEED_MODIFIER, "Weapon modifier", -2.4F, 0));
            }
            return map;
        }
    }

    static class Shiny extends Item {
        Shiny(int stack) { setMaxStackSize(stack); }

        @Override
        @SideOnly(Side.CLIENT)
        public boolean hasEffect(ItemStack stack) { return true; }
    }

    /** eaten on right click: water breathing for 2 minutes */
    static class PainJelly extends Item {
        PainJelly() { setMaxStackSize(32); }

        @Override
        public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
            ItemStack stack = player.getHeldItem(hand);
            if (!player.capabilities.isCreativeMode) stack.shrink(1);
            LegacySounds.playSoundAtEntity(world, player, "random.bow", 0.5F, 0.4F / (itemRand.nextFloat() * 0.4F + 0.8F));
            if (!world.isRemote) player.addPotionEffect(new PotionEffect(MobEffects.WATER_BREATHING, 2400, 120));
            return new ActionResult<>(EnumActionResult.SUCCESS, stack);
        }
    }

    static class WeatherStick extends Shiny {
        WeatherStick() { super(1); }

        @Override
        public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
            if (!world.isRemote) world.getWorldInfo().setRainTime(1); // 1.5 World.toggleRain()
            return new ActionResult<>(EnumActionResult.SUCCESS, player.getHeldItem(hand));
        }
    }

    /**
     * Summons four leaf guardians. The original kept the use counter in a field of the item class (shared by every
     * stick in the game) and destroyed the stick from the second use on; the counter is kept per stack here.
     */
    static class CreatureStick extends Shiny {
        CreatureStick() { super(1); }

        @Override
        public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
            ItemStack stack = player.getHeldItem(hand);
            if (!world.isRemote) {
                for (int k = 0; k < 4; k++) {
                    EntityLeafGuardian g = new EntityLeafGuardian(world);
                    g.setLocationAndAngles(player.posX, player.posY + 0.5, player.posZ, itemRand.nextFloat() * 360.0F, 0.0F);
                    world.spawnEntity(g);
                }
                net.minecraft.nbt.NBTTagCompound tag = stack.getTagCompound();
                if (tag == null) stack.setTagCompound(tag = new net.minecraft.nbt.NBTTagCompound());
                int uses = tag.getInteger("Uses");
                tag.setInteger("Uses", uses + 1);
                if (uses >= 1) stack.shrink(1);
            }
            return new ActionResult<>(EnumActionResult.SUCCESS, stack);
        }
    }

    /** eight lightning bolts in a ring of radius 4 around the player */
    static class LightningStaff extends Shiny {
        LightningStaff() { super(1); }

        @Override
        public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
            if (!world.isRemote) {
                int[][] off = {{-4, 0}, {4, 0}, {0, -4}, {0, 4}, {-4, 4}, {-4, -4}, {4, -4}, {4, 4}};
                for (int[] o : off) world.addWeatherEffect(new EntityLightningBolt(world, player.posX + o[0], player.posY, player.posZ + o[1], false));
            }
            return new ActionResult<>(EnumActionResult.SUCCESS, player.getHeldItem(hand));
        }
    }

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> e) {
        for (Block b : BLOCKS) e.getRegistry().register(b);
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> e) {
        for (Item i : ITEMS) e.getRegistry().register(i);
    }

    @SubscribeEvent
    @SideOnly(Side.CLIENT)
    public static void registerModels(ModelRegistryEvent e) {
        for (Item i : ITEMS) ModelLoader.setCustomModelResourceLocation(i, 0, new ModelResourceLocation(i.getRegistryName(), "inventory"));
    }
}
