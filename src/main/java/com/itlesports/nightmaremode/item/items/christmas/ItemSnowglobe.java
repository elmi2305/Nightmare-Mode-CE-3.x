package com.itlesports.nightmaremode.item.items.christmas;

import com.itlesports.nightmaremode.entity.EntitySnowglobe;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.*;

import java.util.List;

public class ItemSnowglobe extends Item {
    public static final String[] VARIANTS = new String[]{
            "saturation", "regeneration", "speed", "strength", "resistance",
            "jump", "poison", "wither", "slowness", "weakness"
    };

    public static final int[] POTION_IDS = new int[]{
            Potion.field_76443_y.id,
            Potion.regeneration.id,
            Potion.moveSpeed.id,
            Potion.damageBoost.id,
            Potion.resistance.id,
            Potion.jump.id,
            Potion.poison.id,
            Potion.wither.id,
            Potion.moveSlowdown.id,
            Potion.weakness.id
    };

    public static final boolean[] IS_NEGATIVE = new boolean[]{
            false, false, false, false, false,
            false, true, true, true, true
    };

    public static final int[] COLORS = new int[]{
            0xE3CFA3, // beige (saturation)
            0xF573B4, // pink (regeneration)
            0x4CD9F5, // cyan (speed)
            0xE83535, // red (strength)
            0x4A7EC7, // blue (resistance)
            0x52E05E, // lime (jump)
            0x2C9E38, // green (poison)
            0x4D1E6E, // dark purple (wither)
            0x7FA8C9, // icy gray-blue (slowness)
            0x55555F  // dark gray (weakness)
    };

    @Environment(EnvType.CLIENT)
    private Icon[] icons;

    public ItemSnowglobe(int itemId) {
        super(itemId);
        this.setHasSubtypes(true);
        this.setMaxDamage(0);
        this.maxStackSize = 16;
        this.setCreativeTab(CreativeTabs.tabMisc);
        this.setUnlocalizedName("nmSnowglobe");
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        int meta = MathHelper.clamp_int(stack.getItemDamage(), 0, VARIANTS.length - 1);
        return super.getUnlocalizedName() + "." + VARIANTS[meta];
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void registerIcons(IconRegister register) {
        this.icons = new Icon[VARIANTS.length];
        for (int i = 0; i < VARIANTS.length; i++) {
            this.icons[i] = register.registerIcon("nightmare:nmSnowglobe_" + VARIANTS[i]);
        }
    }

    @Override
    @Environment(EnvType.CLIENT)
    public Icon getIconFromDamage(int meta) {
        int idx = MathHelper.clamp_int(meta, 0, VARIANTS.length - 1);
        return this.icons != null ? this.icons[idx] : super.getIconFromDamage(meta);
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void getSubItems(int itemId, CreativeTabs tab, List list) {
        for (int i = 0; i < VARIANTS.length; i++) {
            list.add(new ItemStack(itemId, 1, i));
        }
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        int variant = MathHelper.clamp_int(stack.getItemDamage(), 0, VARIANTS.length - 1);
        if (!player.capabilities.isCreativeMode) {
            --stack.stackSize;
        }
        world.playSoundAtEntity(player, "random.bow", 0.5F, 0.4F / (itemRand.nextFloat() * 0.4F + 0.8F));
        if (!world.isRemote) {
            world.spawnEntityInWorld(new EntitySnowglobe(world, player, variant));
        }
        return stack;
    }
}
