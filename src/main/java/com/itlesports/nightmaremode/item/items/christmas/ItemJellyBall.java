package com.itlesports.nightmaremode.item.items.christmas;

import com.itlesports.nightmaremode.entity.EntityJellyBall;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.*;

import java.util.List;

public class ItemJellyBall extends Item {
    public static final int COLOR_RED = 0;
    public static final int COLOR_GREEN = 1;
    public static final int COLOR_BLUE = 2;
    public static final int COLOR_YELLOW = 3;
    public static final int COLOR_PURPLE = 4;
    public static final int COLOR_ORANGE = 5;
    public static final int COLOR_BLACK = 6;
    public static final int COLOR_WHITE = 7;
    public static final int COLOR_FIRE = 8;
    public static final int COLOR_GROWTH = 9;
    public static final int COLOR_EXPLOSIVE = 10;
    public static final int COLOR_SHUFFLE = 11;
    public static final int COLOR_SLIME = 12;
    // single-stack rare source balls use EntityJellyBall color IDs 13 (water) and 14 (lava)
    public static final int COLOR_WATER = 13;
    public static final int COLOR_LAVA = 14;

    public static final String[] COLOR_NAMES = new String[]{
            "red", "green", "blue", "yellow", "purple", "orange", "black", "white",
            "fire", "growth", "explosive", "shuffle", "slime"
    };

    @Environment(EnvType.CLIENT)
    private Icon[] icons;

    public ItemJellyBall(int itemId) {
        super(itemId);
        this.setHasSubtypes(true);
        this.setMaxDamage(0);
        this.maxStackSize = 16;
        this.setCreativeTab(CreativeTabs.tabCombat);
        this.setUnlocalizedName("nmJellyBall");
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        int meta = MathHelper.clamp_int(stack.getItemDamage(), 0, COLOR_NAMES.length - 1);
        return super.getUnlocalizedName() + "." + COLOR_NAMES[meta];
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void registerIcons(IconRegister register) {
        this.icons = new Icon[COLOR_NAMES.length];
        for (int i = 0; i < COLOR_NAMES.length; i++) {
            this.icons[i] = register.registerIcon("nightmare:nmJellyBall_" + COLOR_NAMES[i]);
        }
    }

    @Override
    @Environment(EnvType.CLIENT)
    public Icon getIconFromDamage(int meta) {
        int idx = MathHelper.clamp_int(meta, 0, COLOR_NAMES.length - 1);
        return this.icons != null ? this.icons[idx] : super.getIconFromDamage(meta);
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void getSubItems(int itemId, CreativeTabs tab, List list) {
        for (int i = 0; i < COLOR_NAMES.length; i++) {
            list.add(new ItemStack(itemId, 1, i));
        }
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        int color = MathHelper.clamp_int(stack.getItemDamage(), 0, COLOR_NAMES.length - 1);
        if (!player.capabilities.isCreativeMode) {
            --stack.stackSize;
        }
        world.playSoundAtEntity(player, "random.bow", 0.5F, 0.4F / (itemRand.nextFloat() * 0.4F + 0.8F));
        if (!world.isRemote) {
            world.spawnEntityInWorld(new EntityJellyBall(world, player, color));
        }
        return stack;
    }
}
