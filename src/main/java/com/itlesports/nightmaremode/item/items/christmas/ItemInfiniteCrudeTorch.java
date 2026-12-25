package com.itlesports.nightmaremode.item.items.christmas;

import btw.block.BTWBlocks;
import net.minecraft.src.*;

public class ItemInfiniteCrudeTorch extends Item {
    private static final long COOLDOWN_TICKS = 200L; // 10 seconds

    public ItemInfiniteCrudeTorch(int itemId) {
        super(itemId);
        this.maxStackSize = 1;
        this.setCreativeTab(CreativeTabs.tabDecorations);
        this.setUnlocalizedName("nmInfiniteCrudeTorch");
        this.setTextureName("nightmare:nmInfiniteCrudeTorch");
    }

    @Override
    public void onUpdate(ItemStack stack, World world, EntityPlayer player, int slot, boolean isSelected) {
        if (world.isRemote || player == null) return;
        if (player.ticksExisted % 10 != 0) return;

        int bx = MathHelper.floor_double(player.posX);
        int by = MathHelper.floor_double(player.posY + 1.0D);
        int bz = MathHelper.floor_double(player.posZ);
        boolean exposedToRain = world.isRaining() && world.canLightningStrikeAt(bx, by, bz);

        if (player.isInWater() || exposedToRain) {
            world.playSoundAtEntity(player, "random.fizz", 0.6F, 2.2F);
            player.inventory.setInventorySlotContents(slot, new ItemStack(BTWBlocks.finiteUnlitTorch, 1));
        }
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
        long now = world.getTotalWorldTime();
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            stack.setTagCompound(tag);
        }
        long lastUse = tag.getLong("LastUse");
        if (!player.capabilities.isCreativeMode && now - lastUse < COOLDOWN_TICKS && now >= lastUse) {
            return false;
        }

        int blockId = world.getBlockId(x, y, z);
        if (blockId == Block.snow.blockID && (world.getBlockMetadata(x, y, z) & 7) < 1) {
            side = 1;
        } else if (blockId != Block.vine.blockID && blockId != Block.tallGrass.blockID && blockId != Block.deadBush.blockID) {
            switch (side) {
                case 0 -> y--;
                case 1 -> y++;
                case 2 -> z--;
                case 3 -> z++;
                case 4 -> x--;
                case 5 -> x++;
            }
        }

        if (!player.canPlayerEdit(x, y, z, side, stack)) return false;

        Block torch = BTWBlocks.finiteBurningTorch;
        if (world.canPlaceEntityOnSide(torch.blockID, x, y, z, false, side, player, stack)) {
            if (!world.isRemote) {
                int meta = torch.onBlockPlaced(world, x, y, z, side, hitX, hitY, hitZ, 0);
                if (world.setBlock(x, y, z, torch.blockID, meta, 3)) {
                    torch.onBlockPlacedBy(world, x, y, z, player, stack);
                    torch.onPostBlockPlaced(world, x, y, z, meta);
                    tag.setLong("LastUse", now);
                    world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, torch.stepSound.getPlaceSound(),
                            (torch.stepSound.getVolume() + 1.0F) / 2.0F, torch.stepSound.getPitch() * 0.8F);
                }
            }
            return true;
        }
        return false;
    }
}
