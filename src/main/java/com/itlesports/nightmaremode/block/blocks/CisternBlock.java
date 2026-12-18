package com.itlesports.nightmaremode.block.blocks;

import com.itlesports.nightmaremode.network.InspectionChat;
import btw.item.items.BucketItem;
import com.itlesports.nightmaremode.block.NMBlocks;
import com.itlesports.nightmaremode.block.tileEntities.CisternTileEntity;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.item.items.ItemMechanicalWrench;
import com.itlesports.nightmaremode.skill.SkillHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.*;

import java.util.List;
import java.util.Random;

public class CisternBlock extends BlockCauldron implements ITileEntityProvider {
    private final Random random = new Random();
    protected Icon innerIcon;
    protected Icon topIcon;
    protected Icon bottomIcon;

    public CisternBlock(int id) {
        super(id);
        this.setCreativeTab(null);
        this.setHardness(3.0F);
        this.setResistance(10.0F);
        this.setStepSound(soundMetalFootstep);
        this.initBlockBounds(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D);
    }

    @Override
    public TileEntity createNewTileEntity(World world) {
        return new CisternTileEntity();
    }

    @Override
    public boolean hasTileEntity() {
        return true;
    }

    @Override
    public int idDropped(int meta, Random random, int fortune) {
        return Item.cauldron.itemID;
    }

    @Override
    public int idPicked(World world, int x, int y, int z) {
        return Item.cauldron.itemID;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
        ItemStack held = player.inventory.getCurrentItem();
        if (held != null && held.itemID == NMBlocks.cisternInterface.blockID) return false;
        if (held != null && held.getItem() instanceof ItemMechanicalWrench) {
            if (!world.isRemote && world.getBlockTileEntity(x, y, z) instanceof CisternTileEntity cistern) {
                this.sendCisternStatus(player, cistern);
            }
            return true;
        }
        if (!SkillHandler.getPlayerData(player).canUseCistern) {
            if (!world.isRemote) {
                SkillHandler.sendStatus(player, "Requires skill: Shallow Hydraulics - Mine 1,000 strata-one stone.");
            }
            return true;
        }
        TileEntity tile = world.getBlockTileEntity(x, y, z);
        if (!(tile instanceof CisternTileEntity)) {
            return false;
        }
        CisternTileEntity cistern = (CisternTileEntity) tile;
        if (world.isRemote) {
            if (player.isSneaking() && !player.capabilities.disableDamage
                    && player instanceof EntityClientPlayerMP clientPlayer) {
                clientPlayer.exhaustionAddedSinceLastGuiUpdate = true;
            }
            return true;
        }

        if (player.isSneaking()) {
            if(!player.capabilities.isCreativeMode && player.getFoodStats().getFoodLevel() == 0)
            {
                return true;
            }
            cistern.stir(player);
            world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "random.splash", 0.2F, 1.2F + world.rand.nextFloat() * 0.2F);
            return true;
        }

        if (held == null) {
            ItemStack output = cistern.removeFirstOutput();
            if (output != null) {
                givePlayerStackOrDrop(world, player, output);
            }
            return true;
        }

        if (held.itemID == Item.bucketWater.itemID) {
            if (cistern.addFluid(CisternTileEntity.FLUID_WATER)) {
                if (!player.capabilities.isCreativeMode) {
                    player.inventory.setInventorySlotContents(player.inventory.currentItem, new ItemStack(Item.bucketEmpty));
                }
                world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "random.splash", 0.4F, 1.0F);
            }
            return true;
        }

        if (held.itemID == NMItems.tungstenLavaBucket.itemID) {
            if (cistern.addFluid(CisternTileEntity.FLUID_LAVA)) {
                if (!player.capabilities.isCreativeMode) {
                    player.inventory.setInventorySlotContents(player.inventory.currentItem, new ItemStack(NMItems.tungstenBucket));
                }
                world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "liquid.lavapop", 0.4F, 1.0F);
            }
            return true;
        }

        if (held.itemID == NMItems.tungstenBucket.itemID
                && cistern.getFluid() == CisternTileEntity.FLUID_LAVA) {
            cistern.ejectInputsAbove();
            cistern.drainFluid();
            if (!player.capabilities.isCreativeMode) {
                consumeOneAndGive(world, player, new ItemStack(NMItems.tungstenLavaBucket));
            }
            world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D,
                    "liquid.lavapop", 0.4F, 0.8F);
            return true;
        }

        if (held.itemID == Item.bucketEmpty.itemID && cistern.getFluid() == CisternTileEntity.FLUID_WATER) {
            if (cistern.isChemistryRunning()) return true;
            cistern.drainFluid();
            if (!player.capabilities.isCreativeMode) {
                consumeOneAndGive(world, player, new ItemStack(Item.bucketWater));
            }
            world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "random.splash", 0.4F, 0.8F);
            return true;
        }

        if (held.getItem() instanceof BucketItem
                || held.getItem() instanceof ItemBucket
                || held.getItem() instanceof ItemBucketMilk
                || held.itemID == NMItems.tungstenBucket.itemID) {
            return true;
        }

        if (cistern.insertInput(held)) {
            if (!player.capabilities.isCreativeMode) {
                --held.stackSize;
                if (held.stackSize <= 0) {
                    player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
                }
            }
            world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "random.pop", 0.2F, 1.0F);
            return true;
        }

        return true;
    }

    private static void consumeOneAndGive(World world, EntityPlayer player, ItemStack replacement) {
        ItemStack held = player.inventory.getCurrentItem();
        if (held == null) {
            return;
        }
        if (held.stackSize > 1) {
            --held.stackSize;
            if (!player.inventory.addItemStackToInventory(replacement)) {
                player.dropPlayerItem(replacement);
            } else if (player instanceof EntityPlayerMP) {
                ((EntityPlayerMP) player).sendContainerToPlayer(player.inventoryContainer);
            }
        } else {
            player.inventory.setInventorySlotContents(player.inventory.currentItem, replacement);
        }
    }

    @Override
    public void fillWithRain(World world, int x, int y, int z) {
        TileEntity tile = world.getBlockTileEntity(x, y, z);
        if (tile instanceof CisternTileEntity && world.rand.nextInt(20) == 0) {
            ((CisternTileEntity) tile).addFluid(CisternTileEntity.FLUID_WATER);
        }
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, int blockID, int meta) {
        TileEntity tile = world.getBlockTileEntity(x, y, z);
        if (tile instanceof CisternTileEntity) {
            CisternTileEntity cistern = (CisternTileEntity) tile;
            for (int i = 0; i < cistern.getSizeInventory(); ++i) {
                ItemStack stack = cistern.getStackInSlot(i);
                if (stack != null) {
                    this.dropInventoryStack(world, x, y, z, stack);
                }
            }
            world.func_96440_m(x, y, z, blockID);
        }
        super.breakBlock(world, x, y, z, blockID, meta);
        world.removeBlockTileEntity(x, y, z);
    }

    private void dropInventoryStack(World world, int x, int y, int z, ItemStack stack) {
        float fx = this.random.nextFloat() * 0.8F + 0.1F;
        float fy = this.random.nextFloat() * 0.8F + 0.1F;
        float fz = this.random.nextFloat() * 0.8F + 0.1F;
        while (stack.stackSize > 0) {
            int count = this.random.nextInt(21) + 10;
            if (count > stack.stackSize) {
                count = stack.stackSize;
            }
            stack.stackSize -= count;
            ItemStack drop = new ItemStack(stack.itemID, count, stack.getItemDamage());
            if (stack.hasTagCompound()) {
                drop.setTagCompound((NBTTagCompound) stack.getTagCompound().copy());
            }
            EntityItem entity = new EntityItem(world, x + fx, y + fy, z + fz, drop);
            float velocity = 0.05F;
            entity.motionX = this.random.nextGaussian() * velocity;
            entity.motionY = this.random.nextGaussian() * velocity + 0.2F;
            entity.motionZ = this.random.nextGaussian() * velocity;
            world.spawnEntityInWorld(entity);
        }
    }

    private static void givePlayerStackOrDrop(World world, EntityPlayer player, ItemStack stack) {
        if (!player.inventory.addItemStackToInventory(stack)) {
            player.dropPlayerItem(stack);
        } else if (player instanceof EntityPlayerMP) {
            ((EntityPlayerMP) player).sendContainerToPlayer(player.inventoryContainer);
        }
    }

    private void sendCisternStatus(EntityPlayer player, CisternTileEntity cistern) {
        String heat = switch (cistern.getHeatLevel()) {
            case 1 -> "Warm (1)";
            case 2 -> "Hot (2)";
            case 3 -> "Intense (3)";
            default -> "Ambient (0)";
        };
        StringBuilder text = new StringBuilder("Cistern: ").append(CisternTileEntity.getFluidDisplayName(cistern.getFluid()))
                .append(" | Heat ").append(heat).append(" | Stir ").append(cistern.getStirProgress());
        if (!cistern.getWaitingCompound().isEmpty()) {
            text.append("\n").append(com.itlesports.nightmaremode.crafting.recipe.types.CisternCompoundRecipe
                    .displayName(cistern.getWaitingCompound())).append(": one batch ready for the Cistern Drain.");
        }
        appendSlots(text, cistern, "Inputs", CisternTileEntity.FIRST_INPUT_SLOT, CisternTileEntity.LAST_INPUT_SLOT);
        appendSlots(text, cistern, "Outputs", CisternTileEntity.FIRST_OUTPUT_SLOT, CisternTileEntity.LAST_OUTPUT_SLOT);
        int duration = cistern.getCurrentRecipeDuration();
        if (duration > 0) {
            text.append("\nProcessing: ").append(cistern.getProcessingTime()).append(" / ").append(duration)
                    .append(" ticks (").append(cistern.getProcessingTime() * 100 / duration).append("%)");
        } else if (cistern.hasOutputs()) {
            text.append("\nRecipe finished. Empty-hand interact to collect outputs.");
        } else if (cistern.getWaitingCompound().isEmpty()) {
            text.append("\nNo valid recipe is currently running.");
        }
        InspectionChat.send(player, text.toString());
    }

    private static void appendSlots(StringBuilder text, CisternTileEntity cistern, String label, int first, int last) {
        text.append("\n").append(label).append(": ");
        boolean empty = true;
        for (int i = first; i <= last; ++i) {
            ItemStack stack = cistern.getStackInSlot(i);
            if (stack == null) continue;
            if (!empty) text.append(", ");
            text.append(stack.stackSize).append("x ").append(stack.getDisplayName());
            empty = false;
        }
        if (empty) text.append("empty");
    }

    @Override
    public Icon getIcon(int side, int meta) {
        return side == 1 ? this.topIcon : side == 0 ? this.bottomIcon : this.blockIcon;
    }

    @Override
    public void registerIcons(IconRegister register) {
        this.innerIcon = register.registerIcon("cauldron_inner");
        this.topIcon = register.registerIcon("cauldron_top");
        this.bottomIcon = register.registerIcon("cauldron_bottom");
        this.blockIcon = register.registerIcon("cauldron_side");
    }

    public Icon getInnerIcon() {
        return this.innerIcon;
    }

    @Override
    public void setBlockBoundsForItemRender() {
        this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public int getRenderType() {
        return 24;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean hasComparatorInputOverride() {
        return true;
    }

    @Override
    public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
        TileEntity tile = world.getBlockTileEntity(x, y, z);
        if (tile instanceof CisternTileEntity) {
            return ((CisternTileEntity) tile).getFluid();
        }
        return 0;
    }

    @Override
    public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB box, List list, Entity entity) {
        AxisAlignedBB tempBox = this.getCollisionBoundingBoxFromPool(world, x, y, z);
        tempBox.addToListIfIntersects(box, list);
    }

    @Override
    @Environment(EnvType.CLIENT)
    public boolean renderBlock(RenderBlocks renderer, int x, int y, int z) {
        renderer.setRenderBounds(this.getBlockBoundsFromPoolBasedOnState(renderer.blockAccess, x, y, z));
        return renderer.renderBlockCauldron(this, x, y, z);
    }
}
