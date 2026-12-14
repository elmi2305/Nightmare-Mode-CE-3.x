package com.itlesports.nightmaremode.block.blocks;

import api.block.MechanicalBlock;
import api.block.util.MechPowerUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.*;

public final class DeepCoreExtractorBlock extends BlockTerrainExtractor implements MechanicalBlock {
    @Environment(EnvType.CLIENT) private Icon[][] faces;
    public DeepCoreExtractorBlock(int id) {
        super(id);
        setUnlocalizedName("ifhyDeepCoreExtractor");
    }
    @Override @Environment(EnvType.CLIENT) public void registerIcons(IconRegister register) {
        super.registerIcons(register);
        faces = new Icon[TYPES.length][3];
        for (int i = 0; i < faces.length; i++) {
            String name = "nightmare:ifhyDeepCoreExtractor" + i;
            faces[i][0] = register.registerIcon(name + "Bottom");
            faces[i][1] = register.registerIcon(name + "Top");
            faces[i][2] = register.registerIcon(name);
        }
        blockIcon = faces[0][2];
    }
    @Override @Environment(EnvType.CLIENT) public Icon getIcon(int side,int meta) {
        return faces[Math.max(0,meta%TYPES.length)][Math.min(side,2)];
    }
    @Override public boolean canInputMechanicalPower() { return true; }
    @Override public boolean canOutputMechanicalPower() { return false; }
    @Override public boolean canInputAxlePowerToFacing(World w,int x,int y,int z,int side) { return side!=0; }
    @Override public boolean isInputtingMechanicalPower(World w,int x,int y,int z) {
        return MechPowerUtils.isBlockPoweredByAxle(w,x,y,z,this);
    }
    @Override public boolean isOutputtingMechanicalPower(World w,int x,int y,int z) { return false; }
    @Override public void overpower(World w,int x,int y,int z) {
        if (!w.isRemote) { dropBlockAsItem(w,x,y,z,w.getBlockMetadata(x,y,z),0); w.setBlockWithNotify(x,y,z,0); }
    }
}
