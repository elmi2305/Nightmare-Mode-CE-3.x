package com.itlesports.nightmaremode.mixin.gui;

import api.AddonHandler;
import btw.community.nightmaremode.NightmareMode;
import com.itlesports.nightmaremode.nmgui.GuiTexturedButton;
import com.itlesports.nightmaremode.nmgui.GuiWorldInfoConfig;
import com.itlesports.nightmaremode.util.NMChristmasUtils;
import com.itlesports.nightmaremode.util.NMUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.src.*;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

@Mixin(GuiMainMenu.class)
public class GuiMainMenuMixin extends GuiScreen {
    @Shadow private String splashText;
    @Shadow @Final private static Random rand;
    @Unique private static ResourceLocation MENU = null;

    @Unique private final ResourceLocation BLOODMARE_CLEAN = new ResourceLocation("nightmare:textures/menu/NightmareModeBloodmareClean.png");
    @Unique private final ResourceLocation BLOODMARE = new ResourceLocation("nightmare:textures/menu/NightmareModeBloodmare.png");
    @Unique private final ResourceLocation NIGHTMARE_MODE = new ResourceLocation("nightmare:textures/menu/NightmareMode.png");
    @Unique private final ResourceLocation CANCER_MODE = new ResourceLocation("nightmare:textures/menu/CancerMode.png");
    @Unique private final ResourceLocation BTW_CANCER = new ResourceLocation("nightmare:textures/menu/BTWCancer.png");
    @Unique private final ResourceLocation NIGHTMARE_MODE_RED = new ResourceLocation("nightmare:textures/menu/NightmareModeRed.png");
    @Unique private final ResourceLocation NIGHTMARE_MODE_DARK = new ResourceLocation("nightmare:textures/menu/NightmareModeDark.png");
    @Unique private final ResourceLocation NIGHTMARE_MODE_GREEN = new ResourceLocation("nightmare:textures/menu/NightmareModeGreen.png");
    @Unique private final ResourceLocation NIGHTMARE_MODE_BLUE = new ResourceLocation("nightmare:textures/menu/NightmareModeBlue.png");
    @Unique private final ResourceLocation NIGHTMARE_MODE_MISSING = new ResourceLocation("nightmare:textures/menu/NightmareModeMissing.png");
    @Unique private final ResourceLocation NIGHTMARE_MODE_PURPLE = new ResourceLocation("nightmare:textures/menu/NightmareModePurple.png");
    @Unique private final List<ResourceLocation> logoList = Arrays.asList(
            NIGHTMARE_MODE_RED,
            NIGHTMARE_MODE_DARK,
            NIGHTMARE_MODE_GREEN,
            NIGHTMARE_MODE_BLUE,
            NIGHTMARE_MODE_MISSING,
            NIGHTMARE_MODE_PURPLE
    );
    @Unique private final ResourceLocation GEAR = new ResourceLocation("nightmare:textures/gui/gear.png");
    @Unique private final ResourceLocation NIGHTMARE_MODE_CHRISTMAS = new ResourceLocation("nightmare:textures/menu/NightmareModeChristmas.png");
    @Unique private static final int SNOW_COUNT = 95;
    @Unique private final float[] snowX = new float[SNOW_COUNT];
    @Unique private final float[] snowY = new float[SNOW_COUNT];
    @Unique private final float[] snowSpeed = new float[SNOW_COUNT];
    @Unique private final float[] snowDrift = new float[SNOW_COUNT];
    @Unique private final int[] snowSize = new int[SNOW_COUNT];
    @Unique private boolean snowInitialized = false;
    @Unique private long lastSnowTimeMs = 0L;

    @Unique private boolean createClicked;
    @Unique private int heightMod;

    @ModifyConstant(method = "initGui",constant = @Constant(intValue = 72))
    private int changeHeight(int constant){
        if(heightMod != 0){
            return constant + 12;
        }
        return constant;
    }
    @Inject(method = "initGui", at = @At("TAIL"))
    private void manageSplashText(CallbackInfo ci){
        this.splashText = getLocalizedSplash();
        if (MENU == null) {
            MENU = NMChristmasUtils.isChristmasActive() ? NIGHTMARE_MODE_CHRISTMAS
                    : (NightmareMode.isAprilFools ? CANCER_MODE
                    : (NightmareMode.bloodmare ? (rand.nextInt(64) == 0 ? BLOODMARE : BLOODMARE_CLEAN)
                    : (rand.nextInt(100000) == 0 ? logoList.get(rand.nextInt(logoList.size())) : NIGHTMARE_MODE)));
        }
    }

    @Inject(method = "addSingleplayerMultiplayerButtons", at = @At("HEAD"))
    private void addJumpInButtonDevMode(int par1, int par2, CallbackInfo ci){
        int w = 178;
        int h = 20;
        this.heightMod = 0;
        if(AddonHandler.modList.keySet().toString().toLowerCase().contains("modmenu")) {
            heightMod = 24;
        }

        this.buttonList.add(new GuiButton(33, this.width / 2 - 100, par1 + par2 * 2 + heightMod, w, h, I18n.getString("selectWorld.create")));
        this.buttonList.add(new GuiTexturedButton(34, this.width / 2 - 100 + w + 1, par1 + par2 * 2 + heightMod, 20, 20, GEAR));
    }
    @Inject(method = "updateScreen", at = @At("TAIL"))
    private void disableOptionsIfXray(CallbackInfo ci){
        if(AddonHandler.modList.keySet().toString().toLowerCase().contains("xray")){
            this.splashText = "Probably Shouldn't Xray!";
            ((GuiButton)(this.buttonList.get(1))).enabled = false;
            ((GuiButton)(this.buttonList.get(0))).enabled = false;
            ((GuiButton)(this.buttonList.get(2))).enabled = false;
            ((GuiButton)(this.buttonList.get(3))).enabled = false;
            ((GuiButton)(this.buttonList.get(5))).enabled = false;
        }
    }

    @Inject(method = "actionPerformed", at = @At("TAIL"), cancellable = true)
    private void doCustomButton(GuiButton par1GuiButton, CallbackInfo ci){
        if(par1GuiButton.id == 33){
            if (this.createClicked) {
                return;
            }

            this.createClicked = true;
            long seed = rand.nextLong();

            WorldSettings settings = NMUtils.decodeSettings(NightmareMode.getInstance().addonConfig.getString("WorldInfoString"), seed);

            ISaveFormat var1 = this.mc.getSaveLoader();

            List saveList = null;
            try {
                saveList = var1.getSaveList();
            } catch (AnvilConverterException ignored) {}

            saveList.sort(null);
            String mostRecentWorld = NMUtils.updateWorldName(((SaveFormatComparator) saveList.get(0)).getDisplayName());

            try {
                if (MinecraftServer.getServer() != null) {
                    MinecraftServer.getServer().stopServer();
                    this.mc.loadWorld(null);
                }
                this.mc.launchIntegratedServer(NMUtils.makeUseableName(mostRecentWorld,this.mc), mostRecentWorld.trim(), settings);
                this.mc.statFileWriter.readStat(StatList.createWorldStat, 1);
            } catch (Exception e) {
                this.createClicked = false;
                ci.cancel();
                return;
            }
        } else if(par1GuiButton.id == 34){
            this.mc.displayGuiScreen(new GuiWorldInfoConfig(this, NightmareMode.getInstance().addonConfig.getString("WorldInfoString")));
        }
    }

    @Unique
    private static String getLocalizedSplash() {
        List<String> splashList = new ArrayList<>();
        for (int i = 1; i <= 24; ++i) {
            splashList.add(I18n.getString("gui.mainmenu.splash" + i));
        }
        return splashList.get(rand.nextInt(splashList.size()));
    }

    @ModifyArg(method = "drawScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/TextureManager;bindTexture(Lnet/minecraft/src/ResourceLocation;)V"))
    private ResourceLocation cancerBTWLogo(ResourceLocation par1ResourceLocation){
        if(NightmareMode.isAprilFools){
            return BTW_CANCER;
        }
        return par1ResourceLocation;
    }

    @ModifyArg(method = "addSingleplayerMultiplayerButtons", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/GuiButton;<init>(IIILjava/lang/String;)V",ordinal = 0),index = 3)
    private String replaceSinglePlayerText(String par4Str){
        if(NightmareMode.isAprilFools){
            return I18n.getString("gui.mainmenu.skibidiplayer");
        }
        return par4Str;
    }
    @ModifyArg(method = "addSingleplayerMultiplayerButtons", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/GuiButton;<init>(IIILjava/lang/String;)V",ordinal = 1),index = 3)
    private String replaceMultiPlayerText(String par4Str){
        if(NightmareMode.isAprilFools){
            return I18n.getString("gui.mainmenu.rizzfriends");
        }
        return par4Str;
    }

    @ModifyArgs(method = "drawScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/GuiMainMenu;drawCenteredString(Lnet/minecraft/src/FontRenderer;Ljava/lang/String;III)V"))
    private void changeSplashScreenHeight(Args args) {
        int xOffset = args.get(2);
        int yOffset = args.get(3);
        args.set(2, xOffset + 25);
        args.set(3, yOffset - 3);
    }
    @ModifyArgs(method = "drawScreen", at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V", remap = false))
    private void colorOfBetterThanWolvesSign(Args args){
        if (NightmareMode.bloodmare) {
            args.set(1, 0.15f);
            args.set(2, 0.15f);
            args.set(3, 0.15f);
        }
    }

    @ModifyArgs(method = "drawPanorama", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/Tessellator;setColorRGBA_I(II)V"))
    private void modifyColorsOnBloodmare0(Args args){
        if (NightmareMode.bloodmare) {
            args.set(0, (255 << 16) | (40 << 8) | 40);
        }
    }

    @Inject(method = "drawScreen", at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glPushMatrix()V", remap = false))
    private void customNightmareGui(int par1, int par2, float par3, CallbackInfo ci){
        short var5 = 256;
        int var6 = this.width / 2 - var5 / 2;
        byte var7 = 30;

        this.mc.getTextureManager().bindTexture(MENU);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

        int customTextureY = var7 + 46;
        int customWidth = 256;
        int customHeight = 51;
        if (NMChristmasUtils.isChristmasActive() && MENU == NIGHTMARE_MODE_CHRISTMAS) {
            customTextureY -= 22;
            customHeight = 73;
        }

        this.drawTexturedModalRect(var6, customTextureY, 0, 0, customWidth, customHeight);
    }

    @Inject(method = "drawScreen", at = @At("TAIL"))
    private void renderChristmasMenuSnow(int par1, int par2, float par3, CallbackInfo ci) {
        if (!NMChristmasUtils.isChristmasActive()) {
            return;
        }
        if (!this.snowInitialized && this.width > 0 && this.height > 0) {
            for (int i = 0; i < SNOW_COUNT; i++) {
                this.snowX[i] = rand.nextFloat() * this.width;
                this.snowY[i] = rand.nextFloat() * this.height;
                this.snowSpeed[i] = 18.0F + rand.nextFloat() * 32.0F;
                this.snowDrift[i] = (rand.nextFloat() - 0.5F) * 14.0F;
                this.snowSize[i] = rand.nextInt(4) == 0 ? 3 : 2;
            }
            this.snowInitialized = true;
            this.lastSnowTimeMs = System.currentTimeMillis();
        }
        long now = System.currentTimeMillis();
        float dt = Math.min(0.1F, Math.max(0.0F, (now - this.lastSnowTimeMs) / 1000.0F));
        this.lastSnowTimeMs = now;

        for (int i = 0; i < SNOW_COUNT; i++) {
            this.snowY[i] += this.snowSpeed[i] * dt;
            this.snowX[i] += (this.snowDrift[i] + (float) Math.sin(now * 0.0015D + i) * 6.0F) * dt;
            if (this.snowY[i] > this.height + 4) {
                this.snowY[i] = -4.0F;
                this.snowX[i] = rand.nextFloat() * this.width;
            }
            if (this.snowX[i] < -4) {
                this.snowX[i] = this.width + 2;
            } else if (this.snowX[i] > this.width + 4) {
                this.snowX[i] = -2;
            }
            int ix = (int) this.snowX[i];
            int iy = (int) this.snowY[i];
            int sz = this.snowSize[i];
            int color = (sz == 3) ? 0xEEFFFFFF : 0xBBE6F5FF;
            drawRect(ix, iy, ix + sz, iy + sz, color);
        }
    }
}
