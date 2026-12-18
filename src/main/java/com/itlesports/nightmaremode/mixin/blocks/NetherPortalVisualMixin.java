package com.itlesports.nightmaremode.mixin.blocks;

import com.itlesports.nightmaremode.client.NetherPortalRenderer;
import net.minecraft.src.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BlockPortal.class)
public abstract class NetherPortalVisualMixin extends BlockBreakable {
    protected NetherPortalVisualMixin(int id, String texture, Material material, boolean flag) {
        super(id, texture, material, flag);
    }

    @Override
    public void registerIcons(IconRegister icons) {
        if ((Object) this == Block.portal) this.blockIcon = icons.registerIcon("nightmare:netherPortal");
        else super.registerIcons(icons);
    }

    @Override
    public boolean renderBlock(RenderBlocks renderer, int x, int y, int z) {
        if ((Object) this == Block.portal && NetherPortalRenderer.opening(Minecraft.getMinecraft().theWorld, x, y, z)) {
            return false;
        }
        return super.renderBlock(renderer, x, y, z);
    }

    @Redirect(method = "randomDisplayTick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/src/World;spawnParticle(Ljava/lang/String;DDDDDD)V"))
    private void emitPortalFlames(World world, String name, double x, double y, double z, double vx, double vy, double vz) {
        if ((Object) this != Block.portal) {
            world.spawnParticle(name, x, y, z, vx, vy, vz);
            return;
        }
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player != null && player.getDistanceSq(x, y, z) <= 12 * 12 && world.rand.nextInt(3) == 0) {
            world.spawnParticle("flame", x, y, z, vx * 0.018, 0.025 + Math.abs(vy) * 0.1, vz * 0.018);
        }
    }
}
