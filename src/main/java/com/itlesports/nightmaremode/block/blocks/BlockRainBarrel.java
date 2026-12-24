package com.itlesports.nightmaremode.block.blocks;

import com.itlesports.nightmaremode.network.InspectionChat;
import com.itlesports.nightmaremode.block.tileEntities.RainBarrelTileEntity;
import com.itlesports.nightmaremode.item.items.ItemWaterVessel;
import com.itlesports.nightmaremode.item.items.ItemDrinkingCup;
import com.itlesports.nightmaremode.util.NMFields;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.*;

public final class BlockRainBarrel extends BlockContainer {
    private static final float WALL = 2.0F / 16.0F;
    private static final float[][] PARTS = {
            {0, 0, 0, 1, WALL, 1},
            {0, WALL, 0, WALL, 1, 1}, {1 - WALL, WALL, 0, 1, 1, 1},
            {WALL, WALL, 0, 1 - WALL, 1, WALL}, {WALL, WALL, 1 - WALL, 1 - WALL, 1, 1}
    };
    private final int capacity;
    private final int ticksPerUnit;
    @Environment(EnvType.CLIENT) private Icon top;

    public BlockRainBarrel(int id, String name, int capacity, int ticksPerUnit, Material material) {
        super(id, material);
        this.capacity = capacity;
        this.ticksPerUnit = ticksPerUnit;
        this.setUnlocalizedName(name);
        this.setTextureName("nightmare:" + name);
        this.setCreativeTab(CreativeTabs.tabDecorations);
        this.setHardness(material == Material.wood ? 1.5F : 3.0F);
    }

    public int capacity() { return this.capacity; }
    public int ticksPerUnit() { return this.ticksPerUnit; }
    @Override public String getModId() { return NMFields.modID; }
    @Override public TileEntity createNewTileEntity(World world) { return new RainBarrelTileEntity(); }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player,
                                    int side, float hitX, float hitY, float hitZ) {
        ItemStack held = player.getCurrentEquippedItem();
        if (held != null && !(held.getItem() instanceof ItemWaterVessel)
                && !(held.getItem() instanceof ItemDrinkingCup)) return false;
        if (world.isRemote) return true;
        if (!(world.getBlockTileEntity(x, y, z) instanceof RainBarrelTileEntity barrel)) return false;
        if (held == null) {
            InspectionChat.send(player, barrel.amount() + "/" + this.capacity + " water");
        } else if (held.getItem() instanceof ItemDrinkingCup && held.getItemDamage() == 0) {
            if (barrel.take(1) == 1) {
                player.inventory.setInventorySlotContents(player.inventory.currentItem,
                        ItemDrinkingCup.exchangeOne(player, held, new ItemStack(held.getItem(), 1, 1)));
                world.playSoundAtEntity(player, "random.splash", 0.4F, 1.2F);
            }
        } else if (held.getItem() instanceof ItemWaterVessel vessel) {
            int count = barrel.take(vessel.cleanRoom(held));
            if (count > 0) {
                player.inventory.setInventorySlotContents(player.inventory.currentItem, vessel.fillClean(held, count));
                world.playSoundAtEntity(player, "random.splash", 0.4F, 1.2F);
            }
        }
        return true;
    }

    @Override @Environment(EnvType.CLIENT)
    public void registerIcons(IconRegister register) {
        super.registerIcons(register);
        this.top = register.registerIcon(this.getTextureName() + "_top");
    }

    @Override @Environment(EnvType.CLIENT)
    public Icon getIcon(int side, int metadata) { return side == 1 ? this.top : this.blockIcon; }

    @Override public boolean isOpaqueCube() { return false; }
    @Override public boolean renderAsNormalBlock() { return false; }

    @Override
    public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB mask, java.util.List boxes, Entity entity) {
        for (float[] part : PARTS) {
            AxisAlignedBB bounds = AxisAlignedBB.getAABBPool().getAABB(x + part[0], y + part[1], z + part[2],
                    x + part[3], y + part[4], z + part[5]);
            if (bounds.intersectsWith(mask)) boxes.add(bounds);
        }
    }

    @Override @Environment(EnvType.CLIENT)
    public boolean renderBlock(RenderBlocks renderer, int x, int y, int z) {
        for (int i = 0; i < PARTS.length; ++i) this.renderPart(renderer, x, y, z, PARTS[i], i == 0);
        int level = renderer.blockAccess.getBlockMetadata(x, y, z);
        if (level > 0 && !renderer.hasOverrideBlockTexture()) {
            float height = WALL + (13.0F / 16.0F) * level / 15.0F;
            renderer.setRenderBounds(WALL, 0, WALL, 1-WALL, height, 1-WALL);
            Tessellator tessellator = Tessellator.instance;
            tessellator.setBrightness(this.getMixedBrightnessForBlock(renderer.blockAccess, x, y, z));
            tessellator.setColorOpaque_I(Block.waterStill.colorMultiplier(renderer.blockAccess, x, y, z));
            renderer.renderFaceYPos(this, x, y, z, BlockFluid.getFluidIcon("water_still"));
        }
        renderer.setRenderBounds(0, 0, 0, 1, 1, 1);
        return true;
    }

    @Override @Environment(EnvType.CLIENT)
    public void renderBlockAsItem(RenderBlocks renderer, int metadata, float brightness) {
        for (int i = 0; i < PARTS.length; ++i) {
            float[] part = PARTS[i];
            renderer.setRenderBounds(part[0], part[1], part[2], part[3], part[4], part[5]);
            if (i == 0) {
                btw.client.render.util.RenderUtils.renderInvBlockWithTexture(renderer, this, -0.5F, -0.5F, -0.5F, blockIcon);
            } else {
                btw.client.render.util.RenderUtils.renderInvBlockWithMetadata(renderer, this, -0.5F, -0.5F, -0.5F, metadata);
            }
        }
        renderer.setRenderBounds(0, 0, 0, 1, 1, 1);
    }

    @Environment(EnvType.CLIENT)
    private void renderPart(RenderBlocks renderer, int x, int y, int z, float[] part, boolean floor) {
        renderer.setRenderBounds(part[0], part[1], part[2], part[3], part[4], part[5]);
        Tessellator tessellator = Tessellator.instance;
        tessellator.setBrightness(this.getMixedBrightnessForBlock(renderer.blockAccess, x, y, z));
        tessellator.setColorOpaque_F(0.5F, 0.5F, 0.5F);
        renderer.renderFaceYNeg(this, x, y, z, this.blockIcon);
        tessellator.setColorOpaque_F(1, 1, 1);
        renderer.renderFaceYPos(this, x, y, z, floor ? this.blockIcon : this.top);
        tessellator.setColorOpaque_F(0.8F, 0.8F, 0.8F);
        renderer.renderFaceZNeg(this, x, y, z, this.blockIcon);
        renderer.renderFaceZPos(this, x, y, z, this.blockIcon);
        tessellator.setColorOpaque_F(0.6F, 0.6F, 0.6F);
        renderer.renderFaceXNeg(this, x, y, z, this.blockIcon);
        renderer.renderFaceXPos(this, x, y, z, this.blockIcon);
    }
}
