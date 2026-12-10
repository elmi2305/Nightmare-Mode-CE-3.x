package com.itlesports.nightmaremode.mixin;

import api.world.data.DataEntry;
import api.world.data.DataSyncManager;
import btw.community.nightmaremode.NightmareMode;
import com.itlesports.nightmaremode.network.GlobalDataSync;
import com.itlesports.nightmaremode.world.SandboxRules;
import net.minecraft.src.EntityPlayerMP;
import net.minecraft.src.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.IOException;

@Mixin(value = DataSyncManager.class, remap = false)
public abstract class DataSyncManagerMixin {
    @Inject(method = "syncWorldDataToPlayer", at = @At("HEAD"), cancellable = true)
    private static void onlySyncProfileToSandbox(EntityPlayerMP player, DataEntry.WorldDataEntry<?> entry,
                                                  CallbackInfo ci) {
        if (entry == NightmareMode.JOURNEY_PROFILE && !player.capabilities.isCreativeMode
                && !SandboxRules.isSandbox(player.worldObj)) ci.cancel();
    }

    @Inject(method = "syncDataToPlayer", at = @At("HEAD"), cancellable = true)
    private static void sendGlobalDataWithinPacketLimit(EntityPlayerMP player, NBTTagCompound tag, String channel,
                                                        CallbackInfo ci) throws IOException {
        if (DataSyncManager.GLOBAL_WORLD_DATA_SYNC_CHANNEL.equals(channel)) {
            GlobalDataSync.send(player, tag);
            ci.cancel();
        }
    }
}
