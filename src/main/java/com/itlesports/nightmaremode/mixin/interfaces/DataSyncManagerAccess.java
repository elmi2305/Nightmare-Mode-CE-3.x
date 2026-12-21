package com.itlesports.nightmaremode.mixin.interfaces;

import api.world.data.DataEntry;
import api.world.data.DataSyncManager;
import net.minecraft.src.EntityPlayer;
import net.minecraft.src.EntityPlayerMP;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = DataSyncManager.class, remap = false)
public interface DataSyncManagerAccess {
    @Invoker("syncPlayerDataToPlayer")
    static void nm$syncPlayerData(EntityPlayerMP recipient, EntityPlayer owner, DataEntry.PlayerDataEntry<?> entry) {
        throw new AssertionError();
    }
}
