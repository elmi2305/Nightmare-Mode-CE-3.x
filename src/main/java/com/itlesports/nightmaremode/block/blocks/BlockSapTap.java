package com.itlesports.nightmaremode.block.blocks;

import com.itlesports.nightmaremode.network.InspectionChat;
import btw.block.BTWBlocks;
import com.itlesports.nightmaremode.item.NMItems;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.AxisAlignedBB;
import net.minecraft.src.Block;
import net.minecraft.src.BlockLog;
import net.minecraft.src.CreativeTabs;
import net.minecraft.src.EntityPlayer;
import net.minecraft.src.EntityPlayerMP;
import net.minecraft.src.IBlockAccess;
import net.minecraft.src.Icon;
import net.minecraft.src.IconRegister;
import net.minecraft.src.Item;
import com.itlesports.nightmaremode.worldgen.JourneyBiome;
import net.minecraft.src.ItemStack;
import net.minecraft.src.Material;
import net.minecraft.src.RenderBlocks;
import net.minecraft.src.World;

public class BlockSapTap extends Block {
    private static final int BLOOD_WOOD_TYPE = 4;

    @Environment(EnvType.CLIENT)
    private Icon[] icons;

    public BlockSapTap(int blockID) {
        super(blockID, Material.wood);
        this.setHardness(0.2f);
        this.setStepSound(Block.soundWoodFootstep);
        this.setCreativeTab(CreativeTabs.tabDecorations);
        this.setUnlocalizedName("ifhySapTap");
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return null;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean canPlaceBlockOnSide(World world, int x, int y, int z, int facing) {
        return this.getAttachedLogType(world, x, y, z, facing) >= 0;
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        return this.canPlaceBlockOnSide(world, x, y, z, 2)
                || this.canPlaceBlockOnSide(world, x, y, z, 3)
                || this.canPlaceBlockOnSide(world, x, y, z, 4)
                || this.canPlaceBlockOnSide(world, x, y, z, 5);
    }

    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int facing, float clickX, float clickY, float clickZ, int metadata) {
        int logType = this.getAttachedLogType(world, x, y, z, facing);
        if (logType < 0) {
            facing = this.getFirstValidFacing(world, x, y, z);
            logType = this.getAttachedLogType(world, x, y, z, facing);
        }

        if (logType < 0) {
            logType = 0;
        }

        // Keep the attachment in bits 2..3. The live trunk selects the product, not two spare metadata bits.
        return (logType >= BLOOD_WOOD_TYPE ? 0 : logType) | (this.getAttachmentIndexForFacing(facing) << 2);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, int neighborBlockID) {
        if (!this.hasAttachedLog(world, x, y, z)) {
            if (!world.isRemote) {
                this.dropItemsIndividually(world, x, y, z, NMItems.rawSap.itemID, 1, 0, 1.0F);
            }
            world.setBlockToAir(x, y, z);
        }
    }

    @Override
    public void dropBlockAsItemWithChance(World world, int x, int y, int z, int metadata, float chance, int fortune) {
    }

    @Override
    public ItemStack getStackRetrievedByBlockDispenser(World world, int x, int y, int z) {
        return null;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int facing, float clickX, float clickY, float clickZ) {
        ItemStack heldStack = player.getHeldItem();
        if (heldStack == null || heldStack.itemID != NMItems.woodCup.itemID
                || heldStack.getItemDamage() != 0 || player.isUsingSpecialKey()) {
            return false;
        }

        int type = this.getAttachedLogType(world, x, y, z,
                this.getPlacementFacingFromAttachment(this.getAttachmentFromMetadata(world.getBlockMetadata(x, y, z))));
        if (type < 0) return false;
        if (!world.isRemote) {
            boolean specialty = type > BLOOD_WOOD_TYPE;
            if (specialty && (world.isUpdateScheduledForBlock(x, y, z, blockID)
                    || world.isUpdatePendingThisTickForBlock(x, y, z, blockID))) {
                InspectionChat.send(player, "The tap is still gathering resin.");
                return true;
            }
            if (!specialty && !player.capabilities.isCreativeMode) {
                --heldStack.stackSize;
                if (heldStack.stackSize <= 0) {
                    player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
                }
            }

            ItemStack sapStack = specialty ? new ItemStack(product(type)) : new ItemStack(NMItems.cupOfSap, 1, type);
            if (specialty) world.scheduleBlockUpdate(x, y, z, blockID, 1200);
            if (!player.inventory.addItemStackToInventory(sapStack)) {
                player.dropPlayerItem(sapStack);
            }
            if (player instanceof EntityPlayerMP serverPlayer) {
                serverPlayer.sendContainerToPlayer(player.inventoryContainer);
            }

            world.playSoundEffect((double)x + 0.5, (double)y + 0.5, (double)z + 0.5, "random.pop", 0.25f, 1.0f);
        }

        return true;
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess blockAccess, int x, int y, int z) {
    }

    @Override
    public void setBlockBoundsForItemRender() {
    }

    @Override
    public AxisAlignedBB getBlockBoundsFromPoolBasedOnState(IBlockAccess blockAccess, int x, int y, int z) {
        return this.getTapBounds(blockAccess.getBlockMetadata(x, y, z));
    }

    @Override
    @Environment(EnvType.CLIENT)
    public AxisAlignedBB getBlockBoundsFromPoolForItemRender(int itemDamage) {
        return this.getItemRenderBounds();
    }

    @Override
    @Environment(EnvType.CLIENT)
    public boolean renderBlock(RenderBlocks renderer, int x, int y, int z) {
        renderer.setRenderBounds(this.getBlockBoundsFromPoolBasedOnState(renderer.blockAccess, x, y, z));
        int logType = this.getAttachedLogType(renderer.blockAccess, x, y, z,
                this.getPlacementFacingFromAttachment(this.getAttachmentFromMetadata(renderer.blockAccess.getBlockMetadata(x, y, z))));
        if (logType >= 0) {
            renderer.setOverrideBlockTexture(this.icons[logType > BLOOD_WOOD_TYPE ? 0 : logType]);
        }
        boolean rendered = renderer.renderStandardBlock(this, x, y, z);
        renderer.clearOverrideBlockTexture();
        return rendered;
    }

    @Override
    @Environment(EnvType.CLIENT)
    public boolean shouldSideBeRendered(IBlockAccess blockAccess, int neighborX, int neighborY, int neighborZ, int side) {
        return this.currentBlockRenderer.shouldSideBeRenderedBasedOnCurrentBounds(neighborX, neighborY, neighborZ, side);
    }

    private AxisAlignedBB getItemRenderBounds() {
        return AxisAlignedBB.getAABBPool().getAABB(0.25, 0.25, 0.3125, 0.75, 0.75, 0.6875);
    }

    private AxisAlignedBB getTapBounds(int metadata) {
        int attachment = this.getAttachmentFromMetadata(metadata);
        float min = 0.25f;
        float max = 0.75f;
        float depth = 0.1875f;

        if (attachment == 1) {
            return AxisAlignedBB.getAABBPool().getAABB(0.0f, min, min, depth, max, max);
        } else if (attachment == 2) {
            return AxisAlignedBB.getAABBPool().getAABB(1.0f - depth, min, min, 1.0f, max, max);
        } else if (attachment == 3) {
            return AxisAlignedBB.getAABBPool().getAABB(min, min, 0.0f, max, max, depth);
        }

        return AxisAlignedBB.getAABBPool().getAABB(min, min, 1.0f - depth, max, max, 1.0f);
    }

    private boolean hasAttachedLog(World world, int x, int y, int z) {
        int placementFacing = this.getPlacementFacingFromAttachment(this.getAttachmentFromMetadata(world.getBlockMetadata(x, y, z)));
        return this.getAttachedLogType(world, x, y, z, placementFacing) >= 0;
    }

    private int getFirstValidFacing(World world, int x, int y, int z) {
        for (int facing = 2; facing <= 5; ++facing) {
            if (this.getAttachedLogType(world, x, y, z, facing) >= 0) {
                return facing;
            }
        }
        return 2;
    }

    private int getAttachedLogType(IBlockAccess world, int x, int y, int z, int facing) {
        int logX = x;
        int logZ = z;

        if (facing == 2) {
            ++logZ;
        } else if (facing == 3) {
            --logZ;
        } else if (facing == 4) {
            ++logX;
        } else if (facing == 5) {
            --logX;
        } else {
            return -1;
        }

        if (world.getBlockId(logX, y, logZ) == Block.wood.blockID) {
            return BlockLog.limitToValidMetadata(world.getBlockMetadata(logX, y, logZ));
        }

        int id = world.getBlockId(logX, y, logZ);
        if (id == BTWBlocks.bloodWoodLog.blockID) return BLOOD_WOOD_TYPE;
        return specialtyType(id);
    }

    public static Item resin(int blockId) {
        return product(specialtyType(blockId));
    }

    private static int specialtyType(int id) {
        if (log(JourneyBiome.RIVER_MEADOW, id) || log(JourneyBiome.BOG, id)) return 5;
        if (log(JourneyBiome.MISTY_JUNGLE, id) || log(JourneyBiome.CHALK_HILLS, id)) return 6;
        if (log(JourneyBiome.SNOWY_VALLEY, id) || log(JourneyBiome.DRY_FLATS, id)) return 7;
        return -1;
    }

    private static boolean log(JourneyBiome biome, int id) {
        return biome.logBlock() != null && biome.logBlock().blockID == id;
    }

    private static Item product(int type) {
        return switch (type) {
            case 5 -> NMItems.paleSap;
            case 6 -> NMItems.amberResin;
            case 7 -> NMItems.frostGum;
            default -> null;
        };
    }

    private int getAttachmentIndexForFacing(int facing) {
        if (facing == 5) {
            return 0;
        }
        if (facing == 4) {
            return 1;
        }
        if (facing == 3) {
            return 2;
        }
        return 3;
    }

    private int getAttachmentFromMetadata(int metadata) {
        return ((metadata >> 2) & 3) + 1;
    }

    private int getPlacementFacingFromAttachment(int attachment) {
        if (attachment == 1) {
            return 5;
        }
        if (attachment == 2) {
            return 4;
        }
        if (attachment == 3) {
            return 3;
        }
        return 2;
    }

    private int getLogType(int metadata) {
        return metadata & 3;
    }

    @Override
    @Environment(EnvType.CLIENT)
    public Icon getIcon(int side, int metadata) {
        return this.icons[this.getLogType(metadata)];
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void registerIcons(IconRegister register) {
        this.icons = new Icon[BlockLog.woodType.length + 1];
        for (int i = 0; i < BlockLog.woodType.length; ++i) {
            this.icons[i] = register.registerIcon("nightmare:ifhySapTap_" + BlockLog.woodType[i]);
        }
        this.icons[BLOOD_WOOD_TYPE] = register.registerIcon("nightmare:ifhySapTap_bloodWood");
    }
}
