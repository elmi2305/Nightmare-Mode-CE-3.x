package com.itlesports.nightmaremode.block.blocks;

import api.block.MechanicalBlock;
import api.block.util.MechPowerUtils;
import btw.block.BTWBlocks;
import com.itlesports.nightmaremode.block.tileEntities.ExpeditionAirPumpTileEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.*;

import java.util.Random;

public final class BlockExpeditionAirPump extends BlockContainer implements MechanicalBlock {
    @Environment(EnvType.CLIENT)
    private Icon topIcon;

    public BlockExpeditionAirPump(int id) {
        super(id, Material.iron);
        this.setHardness(4.0F);
        this.setResistance(10.0F);
        this.setPicksEffectiveOn();
        this.setStepSound(BTWBlocks.oreStepSound);
        this.setCreativeTab(CreativeTabs.tabRedstone);
        this.setUnlocalizedName("ifhyExpeditionAirPump");
        this.setTextureName("nightmare:ifhyExpeditionAirPump");
    }

    @Override
    public String getModId() {
        return "nightmare";
    }

    @Override
    public TileEntity createNewTileEntity(World world) {
        return new ExpeditionAirPumpTileEntity();
    }

    @Override
    public int damageDropped(int meta) {
        return 0;
    }

    @Override
    public boolean canInputMechanicalPower() {
        return true;
    }

    @Override
    public boolean canOutputMechanicalPower() {
        return false;
    }

    @Override
    public boolean canInputAxlePowerToFacing(World world, int x, int y, int z, int face) {
        // accepts axle power from bottom or any horizontal side; top remains the oxygen vent. never accepts hand cranks.
        return face == 0 || (face >= 2 && face <= 5);
    }

    public static boolean isAxlePowered(World world, int x, int y, int z) {
        if (world == null) return false;
        if (y > 0 && world.blockExists(x, y - 1, z) && MechPowerUtils.isBlockPoweredByAxleToSide(world, x, y, z, 0)) {
            return true;
        }
        int[] sides = {2, 3, 4, 5};
        int[] dx = {0, 0, -1, 1};
        int[] dz = {-1, 1, 0, 0};
        for (int i = 0; i < sides.length; i++) {
            if (world.blockExists(x + dx[i], y, z + dz[i])
                    && MechPowerUtils.isBlockPoweredByAxleToSide(world, x, y, z, sides[i])) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isInputtingMechanicalPower(World world, int x, int y, int z) {
        return isAxlePowered(world, x, y, z);
    }

    @Override
    public boolean isOutputtingMechanicalPower(World world, int x, int y, int z) {
        return false;
    }

    @Override
    public void overpower(World world, int x, int y, int z) {
        if (world.isRemote || !world.blockExists(x, y, z) || world.getBlockId(x, y, z) != this.blockID) return;
        this.dropBlockAsItem(world, x, y, z, 0, 0);
        world.setBlockToAir(x, y, z);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
        if (world.isRemote) return true;
        if (!(world.getBlockTileEntity(x, y, z) instanceof ExpeditionAirPumpTileEntity pump)) return false;
        int amount = player.isSneaking() ? 0 : pump.dispense(player);
        if (amount > 0) {
            world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "random.breath", 0.6F, 1.25F);
            player.sendChatToPlayer(ChatMessageComponent.createFromTranslationWithSubstitutions(
                    "airpump.filled", pump.pressure(), ExpeditionAirPumpTileEntity.MAX, amount));
        } else {
            String key = pump.isFieldActive() ? "airpump.gauge.active" : "airpump.gauge.idle";
            player.sendChatToPlayer(ChatMessageComponent.createFromTranslationWithSubstitutions(
                    key, pump.pressure(), ExpeditionAirPumpTileEntity.MAX, ExpeditionAirPumpTileEntity.OXYGEN_FIELD_RADIUS));
        }
        return true;
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void randomDisplayTick(World world, int x, int y, int z, Random rand) {
        if ((world.getBlockMetadata(x, y, z) & 1) == 0) return;
        for (int i = 0; i < 2; i++) {
            double px = x + 0.3D + rand.nextDouble() * 0.4D;
            double pz = z + 0.3D + rand.nextDouble() * 0.4D;
            // vanilla bubbles immediately expire outside water.
            net.minecraft.src.Minecraft.getMinecraft().effectRenderer.addEffect(new net.minecraft.src.EntityBubbleFX(
                    world, px, y + 1.05D, pz, 0, 0.08D, 0) {
                @Override public void onUpdate() {
                    prevPosX = posX;
                    prevPosY = posY;
                    prevPosZ = posZ;
                    moveEntity(motionX * 0.25D, 0.04D + particleAge * 0.001D, motionZ * 0.25D);
                    if (++particleAge >= 18) setDead();
                }
            });
            world.spawnParticle("cloud", px, y + 1.05D, pz, 0.0D, 0.04D, 0.0D);
        }
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void registerIcons(IconRegister register) {
        super.registerIcons(register);
        this.topIcon = register.registerIcon("nightmare:ifhyExpeditionAirPumpTop");
    }

    @Override
    @Environment(EnvType.CLIENT)
    public Icon getIcon(int side, int meta) {
        return side == 1 ? this.topIcon : this.blockIcon;
    }
}
