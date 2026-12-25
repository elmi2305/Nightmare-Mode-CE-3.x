package com.itlesports.nightmaremode.block.blocks;

import btw.community.nightmaremode.NightmareMode;
import btw.block.blocks.BedBlock;
import com.itlesports.nightmaremode.block.NMBlocks;
import net.minecraft.src.*;

import java.util.Random;

public class BlockComfyBed extends BedBlock {
    public BlockComfyBed(int blockId) {
        super(blockId);
        this.setHardness(0.6F);
        this.setUnlocalizedName("nmComfyBed");
        this.setTextureName("nightmare:nmComfyBed");
        this.setCreativeTab(CreativeTabs.tabDecorations);
    }

    @Override
    public String getItemIconName() {
        return "nightmare:nmComfyBed";
    }

    public static boolean isBound(EntityPlayer player) {
        int[] pos = player.getData(NightmareMode.COMFY_BED_POS);
        ChunkCoordinates spawn = player.getBedLocation();
        return pos != null && pos.length == 3 && pos[1] > 0 && player.isSpawnForced()
                && player.spawnDimension == 0 && spawn != null
                && spawn.posX == pos[0] && spawn.posY == pos[1] && spawn.posZ == pos[2];
    }

    public static boolean isIntact(World world, int x, int y, int z) {
        int id = NMBlocks.comfyBed.blockID;
        if (world.getBlockId(x, y, z) != id) return false;
        int meta = world.getBlockMetadata(x, y, z);
        int[] offset = footBlockToHeadBlockMap[getDirection(meta)];
        int sign = isBlockHeadOfBed(meta) ? -1 : 1;
        x += sign * offset[0];
        z += sign * offset[1];
        return world.getBlockId(x, y, z) == id && (world.getBlockMetadata(x, y, z) & 11) == ((meta & 11) ^ 8);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
        if (!world.isRemote) {
            if (world.provider.dimensionId != 0) {
                ChatMessageComponent msg = new ChatMessageComponent();
                msg.addText(EnumChatFormatting.RED + "The Comfy Bed only works in the Overworld.");
                player.sendChatToPlayer(msg);
                return true;
            }
            if (!isIntact(world, x, y, z)) return false;
            int meta = world.getBlockMetadata(x, y, z);
            if (!isBlockHeadOfBed(meta)) {
                int[] offset = footBlockToHeadBlockMap[getDirection(meta)];
                x += offset[0];
                z += offset[1];
            }
            player.setData(NightmareMode.COMFY_BED_POS, new int[]{x, y, z});
            player.setSpawnChunk(new ChunkCoordinates(x, y, z), true);
            world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "random.orb", 0.8F, 1.25F);
            ChatMessageComponent msg = new ChatMessageComponent();
            msg.addText(EnumChatFormatting.LIGHT_PURPLE + "Spawn point set to your Comfy Bed!");
            player.sendChatToPlayer(msg);
        }
        return true;
    }

    @Override
    public int idPicked(World world, int x, int y, int z) {
        return this.blockID;
    }

    @Override
    protected boolean canSilkHarvest(int meta) {
        return false;
    }

    @Override
    public boolean dropComponentItemsOnBadBreak(World world, int x, int y, int z, int meta, float chance) {
        return true;
    }

    @Override
    public void dropBlockAsItemWithChance(World world, int x, int y, int z, int meta, float chance, int fortune) {
        // neither half yields an item or components
    }

    @Override
    public int idDropped(int meta, Random rand, int fortune) {
        return 0;
    }
}
