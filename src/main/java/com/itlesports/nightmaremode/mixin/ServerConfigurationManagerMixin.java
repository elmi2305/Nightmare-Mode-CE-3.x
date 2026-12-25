package com.itlesports.nightmaremode.mixin;

import btw.community.nightmaremode.NightmareMode;
import com.itlesports.nightmaremode.block.blocks.BlockComfyBed;
import com.itlesports.nightmaremode.util.NMFields;
import net.minecraft.server.MinecraftServer;
import net.minecraft.src.WorldServer;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.itlesports.nightmaremode.util.interfaces.EntityPlayerExt;
import com.itlesports.nightmaremode.util.interfaces.FoodStatsExt;
import net.minecraft.src.Entity;
import net.minecraft.src.EntityPlayerMP;
import net.minecraft.src.ServerConfigurationManager;
import net.minecraft.src.Teleporter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerConfigurationManager.class)
public class ServerConfigurationManagerMixin {
    @Inject(method = "respawnPlayer", at = @At("HEAD"))
    private void consumeComfyBed(EntityPlayerMP player, int dimension, boolean leavingEnd, CallbackInfoReturnable<EntityPlayerMP> cir) {
        if (leavingEnd || !BlockComfyBed.isBound(player)) return;
        int[] pos = player.getData(NightmareMode.COMFY_BED_POS);
        WorldServer world = MinecraftServer.getServer().worldServerForDimension(0);
        int x = pos[0], y = pos[1], z = pos[2];
        // load both sides of a possible chunk boundary before checking the pair
        world.getChunkProvider().loadChunk(x >> 4, z >> 4);
        int[] offset = BlockComfyBed.footBlockToHeadBlockMap[BlockComfyBed.getDirection(world.getBlockMetadata(x, y, z))];
        world.getChunkProvider().loadChunk((x - offset[0]) >> 4, (z - offset[1]) >> 4);
        if (!BlockComfyBed.isIntact(world, x, y, z)) {
            player.setSpawnChunk(null, false);
            player.setData(NightmareMode.COMFY_BED_POS, new int[]{0, -1, 0});
            return;
        }
        // the bed's neighbor update removes the foot before btw checks the forced spawn
        world.setBlockToAir(x, y, z);
        world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "step.cloth", 1.0F, 0.85F);
    }

    @Inject(method = "respawnPlayer", at = @At("RETURN"))
    private void forgetUsedBed(EntityPlayerMP oldPlayer, int dimension, boolean leavingEnd, CallbackInfoReturnable<EntityPlayerMP> cir) {
        EntityPlayerMP player = cir.getReturnValue();
        if (!leavingEnd && !MinecraftServer.getIsServer()
                && com.itlesports.nightmaremode.util.NMChristmasUtils.isChristmasActive()
                && player != null && player.worldObj != null && player.dimension == 0) {
            int count = 3 + player.worldObj.rand.nextInt(4);
            for (int i = 0; i < count; i++) {
                com.itlesports.nightmaremode.util.ChristmasPresentLoot.spawnFallingPresentNear(
                        player.worldObj, player.posX, player.posZ, 14, 64, 28, 76, player.worldObj.rand);
            }
        }
        if (leavingEnd || !BlockComfyBed.isBound(oldPlayer)) return;
        if (player.isSpawnForced() && oldPlayer.getBedLocation().equals(player.getBedLocation())) {
            player.setSpawnChunk(null, false);
        }
        player.setData(NightmareMode.COMFY_BED_POS, new int[]{0, -1, 0});
    }


    @Redirect(method = "transferEntityToWorld", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/Teleporter;placeInPortal(Lnet/minecraft/src/Entity;DDDF)V"))
    private void doNotGenerateNetherPortalForUnderworld(Teleporter instance, Entity d, double e, double f, double g, float v){
        if(d.dimension == NMFields.UNDERWORLD_DIMENSION) return;

        instance.placeInPortal(d,e,f,g,v);
    }

    @Inject(method = "playerLoggedIn", at = @At("TAIL"))
    private void sendFoodPacketToJoinedPlayer(EntityPlayerMP player, CallbackInfo ci){
        if (player instanceof EntityPlayerExt ext){
            ext.nightmareMode$setFoodMax(((FoodStatsExt)player.getFoodStats()).nightmareMode$getMaxFoodLevel());
        }
    }
    @Inject(method = "transferPlayerToDimension", at = @At("TAIL"))
    private void sendFoodPacketToDimensionChangedPlayer(EntityPlayerMP player, int dimensionID, CallbackInfo ci){
        if (player instanceof EntityPlayerExt ext){
            ext.nightmareMode$setFoodMax(((FoodStatsExt)player.getFoodStats()).nightmareMode$getMaxFoodLevel());
        }
    }
}
