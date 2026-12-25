package com.itlesports.nightmaremode.item.items.christmas;

import btw.community.nightmaremode.NightmareMode;
import com.itlesports.nightmaremode.block.blocks.BlockComfyBed;
import com.itlesports.nightmaremode.util.NMChristmasUtils;
import net.minecraft.src.*;

public class ItemRecallPotion extends ItemFood {
    public ItemRecallPotion(int itemId) {
        super(itemId, 0, 0.0F, false);
        this.setAlwaysEdible();
        this.maxStackSize = 4;
        this.setCreativeTab(CreativeTabs.tabBrewing);
        this.setUnlocalizedName("nmRecallPotion");
        this.setTextureName("nightmare:nmRecallPotion");
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.drink;
    }

    @Override
    protected void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
        if (!world.isRemote && player.dimension == 0) {
            double tx;
            double ty;
            double tz;
            int[] bed = player.getData(NightmareMode.COMFY_BED_POS);
            if (BlockComfyBed.isBound(player) && BlockComfyBed.isIntact(world, bed[0], bed[1], bed[2])) {
                tx = bed[0] + 0.5D;
                ty = bed[1] + 0.7D;
                tz = bed[2] + 0.5D;
            } else {
                ChunkCoordinates spawn = player.getBedLocation();
                if (spawn == null || BlockComfyBed.isBound(player)) {
                    spawn = world.getSpawnPoint();
                }
                tx = spawn.posX + 0.5D;
                ty = world.getTopSolidOrLiquidBlock(spawn.posX, spawn.posZ) + 0.5D;
                tz = spawn.posZ + 0.5D;
            }

            if (player.isRiding()) {
                player.mountEntity(null);
            }
            if (player instanceof EntityPlayerMP mp) {
                mp.setPositionAndUpdate(tx, ty, tz);
            } else {
                player.setPositionAndUpdate(tx, ty, tz);
            }
            player.fallDistance = 0.0F;
            world.playSoundEffect(tx, ty, tz, "mob.endermen.portal", 1.0F, 1.15F);
            NMChristmasUtils.spawnPresentFireworkBurst(world, tx, ty, tz, 0x3DF5FF, 0xA55EFF);
        }
        super.onFoodEaten(stack, world, player);
    }
}
