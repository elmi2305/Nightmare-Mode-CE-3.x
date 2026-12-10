package com.itlesports.nightmaremode.mixin;

import com.itlesports.nightmaremode.mixin.interfaces.TeleporterAccess;
import com.itlesports.nightmaremode.util.NMFields;
import com.itlesports.nightmaremode.util.NMRespawn;
import btw.util.hardcorespawn.HardcoreSpawnUtils;
import com.itlesports.nightmaremode.util.NetherRecall;
import com.itlesports.nightmaremode.util.NetherPostProgress;
import com.itlesports.nightmaremode.util.interfaces.PhaseTransitEntity;
import com.itlesports.nightmaremode.util.interfaces.NetherPortalRespawnPlayer;
import net.minecraft.src.NBTTagCompound;
import com.itlesports.nightmaremode.util.NetherItemHelper;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.util.interfaces.EntityPlayerExt;
import com.itlesports.nightmaremode.util.interfaces.FoodStatsExt;
import com.itlesports.nightmaremode.world.JourneyProfile;
import com.itlesports.nightmaremode.world.PhasePortalData;
import com.itlesports.nightmaremode.world.PhasePortalManager;
import net.minecraft.src.Entity;
import net.minecraft.src.EntityPlayerMP;
import net.minecraft.src.ItemStack;
import net.minecraft.src.Block;
import net.minecraft.src.MathHelper;
import net.minecraft.src.ServerConfigurationManager;
import net.minecraft.src.Teleporter;
import net.minecraft.src.WorldServer;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerConfigurationManager.class)
public class ServerConfigurationManagerMixin {
    @Inject(method = "initializeConnectionToPlayer", at = @At("HEAD"))
    private void announceBalanceBeforeLogin(net.minecraft.src.INetworkManager connection, EntityPlayerMP player, CallbackInfo ci) {
        connection.addToSendQueue(new net.minecraft.src.Packet250CustomPayload(com.itlesports.nightmaremode.world.BalanceProfile.CHANNEL,
                com.itlesports.nightmaremode.world.BalanceProfile.wireProfile()));
    }
    @Unique private final java.util.Map<EntityPlayerMP, ItemStack> pendingRecalls = new java.util.IdentityHashMap<>();
    @Unique private long deathWorldTime;

    @Unique
    private static NBTTagCompound getNetherDeathPortal(EntityPlayerMP player) {
        return player.worldObj.provider.dimensionId == -1
                ? ((NetherPortalRespawnPlayer)player).nm$getLastOverworldPortal() : null;
    }

    @Redirect(method = "respawnPlayer", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/src/EntityPlayerMP;hasRespawnCoordinates()Z"))
    private boolean preferOverworldPortalAfterNetherDeath(EntityPlayerMP player, EntityPlayerMP oldPlayer,
                                                          int defaultDimension, boolean leavingEnd) {
        return (leavingEnd || defaultDimension != 0 || getNetherDeathPortal(player) == null)
                && player.hasRespawnCoordinates();
    }

    @Redirect(method = "respawnPlayer", at = @At(value = "INVOKE", target = "Lbtw/util/hardcorespawn/HardcoreSpawnUtils;handleHardcoreSpawn(Lnet/minecraft/server/MinecraftServer;Lnet/minecraft/src/EntityPlayerMP;Lnet/minecraft/src/EntityPlayerMP;)V"))
    private void respawnAroundDeathLocation(MinecraftServer server, EntityPlayerMP oldPlayer, EntityPlayerMP newPlayer) {
        NBTTagCompound portal = getNetherDeathPortal(oldPlayer);
        if (portal != null && newPlayer.worldObj.provider.dimensionId == 0) {
            newPlayer.setLocationAndAngles(portal.getDouble("X"), portal.getDouble("Y"), portal.getDouble("Z"),
                    portal.getFloat("Yaw"), 0.0F);
            newPlayer.timeUntilPortal = newPlayer.getPortalCooldown();
            newPlayer.setSpawnChunk(oldPlayer.getBedLocation(), oldPlayer.isSpawnForced(), oldPlayer.spawnDimension);
            ++newPlayer.deathCount;
            newPlayer.lastDeathDimension = -1;
            newPlayer.lastDeathLocationX = MathHelper.floor_double(oldPlayer.posX);
            newPlayer.lastDeathLocationY = MathHelper.floor_double(oldPlayer.boundingBox.minY);
            newPlayer.lastDeathLocationZ = MathHelper.floor_double(oldPlayer.posZ);
            return;
        }
        if (NMRespawn.returnsToSpawn(oldPlayer)) {
            HardcoreSpawnUtils.handleHardcoreSpawn(server, oldPlayer, newPlayer);
            return;
        }
        NMRespawn.runWithDeathOrigin(oldPlayer, newPlayer,
                () -> HardcoreSpawnUtils.handleHardcoreSpawn(server, oldPlayer, newPlayer));
    }

    @Redirect(method = "respawnPlayer", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/src/EntityPlayerMP;getValidatedRespawnCoordinates(Lnet/minecraft/src/World;Lnet/minecraft/src/ChunkCoordinates;)Lapi/world/BeaconStatus;"))
    private api.world.BeaconStatus validateOuterDeathAnchor(EntityPlayerMP player, net.minecraft.src.World world,
                                                           net.minecraft.src.ChunkCoordinates coordinates) {
        api.world.BeaconStatus status = player.getValidatedRespawnCoordinates(world, coordinates);
        // a valid non-forced spawn is already checked against the steel beacon's spawn-anchor effect.
        return NMRespawn.returnsToSpawn(player) && player.isSpawnForced()
                ? api.world.BeaconStatus.INVALID : status;
    }

    @Inject(method = "respawnPlayer", at = @At("HEAD"))
    private void rememberDeathWorldTime(EntityPlayerMP oldPlayer, int dimension, boolean leavingEnd,
                                        CallbackInfoReturnable<EntityPlayerMP> cir) {
        if (!leavingEnd) deathWorldTime = MinecraftServer.getServer().worldServerForDimension(0).getWorldTime();
    }

    @Inject(method = "respawnPlayer", at = @At("RETURN"))
    private void setMorningAfterDeath(EntityPlayerMP oldPlayer, int dimension, boolean leavingEnd,
                                      CallbackInfoReturnable<EntityPlayerMP> cir) {
        if (leavingEnd) return;
        EntityPlayerMP respawned = cir.getReturnValue();
        if (com.itlesports.nightmaremode.util.NMUtils.getWorldProgress() != NMFields.PREHARDMODE
                && !com.itlesports.nightmaremode.world.BalanceProfile.isCombatEasy()) {
            for (ItemStack stack : oldPlayer.inventory.mainInventory) {
                if (stack != null && stack.itemID == NMItems.skillBook.itemID) {
                    ItemStack retained = stack.copy();
                    if (!respawned.inventory.addItemStackToInventory(retained)) respawned.dropPlayerItem(retained);
                }
            }
        }
        com.itlesports.nightmaremode.util.NMInventoryLocks.relocateSkillBooks(respawned);
        respawned.inventoryContainer.detectAndSendChanges();
        WorldServer world = MinecraftServer.getServer().worldServerForDimension(0);
        long time = world.getWorldTime();
        world.setWorldTime(NMRespawn.getRespawnTime(deathWorldTime, time,
                JourneyProfile.getOrCreate(world).deaths));
    }


    @Inject(method = "transferEntityToWorld", at = @At("HEAD"), cancellable = true)
    private void transferPhaseEntityToWorld(Entity entity, int sourceDimension, WorldServer sourceWorld,
                                            WorldServer destinationWorld, CallbackInfo ci) {
        PhasePortalData.Endpoint phaseTarget = PhasePortalManager.getTransferTarget();
        NBTTagCompound recall = NetherRecall.getTransferTarget();
        if (phaseTarget == null && recall == null) return;

        // vanilla skips placement entirely when the source is the end.
        // phase portals have an explicit destination, so bypass its coordinate scaling,
        // end-return handling, and portal generation for every source dimension.
        double x = recall != null ? recall.getDouble("X") : phaseTarget.x + (phaseTarget.axis == 0 ? 1.0D : 0.5D);
        double y = recall != null ? recall.getDouble("Y") : phaseTarget.y + 0.1D;
        double z = recall != null ? recall.getDouble("Z") : phaseTarget.z + (phaseTarget.axis == 1 ? 1.0D : 0.5D);
        int chunkX = MathHelper.floor_double(x / 16.0D);
        int chunkZ = MathHelper.floor_double(z / 16.0D);

        destinationWorld.theChunkProviderServer.loadChunk(chunkX, chunkZ);
        destinationWorld.addChunkRangeToCheckForUnloadList(chunkX - 9, chunkZ - 9, chunkX + 9, chunkZ + 9);
        entity.setLocationAndAngles(x, y, z, recall != null ? recall.getFloat("Yaw") : entity.rotationYaw,
                recall != null ? recall.getFloat("Pitch") : entity.rotationPitch);
        entity.motionX = 0.0D;
        entity.motionY = 0.0D;
        entity.motionZ = 0.0D;

        if (entity.isEntityAlive()) {
            destinationWorld.spawnEntityInWorld(entity);
            destinationWorld.updateEntityWithOptionalForce(entity, false);
        }
        entity.setWorld(destinationWorld);
        ci.cancel();
    }

    @Redirect(method = "transferEntityToWorld", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/Teleporter;placeInPortal(Lnet/minecraft/src/Entity;DDDF)V"))
    private void doNotGenerateNetherPortalForUnderworld(Teleporter instance, Entity d, double e, double f, double g, float v){
        if(d.dimension == NMFields.UNDERWORLD_DIMENSION) return;
        if (d.dimension == -1) {
            if (!instance.placeInExistingPortal(d, e, f, g, v)) {
                this.createNetherArrivalPlatform(instance, d);
            }
            return;
        }

        instance.placeInPortal(d,e,f,g,v);
    }

    @Unique
    private void createNetherArrivalPlatform(Teleporter teleporter, Entity entity) {
        int centerX = MathHelper.floor_double(entity.posX);
        int platformY = Math.max(1, Math.min(MathHelper.floor_double(entity.posY) - 1,
                ((TeleporterAccess)teleporter).getWorld().getActualHeight() - 4));
        int centerZ = MathHelper.floor_double(entity.posZ);
        WorldServer world = ((TeleporterAccess)teleporter).getWorld();

        for (int cx = (centerX - 34) >> 4; cx <= (centerX + 34) >> 4; cx++) {
            for (int cz = (centerZ - 34) >> 4; cz <= (centerZ + 34) >> 4; cz++) {
                world.theChunkProviderServer.loadChunk(cx, cz);
            }
        }
        int[] arrival = com.itlesports.nightmaremode.util.NetherArrivalSearch.find(world, centerX, platformY + 1, centerZ);
        if (arrival != null) {
            centerX = arrival[0];
            platformY = arrival[1];
            centerZ = arrival[2];
        }

        for (int x = centerX - 2; x <= centerX + 2; ++x) {
            for (int z = centerZ - 2; z <= centerZ + 2; ++z) {
                if (arrival == null) world.setBlock(x, platformY, z, Block.netherrack.blockID, 0, 2);
                for (int y = platformY + 1; y <= platformY + 3; ++y) {
                    world.setBlockToAir(x, y, z);
                }
            }
        }
        entity.setLocationAndAngles(centerX + 0.5D, platformY + 1.0D, centerZ + 0.5D,
                entity.rotationYaw, entity.rotationPitch);
        entity.motionX = 0.0D;
        entity.motionY = 0.0D;
        entity.motionZ = 0.0D;
    }

    @Inject(method = "transferPlayerToDimension", at = @At("HEAD"), cancellable = true)
    private void incinerateInventoryOnNetherEntry(EntityPlayerMP player, int dimensionID, CallbackInfo ci) {
        if (NetherRecall.getTransferTarget() == null && PhasePortalManager.getTransferTarget() == null
                && ((PhaseTransitEntity)player).nm$mustLeavePhasePortal()) {
            ci.cancel();
            return;
        }
        if (PhasePortalManager.getTransferTarget() != null || NetherRecall.getTransferTarget() != null) return;
        if (player.dimension != 0 || dimensionID != -1) {
            return;
        }
        if ((NetherPostProgress.completedTiers(player) & 1) != 0) {
            this.pendingRecalls.remove(player);
            return;
        }
        this.pendingRecalls.put(player, NetherRecall.create(player));
        for (int slot = 0; slot < player.inventory.mainInventory.length; ++slot) {
            ItemStack stack = player.inventory.mainInventory[slot];
            if (stack != null && !NetherItemHelper.survivesNetherEntry(stack, player)) {
                player.inventory.mainInventory[slot] = new ItemStack(NMItems.ash);
            }
        }
        player.inventory.onInventoryChanged();
    }

    @Inject(method = "playerLoggedIn", at = @At("TAIL"))
    private void sendFoodPacketToJoinedPlayer(EntityPlayerMP player, CallbackInfo ci){
        if (!player.worldObj.isRemote) {
            com.itlesports.nightmaremode.skill.NMSkillNodes.refreshSlabItems();
            JourneyProfile profile = JourneyProfile.getOrCreate(player.worldObj);
            profile.joins++;
            com.itlesports.nightmaremode.world.SandboxRules.recordSurvivalInventory(player);
            com.itlesports.nightmaremode.world.SandboxRules.inheritSkills(player);
            com.itlesports.nightmaremode.util.EasyCombatStarter.giveBook(player);
            profile.recordSkillState(player, player.worldObj);
            player.worldObj.setData(btw.community.nightmaremode.NightmareMode.JOURNEY_PROFILE, profile);
        }
        if (player instanceof EntityPlayerExt ext){
            ext.nightmareMode$setFoodMax(((FoodStatsExt)player.getFoodStats()).nightmareMode$getMaxFoodLevel());
        }
    }
    @Inject(method = "transferPlayerToDimension", at = @At("TAIL"))
    private void sendFoodPacketToDimensionChangedPlayer(EntityPlayerMP player, int dimensionID, CallbackInfo ci){
        player.playerNetServerHandler.sendPacketToPlayer(new net.minecraft.src.Packet43Experience(
                player.experience, player.experienceTotal, player.experienceLevel));
        ItemStack recall = this.pendingRecalls.remove(player);
        if (recall != null && player.dimension == -1) {
            recall.getTagCompound().setLong("Expires", System.currentTimeMillis() + 15000L);
            int slot = player.inventory.currentItem;
            ItemStack displaced = player.inventory.mainInventory[slot];
            player.inventory.mainInventory[slot] = recall;
            if (displaced != null && !player.inventory.addItemStackToInventory(displaced)) player.dropPlayerItem(displaced);
            player.inventory.onInventoryChanged();
            player.inventoryContainer.detectAndSendChanges();
        }
        if (player instanceof EntityPlayerExt ext){
            ext.nightmareMode$setFoodMax(((FoodStatsExt)player.getFoodStats()).nightmareMode$getMaxFoodLevel());
        }
    }
}
