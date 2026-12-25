package com.itlesports.nightmaremode;

import api.AddonHandler;
import api.BTWAddon;
import api.util.AddonSoundRegistryEntry;
import btw.client.network.packet.handler.CustomEntityPacketHandler;
import com.itlesports.nightmaremode.entity.EntityBloodAltar;
import com.itlesports.nightmaremode.entity.EntityCannonSnowball;
import com.itlesports.nightmaremode.entity.EntityChristmasOrnament;
import com.itlesports.nightmaremode.entity.EntityFallingPresent;
import com.itlesports.nightmaremode.entity.EntityGrapplingHook;
import com.itlesports.nightmaremode.entity.EntityHolidayProjectile;
import com.itlesports.nightmaremode.entity.EntityJellyBall;
import com.itlesports.nightmaremode.entity.EntitySnowglobe;
import com.itlesports.nightmaremode.entity.EntitySnowglobeCloud;
import com.itlesports.nightmaremode.entity.EntitySpecialSnowball;
import com.itlesports.nightmaremode.entity.EntitySuperXPBottle;
import com.itlesports.nightmaremode.util.ChristmasPresentRarity;
import com.itlesports.nightmaremode.entity.creepers.*;
import com.itlesports.nightmaremode.entity.underworld.*;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.api.ModInitializer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.src.Packet24MobSpawn;

import java.util.List;

import static com.itlesports.nightmaremode.util.NMFields.*;

public class NightmareModeAddon extends BTWAddon implements ModInitializer {
    private static NightmareModeAddon instance;

    public static final AddonSoundRegistryEntry NM_BOSS_MUSIC = new AddonSoundRegistryEntry("nightmare:nmBoss");
    public static final AddonSoundRegistryEntry NM_BLOODMOON = new AddonSoundRegistryEntry("nightmare:nmBloodmoon");
    public static final AddonSoundRegistryEntry NM_BLOODWITHER = new AddonSoundRegistryEntry("nightmare:nmWither");
    public static final AddonSoundRegistryEntry NM_CRACK = new AddonSoundRegistryEntry("nightmare:nmCrack");

    public NightmareModeAddon() {
        super();
    }

    @Override
    public void initialize() {
        AddonHandler.logMessage(this.getName() + " Version " + this.getVersionString() + " Initializing...");
        if (!MinecraftServer.getIsServer()) {
            postInitClient();
        }
    }

    public static NightmareModeAddon getInstance() {
        if (instance == null)
            instance = new NightmareModeAddon();
        return instance;
    }

    @Override
    public void onInitialize() {
        if(!MinecraftServer.getIsServer()){
            addPacketManagementForCustomEntities();
        }
    }

    @Environment(EnvType.CLIENT)
    private void postInitClient() {
        addPacketManagementForCustomEntities();
    }

    @Environment (EnvType.CLIENT)
    private static void addPacketManagementForCustomEntities() {
        CustomEntityPacketHandler.entryMap.put(PACKET_CREEPER_FIRE, (world, dataStream, packet) -> {
            EntityFireCreeper entityToSpawn = new EntityFireCreeper(world);
            Packet24MobSpawn mobSpawnPacket = new Packet24MobSpawn();
            mobSpawnPacket.readPacketData(dataStream);
            double var2 = (double) mobSpawnPacket.xPosition / 32.0;
            double var4 = (double) mobSpawnPacket.yPosition / 32.0;
            double var6 = (double) mobSpawnPacket.zPosition / 32.0;
            float var8 = (float) (mobSpawnPacket.yaw * 360) / 256.0f;
            float var9 = (float) (mobSpawnPacket.pitch * 360) / 256.0f;
            entityToSpawn.serverPosX = mobSpawnPacket.xPosition;
            entityToSpawn.serverPosY = mobSpawnPacket.yPosition;
            entityToSpawn.serverPosZ = mobSpawnPacket.zPosition;
            entityToSpawn.rotationYawHead = (float) (mobSpawnPacket.headYaw * 360) / 256.0f;
            entityToSpawn.entityId = mobSpawnPacket.entityId;
            entityToSpawn.setPositionAndRotation(var2, var4, var6, var8, var9);
            entityToSpawn.motionX = (float) mobSpawnPacket.velocityX / 8000.0f;
            entityToSpawn.motionY = (float) mobSpawnPacket.velocityY / 8000.0f;
            entityToSpawn.motionZ = (float) mobSpawnPacket.velocityZ / 8000.0f;
            List var14 = mobSpawnPacket.getMetadata();
            if (var14 != null) {
                entityToSpawn.getDataWatcher().updateWatchedObjectsFromList(var14);
            }
            int timeSinceIgnited = dataStream.readInt();
            entityToSpawn.setTimeSinceIgnited(timeSinceIgnited);
            return entityToSpawn;
        });
        CustomEntityPacketHandler.entryMap.put(PACKET_CREEPER_OBSIDIAN, (world, dataStream, packet) -> {
            EntityObsidianCreeper entityToSpawn = new EntityObsidianCreeper(world);
            Packet24MobSpawn mobSpawnPacket = new Packet24MobSpawn();
            mobSpawnPacket.readPacketData(dataStream);
            double var2 = (double) mobSpawnPacket.xPosition / 32.0;
            double var4 = (double) mobSpawnPacket.yPosition / 32.0;
            double var6 = (double) mobSpawnPacket.zPosition / 32.0;
            float var8 = (float) (mobSpawnPacket.yaw * 360) / 256.0f;
            float var9 = (float) (mobSpawnPacket.pitch * 360) / 256.0f;
            entityToSpawn.serverPosX = mobSpawnPacket.xPosition;
            entityToSpawn.serverPosY = mobSpawnPacket.yPosition;
            entityToSpawn.serverPosZ = mobSpawnPacket.zPosition;
            entityToSpawn.rotationYawHead = (float) (mobSpawnPacket.headYaw * 360) / 256.0f;
            entityToSpawn.entityId = mobSpawnPacket.entityId;
            entityToSpawn.setPositionAndRotation(var2, var4, var6, var8, var9);
            entityToSpawn.motionX = (float) mobSpawnPacket.velocityX / 8000.0f;
            entityToSpawn.motionY = (float) mobSpawnPacket.velocityY / 8000.0f;
            entityToSpawn.motionZ = (float) mobSpawnPacket.velocityZ / 8000.0f;
            List var14 = mobSpawnPacket.getMetadata();
            if (var14 != null) {
                entityToSpawn.getDataWatcher().updateWatchedObjectsFromList(var14);
            }
            int timeSinceIgnited = dataStream.readInt();
            entityToSpawn.setTimeSinceIgnited(timeSinceIgnited);
            return entityToSpawn;
        });
        CustomEntityPacketHandler.entryMap.put(PACKET_CREEPER_SUPERCRITICAL, (world, dataStream, packet) -> {
            EntityNitroCreeper entityToSpawn = new EntityNitroCreeper(world);
            Packet24MobSpawn mobSpawnPacket = new Packet24MobSpawn();
            mobSpawnPacket.readPacketData(dataStream);
            double var2 = (double) mobSpawnPacket.xPosition / 32.0;
            double var4 = (double) mobSpawnPacket.yPosition / 32.0;
            double var6 = (double) mobSpawnPacket.zPosition / 32.0;
            float var8 = (float) (mobSpawnPacket.yaw * 360) / 256.0f;
            float var9 = (float) (mobSpawnPacket.pitch * 360) / 256.0f;
            entityToSpawn.serverPosX = mobSpawnPacket.xPosition;
            entityToSpawn.serverPosY = mobSpawnPacket.yPosition;
            entityToSpawn.serverPosZ = mobSpawnPacket.zPosition;
            entityToSpawn.rotationYawHead = (float) (mobSpawnPacket.headYaw * 360) / 256.0f;
            entityToSpawn.entityId = mobSpawnPacket.entityId;
            entityToSpawn.setPositionAndRotation(var2, var4, var6, var8, var9);
            entityToSpawn.motionX = (float) mobSpawnPacket.velocityX / 8000.0f;
            entityToSpawn.motionY = (float) mobSpawnPacket.velocityY / 8000.0f;
            entityToSpawn.motionZ = (float) mobSpawnPacket.velocityZ / 8000.0f;
            List var14 = mobSpawnPacket.getMetadata();
            if (var14 != null) {
                entityToSpawn.getDataWatcher().updateWatchedObjectsFromList(var14);
            }
            int timeSinceIgnited = dataStream.readInt();
            entityToSpawn.setTimeSinceIgnited(timeSinceIgnited);
            return entityToSpawn;
        });
        CustomEntityPacketHandler.entryMap.put(PACKET_CREEPER_DUNG, (world, dataStream, packet) -> {
            EntityDungCreeper entityToSpawn = new EntityDungCreeper(world);
            Packet24MobSpawn mobSpawnPacket = new Packet24MobSpawn();
            mobSpawnPacket.readPacketData(dataStream);
            double var2 = (double) mobSpawnPacket.xPosition / 32.0;
            double var4 = (double) mobSpawnPacket.yPosition / 32.0;
            double var6 = (double) mobSpawnPacket.zPosition / 32.0;
            float var8 = (float) (mobSpawnPacket.yaw * 360) / 256.0f;
            float var9 = (float) (mobSpawnPacket.pitch * 360) / 256.0f;
            entityToSpawn.serverPosX = mobSpawnPacket.xPosition;
            entityToSpawn.serverPosY = mobSpawnPacket.yPosition;
            entityToSpawn.serverPosZ = mobSpawnPacket.zPosition;
            entityToSpawn.rotationYawHead = (float) (mobSpawnPacket.headYaw * 360) / 256.0f;
            entityToSpawn.entityId = mobSpawnPacket.entityId;
            entityToSpawn.setPositionAndRotation(var2, var4, var6, var8, var9);
            entityToSpawn.motionX = (float) mobSpawnPacket.velocityX / 8000.0f;
            entityToSpawn.motionY = (float) mobSpawnPacket.velocityY / 8000.0f;
            entityToSpawn.motionZ = (float) mobSpawnPacket.velocityZ / 8000.0f;
            List var14 = mobSpawnPacket.getMetadata();
            if (var14 != null) {
                entityToSpawn.getDataWatcher().updateWatchedObjectsFromList(var14);
            }
            int timeSinceIgnited = dataStream.readInt();
            entityToSpawn.setTimeSinceIgnited(timeSinceIgnited);
            return entityToSpawn;
        });
        CustomEntityPacketHandler.entryMap.put(PACKET_CREEPER_LIGHTNING, (world, dataStream, packet) -> {
            EntityLightningCreeper entityToSpawn = new EntityLightningCreeper(world);
            Packet24MobSpawn mobSpawnPacket = new Packet24MobSpawn();
            mobSpawnPacket.readPacketData(dataStream);
            double var2 = (double) mobSpawnPacket.xPosition / 32.0;
            double var4 = (double) mobSpawnPacket.yPosition / 32.0;
            double var6 = (double) mobSpawnPacket.zPosition / 32.0;
            float var8 = (float) (mobSpawnPacket.yaw * 360) / 256.0f;
            float var9 = (float) (mobSpawnPacket.pitch * 360) / 256.0f;
            entityToSpawn.serverPosX = mobSpawnPacket.xPosition;
            entityToSpawn.serverPosY = mobSpawnPacket.yPosition;
            entityToSpawn.serverPosZ = mobSpawnPacket.zPosition;
            entityToSpawn.rotationYawHead = (float) (mobSpawnPacket.headYaw * 360) / 256.0f;
            entityToSpawn.entityId = mobSpawnPacket.entityId;
            entityToSpawn.setPositionAndRotation(var2, var4, var6, var8, var9);
            entityToSpawn.motionX = (float) mobSpawnPacket.velocityX / 8000.0f;
            entityToSpawn.motionY = (float) mobSpawnPacket.velocityY / 8000.0f;
            entityToSpawn.motionZ = (float) mobSpawnPacket.velocityZ / 8000.0f;
            List var14 = mobSpawnPacket.getMetadata();
            if (var14 != null) {
                entityToSpawn.getDataWatcher().updateWatchedObjectsFromList(var14);
            }
            int timeSinceIgnited = dataStream.readInt();
            entityToSpawn.setTimeSinceIgnited(timeSinceIgnited);
            return entityToSpawn;
        });

        CustomEntityPacketHandler.entryMap.put(PACKET_CREEPER_FLOWER, (world, dataStream, packet) -> {
            FlowerCreeper entityToSpawn = new FlowerCreeper(world);
            Packet24MobSpawn mobSpawnPacket = new Packet24MobSpawn();
            mobSpawnPacket.readPacketData(dataStream);
            double var2 = (double) mobSpawnPacket.xPosition / 32.0;
            double var4 = (double) mobSpawnPacket.yPosition / 32.0;
            double var6 = (double) mobSpawnPacket.zPosition / 32.0;
            float var8 = (float) (mobSpawnPacket.yaw * 360) / 256.0f;
            float var9 = (float) (mobSpawnPacket.pitch * 360) / 256.0f;
            entityToSpawn.serverPosX = mobSpawnPacket.xPosition;
            entityToSpawn.serverPosY = mobSpawnPacket.yPosition;
            entityToSpawn.serverPosZ = mobSpawnPacket.zPosition;
            entityToSpawn.rotationYawHead = (float) (mobSpawnPacket.headYaw * 360) / 256.0f;
            entityToSpawn.entityId = mobSpawnPacket.entityId;
            entityToSpawn.setPositionAndRotation(var2, var4, var6, var8, var9);
            entityToSpawn.motionX = (float) mobSpawnPacket.velocityX / 8000.0f;
            entityToSpawn.motionY = (float) mobSpawnPacket.velocityY / 8000.0f;
            entityToSpawn.motionZ = (float) mobSpawnPacket.velocityZ / 8000.0f;
            List var14 = mobSpawnPacket.getMetadata();
            if (var14 != null) {
                entityToSpawn.getDataWatcher().updateWatchedObjectsFromList(var14);
            }
            int timeSinceIgnited = dataStream.readInt();
            entityToSpawn.setTimeSinceIgnited(timeSinceIgnited);
            return entityToSpawn;
        });
        CustomEntityPacketHandler.entryMap.put(PACKET_CREEPER_VOID, (world, dataStream, packet) -> {
            EntityVoidCreeper entityToSpawn = new EntityVoidCreeper(world);
            Packet24MobSpawn mobSpawnPacket = new Packet24MobSpawn();
            mobSpawnPacket.readPacketData(dataStream);
            double var2 = (double) mobSpawnPacket.xPosition / 32.0;
            double var4 = (double) mobSpawnPacket.yPosition / 32.0;
            double var6 = (double) mobSpawnPacket.zPosition / 32.0;
            float var8 = (float) (mobSpawnPacket.yaw * 360) / 256.0f;
            float var9 = (float) (mobSpawnPacket.pitch * 360) / 256.0f;
            entityToSpawn.serverPosX = mobSpawnPacket.xPosition;
            entityToSpawn.serverPosY = mobSpawnPacket.yPosition;
            entityToSpawn.serverPosZ = mobSpawnPacket.zPosition;
            entityToSpawn.rotationYawHead = (float) (mobSpawnPacket.headYaw * 360) / 256.0f;
            entityToSpawn.entityId = mobSpawnPacket.entityId;
            entityToSpawn.setPositionAndRotation(var2, var4, var6, var8, var9);
            entityToSpawn.motionX = (float) mobSpawnPacket.velocityX / 8000.0f;
            entityToSpawn.motionY = (float) mobSpawnPacket.velocityY / 8000.0f;
            entityToSpawn.motionZ = (float) mobSpawnPacket.velocityZ / 8000.0f;
            List var14 = mobSpawnPacket.getMetadata();
            if (var14 != null) {
                entityToSpawn.getDataWatcher().updateWatchedObjectsFromList(var14);
            }
            int timeSinceIgnited = dataStream.readInt();
            entityToSpawn.setTimeSinceIgnited(timeSinceIgnited);
            return entityToSpawn;
        });
        CustomEntityPacketHandler.entryMap.put(PACKET_CREEPER_GEL, (world, dataStream, packet) -> {
            EntityGelCreeper entityToSpawn = new EntityGelCreeper(world);
            Packet24MobSpawn mobSpawnPacket = new Packet24MobSpawn();
            mobSpawnPacket.readPacketData(dataStream);
            double var2 = (double) mobSpawnPacket.xPosition / 32.0;
            double var4 = (double) mobSpawnPacket.yPosition / 32.0;
            double var6 = (double) mobSpawnPacket.zPosition / 32.0;
            float var8 = (float) (mobSpawnPacket.yaw * 360) / 256.0f;
            float var9 = (float) (mobSpawnPacket.pitch * 360) / 256.0f;
            entityToSpawn.serverPosX = mobSpawnPacket.xPosition;
            entityToSpawn.serverPosY = mobSpawnPacket.yPosition;
            entityToSpawn.serverPosZ = mobSpawnPacket.zPosition;
            entityToSpawn.rotationYawHead = (float) (mobSpawnPacket.headYaw * 360) / 256.0f;
            entityToSpawn.entityId = mobSpawnPacket.entityId;
            entityToSpawn.setPositionAndRotation(var2, var4, var6, var8, var9);
            entityToSpawn.motionX = (float) mobSpawnPacket.velocityX / 8000.0f;
            entityToSpawn.motionY = (float) mobSpawnPacket.velocityY / 8000.0f;
            entityToSpawn.motionZ = (float) mobSpawnPacket.velocityZ / 8000.0f;
            List var14 = mobSpawnPacket.getMetadata();
            if (var14 != null) {
                entityToSpawn.getDataWatcher().updateWatchedObjectsFromList(var14);
            }
            int timeSinceIgnited = dataStream.readInt();
            entityToSpawn.setTimeSinceIgnited(timeSinceIgnited);
            return entityToSpawn;
        });
        CustomEntityPacketHandler.entryMap.put(PACKET_CREEPER_GLITCH, (world, dataStream, packet) -> {
            EntityGlitchCreeper entityToSpawn = new EntityGlitchCreeper(world);
            Packet24MobSpawn mobSpawnPacket = new Packet24MobSpawn();
            mobSpawnPacket.readPacketData(dataStream);
            double var2 = (double) mobSpawnPacket.xPosition / 32.0;
            double var4 = (double) mobSpawnPacket.yPosition / 32.0;
            double var6 = (double) mobSpawnPacket.zPosition / 32.0;
            float var8 = (float) (mobSpawnPacket.yaw * 360) / 256.0f;
            float var9 = (float) (mobSpawnPacket.pitch * 360) / 256.0f;
            entityToSpawn.serverPosX = mobSpawnPacket.xPosition;
            entityToSpawn.serverPosY = mobSpawnPacket.yPosition;
            entityToSpawn.serverPosZ = mobSpawnPacket.zPosition;
            entityToSpawn.rotationYawHead = (float) (mobSpawnPacket.headYaw * 360) / 256.0f;
            entityToSpawn.entityId = mobSpawnPacket.entityId;
            entityToSpawn.setPositionAndRotation(var2, var4, var6, var8, var9);
            entityToSpawn.motionX = (float) mobSpawnPacket.velocityX / 8000.0f;
            entityToSpawn.motionY = (float) mobSpawnPacket.velocityY / 8000.0f;
            entityToSpawn.motionZ = (float) mobSpawnPacket.velocityZ / 8000.0f;
            List var14 = mobSpawnPacket.getMetadata();
            if (var14 != null) {
                entityToSpawn.getDataWatcher().updateWatchedObjectsFromList(var14);
            }
            int timeSinceIgnited = dataStream.readInt();
            entityToSpawn.setTimeSinceIgnited(timeSinceIgnited);
            return entityToSpawn;
        });
        CustomEntityPacketHandler.entryMap.put(PACKET_SPORE, (world, dataStream, packet) -> {
            double radius = dataStream.readDouble();
            EntityPollenCloud entityToSpawn = new EntityPollenCloud(world, radius);
            Packet24MobSpawn mobSpawnPacket = new Packet24MobSpawn();
            mobSpawnPacket.readPacketData(dataStream);
            double var2 = (double) mobSpawnPacket.xPosition / 32.0;
            double var4 = (double) mobSpawnPacket.yPosition / 32.0;
            double var6 = (double) mobSpawnPacket.zPosition / 32.0;
            float var8 = (float) (mobSpawnPacket.yaw * 360) / 256.0f;
            float var9 = (float) (mobSpawnPacket.pitch * 360) / 256.0f;
            entityToSpawn.serverPosX = mobSpawnPacket.xPosition;
            entityToSpawn.serverPosY = mobSpawnPacket.yPosition;
            entityToSpawn.serverPosZ = mobSpawnPacket.zPosition;
            entityToSpawn.entityId = mobSpawnPacket.entityId;
            entityToSpawn.setPositionAndRotation(var2, var4, var6, var8, var9);
            entityToSpawn.motionX = (float) mobSpawnPacket.velocityX / 8000.0f;
            entityToSpawn.motionY = (float) mobSpawnPacket.velocityY / 8000.0f;
            entityToSpawn.motionZ = (float) mobSpawnPacket.velocityZ / 8000.0f;
            List var14 = mobSpawnPacket.getMetadata();
            if (var14 != null) {
                entityToSpawn.getDataWatcher().updateWatchedObjectsFromList(var14);
            }
            return entityToSpawn;
        });
        CustomEntityPacketHandler.entryMap.put(PACKET_BLACKHOLE, (world, dataStream, packet) -> {
            double radius = dataStream.readDouble();
            EntityBlackHole entityToSpawn = new EntityBlackHole(world, radius);
            Packet24MobSpawn mobSpawnPacket = new Packet24MobSpawn();
            mobSpawnPacket.readPacketData(dataStream);
            double var2 = (double) mobSpawnPacket.xPosition / 32.0;
            double var4 = (double) mobSpawnPacket.yPosition / 32.0;
            double var6 = (double) mobSpawnPacket.zPosition / 32.0;
            float var8 = (float) (mobSpawnPacket.yaw * 360) / 256.0f;
            float var9 = (float) (mobSpawnPacket.pitch * 360) / 256.0f;
            entityToSpawn.serverPosX = mobSpawnPacket.xPosition;
            entityToSpawn.serverPosY = mobSpawnPacket.yPosition;
            entityToSpawn.serverPosZ = mobSpawnPacket.zPosition;
            entityToSpawn.entityId = mobSpawnPacket.entityId;
            entityToSpawn.setPositionAndRotation(var2, var4, var6, var8, var9);
            entityToSpawn.motionX = (float) mobSpawnPacket.velocityX / 8000.0f;
            entityToSpawn.motionY = (float) mobSpawnPacket.velocityY / 8000.0f;
            entityToSpawn.motionZ = (float) mobSpawnPacket.velocityZ / 8000.0f;
            List var14 = mobSpawnPacket.getMetadata();
            if (var14 != null) {
                entityToSpawn.getDataWatcher().updateWatchedObjectsFromList(var14);
            }
            return entityToSpawn;
        });
        CustomEntityPacketHandler.entryMap.put(PACKET_BLOOD_ALTAR, (world, dataStream, packet) -> {
            EntityBloodAltar entityToSpawn = new EntityBloodAltar(world);
            Packet24MobSpawn mobSpawnPacket = new Packet24MobSpawn();
            mobSpawnPacket.readPacketData(dataStream);
            double var2 = (double) mobSpawnPacket.xPosition / 32.0;
            double var4 = (double) mobSpawnPacket.yPosition / 32.0;
            double var6 = (double) mobSpawnPacket.zPosition / 32.0;
            float var8 = (float) (mobSpawnPacket.yaw * 360) / 256.0f;
            float var9 = (float) (mobSpawnPacket.pitch * 360) / 256.0f;
            entityToSpawn.serverPosX = mobSpawnPacket.xPosition;
            entityToSpawn.serverPosY = mobSpawnPacket.yPosition;
            entityToSpawn.serverPosZ = mobSpawnPacket.zPosition;
            entityToSpawn.entityId = mobSpawnPacket.entityId;
            entityToSpawn.setPositionAndRotation(var2, var4, var6, var8, var9);
            entityToSpawn.motionX = (float) mobSpawnPacket.velocityX / 8000.0f;
            entityToSpawn.motionY = (float) mobSpawnPacket.velocityY / 8000.0f;
            entityToSpawn.motionZ = (float) mobSpawnPacket.velocityZ / 8000.0f;
            List var14 = mobSpawnPacket.getMetadata();
            if (var14 != null) {
                entityToSpawn.getDataWatcher().updateWatchedObjectsFromList(var14);
            }
            return entityToSpawn;
        });
        CustomEntityPacketHandler.entryMap.put(PACKET_RITUAL_ENTITY, (world, dataStream, packet) -> {
            EntityRitualPortal entityToSpawn = new EntityRitualPortal(world);
            Packet24MobSpawn mobSpawnPacket = new Packet24MobSpawn();
            mobSpawnPacket.readPacketData(dataStream);
            double var2 = (double) mobSpawnPacket.xPosition / 32.0;
            double var4 = (double) mobSpawnPacket.yPosition / 32.0;
            double var6 = (double) mobSpawnPacket.zPosition / 32.0;
            float var8 = (float) (mobSpawnPacket.yaw * 360) / 256.0f;
            float var9 = (float) (mobSpawnPacket.pitch * 360) / 256.0f;
            entityToSpawn.serverPosX = mobSpawnPacket.xPosition;
            entityToSpawn.serverPosY = mobSpawnPacket.yPosition;
            entityToSpawn.serverPosZ = mobSpawnPacket.zPosition;
            entityToSpawn.entityId = mobSpawnPacket.entityId;
            entityToSpawn.setPositionAndRotation(var2, var4, var6, var8, var9);
            entityToSpawn.motionX = (float) mobSpawnPacket.velocityX / 8000.0f;
            entityToSpawn.motionY = (float) mobSpawnPacket.velocityY / 8000.0f;
            entityToSpawn.motionZ = (float) mobSpawnPacket.velocityZ / 8000.0f;
            List var14 = mobSpawnPacket.getMetadata();
            if (var14 != null) {
                entityToSpawn.getDataWatcher().updateWatchedObjectsFromList(var14);
            }
            return entityToSpawn;
        });

        CustomEntityPacketHandler.entryMap.put(PACKET_RIFT, (world, dataStream, packet) -> {
            EntityRift entityToSpawn = new EntityRift(world);
            Packet24MobSpawn mobSpawnPacket = new Packet24MobSpawn();
            mobSpawnPacket.readPacketData(dataStream);
            double var2 = (double) mobSpawnPacket.xPosition / 32.0;
            double var4 = (double) mobSpawnPacket.yPosition / 32.0;
            double var6 = (double) mobSpawnPacket.zPosition / 32.0;
            float var8 = (float) (mobSpawnPacket.yaw * 360) / 256.0f;
            float var9 = (float) (mobSpawnPacket.pitch * 360) / 256.0f;
            entityToSpawn.serverPosX = mobSpawnPacket.xPosition;
            entityToSpawn.serverPosY = mobSpawnPacket.yPosition;
            entityToSpawn.serverPosZ = mobSpawnPacket.zPosition;
            entityToSpawn.entityId = mobSpawnPacket.entityId;
            entityToSpawn.setPositionAndRotation(var2, var4, var6, var8, var9);
            entityToSpawn.motionX = (float) mobSpawnPacket.velocityX / 8000.0f;
            entityToSpawn.motionY = (float) mobSpawnPacket.velocityY / 8000.0f;
            entityToSpawn.motionZ = (float) mobSpawnPacket.velocityZ / 8000.0f;
            List var14 = mobSpawnPacket.getMetadata();
            if (var14 != null) {
                entityToSpawn.getDataWatcher().updateWatchedObjectsFromList(var14);
            }
            return entityToSpawn;
        });

        CustomEntityPacketHandler.entryMap.put(PACKET_FALLING_PRESENT, (world, dataStream, packet) -> {
            double x = dataStream.readDouble();
            double y = dataStream.readDouble();
            double z = dataStream.readDouble();
            int rarityId = dataStream.readByte() & 0xFF;
            float fallSpeed = dataStream.readFloat();
            EntityFallingPresent entity = new EntityFallingPresent(world, x, y, z, ChristmasPresentRarity.fromId(rarityId), fallSpeed);
            entity.serverPosX = net.minecraft.src.MathHelper.floor_double(x * 32.0D);
            entity.serverPosY = net.minecraft.src.MathHelper.floor_double(y * 32.0D);
            entity.serverPosZ = net.minecraft.src.MathHelper.floor_double(z * 32.0D);
            return entity;
        });

        CustomEntityPacketHandler.entryMap.put(PACKET_JELLY_BALL, (world, dataStream, packet) -> {
            double x = dataStream.readDouble();
            double y = dataStream.readDouble();
            double z = dataStream.readDouble();
            double mx = dataStream.readDouble();
            double my = dataStream.readDouble();
            double mz = dataStream.readDouble();
            int colorMeta = dataStream.readByte() & 0xFF;
            EntityJellyBall entity = new EntityJellyBall(world, x, y, z, colorMeta);
            entity.serverPosX = net.minecraft.src.MathHelper.floor_double(x * 32.0D);
            entity.serverPosY = net.minecraft.src.MathHelper.floor_double(y * 32.0D);
            entity.serverPosZ = net.minecraft.src.MathHelper.floor_double(z * 32.0D);
            entity.motionX = mx;
            entity.motionY = my;
            entity.motionZ = mz;
            return entity;
        });

        CustomEntityPacketHandler.entryMap.put(PACKET_ORNAMENT, (world, dataStream, packet) -> {
            double x = dataStream.readDouble();
            double y = dataStream.readDouble();
            double z = dataStream.readDouble();
            double mx = dataStream.readDouble();
            double my = dataStream.readDouble();
            double mz = dataStream.readDouble();
            int type = dataStream.readByte() & 0xFF;
            EntityChristmasOrnament entity = new EntityChristmasOrnament(world, x, y, z, type);
            entity.serverPosX = net.minecraft.src.MathHelper.floor_double(x * 32.0D);
            entity.serverPosY = net.minecraft.src.MathHelper.floor_double(y * 32.0D);
            entity.serverPosZ = net.minecraft.src.MathHelper.floor_double(z * 32.0D);
            entity.motionX = mx;
            entity.motionY = my;
            entity.motionZ = mz;
            return entity;
        });

        CustomEntityPacketHandler.entryMap.put(PACKET_SPECIAL_SNOWBALL, (world, dataStream, packet) -> {
            double x = dataStream.readDouble();
            double y = dataStream.readDouble();
            double z = dataStream.readDouble();
            double mx = dataStream.readDouble();
            double my = dataStream.readDouble();
            double mz = dataStream.readDouble();
            int type = dataStream.readByte() & 0xFF;
            EntitySpecialSnowball entity = new EntitySpecialSnowball(world, x, y, z, type);
            entity.serverPosX = net.minecraft.src.MathHelper.floor_double(x * 32.0D);
            entity.serverPosY = net.minecraft.src.MathHelper.floor_double(y * 32.0D);
            entity.serverPosZ = net.minecraft.src.MathHelper.floor_double(z * 32.0D);
            entity.motionX = mx;
            entity.motionY = my;
            entity.motionZ = mz;
            return entity;
        });

        CustomEntityPacketHandler.entryMap.put(PACKET_SNOWGLOBE, (world, dataStream, packet) -> {
            double x = dataStream.readDouble();
            double y = dataStream.readDouble();
            double z = dataStream.readDouble();
            double mx = dataStream.readDouble();
            double my = dataStream.readDouble();
            double mz = dataStream.readDouble();
            int variant = dataStream.readByte() & 0xFF;
            EntitySnowglobe entity = new EntitySnowglobe(world, x, y, z, variant);
            entity.serverPosX = net.minecraft.src.MathHelper.floor_double(x * 32.0D);
            entity.serverPosY = net.minecraft.src.MathHelper.floor_double(y * 32.0D);
            entity.serverPosZ = net.minecraft.src.MathHelper.floor_double(z * 32.0D);
            entity.motionX = mx;
            entity.motionY = my;
            entity.motionZ = mz;
            return entity;
        });

        CustomEntityPacketHandler.entryMap.put(PACKET_SNOWGLOBE_CLOUD, (world, dataStream, packet) -> {
            double radius = dataStream.readDouble();
            int variant = dataStream.readByte() & 0xFF;
            EntitySnowglobeCloud entityToSpawn = new EntitySnowglobeCloud(world, radius, variant);
            Packet24MobSpawn mobSpawnPacket = new Packet24MobSpawn();
            mobSpawnPacket.readPacketData(dataStream);
            double var2 = (double) mobSpawnPacket.xPosition / 32.0;
            double var4 = (double) mobSpawnPacket.yPosition / 32.0;
            double var6 = (double) mobSpawnPacket.zPosition / 32.0;
            float var8 = (float) (mobSpawnPacket.yaw * 360) / 256.0f;
            float var9 = (float) (mobSpawnPacket.pitch * 360) / 256.0f;
            entityToSpawn.serverPosX = mobSpawnPacket.xPosition;
            entityToSpawn.serverPosY = mobSpawnPacket.yPosition;
            entityToSpawn.serverPosZ = mobSpawnPacket.zPosition;
            entityToSpawn.entityId = mobSpawnPacket.entityId;
            entityToSpawn.setPositionAndRotation(var2, var4, var6, var8, var9);
            List var14 = mobSpawnPacket.getMetadata();
            if (var14 != null) {
                entityToSpawn.getDataWatcher().updateWatchedObjectsFromList(var14);
            }
            return entityToSpawn;
        });

        CustomEntityPacketHandler.entryMap.put(PACKET_HOLIDAY_PROJ, (world, dataStream, packet) -> {
            double x = dataStream.readDouble();
            double y = dataStream.readDouble();
            double z = dataStream.readDouble();
            double mx = dataStream.readDouble();
            double my = dataStream.readDouble();
            double mz = dataStream.readDouble();
            int type = dataStream.readByte() & 0xFF;
            EntityHolidayProjectile entity = new EntityHolidayProjectile(world, x, y, z, type);
            entity.serverPosX = net.minecraft.src.MathHelper.floor_double(x * 32.0D);
            entity.serverPosY = net.minecraft.src.MathHelper.floor_double(y * 32.0D);
            entity.serverPosZ = net.minecraft.src.MathHelper.floor_double(z * 32.0D);
            entity.motionX = mx;
            entity.motionY = my;
            entity.motionZ = mz;
            return entity;
        });

        CustomEntityPacketHandler.entryMap.put(PACKET_GRAPPLING_HOOK, (world, dataStream, packet) -> {
            double x = dataStream.readDouble();
            double y = dataStream.readDouble();
            double z = dataStream.readDouble();
            double mx = dataStream.readDouble();
            double my = dataStream.readDouble();
            double mz = dataStream.readDouble();
            int ownerId = dataStream.readInt();
            EntityGrapplingHook entity = new EntityGrapplingHook(world, x, y, z, ownerId);
            entity.serverPosX = net.minecraft.src.MathHelper.floor_double(x * 32.0D);
            entity.serverPosY = net.minecraft.src.MathHelper.floor_double(y * 32.0D);
            entity.serverPosZ = net.minecraft.src.MathHelper.floor_double(z * 32.0D);
            entity.motionX = mx;
            entity.motionY = my;
            entity.motionZ = mz;
            return entity;
        });

        CustomEntityPacketHandler.entryMap.put(PACKET_CANNON_SNOWBALL, (world, dataStream, packet) -> {
            double x = dataStream.readDouble();
            double y = dataStream.readDouble();
            double z = dataStream.readDouble();
            double mx = dataStream.readDouble();
            double my = dataStream.readDouble();
            double mz = dataStream.readDouble();
            EntityCannonSnowball entity = new EntityCannonSnowball(world, x, y, z);
            entity.serverPosX = net.minecraft.src.MathHelper.floor_double(x * 32.0D);
            entity.serverPosY = net.minecraft.src.MathHelper.floor_double(y * 32.0D);
            entity.serverPosZ = net.minecraft.src.MathHelper.floor_double(z * 32.0D);
            entity.motionX = mx;
            entity.motionY = my;
            entity.motionZ = mz;
            return entity;
        });

        CustomEntityPacketHandler.entryMap.put(PACKET_SUPER_XP, (world, dataStream, packet) -> {
            double x = dataStream.readDouble();
            double y = dataStream.readDouble();
            double z = dataStream.readDouble();
            double mx = dataStream.readDouble();
            double my = dataStream.readDouble();
            double mz = dataStream.readDouble();
            EntitySuperXPBottle entity = new EntitySuperXPBottle(world, x, y, z);
            entity.serverPosX = net.minecraft.src.MathHelper.floor_double(x * 32.0D);
            entity.serverPosY = net.minecraft.src.MathHelper.floor_double(y * 32.0D);
            entity.serverPosZ = net.minecraft.src.MathHelper.floor_double(z * 32.0D);
            entity.motionX = mx;
            entity.motionY = my;
            entity.motionZ = mz;
            return entity;
        });
    }
}