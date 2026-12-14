package com.itlesports.nightmaremode.mixin.blocks;

import btw.block.BTWBlocks;
import btw.block.blocks.SawBlock;
import com.itlesports.nightmaremode.agriculture.ChunkPollutionManager;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.util.BatchDrive;
import com.itlesports.nightmaremode.util.MachineSpeedBonuses;
import net.minecraft.src.Block;
import net.minecraft.src.DamageSource;
import net.minecraft.src.EntityLivingBase;
import net.minecraft.src.EntityItem;
import net.minecraft.src.ItemStack;
import net.minecraft.src.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(SawBlock.class)
public class SawBlockMixin {

    @Redirect(method = "scheduleUpdateIfRequired", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/src/World;scheduleBlockUpdate(IIIII)V", ordinal = 1))
    private void applySawSkillSpeed(World world, int x, int y, int z, int blockId, int ticks) {
        float bonus = MachineSpeedBonuses.get(world, x, y, z);
        float baseTicks = (Object) this instanceof com.itlesports.nightmaremode.block.blocks.AlloySawBlock alloy
                ? alloy.tier.cutTicks : 120.0F;
        world.scheduleBlockUpdate(x, y, z, blockId, Math.max(1, Math.round(baseTicks / (1.0F + com.itlesports.nightmaremode.util.EasyBalance.processingBonus(bonus)))));
    }

    @Redirect(method = "sawBlockToFront", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/Block;onBlockSawed(Lnet/minecraft/src/World;IIIIII)Z"))
    private boolean polluteWhenSawingBlock(Block target, World world, int x, int y, int z, int sawX, int sawY, int sawZ) {
        boolean sawed = target.onBlockSawed(world, x, y, z, sawX, sawY, sawZ);
        if (sawed) {
            BatchDrive.completed(world, sawX, sawY, sawZ);
            float poll = (Object) this instanceof com.itlesports.nightmaremode.block.blocks.AlloySawBlock alloy
                    ? alloy.tier.blockPollution : 6.0F;
            if (poll > 0.0F) ChunkPollutionManager.pollute(world, sawX, sawY, sawZ, poll);
            if (!world.isRemote && (target instanceof net.minecraft.src.BlockLog || target == BTWBlocks.bloodWoodLog)
                    && world.rand.nextInt(4) == 0) {
                world.spawnEntityInWorld(new EntityItem(world, x + 0.5D, y + 0.5D, z + 0.5D,
                        new ItemStack(NMItems.rawSap)));
            }
        }
        return sawed;
    }

    @Redirect(method = "onEntityCollidedWithBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/EntityLivingBase;attackEntityFrom(Lnet/minecraft/src/DamageSource;F)Z"))
    private boolean polluteWhenSawKills(EntityLivingBase target, DamageSource source, float damage) {
        boolean lethal = target.getHealth() <= damage;
        boolean hit = target.attackEntityFrom(source, damage);
        if (hit && lethal) {
            float poll = (Object) this instanceof com.itlesports.nightmaremode.block.blocks.AlloySawBlock alloy
                    ? alloy.tier.killPollution : 45.0F;
            if (poll > 0.0F) ChunkPollutionManager.pollute(target.worldObj, (int)Math.floor(target.posX), (int)Math.floor(target.posY), (int)Math.floor(target.posZ), poll);
        }
        return hit;
    }
}
