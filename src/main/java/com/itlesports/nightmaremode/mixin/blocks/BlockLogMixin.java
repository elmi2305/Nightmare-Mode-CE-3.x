package com.itlesports.nightmaremode.mixin.blocks;

import api.item.items.AxeItem;
import com.itlesports.nightmaremode.block.blocks.BlockJourneyLog;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import api.item.items.ToolItem;
import btw.community.nightmaremode.NightmareMode;
import btw.item.items.ChiselItem;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.util.NMUtils;
import net.minecraft.src.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.Random;

import static com.itlesports.nightmaremode.util.NMFields.PREHARDMODE;

@Mixin(BlockLog.class)
public abstract class BlockLogMixin extends BlockRotatedPillar {
    @Unique private static final int[] LEAF_DX = {-1, 1, 0, 0, 0, 0};
    @Unique private static final int[] LEAF_DY = {0, 0, -1, 1, 0, 0};
    @Unique private static final int[] LEAF_DZ = {0, 0, 0, 0, -1, 1};
    @Shadow public abstract boolean getIsStump(int iMetadata);

    protected BlockLogMixin(int i, Material material) {
        super(i, material);
    }

    @ModifyArg(method = "convertBlock", at = @At(value = "INVOKE",
            target = "Lapi/item/util/ItemUtils;ejectStackFromBlockTowardsFacing(Lnet/minecraft/src/World;IIILnet/minecraft/src/ItemStack;I)V"), index = 4)
    private ItemStack selectBark(ItemStack original) {
        return (Object)this instanceof BlockJourneyLog log ? new ItemStack(log.bark, original.stackSize) : original;
    }

    @Override
    public boolean canConvertBlock(ItemStack stack, World world, int i, int j, int k) {
        return stack != null && (stack.itemID == NMItems.sharpTwig.itemID || stack.itemID == NMItems.sharpBarkTwig.itemID || stack.getItem() instanceof ChiselItem || stack.getItem() instanceof AxeItem);
    }

    @Override
    public boolean dropComponentItemsOnBadBreak(World world, int i, int j, int k, int iMetadata, float fChanceOfDrop) {
        // drops nothing
        return true;
    }

    public boolean isFallingBlock() {
        return NightmareMode.noSkybases || super.isFallingBlock();
    }

    public void onBlockAdded(World world, int i, int j, int k) {
        if (NMUtils.shouldWoodBlocksHaveSkybaseGravity(world)) {
            this.scheduleCheckForFall(world, i, j, k);
        }
        super.onBlockAdded(world,i,j,k);
    }

    public void onNeighborBlockChange(World world, int i, int j, int k, int iNeighborBlockID) {
        if (NMUtils.shouldWoodBlocksHaveSkybaseGravity(world)) {
            this.scheduleCheckForFall(world, i, j, k);
        }
        super.onNeighborBlockChange(world,i,j,k,iNeighborBlockID);
    }

    public void updateTick(World world, int i, int j, int k, Random rand) {
        if (NMUtils.shouldWoodBlocksHaveSkybaseGravity(world)) {
            this.checkForFall(world, i, j, k);
        }
        super.updateTick(world,i,j,k,rand);
    }

    @Override
    protected boolean checkForFall(World world, int x, int y, int z) {
        for (int side = 0; side < 6; ++side) {
            int leafX = x + LEAF_DX[side];
            int leafY = y + LEAF_DY[side];
            int leafZ = z + LEAF_DZ[side];
            Block leafBlock = Block.blocksList[world.getBlockId(leafX, leafY, leafZ)];
            if (leafBlock != null && leafBlock.isLeafBlock(world, leafX, leafY, leafZ)
                    && (world.getBlockMetadata(leafX, leafY, leafZ) & 4) == 0) {
                return false;
            }
        }
        return super.checkForFall(world, x, y, z);
    }

    public int tickRate(World par1World) {
        if (NMUtils.shouldWoodBlocksHaveSkybaseGravity(par1World)) {
            return 4;
        }
        return super.tickRate(par1World);
    }

    @Override
    public boolean canSupportLeaves(IBlockAccess blockAccess, int x, int y, int z) {
        int iMetadata = blockAccess.getBlockMetadata(x, y, z);
        return super.canSupportLeaves(blockAccess, x, y, z) && !this.getIsStump(iMetadata);
    }

    @Override
    public boolean isBreakableBarricade(World world, int i, int j, int k, boolean adv) {
        return true;
    }
}
