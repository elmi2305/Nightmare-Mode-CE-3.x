package com.itlesports.nightmaremode.item.items.christmas;

import com.itlesports.nightmaremode.entity.EntityFallingPresent;
import com.itlesports.nightmaremode.util.ChristmasPresentRarity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.*;

import java.util.List;

public class ItemStarTopper extends Item {
    public static final String[] TIER_NAMES = new String[]{
            "common", "uncommon", "rare", "epic", "legendary", "mythical"
    };

    @Environment(EnvType.CLIENT)
    private Icon[] icons;

    public ItemStarTopper(int itemId) {
        super(itemId);
        this.setHasSubtypes(true);
        this.setMaxDamage(0);
        this.maxStackSize = 16;
        this.setCreativeTab(CreativeTabs.tabMisc);
        this.setUnlocalizedName("nmStarTopper");
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        int meta = MathHelper.clamp_int(stack.getItemDamage(), 0, TIER_NAMES.length - 1);
        return super.getUnlocalizedName() + "." + TIER_NAMES[meta];
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void registerIcons(IconRegister register) {
        this.icons = new Icon[TIER_NAMES.length];
        for (int i = 0; i < TIER_NAMES.length; i++) {
            this.icons[i] = register.registerIcon("nightmare:nmStarTopper_" + TIER_NAMES[i]);
        }
    }

    @Override
    @Environment(EnvType.CLIENT)
    public Icon getIconFromDamage(int meta) {
        int idx = MathHelper.clamp_int(meta, 0, TIER_NAMES.length - 1);
        return this.icons != null ? this.icons[idx] : super.getIconFromDamage(meta);
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void getSubItems(int itemId, CreativeTabs tab, List list) {
        for (int i = 0; i < TIER_NAMES.length; i++) {
            list.add(new ItemStack(itemId, 1, i));
        }
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        ChristmasPresentRarity rarity = ChristmasPresentRarity.fromId(stack.getItemDamage());
        if (!player.capabilities.isCreativeMode) {
            --stack.stackSize;
        }
        world.playSoundAtEntity(player, "random.orb", 0.9F, 1.35F);
        if (!world.isRemote) {
            double spawnY = Math.min(250.0D, player.posY + 12.0D);
            EntityFallingPresent present = new EntityFallingPresent(world, MathHelper.floor_double(player.posX) + 0.5D, spawnY, MathHelper.floor_double(player.posZ) + 0.5D, rarity);
            world.spawnEntityInWorld(present);
        }
        return stack;
    }
}
