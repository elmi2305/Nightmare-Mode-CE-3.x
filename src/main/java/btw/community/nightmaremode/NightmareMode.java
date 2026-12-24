package btw.community.nightmaremode;

import api.AddonHandler;
import api.BTWAddon;
import api.config.AddonConfig;
import api.world.BiomeDecoratorBase;
import api.world.data.DataEntry;
import api.world.data.DataProvider;
import btw.block.BTWBlocks;
import com.itlesports.nightmaremode.achievements.NMAchievements;
import com.itlesports.nightmaremode.block.NMBlocks;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.item.NMTags;
import com.itlesports.nightmaremode.mixin.interfaces.EntityRendererAccessor;
import com.itlesports.nightmaremode.mixin.interfaces.MapGenStructureIOAccess;
import com.itlesports.nightmaremode.network.SteelLockerNet;
import com.itlesports.nightmaremode.network.PollutionVisualNet;
import com.itlesports.nightmaremode.network.PortalOpeningNet;
import com.itlesports.nightmaremode.network.StorageColorNet;
import com.itlesports.nightmaremode.skill.NMSkillNodes;
import com.itlesports.nightmaremode.skill.SkillNet;
import com.itlesports.nightmaremode.util.CarcassHarvestNet;
import com.itlesports.nightmaremode.skill.SkillTreeData;
import com.itlesports.nightmaremode.skill.WorldSkillData;
import com.itlesports.nightmaremode.world.BalanceProfile;
import com.itlesports.nightmaremode.world.ChunkLoaderData;
import com.itlesports.nightmaremode.world.JourneyProfile;
import com.itlesports.nightmaremode.worldgen.JourneyBiome;
import com.itlesports.nightmaremode.tpa.TPACommand;
import com.itlesports.nightmaremode.underworld.BiomeGenUnderworld;
import com.itlesports.nightmaremode.underworld.poi.scatteredfeatures.utils.StructureScatteredFeatureStartUnderworld;
import com.itlesports.nightmaremode.util.*;
import com.itlesports.nightmaremode.util.command.*;
import com.itlesports.nightmaremode.util.elements.LogSettings;
import com.itlesports.nightmaremode.util.interfaces.AddonConfigExtender;
import com.itlesports.nightmaremode.util.interfaces.EntityPlayerExt;
import com.itlesports.nightmaremode.util.interfaces.IHorseTamingClient;
import com.itlesports.nightmaremode.util.interfaces.IPlayerDirectionTracker;
import com.itlesports.nightmaremode.world.PhasePortalData;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;
import net.minecraft.src.*;

import java.io.*;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class NightmareMode extends BTWAddon {

    private static NightmareMode instance;


    // dev
    public static boolean devMode = false;
    public static boolean disableFatigue = false;
    public static boolean benchmarkPerformance = false;
    public static boolean enableLightingFix = true;
    public static volatile double MSPT = 0.0;
    public static boolean showBetaOverlay = true;
    public static String betaEnvironmentLine = "Open Beta";
    public static String betaBuildLine = "Build v1.000";
    public static String betaBuildLineDifficulty = BalanceProfile.journeyName(BalanceProfile.active());
    public static String betaDateLine = LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM d, uuuu"));
    public static boolean allSkillsUnlocked = false;
    public static boolean alwaysShowRewards = false;
    public static boolean unlockSkillsWithClick = false;
    public static boolean fullInventoryCapacity = false;
    public static boolean lockDownCreative = true;
    public static boolean spawnKnowledgeBooksInStructures = false;


    // world gen
    public WorldGenerator lavaPillowGenThirdStrata;
    public WorldGenerator silverfishGenFirstStrata;
    public WorldGenerator silverfishGenSecondStrata;
    public WorldGenerator silverfishGenThirdStrata;

    public WorldGenerator steelOreGenExposedToAir;
    public WorldGenerator steelOreGen;
    public WorldGenerator nickelOreGen;
    public WorldGenerator lithiumOreGen;
    public WorldGenerator potashOreGen;
    public WorldGenerator crystalPocketGen;

    // events
    public static boolean scaryEvents = true;
    public static boolean isBloodMoon;
    public static boolean isEclipse;
    public int activeEventsInt;

    // misc
    public boolean canAccessMenu = true;
    public double NITE_MULTIPLIER = 1;
    public static int worldState;
    public static float[] skyColors;

    // configs
    public static boolean testEasyPollution;
    public static boolean testEasyHungerDrain;
    public static boolean testEasyOreQuantities;
    public static boolean testEasyDurability;
    public static Boolean shouldShowDateTimer;
    public static Boolean shouldShowRealTimer;
    public static Boolean bloodmoonColors;
    public static Boolean crimson;
    public static Boolean bloodmare;
    public static Boolean totalEclipse;
    public static Boolean buffedSquids;
    public static Boolean evolvedMobs;
    public static Boolean magicMonsters;
    public static Boolean noHit;
    public static Boolean perfectStart;
    public static Boolean nite;
    public static final boolean noSkybases = true;
    public static Boolean unkillableMobs;
    public static Boolean potionParticles;
    public static Boolean moreVariants;
    public static Boolean shouldDisplayFishingAnnouncements;
    public static Boolean isAprilFools;
    public static Boolean aprilFoolsRendering;
    public static Boolean extraArmor;
    public static Boolean darkStormyNightmare;
    public static Boolean birthdayBash;
    public static Boolean fullBright;
    public static Boolean fastVillagers;
    public static Boolean bloodMoonHelper;
    private boolean griefLogging;
    public static boolean renderFancyClouds;
    public static boolean renderVignette;

    private LogSettings logSettings;


    public NightmareMode(){
        super();
    }


    public boolean wasConfigModified;
    public void modifyConfigProperty(String propertyName, Object newValue, AddonConfig config, boolean shouldAlert) {

        ((AddonConfigExtender)(Object)config).nightmareMode$modifyProperty(propertyName,newValue);
        wasConfigModified = shouldAlert;
    }

    public static void saveDevConfigProperty(String propertyName, boolean value) {
        if (!showBetaOverlay) return;
        NightmareMode addon = getInstance();
        if (addon.addonConfig != null) {
            addon.modifyConfigProperty(propertyName, value, addon.addonConfig, false);
        }
    }




    @Override
    public String getModID() {
        return NMFields.modID;
    }

    public static NightmareMode getInstance() {
        if (instance == null) {
            instance = new NightmareMode();
        }
        instance.modID = NMFields.modID;
        return instance;
    }

    @Override
    public void postSetup() {
        float multiplier = 2f;
        NMItems.bloodPickaxe.addCustomEfficiencyMultiplier(multiplier);
        NMItems.bloodAxe.addCustomEfficiencyMultiplier(multiplier);
        NMItems.bloodHoe.addCustomEfficiencyMultiplier(multiplier);
        NMItems.bloodShovel.addCustomEfficiencyMultiplier(multiplier);


        super.postSetup();
    }

    @Override
    public void postInitialize() {
        super.postInitialize();
    }

    public static int getCurrentStackSize(World world) {
        return world.getData(NightmareMode.DRAGON_DEFEATED) ? 32 : 16;
    }
    public static void syncItemStackSizesToProgress(World world) {
        int size = getCurrentStackSize(world);
        NMUtils.setItemStackSizes(size);

        for (Object obj : MinecraftServer.getServer().getConfigurationManager().playerEntityList) {
            if (obj instanceof EntityPlayerMP player) {
                sendStackSizeSyncPacket(player, size);
            }
        }
    }
    private void setLogging(boolean b, int level){
        this.griefLogging = b;
        this.logSettings = new LogSettings(level);
    }
    public LogSettings getLogSettings(){
        return this.logSettings;
    }
    public boolean isGriefLogging(){
        return this.griefLogging;
    }

    private static final File griefLogFile = new File("nmGriefLog.txt");

    public static void appendLogLine(String text) {
        try {
            if (!griefLogFile.exists()) {
                File parent = griefLogFile.getParentFile();
                if (parent != null && !parent.exists()) {
                    parent.mkdirs();
                }
                griefLogFile.createNewFile();
            }

            ZonedDateTime now = ZonedDateTime.now();

            String timestamp = now.format(
                    DateTimeFormatter.ofPattern("d.M.yyyy | HH:mm:ss z")
            );

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(griefLogFile, true))) {
                writer.write("[" + timestamp + "] " + text);
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void initialize() {
        AddonHandler.logMessage(this.getName() + " Version " + this.getVersionString() + " Initializing...");
        if (!MinecraftServer.getIsServer()) {
            // server to client
            initClientPacketInfo();
        } else{
            // client to server
            initServerPacketInfo();
            AddonHandler.registerCommand(new TPACommand(), false);
        }
        AddonHandler.registerCommand(new com.itlesports.nightmaremode.util.command.ReloadSkillsCommand(), false);
        AddonHandler.registerCommand(new WorldStateCommand(), false);
        AddonHandler.registerCommand(new EventCommand(), false);
        AddonHandler.registerCommand(new ScaryCommand(), false);
        AddonHandler.registerCommand(new DayCommand(), false);
        AddonHandler.registerCommand(new NightCommand(), false);
        AddonHandler.registerCommand(new RevertEventTimeCommand(), false);
        AddonHandler.registerCommand(new WarpCommand(), false);
        for (String name : com.itlesports.nightmaremode.util.command.TestEasyBalanceCommand.NAMES) {
            AddonHandler.registerCommand(new com.itlesports.nightmaremode.util.command.TestEasyBalanceCommand(name), false);
        }
        if (showBetaOverlay) {
            AddonHandler.registerCommand(new com.itlesports.nightmaremode.util.command.TestJourneySettingsCommand(true), false);
            AddonHandler.registerCommand(new com.itlesports.nightmaremode.util.command.TestJourneySettingsCommand(false), false);
            for (String name : TestToolsCommand.NAMES) {
                AddonHandler.registerCommand(new TestToolsCommand(name), false);
            }
        }
        if (devMode || showBetaOverlay) {
            AddonHandler.registerCommand(new WitherStructureCommand(), false);
            AddonHandler.registerCommand(new ToggleSandboxCommand(), false);
        }

        NMBlocks.initNightmareBlocks();
        NMItems.runItemInit();
        OldNMInitializer.initBeaconEffects();
        NMEntityMapper.createModEntityMappings();
        NMEntityMapper.createTileEntityMappings();
        OldNMInitializer.initNightmareRecipes();

        NMTags.initTags();
        NMSkillNodes.initialize();
        OldNMInitializer.miscInit();
        NMAchievements.initialize();
        OldNMInitializer.manipulateAchievements();

        OldNMInitializer.runItemPostInit();
        OldNMInitializer.runDevModePostInit();
        OldNMInitializer.initNightmareTrades();
        OldNMInitializer.initMobSpawning();


        NMInitializer.initIFHYRecipes();

        NMInitializer.miscInit();
        NMInitializer.manipulateAchievements();


        NMInitializer.initNightmareTrades();
        NMInitializer.initMobSpawning();



        SteelLockerNet.register(this);
        PollutionVisualNet.register(this);
        StorageColorNet.register(this);
        com.itlesports.nightmaremode.network.HammerAnvilNet.register(this);
        com.itlesports.nightmaremode.network.SkylightSync.register(this);
        com.itlesports.nightmaremode.network.GlobalDataSync.register(this);
        com.itlesports.nightmaremode.network.ScaryEventNet.register(this);
        com.itlesports.nightmaremode.network.TesterSettingsNet.register(this);
        com.itlesports.nightmaremode.network.FishingNet.register(this);


        this.lavaPillowGenThirdStrata = new WorldGenMinable(BTWBlocks.lavaPillow.blockID, 10);
        this.silverfishGenFirstStrata = new WorldGenMinable(BTWBlocks.infestedStone.blockID, 8);
        this.silverfishGenSecondStrata = new WorldGenMinable(BTWBlocks.infestedMidStrataStone.blockID, 8);
        this.silverfishGenThirdStrata = new WorldGenMinable(BTWBlocks.infestedDeepStrataStone.blockID, 16);
        this.steelOreGenExposedToAir = new WorldGenMinable(NMBlocks.steelOre.blockID,6).setNeedsAirExposure();
        this.steelOreGen = new WorldGenMinable(NMBlocks.steelOre.blockID,6);
        this.nickelOreGen = new WorldGenMinable(NMBlocks.nickelOre.blockID, 7);
        this.lithiumOreGen = new WorldGenMinable(NMBlocks.lithiumOre.blockID, 8);
        this.potashOreGen = new WorldGenMinable(NMBlocks.potashOre.blockID, 5);
        this.crystalPocketGen = new WorldGenMinable(NMBlocks.crystalPocket.blockID, 5);

//        BiomeGenBase.biomeList[24] = new BiomeGenBlightlands(24).setBiomeName("UnderworldPlains").setMinMaxHeight(1.1F, 1.4F);
//        BiomeGenBase.biomeList[25] = new BiomeGenHighlands(25).setBiomeName("UnderworldDesert").setMinMaxHeight(1.9F, 2.1F).setDisableRain();
//        BiomeGenBase.biomeList[26] = new BiomeGenFlowerFields(26).setBiomeName("UnderworldFlowerFields").setMinMaxHeight(-0.1F, 0.1F).setDisableRain();


//        System.out.println("DEBUGGING IN NIGTHMAREMODE.JAVA");
//        BiomeGenBase.biomeList[24] = BiomeGenUnderworld.flowerFields;

        BiomeGenBase.biomeList[24] = BiomeGenUnderworld.blightlands;
        BiomeGenBase.biomeList[25] = BiomeGenUnderworld.highlands;
        BiomeGenBase.biomeList[26] = BiomeGenUnderworld.flowerFields;
        BiomeGenBase.biomeList[27] = BiomeGenUnderworld.shadowRealm;
        BiomeGenBase.biomeList[28] = BiomeGenUnderworld.underHell;
        MapGenStructureIOAccess.invokeFunctionB(StructureScatteredFeatureStartUnderworld.class, "nmTemple");
    }

    @Environment(EnvType.SERVER)
    private void initServerPacketInfo(){
        // client sending player's held direction to the server
        AddonHandler.registerPacketHandler("nm|Dir", (packet, player) -> {
            try (DataInputStream data = new DataInputStream(new ByteArrayInputStream(packet.data))) {
                byte dirOrdinal = data.readByte();

                EnumFacing direction = dirOrdinal >= 0 ? EnumFacing.values()[dirOrdinal] : null;

                if (player instanceof IPlayerDirectionTracker) {
                    ((IPlayerDirectionTracker) player).nm$setHeldDirectionServer(direction);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        });

        // client skill GUI sending click packet to player
        AddonHandler.registerPacketHandler(SkillNet.UNLOCK_CHANNEL, (packet, player) -> {
            if (player instanceof EntityPlayerMP playerMP) {
                SkillNet.handleUnlockRequest(packet.data, playerMP);
            }
        });

        AddonHandler.registerPacketHandler(CarcassHarvestNet.CHANNEL, (packet, player) -> {
            if (player instanceof EntityPlayerMP playerMP) {
                CarcassHarvestNet.handle(packet.data, playerMP);
            }
        });
        AddonHandler.registerPacketHandler(EnderArmorNet.CHANNEL, (packet, player) -> {
            if (player instanceof EntityPlayerMP playerMP) EnderArmorNet.handle(playerMP);
        });


    }

    @Override
    public boolean serverCustomPacketReceived(NetServerHandler handler, Packet250CustomPayload packet) {
        if (SkillNet.UNLOCK_CHANNEL.equals(packet.channel) && handler != null && handler.playerEntity != null) {
            SkillNet.handleUnlockRequest(packet.data, handler.playerEntity);
            return true;
        }
        if (CarcassHarvestNet.CHANNEL.equals(packet.channel) && handler != null && handler.playerEntity != null) {
            CarcassHarvestNet.handle(packet.data, handler.playerEntity);
            return true;
        }
        if (EnderArmorNet.CHANNEL.equals(packet.channel) && handler != null && handler.playerEntity != null) {
            EnderArmorNet.handle(handler.playerEntity);
            return true;
        }
        return super.serverCustomPacketReceived(handler, packet);
    }

    @Environment(EnvType.CLIENT)
    private void initClientPacketInfo() {
        AddonHandler.registerPacketHandler(SkillNet.CELEBRATE_CHANNEL, (packet, player) -> {
            if (player.worldObj.isRemote) SkillNet.celebrate(packet.data);
        });
        AddonHandler.registerPacketHandler(PortalOpeningNet.CHANNEL, (packet, player) -> {
            if (player.worldObj.isRemote) PortalOpeningNet.receive(player.worldObj, packet.data);
        });

        // world state packet handler
        AddonHandler.registerPacketHandler("nm|stat", (packet, player) -> {
            DataInputStream dataStream = new DataInputStream(new ByteArrayInputStream(packet.data));
            int worldState = -1;
            try {
                worldState = dataStream.readInt();
            } catch (IOException e) {
                e.printStackTrace();
            }
            if (worldState != -1) {
                NightmareMode.worldState = worldState;
            }
        });

        // bloodmoon eclipse sync
        AddonHandler.registerPacketHandler("nm|BMEC", (packet, player) -> {
            DataInputStream dataStream = new DataInputStream(new ByteArrayInputStream(packet.data));
            try {
                isBloodMoon = dataStream.readBoolean();
                isEclipse = dataStream.readBoolean();
            } catch (IOException e) {
                e.printStackTrace();
            }
            Minecraft mc = Minecraft.getMinecraft();
            if (mc != null && mc.entityRenderer != null) {
                ((EntityRendererAccessor) mc.entityRenderer).nightmaremode$updateLightmap(1.0f);
            }
        });
        // stacksize sync
        AddonHandler.registerPacketHandler("nm|stacksize", (packet, player) -> {
            DataInputStream dataStream = new DataInputStream(new ByteArrayInputStream(packet.data));
            try {
                int newSize = dataStream.readInt();
                NMUtils.setItemStackSizes(newSize);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });

        // the direction the horse desires
        AddonHandler.registerPacketHandler("nm|HorseDir", (packet, player) -> {
            DataInputStream dataStream = new DataInputStream(new ByteArrayInputStream(packet.data));
            try {
                int horseId = dataStream.readInt();
                byte directionOrdinal = dataStream.readByte();

                Minecraft mc = Minecraft.getMinecraft();
                if (mc != null && mc.theWorld != null) {
                    Entity entity = mc.theWorld.getEntityByID(horseId);
                    if (entity instanceof EntityHorse) {
                        ((IHorseTamingClient) entity).nm$setRequiredDirection(directionOrdinal);
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        });



        // horse progress (for the GUI to draw)
        AddonHandler.registerPacketHandler("nm|HorseProg", (packet, player) -> {
            DataInputStream in = new DataInputStream(new ByteArrayInputStream(packet.data));
            try {
                int horseId = in.readInt();
                int progress = in.readInt();

                Entity e = Minecraft.getMinecraft().theWorld.getEntityByID(horseId);
                if (e instanceof EntityHorse && e instanceof IHorseTamingClient) {
                    ((IHorseTamingClient) e).nm$setTamingProgress(progress);
                }
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        });
        // the current held direction by the player (horse minigame)
        AddonHandler.registerPacketHandler("nm|Dir", (packet, player) -> {
            try (DataInputStream data = new DataInputStream(new ByteArrayInputStream(packet.data))) {
                byte dirOrdinal = data.readByte();

                EnumFacing direction = dirOrdinal >= 0 ? EnumFacing.values()[dirOrdinal] : null;

                if (player instanceof IPlayerDirectionTracker) {
                    ((IPlayerDirectionTracker) player).nm$setHeldDirectionServer(direction);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        });

        // server sending active events to client
        AddonHandler.registerPacketHandler("nm|events", (packet, player) -> {
            DataInputStream dataStream = new DataInputStream(new ByteArrayInputStream(packet.data));
            try {
                getInstance().activeEventsInt = dataStream.readInt();
            } catch (IOException e) {
                e.printStackTrace();
            }
        });

        AddonHandler.registerPacketHandler("nm|fear", (packet, player) -> {
            try (DataInputStream data = new DataInputStream(new ByteArrayInputStream(packet.data))) {
                float fear = data.readFloat();
                if (player instanceof EntityPlayerExt) {
                    ((EntityPlayerExt) player).nightmareMode$setFear(fear);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
        AddonHandler.registerPacketHandler("nm|blink", (packet, player) -> {
            try (DataInputStream data = new DataInputStream(new ByteArrayInputStream(packet.data))) {
                int blink = data.readInt();
                if (player instanceof EntityPlayerExt) {
                    ((EntityPlayerExt) player).nightmareMode$setBlinkLength(blink);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
        AddonHandler.registerPacketHandler("nm|heartC", (packet, player) -> {
            try (DataInputStream data = new DataInputStream(new ByteArrayInputStream(packet.data))) {
                int heartCrackingLength = data.readInt();
                if (player instanceof EntityPlayerExt) {
                    ((EntityPlayerExt) player).nightmareMode$setHeartCrack(heartCrackingLength);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
        AddonHandler.registerPacketHandler("nm|foodstat", (packet, player) -> {
            try (DataInputStream data = new DataInputStream(new ByteArrayInputStream(packet.data))) {
                int foodMax = data.readInt();
                if (player instanceof EntityPlayerExt) {
                    ((EntityPlayerExt) player).nightmareMode$setFoodMax(foodMax);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
        // song
        AddonHandler.registerPacketHandler("nm|music", (packet, player) -> {

            try (DataInputStream data = new DataInputStream(new ByteArrayInputStream(packet.data))) {
                String soundID = data.readUTF();
                NMUtils.forcePlayMusic(soundID, true);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
        // server telling the client that the nether needs an update
        AddonHandler.registerPacketHandler("nm|nUpd8", (packet, player) -> {
            if (player.dimension == -1) {
                player.worldObj.provider.generateLightBrightnessTable();
            }
        });
    }


    private static Packet250CustomPayload createHorseProgressPacket(int horseId, int progress) {
        ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
        DataOutputStream dataStream = new DataOutputStream(byteStream);

        try {
            dataStream.writeInt(horseId);
            dataStream.writeInt(progress);
        } catch (IOException e) {
            e.printStackTrace();
        }

        return new Packet250CustomPayload("nm|HorseProg", byteStream.toByteArray());
    }

    private static Packet250CustomPayload createEventPacket(int eventID) {
        ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
        DataOutputStream dataStream = new DataOutputStream(byteStream);

        try {
            dataStream.writeInt(eventID);
        } catch (IOException e) {
            e.printStackTrace();
        }

        return new Packet250CustomPayload("nm|events", byteStream.toByteArray());
    }

    public static void sendHorseProgressToAll(EntityHorse horse, int progress) {
        Packet250CustomPayload packet = createHorseProgressPacket(horse.entityId, progress);
        for (Object playerObj : MinecraftServer.getServer().getConfigurationManager().playerEntityList) {
            if (playerObj instanceof EntityPlayerMP player && player.ridingEntity instanceof EntityHorse) {
                if (player.getDistanceSqToEntity(horse) < 8 * 8) {
                    player.playerNetServerHandler.sendPacketToPlayer(packet);
                }
            }
        }
    }
    public static void sendHorseProgressToPlayer(EntityHorse horse, int progress, EntityPlayer p) {
        Packet250CustomPayload packet = createHorseProgressPacket(horse.entityId, progress);
        if (p instanceof EntityPlayerMP player && player.ridingEntity instanceof EntityHorse) {
            player.playerNetServerHandler.sendPacketToPlayer(packet);
        }
    }

    public static void sendEventsPacketToAll(int eventID) {
        Packet250CustomPayload packet = createEventPacket(eventID);
        for (Object playerObj : MinecraftServer.getServer().getConfigurationManager().playerEntityList) {
            if (playerObj instanceof EntityPlayerMP player) {
                player.playerNetServerHandler.sendPacketToPlayer(packet);
            }
        }
    }


    private static Packet250CustomPayload createWorldStatePacket() {
        ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
        DataOutputStream dataStream = new DataOutputStream(byteStream);

        try {
            dataStream.writeInt(NightmareMode.worldState);
        } catch (Exception var4) {
            var4.printStackTrace();
        }

        return new Packet250CustomPayload("nm|stat", byteStream.toByteArray());
    }

    private static Packet250CustomPayload createNetherChangePacket() {
        ByteArrayOutputStream byteStream = new ByteArrayOutputStream();

        return new Packet250CustomPayload("nm|nUpd8", byteStream.toByteArray());
    }
    private static Packet250CustomPayload createSongPacket(String soundId) {
        ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
        DataOutputStream dataStream = new DataOutputStream(byteStream);

        try {
            dataStream.writeUTF(soundId);
        } catch (Exception var4) {
            var4.printStackTrace();
        }

        return new Packet250CustomPayload("nm|music", byteStream.toByteArray());
    }
    public static void sendSongToAll(String sourceId) {
        Packet250CustomPayload packet = createSongPacket(sourceId);
        for (Object playerObj : MinecraftServer.getServer().getConfigurationManager().playerEntityList) {
            if (playerObj instanceof EntityPlayerMP player) {
                player.playerNetServerHandler.sendPacketToPlayer(packet);
            }
        }
    }

    public static void sendSongToPlayer(String sourceId, EntityPlayerMP player) {
        Packet250CustomPayload packet = createSongPacket(sourceId);

        player.playerNetServerHandler.sendPacketToPlayer(packet);
    }



    private static Packet250CustomPayload createMoonAndSunEventPacket(){
        ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
        DataOutputStream dataStream = new DataOutputStream(byteStream);

        try {
            dataStream.writeBoolean(isBloodMoon);
            dataStream.writeBoolean(isEclipse);
        } catch (Exception var4) {
            var4.printStackTrace();
        }

        return new Packet250CustomPayload("nm|BMEC", byteStream.toByteArray());
    }


    public static void setEclipse(boolean par1){
        isEclipse = par1;
    }
    public static void setBloodmoon(boolean par1){
        isBloodMoon = par1;
    }

    public static void sendWorldStateToAllPlayers() {
        MinecraftServer server = MinecraftServer.getServer();
        if (server == null || server.getConfigurationManager() == null) return;
        Packet250CustomPayload packet = createWorldStatePacket();
        for (Object player : server.getConfigurationManager().playerEntityList) {
            if (player instanceof EntityPlayerMP) {
                ((EntityPlayerMP) player).playerNetServerHandler.sendPacketToPlayer(packet);
            }
        }
    }
    public static void sendMoonAndSunEventsToAllPlayers() {
        MinecraftServer server = MinecraftServer.getServer();
        if (server == null || server.getConfigurationManager() == null) return;
        Packet250CustomPayload packet = createMoonAndSunEventPacket();
        for (Object player : server.getConfigurationManager().playerEntityList) {
            if (player instanceof EntityPlayerMP) {
                ((EntityPlayerMP) player).playerNetServerHandler.sendPacketToPlayer(packet);
            }
        }
    }

    public static void sendNetherLightmapUpdateToClients() {
        MinecraftServer server = MinecraftServer.getServer();
        if (server == null || server.getConfigurationManager() == null) return;
        Packet250CustomPayload packet = createNetherChangePacket();
        for (Object player : server.getConfigurationManager().playerEntityList) {
            if (player instanceof EntityPlayerMP) {
                ((EntityPlayerMP) player).playerNetServerHandler.sendPacketToPlayer(packet);
            }
        }
    }





    public static void sendHorseDirectionToAll(EntityHorse horse, EnumFacing direction) {
        Packet250CustomPayload packet = createHorseDirectionPacket(horse.entityId, (byte) direction.ordinal());
        for (Object playerObj : MinecraftServer.getServer().getConfigurationManager().playerEntityList) {
            if (playerObj instanceof EntityPlayerMP player && player.ridingEntity instanceof EntityHorse) {
                if (player.getDistanceSqToEntity(horse) < 8 * 8) {
                    player.playerNetServerHandler.sendPacketToPlayer(packet);
                }
            }
        }
    }
    public static void sendHorseDirectionToPlayer(EntityHorse horse, EnumFacing direction, EntityPlayer p) {
        Packet250CustomPayload packet = createHorseDirectionPacket(horse.entityId, (byte) direction.ordinal());
        if (p instanceof EntityPlayerMP player && player.ridingEntity instanceof EntityHorse) {
            player.playerNetServerHandler.sendPacketToPlayer(packet);
        }
    }
    private static Packet250CustomPayload createHorseDirectionPacket(int horseId, byte directionOrdinal) {
        ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
        DataOutputStream dataStream = new DataOutputStream(byteStream);

        try {
            dataStream.writeInt(horseId);
            dataStream.writeByte(directionOrdinal); // send as byte
        } catch (IOException e) {
            e.printStackTrace();
        }

        return new Packet250CustomPayload("nm|HorseDir", byteStream.toByteArray());
    }
    public static void sendDirectionUpdate(EnumFacing direction) {
        ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
        DataOutputStream dataStream = new DataOutputStream(byteStream);

        try {
            // Match the server's read expectations: just send a single byte (-1 = none)
            dataStream.writeByte(direction == null ? -1 : direction.ordinal());
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Use the constructor that automatically sets data and length properly
        Packet250CustomPayload packet = new Packet250CustomPayload("nm|Dir", byteStream.toByteArray());

        // Send to the server
//        System.out.println("Sending nm|Dir packet, dir=" + direction);
        // DEBUG: packet does successfully get sent, and interpreted properly here. whether it arrives at the destination is unknown
        Minecraft.getMinecraft().thePlayer.sendQueue.addToSendQueue(packet);
//        Minecraft.getMinecraft().getNetHandler().addToSendQueue(packet);
    }

    public static void sendTargetFearToClient(EntityPlayerMP player, float target){
        ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
        DataOutputStream dataStream = new DataOutputStream(byteStream);
        try {
            dataStream.writeFloat(target);
        } catch (IOException e) {
            e.printStackTrace();
        }

        Packet250CustomPayload packet = new Packet250CustomPayload("nm|fear", byteStream.toByteArray());
        player.playerNetServerHandler.sendPacketToPlayer(packet);
    }

    public static void sendBlinkDurationToClient(EntityPlayerMP player, int target){
        ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
        DataOutputStream dataStream = new DataOutputStream(byteStream);
        try {
            dataStream.writeInt(target);
        } catch (IOException e) {
            e.printStackTrace();
        }

        Packet250CustomPayload packet = new Packet250CustomPayload("nm|blink", byteStream.toByteArray());
        player.playerNetServerHandler.sendPacketToPlayer(packet);
    }
    public static void sendHeartCrackingToPlayer(EntityPlayerMP player, int target){
        ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
        DataOutputStream dataStream = new DataOutputStream(byteStream);
        try {
            dataStream.writeInt(target);
        } catch (IOException e) {
            e.printStackTrace();
        }

        Packet250CustomPayload packet = new Packet250CustomPayload("nm|heartC", byteStream.toByteArray());
        player.playerNetServerHandler.sendPacketToPlayer(packet);
    }
    public static void sendFoodToClient(EntityPlayerMP player, int target){
        ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
        DataOutputStream dataStream = new DataOutputStream(byteStream);
        try {
            dataStream.writeInt(target);
        } catch (IOException e) {
            e.printStackTrace();
        }

        Packet250CustomPayload packet = new Packet250CustomPayload("nm|foodstat", byteStream.toByteArray());
        player.playerNetServerHandler.sendPacketToPlayer(packet);
    }


    @Override
    public void serverPlayerConnectionInitialized(NetServerHandler serverHandler, EntityPlayerMP playerMP) {
        sendWorldStateToClient(serverHandler);
        Packet250CustomPayload onJoinPacket = new Packet250CustomPayload("nm|onJoin", new byte[0]);
        serverHandler.sendPacketToPlayer(onJoinPacket);
        syncItemStackSizesToProgress(playerMP.worldObj);
    }

    public static void sendStackSizeSyncPacket(EntityPlayerMP player, int size) {
        ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
        DataOutputStream dataStream = new DataOutputStream(byteStream);
        try {
            dataStream.writeInt(size);
        } catch (IOException e) {
            e.printStackTrace();
        }
        Packet250CustomPayload packet = new Packet250CustomPayload("nm|stacksize", byteStream.toByteArray());
        player.playerNetServerHandler.sendPacketToPlayer(packet);
    }

    private static void sendWorldStateToClient(NetServerHandler serverHandler) {
        Packet250CustomPayload packet = createWorldStatePacket();
        serverHandler.sendPacketToPlayer(packet);
    }

    public static void setNiteMultiplier(double par1){
        if (instance != null) {
            instance.NITE_MULTIPLIER = par1;
        }
    }






    public static final DataEntry.WorldDataEntry<Long> PORTAL_TIME =
            DataProvider.getBuilder(Long.class)
                    .name("PortalTime")
                    .defaultSupplier(() -> 0L)
                    .readNBT(nbt -> nbt.getLong("PortalTime"))
                    .writeNBT((nbt, v) -> nbt.setLong("PortalTime", v))
                    .global()
                    .build();

    public static final DataEntry.WorldDataEntry<Boolean> DRAGON_DEFEATED =
            DataProvider.getBuilder(Boolean.class)
                    .name("DragonDefeated")
                    .defaultSupplier(() -> false)
                    .readNBT(nbt -> nbt.getBoolean("DragonDefeated"))
                    .writeNBT((nbt, v) -> nbt.setBoolean("DragonDefeated", v))
                    .global()
                    .build();

    /** Save metadata for the Journey Mode recent-world title card and collection catalog. */
    public static final DataEntry.WorldDataEntry<JourneyProfile> JOURNEY_PROFILE =
            DataProvider.getBuilder(JourneyProfile.class)
                    .name(JourneyProfile.TAG)
                    .defaultSupplier(JourneyProfile::missing)
                    .readNBT(JourneyProfile::read)
                    .writeNBT((nbt, profile) -> profile.write(nbt))
                    .global()
                    .sync()
                    .build();

    public static final DataEntry.WorldDataEntry<ChunkLoaderData> CHUNK_LOADERS =
            DataProvider.getBuilder(ChunkLoaderData.class)
                    .name("ChunkLoaders")
                    .defaultSupplier(ChunkLoaderData::new)
                    .readNBT(ChunkLoaderData::readFromNBT)
                    .writeNBT(ChunkLoaderData::writeToNBT)
                    .global()
                    .build();

    public static final DataEntry.WorldDataEntry<PhasePortalData> PHASE_PORTALS =
            DataProvider.getBuilder(PhasePortalData.class)
                    .name("PhasePortals")
                    .defaultSupplier(PhasePortalData::new)
                    .readNBT(PhasePortalData::readFromNBT)
                    .writeNBT(PhasePortalData::writeToNBT)
                    .global()
                    .build();

    public static final DataEntry.PlayerDataEntry<Long> APPLE_COOLDOWN =
            DataProvider.getBuilder(Long.class)
                    .name("AppleCooldown")
                    .defaultSupplier(() -> 0L)
                    .readNBT(nbt -> nbt.getLong("AppleCooldown"))
                    .writeNBT((nbt, v) -> nbt.setLong("AppleCooldown", v))
                    .player()
                    .syncPlayer()
                    .buildPlayer();

    public static final DataEntry.PlayerDataEntry<Double> SANITY =
            DataProvider.getBuilder(Double.class)
                    .name("Sanity")
                    .defaultSupplier(() -> 0D)
                    .readNBT(nbt -> nbt.getDouble("Sanity"))
                    .writeNBT((nbt, v) -> nbt.setDouble("Sanity", v))
                    .player()
                    .syncPlayer()
                    .buildPlayer();

    public static final DataEntry.PlayerDataEntry<Integer> THIRST =
            DataProvider.getBuilder(Integer.class)
                    .name("nmThirst")
                    .defaultSupplier(() -> 100)
                    .readNBT(nbt -> nbt.hasKey("nmThirst") ? Math.max(0, Math.min(100, nbt.getInteger("nmThirst"))) : 100)
                    .writeNBT((nbt, value) -> nbt.setInteger("nmThirst", value))
                    .player()
                    .syncPlayer()
                    .buildPlayer();

    public static final DataEntry.PlayerDataEntry<Integer> FIREWALKER =
            DataProvider.getBuilder(Integer.class)
                    .name("nmFirewalker")
                    .defaultSupplier(() -> 0)
                    .readNBT(nbt -> Math.max(0, Math.min(1800, nbt.getInteger("nmFirewalker"))))
                    .writeNBT((nbt, ticks) -> nbt.setInteger("nmFirewalker", ticks))
                    .player()
                    .buildPlayer();

    public static final DataEntry.PlayerDataEntry<Integer> WAYFARER =
            DataProvider.getBuilder(Integer.class)
                    .name("nmWayfarer")
                    .defaultSupplier(() -> 0)
                    .readNBT(nbt -> Math.max(0, Math.min(1800, nbt.getInteger("nmWayfarer"))))
                    .writeNBT((nbt, ticks) -> nbt.setInteger("nmWayfarer", ticks))
                    .player()
                    .buildPlayer();

    public static final DataEntry.PlayerDataEntry<Integer> TEMPERATURE =
            DataProvider.getBuilder(Integer.class)
                    .name("nmTemperature")
                    .defaultSupplier(() -> 0)
                    .readNBT(nbt -> Math.max(-100, Math.min(100, nbt.getInteger("nmTemperature"))))
                    .writeNBT((nbt, value) -> nbt.setInteger("nmTemperature", value))
                    .player()
                    .syncPlayer()
                    .buildPlayer();

    public static final DataEntry.PlayerDataEntry<Integer> OUTER_COLD_EXPOSURE =
            DataProvider.getBuilder(Integer.class)
                    .name("nmOuterColdExposure")
                    .defaultSupplier(() -> 0)
                    .readNBT(nbt -> Math.max(0, Math.min(1200, nbt.getInteger("nmOuterColdExposure"))))
                    .writeNBT((nbt, v) -> nbt.setInteger("nmOuterColdExposure", v))
                    .player()
                    .syncPlayer()
                    .buildPlayer();

    public static final DataEntry.PlayerDataEntry<Integer> FATIGUE =
            DataProvider.getBuilder(Integer.class)
                    .name("Fatigue")
                    .defaultSupplier(() -> 0)
                    .readNBT(nbt -> nbt.getInteger("Fatigue"))
                    .writeNBT((nbt, v) -> nbt.setInteger("Fatigue", v))
                    .player()
                    .syncPlayer()
                    .buildPlayer();

    public static final DataEntry.PlayerDataEntry<Boolean> DEFEATED_BM =
            DataProvider.getBuilder(Boolean.class)
                    .name("BloodMoonDefeated")
                    .defaultSupplier(() -> false)
                    .readNBT(nbt -> nbt.getBoolean("BloodMoonDefeated"))
                    .writeNBT((nbt, v) -> nbt.setBoolean("BloodMoonDefeated", v))
                    .player()
                    .syncPlayer()
                    .buildPlayer();


    public static final DataEntry.PlayerDataEntry<Boolean> DEFEATED_BLOODWITHER =
            DataProvider.getBuilder(Boolean.class)
                    .name("BloodWitherDefeated")
                    .defaultSupplier(() -> false)
                    .readNBT(nbt -> nbt.getBoolean("BloodWitherDefeated"))
                    .writeNBT((nbt, v) -> nbt.setBoolean("BloodWitherDefeated", v))
                    .player()
                    .syncPlayer()
                    .buildPlayer();

    public static final DataEntry.PlayerDataEntry<SkillTreeData> SKILL_TREE =
            DataProvider.getBuilder(SkillTreeData.class)
                    .name("NmSkillTree")
                    .defaultSupplier(SkillTreeData::new)
                    .ignorePresenceCheck()
                    .readNBT((nbt, name) -> SkillTreeData.readFromNBT(nbt.hasKey(name) ? nbt.getCompoundTag(name) : nbt))
                    .writeNBT((nbt, name, data) -> {
                        NBTTagCompound skillData = new NBTTagCompound(name);
                        SkillTreeData.writeToNBT(skillData, data);
                        nbt.setTag(name, skillData);
                    })
                    .player()
                    .syncPlayer()
                    .buildPlayer();

    public static final DataEntry.WorldDataEntry<WorldSkillData> WORLD_SKILL_TREE =
            DataProvider.getBuilder(WorldSkillData.class)
                    .name("NmWorldSkillTree")
                    .defaultSupplier(WorldSkillData::new)
                    .ignorePresenceCheck()
                    .readNBT((nbt, name) -> WorldSkillData.readFromNBT(nbt.hasKey(name) ? nbt.getCompoundTag(name) : nbt))
                    .writeNBT((nbt, name, data) -> {
                        NBTTagCompound skillData = new NBTTagCompound(name);
                        WorldSkillData.writeToNBT(skillData, data);
                        nbt.setTag(name, skillData);
                    })
                    .global()
                    .sync()
                    .build();

    public void setCanLeaveGame(boolean par1){
        this.canAccessMenu = par1;
    }
    public boolean getCanLeaveGame(){
        return this.canAccessMenu;
    }

    public static int logical(Boolean b){
        return b ? 1 : 0;
    }
    @Override
    public void preInitialize() {
        super.preInitialize();

        PORTAL_TIME.register();
        DRAGON_DEFEATED.register();
        CHUNK_LOADERS.register();
        PHASE_PORTALS.register();
        APPLE_COOLDOWN.register();
        SANITY.register();
        OUTER_COLD_EXPOSURE.register();
        THIRST.register();
        TEMPERATURE.register();
        FATIGUE.register();
        DEFEATED_BM.register();
        DEFEATED_BLOODWITHER.register();
        SKILL_TREE.register();
        WORLD_SKILL_TREE.register();
        JOURNEY_PROFILE.register();
    }

    @Override
    public void registerConfigProperties(AddonConfig config) {
        super.registerConfigProperties(config);
        config.registerBoolean("TestEasyPollution", false);
        config.registerBoolean("TestEasyHungerDrain", false);
        config.registerBoolean("TestEasyOreQuantities", false);
        config.registerBoolean("TestEasyDurability", false);
        config.registerBoolean("NmMinecraftDayTimer", true);
        config.registerBoolean("NmTimer", true);
        config.registerBoolean("BloodmoonColors", true);
        config.registerBoolean("Crimson", false);
        config.registerBoolean("PotionParticles", true);
        config.registerBoolean("FishingAnnouncements", true);
        config.registerBoolean("PerfectStart", false);
        config.registerBoolean("Bloodmare", false);
        config.registerBoolean("BuffedSquids", false);
        config.registerBoolean("EvolvedMobs", false);
        config.registerBoolean("MagicMonsters", false);
        config.registerBoolean("NoHit", false);
        config.registerBoolean("TotalEclipse", false);
        config.registerBoolean("NITE", false);
        config.registerBoolean("UnkillableMobs", false);
        config.registerBoolean("MoreVariants", false);
        config.registerBoolean("AprilFoolsPatch", false);
        config.registerBoolean("AprilFoolsWarpedRendering", true);
        config.registerBoolean("ExtraArmor", false);
        config.registerBoolean("DarkStormyNightmare", false);
        config.registerBoolean("BirthdayBash", false);
        config.registerBoolean("FullBright", false);
        config.registerBoolean("FastVillagers", false);
        config.registerBoolean("BloodMoonHelper", false);
        config.registerString("WorldInfoString", "STDHF");
        config.registerBoolean("GriefLogging", false, "Enables logging of Tile Entity destruction and signs, including who placed them & where they were placed.", "Useful for detecting griefers.", "Also logs TNT ignited", "MULTIPLAYER ONLY!");
        config.registerInt("GriefLoggingLevel", 1, "First two bits decide logging level", "1 = only log Chests.", "2 = only log Container tile entities", "3 = log ALL tile entity destruction", "Add 4 to any of those values = whether to log items being taken out of chests", "Add 8 to any of those values = whether to log items being destroyed indirectly (not by players mining them)");
        config.registerBoolean("RenderFancyClouds", false, "Enables computationally expensive but cool-looking experimental cloud rendering for the overworld!", "Only use if you have a powerful graphics card.");
        config.registerBoolean("RenderVignette", true, "Enables custom NM Vignette around the screen borders. It gets particularly intense around the edges of the screen or in stressful scenarios, such as caving, Blood Moons, taking damage and similar", "Recommended to keep this enabled");
        if (showBetaOverlay) {
            config.registerBoolean("DevMode", false, "Dev testing only (ignored when showBetaOverlay is false).");
            config.registerBoolean("DisablePlayerFatigue", false, "Dev testing only (ignored when showBetaOverlay is false).");
            config.registerBoolean("SandboxCreative", true, "Dev testing only (ignored when showBetaOverlay is false). Set false to disable sandbox creative restrictions (/togglesandbox).");
        }
        getInstance().addonConfig = config;
    }

    @Override
    public void handleConfigProperties(AddonConfig config) {
        super.handleConfigProperties(config);
        if (showBetaOverlay) {
            devMode = config.getBoolean("DevMode");
            disableFatigue = config.getBoolean("DisablePlayerFatigue");
            lockDownCreative = config.getBoolean("SandboxCreative");
        } else {
            devMode = false;
            disableFatigue = false;
            lockDownCreative = true;
        }
        testEasyPollution = config.getBoolean("TestEasyPollution");
        testEasyHungerDrain = config.getBoolean("TestEasyHungerDrain");
        testEasyOreQuantities = config.getBoolean("TestEasyOreQuantities");
        testEasyDurability = config.getBoolean("TestEasyDurability");

        shouldShowDateTimer = config.getBoolean("NmMinecraftDayTimer");
        shouldShowRealTimer = config.getBoolean("NmTimer");
        perfectStart = false;
        shouldDisplayFishingAnnouncements = config.getBoolean("FishingAnnouncements");
        bloodmoonColors = config.getBoolean("BloodmoonColors");
        potionParticles = config.getBoolean("PotionParticles");
        crimson = config.getBoolean("Crimson");
        bloodmare = false;
        buffedSquids = false;
        evolvedMobs = false;
        magicMonsters = false;
        noHit = false;
        totalEclipse = false;
        nite = false;
        unkillableMobs = false;
        moreVariants = false;
        extraArmor = false;
        isAprilFools = false;
        aprilFoolsRendering = config.getBoolean("AprilFoolsWarpedRendering");
        darkStormyNightmare = false;
        birthdayBash = false;
        fullBright = config.getBoolean("FullBright");
        fastVillagers = false;
        bloodMoonHelper = config.getBoolean("BloodMoonHelper");
        renderFancyClouds = config.getBoolean("RenderFancyClouds");
        renderVignette = config.getBoolean("RenderVignette");
        if (MinecraftServer.getIsServer()) {
            getInstance().setLogging(config.getBoolean("GriefLogging"), config.getInt("GriefLoggingLevel"));
        }
    }


    @Override
    public void decorateWorld(BiomeDecoratorBase decorator, World world, Random rand, int x, int z, BiomeGenBase biome) {
        for(int var5 = 0; var5 < 24; ++var5) {
            int var6 = x + rand.nextInt(16);
            int var7 = rand.nextInt(20)+5;
            int var8 = z + rand.nextInt(16);
            this.lavaPillowGenThirdStrata.generate(world, rand, var6, var7, var8);
        }
        for(int var5 = 0; var5 < 8; ++var5) {
            int var6 = x + rand.nextInt(16);
            int var7 = rand.nextInt(30)+50;
            int var8 = z + rand.nextInt(16);
            this.silverfishGenFirstStrata.generate(world, rand, var6, var7, var8);
        }
        for(int var5 = 0; var5 < 8; ++var5) {
            int var6 = x + rand.nextInt(16);
            int var7 = rand.nextInt(26)+24;
            int var8 = z + rand.nextInt(16);
            this.silverfishGenSecondStrata.generate(world, rand, var6, var7, var8);
        }
        for(int var5 = 0; var5 < 8; ++var5) {
            int var6 = x + rand.nextInt(16);
            int var7 = rand.nextInt(23)+1;
            int var8 = z + rand.nextInt(16);
            this.silverfishGenThirdStrata.generate(world, rand, var6, var7, var8);
        }
        for(int var5 = 0; var5 < 10; ++var5) {
            int var6 = x + rand.nextInt(16);
            int var7 = rand.nextInt(20)+16;
            int var8 = z + rand.nextInt(16);
            this.steelOreGenExposedToAir.generate(world, rand, var6, var7, var8);
        }
        for(int var5 = 0; var5 < 3; ++var5) {
            int var6 = x + rand.nextInt(16);
            int var7 = rand.nextInt(20)+16;
            int var8 = z + rand.nextInt(16);
            this.steelOreGen.generate(world, rand, var6, var7, var8);
        }
        JourneyBiome journey = JourneyBiome.at(biome);
        if (isHillBiome(biome) || journey == JourneyBiome.CHALK_HILLS) {
            for(int var5 = 0; var5 < 6; ++var5) {
                int var6 = x + rand.nextInt(16);
                int var7 = rand.nextInt(36) + 24;
                int var8 = z + rand.nextInt(16);
                this.nickelOreGen.generate(world, rand, var6, var7, var8);
            }
        }
        if (isDesertBiome(biome) || journey == JourneyBiome.DRY_FLATS) {
            for(int var5 = 0; var5 < 9; ++var5) {
                int var6 = x + rand.nextInt(16);
                int var7 = rand.nextInt(40) + 12;
                int var8 = z + rand.nextInt(16);
                this.lithiumOreGen.generate(world, rand, var6, var7, var8);
            }
        }
        for (int attempt = 0; attempt < 4; ++attempt) {
            this.potashOreGen.generate(world, rand, x + rand.nextInt(16), 54 + rand.nextInt(26), z + rand.nextInt(16));
        }
        if (biome == BiomeGenBase.swampland || journey == JourneyBiome.BOG) {
            for(int var5 = 0; var5 < 7; ++var5) {
                int var6 = x + rand.nextInt(16);
                int var7 = rand.nextInt(32) + 16;
                int var8 = z + rand.nextInt(16);
                this.crystalPocketGen.generate(world, rand, var6, var7, var8);
            }
        }
    }

    private static boolean isHillBiome(BiomeGenBase biome) {
        return biome == BiomeGenBase.extremeHills
                || biome == BiomeGenBase.extremeHillsEdge
                || biome == BiomeGenBase.forestHills
                || biome == BiomeGenBase.taigaHills
                || biome == BiomeGenBase.jungleHills;
    }

    private static boolean isDesertBiome(BiomeGenBase biome) {
        return biome == BiomeGenBase.desert || biome == BiomeGenBase.desertHills;
    }
}
