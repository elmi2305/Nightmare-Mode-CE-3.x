package com.itlesports.nightmaremode.mixin.gui;

import btw.community.nightmaremode.NightmareMode;
import api.util.status.StatusEffect;
import com.itlesports.nightmaremode.client.CarcassHarvestClient;
import com.itlesports.nightmaremode.client.FrozenWastesHud;
import com.itlesports.nightmaremode.skill.SkillHandler;
import com.itlesports.nightmaremode.skill.SkillTreeData;
import com.itlesports.nightmaremode.util.NMFields;
import com.itlesports.nightmaremode.util.NMInventoryLocks;
import com.itlesports.nightmaremode.util.NMUtils;
import com.itlesports.nightmaremode.util.interfaces.EntityPlayerExt;
import com.itlesports.nightmaremode.util.interfaces.FoodStatsExt;
import com.itlesports.nightmaremode.util.interfaces.IHorseTamingClient;
import com.itlesports.nightmaremode.util.underworld.CrackFragment;
import net.minecraft.src.*;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import static btw.community.nightmaremode.NightmareMode.SANITY;
import static com.itlesports.nightmaremode.util.NMFields.PREHARDMODE;
import static com.itlesports.nightmaremode.util.NMFields.CRITICAL_SANITY;
import static com.itlesports.nightmaremode.util.NMFields.MAX_SANITY;

@Mixin(GuiIngame.class)
public abstract class GuiIngameMixin extends Gui {
    @Redirect(method = "renderGameOverlay", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/Minecraft;isIntegratedServerRunning()Z"))
    private boolean unlockSingleplayerTabList(Minecraft minecraft) {
        return false;
    }

    @Redirect(method = "renderGameOverlay", at = @At(value = "FIELD", target = "Lnet/minecraft/src/NetClientHandler;playerInfoList:Ljava/util/List;"))
    private List showCosmeticPlayerNames(NetClientHandler connection) {
        return com.itlesports.nightmaremode.client.ScaryEvents.playerList(connection);
    }

    @Redirect(method = "renderGameOverlay", at = @At(value = "FIELD", target = "Lnet/minecraft/src/NetClientHandler;currentServerMaxPlayers:I"))
    private int sizeCosmeticPlayerList(NetClientHandler connection) {
        if (com.itlesports.nightmaremode.client.ScaryEvents.eyePanelActive()) {
            return com.itlesports.nightmaremode.client.ScaryRenderer.EYE_PANEL_ROWS;
        }
        return Math.max(connection.currentServerMaxPlayers, com.itlesports.nightmaremode.client.ScaryEvents.playerList(connection).size());
    }
    @Final @Shadow private Minecraft mc;
    @Shadow @Final private Random rand;
    @Shadow protected abstract void renderVignette(float par1, int par2, int par3);
    @Shadow private void renderInventorySlot(int slot, int x, int y, float partialTicks) {}

    @Unique private final static ResourceLocation vignette = new ResourceLocation("nightmare:textures/effects/nmVignette.png");
    @Unique private final static ResourceLocation crack = new ResourceLocation("nightmare:textures/effects/stare.png");
    @Unique private static final ResourceLocation temperatureIcons = new ResourceLocation("nightmare:textures/gui/ifhyTemperature.png");
    @Unique private static final ResourceLocation thirstIcons = new ResourceLocation("nightmare:textures/gui/thirst.png");
    @Unique private int amountRendered = 0;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void preloadSurvivalIcons(Minecraft minecraft, CallbackInfo ci) {
        TextureManager textures = minecraft.getTextureManager();
        textures.bindTexture(thirstIcons);
        textures.bindTexture(temperatureIcons);
        textures.bindTexture(Gui.icons);
    }

    @Unique
    private void drawSurvivalMeters(int right, int y) {
        int thirst = com.itlesports.nightmaremode.util.JourneyThirst.level(this.mc.thePlayer);
        TextureManager textures = this.mc.getTextureManager();
        textures.bindTexture(thirstIcons);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        for (int droplet = 0; droplet < 10; ++droplet) {
            int remaining = thirst - droplet * 10;
            int icon = remaining > 5 ? 18 : remaining > 0 ? 9 : 0;
            this.drawTexturedModalRect(right - 9 - droplet * 8, y, icon, 0, 9, 9);
        }
        int frame = com.itlesports.nightmaremode.util.JourneyTemperature.icon(this.mc.thePlayer);
        int shake = frame <= 1 && (this.mc.thePlayer.ticksExisted / 3 & 1) == 0 ? 1 : 0;
        textures.bindTexture(temperatureIcons);
        this.drawTexturedModalRect(right + 3 + shake, y - 4, frame * 16, 0, 9, 15);
        textures.bindTexture(Gui.icons);
    }

    @Inject(method = {"renderGameOverlay", "renderGameOverlayWithGuiDisabled"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/src/GuiIngame;renderModSpecificPlayerSightEffects()V"))
    private void renderOuterColdOverlay(float partialTicks, boolean hasScreen, int mouseX, int mouseY, CallbackInfo ci) {
        FrozenWastesHud.renderOverlay(this.mc);
    }

    @Redirect(method = "func_110327_a", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/src/GuiIngame;drawTexturedModalRect(IIIIII)V"))
    private void renderOuterColdHearts(GuiIngame gui, int x, int y, int u, int v, int width, int height) {
        if (!FrozenWastesHud.drawFrozenHeart(this.mc, x, y, u, v, width, height, this.zLevel)) {
            gui.drawTexturedModalRect(x, y, u, v, width, height);
        }
    }

    @Redirect(method = "renderGameOverlay", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/src/GuiIngame;drawTexturedModalRect(IIIIII)V", ordinal = 5))
    private void tintLockedExperienceBarBackground(GuiIngame gui, int x, int y, int u, int v, int width, int height) {
        this.nightmareMode$drawExperienceBar(gui, x, y, u, v, width, height);
    }

    @Redirect(method = "renderGameOverlay", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/src/GuiIngame;drawTexturedModalRect(IIIIII)V", ordinal = 6))
    private void tintLockedExperienceBarFill(GuiIngame gui, int x, int y, int u, int v, int width, int height) {
        this.nightmareMode$drawExperienceBar(gui, x, y, u, v, width, height);
    }

    @Unique private void nightmareMode$drawExperienceBar(GuiIngame gui, int x, int y, int u, int v, int width, int height) {
        boolean xpBar = u == 0 && (v == 64 || v == 69) && height == 5;
        if (xpBar && this.mc.thePlayer != null) {
            SkillTreeData skills = SkillHandler.getPlayerData(this.mc.thePlayer);
            if (!skills.canGainExperience || this.mc.thePlayer.experienceLevel >= 30 && !skills.canExceedXpLevelThirty) {
                GL11.glColor4f(1.0F, 0.28F, 0.28F, 1.0F);
                gui.drawTexturedModalRect(x, y, u, v, width, height);
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                return;
            }
        }
        gui.drawTexturedModalRect(x, y, u, v, width, height);
    }

    @Inject(method = "renderGameOverlay", at = @At("RETURN"))
    private void renderCarcassHarvestProgress(float partialTicks, boolean hasScreen, int mouseX, int mouseY, CallbackInfo ci) {
        CarcassHarvestClient.renderProgress(this.mc);
        com.itlesports.nightmaremode.client.ScaryRenderer.overlay();
    }

    @Inject(method = "renderGameOverlay", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/GuiIngame;renderModSpecificPlayerSightEffects()V"))
    private void renderUnderworldSanity(float partialTicks, boolean hasScreen, int mouseX, int mouseY, CallbackInfo ci){
        if(this.mc.thePlayer.dimension == NMFields.UNDERWORLD_DIMENSION){
            double sanity = this.mc.thePlayer.getData(SANITY);

            double sanityPercent = Math.min(sanity / MAX_SANITY, 1.0);
            double fillPercent = 1.0 - sanityPercent;

            // bar dimensions in pixels
            final int BAR_WIDTH = 81;
            final int BAR_HEIGHT = 9;
            final int TEXTURE_WIDTH = 256;
            final int TEXTURE_HEIGHT = 256;

            ScaledResolution scaledRes = new ScaledResolution(this.mc.gameSettings, this.mc.displayWidth, this.mc.displayHeight);
            int screenWidth = scaledRes.getScaledWidth();
            int screenHeight = scaledRes.getScaledHeight();

            // the position of the sanity meter
            int baseX = screenWidth / 2 - 91;
            int baseY = screenHeight - 49 - BAR_HEIGHT - 5;

            if(this.mc.thePlayer.capabilities.isCreativeMode){
                baseY += 24;
            } else if(this.mc.thePlayer.getTotalArmorValue() == 0){
                baseY += 10;
            }

            // shake at high sanity
            int shakeX = 0;
            int shakeY = 0;
            if (sanity > CRITICAL_SANITY) {
                long time = System.currentTimeMillis();
                double shakeIntensity = ((sanity - CRITICAL_SANITY) / (MAX_SANITY - CRITICAL_SANITY)) * 2.0;
                shakeX = (int)(Math.sin(time * 0.05) * shakeIntensity);
                shakeY = (int)(Math.cos(time * 0.07) * shakeIntensity);
            }

            int barX = baseX + shakeX;
            int barY = baseY + shakeY;

            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);



                // render background bar
            this.mc.renderEngine.bindTexture(new ResourceLocation("nightmare", "textures/gui/sanity_background.png"));
            Tessellator tessellator = Tessellator.instance;

            tessellator.startDrawingQuads();
            tessellator.addVertexWithUV(barX, barY + BAR_HEIGHT, 0, 0.0F, 1.0F);
            tessellator.addVertexWithUV(barX + BAR_WIDTH, barY + BAR_HEIGHT, 0, 1.0F, 1.0F);
            tessellator.addVertexWithUV(barX + BAR_WIDTH, barY, 0, 1.0F, 0.0F);
            tessellator.addVertexWithUV(barX, barY, 0, 0.0F, 0.0F);
            tessellator.draw();


                // render the actual sanity fill
            // drains from right to left
            int fillWidth = (int)(BAR_WIDTH * fillPercent);

            if (fillWidth > 0) {
                float[] color = calculateSanityColor(sanity, partialTicks);

                this.mc.renderEngine.bindTexture(new ResourceLocation("nightmare", "textures/gui/sanity_fill.png"));

                GL11.glColor4f(color[0], color[1], color[2], 1.0F);

                // render fill (from left, width determined by fillPercent)
                renderClippedTexture(barX, barY, 0, 0, fillWidth, BAR_HEIGHT, BAR_WIDTH, BAR_HEIGHT, TEXTURE_WIDTH, TEXTURE_HEIGHT);

                // sparkles
                if (fillPercent > 0.1) {
                    renderSparkles(barX, barY, fillWidth, BAR_HEIGHT, sanityPercent, partialTicks);
                }

                // glow effect
                if (sanity > (MAX_SANITY / 2)) {
                    renderInsanityGlow(barX, barY, fillWidth, BAR_HEIGHT, sanity, partialTicks);
                }
            }
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

                // render border around everything
            int offset = 5;
            int borderWidth = BAR_WIDTH + (offset * 2);  // 91
            int borderHeight = BAR_HEIGHT + (offset * 2); // 19

            this.mc.renderEngine.bindTexture(new ResourceLocation("nightmare", "textures/gui/sanity_border.png"));

            int x = barX - offset;
            int y = barY - offset;
            int z = 0;

            float uMin = 0.0F;
            float uMax = 1.0F;
            float vMin = 0.0F;
            float vMax = 1.0F;

            tessellator.startDrawingQuads();
            tessellator.addVertexWithUV(x, y + borderHeight, z, uMin, vMax);
            tessellator.addVertexWithUV(x + borderWidth, y + borderHeight, z, uMax, vMax);
            tessellator.addVertexWithUV(x + borderWidth, y, z, uMax, vMin);
            tessellator.addVertexWithUV(x, y, z, uMin, vMin);
            tessellator.draw();

            GL11.glDisable(GL11.GL_BLEND);
        }
    }

    /**
     * Calculate color based on sanity level with smooth transitions
     */
    @Unique
    private float[] calculateSanityColor(double sanity, float partialTicks) {
        float r, g, b;

        if (sanity < (MAX_SANITY / 4)) {
            // 75% - 100% sanity, astral blue
            r = 0.3F;
            g = 0.7F;
            b = 1.0F;
        } else if (sanity < (MAX_SANITY / 2)) {
            // 75% - 50%, blue/cyan
            float progress = (float)((sanity - (MAX_SANITY / 4)) / (MAX_SANITY / 4));
            r = 0.3F + (0.5F * progress); // 0.3 -> 0.8
            g = 0.7F + (0.2F * progress); // 0.7 → 0.9
            b = 1.0F;
        } else if (sanity < (MAX_SANITY * 3 / 4)) {
            // 50% - 25% sanity, purple
            float progress = (float)((sanity - (MAX_SANITY / 2)) / (MAX_SANITY / 4));
            r = 0.8F + (0.1F * progress); // 0.8 → 0.9
            g = 0.9F - (0.5F * progress); // 0.9 → 0.4
            b = 1.0F - (0.1F * progress); // 1.0 → 0.9
        } else {
            // 25% - 0% sanity, deep red
            float progress = (float)Math.min((sanity - (MAX_SANITY * 3 / 4)) / (MAX_SANITY / 4), 1.0);
            float pulse = (float)(Math.sin((System.currentTimeMillis() + partialTicks * 50) * 0.01) * 0.15 + 0.85);

            r = (0.9F + (0.1F * progress)) * pulse; // 0.9 → 1.0
            g = (0.4F - (0.3F * progress)) * pulse; // 0.4 → 0.1
            b = (0.9F - (0.6F * progress)) * pulse; // 0.9 → 0.3
        }

        return new float[]{r, g, b};
    }

    /**
     * Render texture with clipping for the drain effect
     */
    @Unique
    private void renderClippedTexture(int x, int y, int u, int v, int width, int height, int textureWidth, int textureHeight, int textureSheetWidth, int textureSheetHeight) {
        Tessellator tessellator = Tessellator.instance;

        float uMin = (float)u / textureSheetWidth;
        float uMax = (float)(u + textureWidth) / textureSheetWidth;
        float vMin = (float)v / textureSheetHeight;
        float vMax = (float)(v + textureHeight) / textureSheetHeight;

        // adjust uMax for clipping (bar drains from right)
        float uvWidth = (uMax - uMin) * ((float)width / textureWidth);
        uMax = uMin + uvWidth;

        tessellator.startDrawingQuads();
        tessellator.addVertexWithUV(x, y + height, 0.0D, uMin, vMax);
        tessellator.addVertexWithUV(x + width, y + height, 0.0D, uMax, vMax);
        tessellator.addVertexWithUV(x + width, y, 0.0D, uMax, vMin);
        tessellator.addVertexWithUV(x, y, 0.0D, uMin, vMin);
        tessellator.draw();
    }

    /**
     * Render sparkle/shine effects on the filled portion
     */
    @Unique
    private void renderSparkles(int barX, int barY, int fillWidth, int barHeight, double sanityPercent, float partialTicks) {
        long time = System.currentTimeMillis(); // used to seed the randomness

        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE); // glow

        Tessellator tessellator = Tessellator.instance;

        int sparkleCount = Math.max(3, fillWidth / 10); // at least 3 sparkles, scales with width

        for (int i = 0; i < sparkleCount; i++) {
            // use unique seed for each sparkle based on index and time. this ensures even distribution across the bar
            long sparkleTimeSeed = (time / 150) + (i * 1000L);
            Random rand = new Random(sparkleTimeSeed);

            // distribute sparkles evenly with some randomness
            float basePosition = (float)i / (float)sparkleCount;
            float randomOffset = (rand.nextFloat() - 0.5F) * 0.15F;
            float normalizedX = Math.max(0.0F, Math.min(1.0F, basePosition + randomOffset));

            float sparkleX = barX + (normalizedX * fillWidth);
            float sparkleY = barY + (rand.nextFloat() * barHeight);
            float sparkleSize = 0.8F + (rand.nextFloat() * 1.2F);

            // Twinkle animation - each sparkle has unique phase
            long phaseOffset = i * 317L;
            float phase = (float)((time + phaseOffset) % 1500) / 1500.0F;
            float alpha = (float)(Math.sin(phase * Math.PI * 2) * 0.5 + 0.5);
            alpha *= (1.0 - sanityPercent * 0.3);

            float colorVariation = 0.9F + (rand.nextFloat() * 0.1F);

            // sparkle color - mostly white with slight blue tint at high sanity
            float r = colorVariation;
            float g = colorVariation;
            float b = 1.0F;

            if (sanityPercent > 0.5) {
                float tintStrength = (float)(sanityPercent - 0.5) * 1.5F;
                r = r * (1.0F - tintStrength) + tintStrength;
                g = g * (1.0F - tintStrength) + 0.3F * tintStrength;
                b = b * (1.0F - tintStrength) + 0.5F * tintStrength;
            }

            GL11.glColor4f(r, g, b, alpha * 0.7F);

            // actually do the render
            tessellator.startDrawingQuads();
            tessellator.addVertex(sparkleX - sparkleSize, sparkleY + sparkleSize, 0.0D);
            tessellator.addVertex(sparkleX + sparkleSize, sparkleY + sparkleSize, 0.0D);
            tessellator.addVertex(sparkleX + sparkleSize, sparkleY - sparkleSize, 0.0D);
            tessellator.addVertex(sparkleX - sparkleSize, sparkleY - sparkleSize, 0.0D);
            tessellator.draw();

            // add a cross-shaped highlight for extra sparkle
            if (alpha > 0.6F) {
                GL11.glColor4f(r, g, b, (alpha - 0.6F) * 0.5F);

                float crossSize = sparkleSize * 1.5F;
                // horizontal bar of cross
                tessellator.startDrawingQuads();
                tessellator.addVertex(sparkleX - crossSize, sparkleY + 0.5F, 0.0D);
                tessellator.addVertex(sparkleX + crossSize, sparkleY + 0.5F, 0.0D);
                tessellator.addVertex(sparkleX + crossSize, sparkleY - 0.5F, 0.0D);
                tessellator.addVertex(sparkleX - crossSize, sparkleY - 0.5F, 0.0D);
                tessellator.draw();

                // vertical bar of cross
                tessellator.startDrawingQuads();
                tessellator.addVertex(sparkleX - 0.5F, sparkleY + crossSize, 0.0D);
                tessellator.addVertex(sparkleX + 0.5F, sparkleY + crossSize, 0.0D);
                tessellator.addVertex(sparkleX + 0.5F, sparkleY - crossSize, 0.0D);
                tessellator.addVertex(sparkleX - 0.5F, sparkleY - crossSize, 0.0D);
                tessellator.draw();
            }
        }

        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
    }

    /**
     * Render pulsing glow effect at high insanity levels
     */
    @Unique
    private void renderInsanityGlow(int barX, int barY, int fillWidth, int barHeight, double sanity, float partialTicks) {
        if (sanity < (MAX_SANITY / 2)) return;

        float intensity = (float)Math.min((sanity - (MAX_SANITY / 2)) / (MAX_SANITY / 2), 1.0);
        float pulse = (float)(Math.sin((System.currentTimeMillis() + partialTicks * 50) * 0.008) * 0.3 + 0.7);

        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);

        // color based on insanity level
        float r = 0.8F + (intensity * 0.2F);
        float g = 0.3F - (intensity * 0.2F);
        float b = 0.6F - (intensity * 0.3F);
        float alpha = intensity * pulse * 0.4F;

        GL11.glColor4f(r, g, b, alpha);

        Tessellator tessellator = Tessellator.instance;

        // render glow slightly larger than the bar
        int glowExpand = 2;
        tessellator.startDrawingQuads();
        tessellator.addVertex(barX - glowExpand, barY + barHeight + glowExpand, 0.0D);
        tessellator.addVertex(barX + fillWidth + glowExpand, barY + barHeight + glowExpand, 0.0D);
        tessellator.addVertex(barX + fillWidth + glowExpand, barY - glowExpand, 0.0D);
        tessellator.addVertex(barX - glowExpand, barY - glowExpand, 0.0D);
        tessellator.draw();

        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
    }


    // unused inject
//    @Inject(method = "renderGameOverlay", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/GuiIngame;renderModSpecificPlayerSightEffects()V"))
//    private void renderVignetteInUnderworld(float par1, boolean par2, int par3, int par4, CallbackInfo ci){}

    @Redirect(method = "func_110327_a", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/EntityClientPlayerMP;getAir()I"))
    private int doNot(EntityClientPlayerMP instance)
    {
        return 500;
    }

    @Redirect(method = "func_110327_a", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/EntityClientPlayerMP;isInsideOfMaterial(Lnet/minecraft/src/Material;)Z"))
    private boolean doNot(EntityClientPlayerMP instance, Material material)
    {
        return false;
    }

    @Redirect(method = "func_110327_a", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/GuiIngame;drawPenaltyText(II)V"))
    private void drawCustomPenaltyText(GuiIngame instance, int screenX, int screenY) {
        if (this.mc.thePlayer.isDead) {
            return;
        }
        AttributeInstance maxHealthAttribute = this.mc.thePlayer.getEntityAttribute(SharedMonsterAttributes.maxHealth);
        float maxHealth = (float)maxHealthAttribute.getAttributeValue();
        float absorption = this.mc.thePlayer.getAbsorptionAmount();


//        int healthRows = MathHelper.ceiling_float_int((maxHealth + absorption) / 2.0F / 10.0F);
//        int healthRowHeight = Math.max(10 - (healthRows - 2), 3);
        ArrayList<StatusEffect> activeStatuses = this.mc.thePlayer.getAllActiveStatusEffects();
        FontRenderer fontRenderer = this.mc.fontRenderer;


        amountRendered = 0;
        if((maxHealth + absorption) > 20){
            amountRendered--;
        }

        if (((FoodStatsExt)this.mc.thePlayer.getFoodStats()).nightmareMode$getMaxFoodLevel() > 60) {
            amountRendered++;
        }

        // reserve a row beside the other survival stats from the first hud frame
        this.drawSurvivalMeters(screenX, screenY - amountRendered * 10 - 2);
        amountRendered++;
        int airBarY = screenY - amountRendered * 10 - 2;

        if (this.mc.thePlayer.isInsideOfMaterial(Material.water) || this.mc.thePlayer.getAir() < 300
                || com.itlesports.nightmaremode.util.NMOxygenRules.isDeepCave(this.mc.thePlayer)
                || com.itlesports.nightmaremode.util.NMOxygenRules.isHighAltitude(this.mc.thePlayer)) {
            int air = this.mc.thePlayer.getAir();

            int fullBubbles = MathHelper.ceiling_double_int((double)(air - 2) * 10.0D / 300.0D);
            int partialBubbles = MathHelper.ceiling_double_int((double)air * 10.0D / 300.0D) - fullBubbles;

            for (int bubbleIndex = 0; bubbleIndex < fullBubbles + partialBubbles; ++bubbleIndex) {
                if (bubbleIndex < fullBubbles) {
                    this.drawTexturedModalRect(screenX - bubbleIndex * 8 - 9, airBarY, 16, 18, 9, 9);
                } else {
                    this.drawTexturedModalRect(screenX - bubbleIndex * 8 - 9, airBarY, 25, 18, 9, 9);
                }
            }

            amountRendered++;
        }

        for (int i = amountRendered; i < (activeStatuses.size() + amountRendered); ++i) {
            String status = StringTranslate.getInstance().translateKey(activeStatuses.get(i - amountRendered).getUnlocalizedName());
            int stringWidth = fontRenderer.getStringWidth(status);
            fontRenderer.drawStringWithShadow(status, screenX - stringWidth, screenY - (i * 10), 0xFFFFFF);
        }


        amountRendered++;

        String period = this.mc.theWorld.isDaytime() ? I18n.getString("gui.nmTimer.day") : I18n.getString("gui.nmTimer.night");
        if (this.mc.thePlayer.dimension == -1) {
            period = NMUtils.getIsDayFromWorldTime(this.mc.theWorld) ? I18n.getString("gui.nmTimer.day") : I18n.getString("gui.nmTimer.night");
        }

        String textToShow = secToTime((int)(this.mc.theWorld.getTotalWorldTime() / 20));
        int stringWidth = fontRenderer.getStringWidth(textToShow);
        if (NightmareMode.shouldShowRealTimer) {
            renderText(textToShow, stringWidth, screenX, screenY, fontRenderer, activeStatuses);
        }

        textToShow = String.format(period, NMUtils.getDayCountFromWorld(this.mc.theWorld));
        stringWidth = fontRenderer.getStringWidth(textToShow);
        if (NightmareMode.shouldShowDateTimer) {
            renderText(textToShow, stringWidth, screenX, screenY, fontRenderer, activeStatuses);
        }

        if (NightmareMode.bloodMoonHelper && this.shouldShowBloodMoonCountdown(this.mc.theWorld)) {
            textToShow = this.getBloodMoonText(this.mc.theWorld);
            stringWidth = fontRenderer.getStringWidth(textToShow);
            renderText(textToShow, stringWidth, screenX, screenY, fontRenderer, activeStatuses);
        }

    }

    @Unique private float vignetteTarget = 0.5f;
    @Unique private float vignetteCurrent = 0.0F;
    @Unique private long vignetteLastUpdate = System.nanoTime();

    @Redirect(method = "renderGameOverlay", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/GuiIngame;renderVignette(FII)V"))
    private void modifyBrightness2(GuiIngame instance, float partialTicks, int screenWidth, int screenHeight){
        if (NightmareMode.renderVignette) {
            this.renderVignetteNightmare(partialTicks,screenWidth,screenHeight);
        } else{
            this.renderVignette(partialTicks, screenWidth, screenHeight);
        }
        this.renderBlink(screenWidth,screenHeight);

        if (!this.mc.thePlayer.capabilities.isCreativeMode) {
            renderHeartCrack(screenWidth, screenHeight);
        }

    }

    @Redirect(method = "renderGameOverlayWithGuiDisabled", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/GuiIngame;renderVignette(FII)V"))
    private void modifyBrightness(GuiIngame instance, float partialTicks, int screenWidth, int screenHeight){
        if (NightmareMode.renderVignette) {
            this.renderVignetteNightmare(partialTicks, screenWidth, screenHeight);
        } else{
            this.renderVignette(partialTicks, screenWidth, screenHeight);
        }
        this.renderBlink(screenWidth,screenHeight);
    }

    @Inject(method = "renderGameOverlay", at = @At("RETURN"))
    private void renderCornerText(float partialTicks, boolean hasScreen, int mouseX, int mouseY, CallbackInfo ci) {
        this.drawCornerText(true);
    }

    @Inject(method = "renderGameOverlayWithGuiDisabled", at = @At("RETURN"))
    private void renderCornerTextWithoutGui(float partialTicks, boolean hasScreen, int mouseX, int mouseY, CallbackInfo ci) {
        this.drawCornerText(false);
    }

    @Unique
    private void drawCornerText(boolean showMspt) {
        if (!NightmareMode.showBetaOverlay && (!showMspt || !NightmareMode.benchmarkPerformance)) return;
        FontRenderer fontRenderer = this.mc.fontRenderer;
        int screenWidth = new ScaledResolution(this.mc.gameSettings, this.mc.displayWidth, this.mc.displayHeight).getScaledWidth();
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(false);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        if (showMspt && NightmareMode.benchmarkPerformance) {
            fontRenderer.drawString(String.format("MSPT: %.2f", NightmareMode.MSPT), 2, 2, 0xFFFFFF);
        }
        this.renderBetaOverlay(screenWidth, fontRenderer);
        GL11.glPopAttrib();
    }

    @Unique
    private void renderBetaOverlay(int screenWidth, FontRenderer fontRenderer) {
        if (!NightmareMode.showBetaOverlay) return;

        String[] lines = {
                NightmareMode.betaEnvironmentLine + " - " + NightmareMode.betaBuildLineDifficulty,
                NightmareMode.betaBuildLine
//                , NightmareMode.betaDateLine
        };

        for (int lineIndex = 0; lineIndex < lines.length; lineIndex++) {
            String line = lines[lineIndex];
            if (line != null && !line.isEmpty()) {
                fontRenderer.drawString(line, screenWidth - fontRenderer.getStringWidth(line) - 2, 2 + lineIndex * 10, 0xFFFFFF);
            }
        }
    }


    @Unique private final List<CrackFragment> heartCrackFragments = new ArrayList<CrackFragment>();
    @Unique private long heartCrackLastNano = -1L;
    @Unique private boolean heartCrackPrevTrigger = false; // placeholder edge-trigger, see note below

    @Unique private void spawnHeartCrack(float originX, float originY) {
        int fragmentCount = 5;
        for (int i = 0; i < fragmentCount; i++) {
            float angle = (float) (this.rand.nextFloat() * Math.PI * 2.0);
            float speed = 18.0f + this.rand.nextFloat() * 14.0f;
            float vx = (float) Math.cos(angle) * speed;
            float vy = (float) Math.sin(angle) * speed - 10.0f; // slight upward pop
            float rotation = this.rand.nextFloat() * 360.0f;
            float rotationSpeed = (this.rand.nextFloat() - 0.5f) * 720.0f;
            float size = 6.0f + this.rand.nextFloat() * 3.0f;
            float maxLife = 0.65f + this.rand.nextFloat() * 0.25f;
            this.heartCrackFragments.add(new CrackFragment(originX, originY, vx, vy, rotation, rotationSpeed, size, maxLife));
        }
    }

    @Unique private void renderHeartCrack(int width, int height) {
        int left = width / 2 - 91;
        int top = height - 39;

        float maxHealth = this.mc.thePlayer.getMaxHealth();
        float absorption = this.mc.thePlayer.getAbsorptionAmount();

        int rows = MathHelper.ceiling_float_int((maxHealth + absorption) / 2.0F / 10.0F);
        int rowSpacing = Math.max(10 - (rows - 2), 3);

        int hp = (int) this.mc.thePlayer.getHealth();
        int heartIndex = (hp - 1) / 2;

        int row = heartIndex / 10;
        int heartX = left + (heartIndex % 10) * 8;
        int heartY = top - row * rowSpacing;

        if (this.mc.thePlayer.getHealth() <= 4.0F) {
            heartY += this.rand.nextInt(2);
        }

        boolean triggerNow = ((EntityPlayerExt)this.mc.thePlayer).nightmareMode$getHeartCrack();

        if (triggerNow && !this.heartCrackPrevTrigger) {
            spawnHeartCrack(heartX + 4.5f, heartY + 4.5f);
        }
        this.heartCrackPrevTrigger = triggerNow;

        if (this.heartCrackFragments.isEmpty()) {
            this.heartCrackLastNano = -1L;
            return;
        }

        long now = System.nanoTime();
        float delta = this.heartCrackLastNano < 0 ? 0.0f : (now - this.heartCrackLastNano) * 1.0E-9f;
        this.heartCrackLastNano = now;
        delta = Math.min(delta, 0.1f); // guard against lag spikes

        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(false);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        this.mc.getTextureManager().bindTexture(crack);

        Tessellator tess = Tessellator.instance;
        Iterator<CrackFragment> it = this.heartCrackFragments.iterator();

        while (it.hasNext()) {
            CrackFragment frag = it.next();

            frag.life -= delta;
            if (frag.life <= 0.0f) {
                it.remove();
                continue;
            }

            frag.vy += 60.0f * delta; // gravity
            frag.x += frag.vx * delta;
            frag.y += frag.vy * delta;
            frag.rotation += frag.rotationSpeed * delta;

            float alpha = frag.life / frag.maxLife;
            float half = frag.size * 0.5f;

            GL11.glPushMatrix();
            GL11.glTranslatef(frag.x, frag.y, 0.0f);
            GL11.glRotatef(frag.rotation, 0.0f, 0.0f, 1.0f);
            GL11.glColor4f(1.0f, 1.0f, 1.0f, alpha);

            tess.startDrawingQuads();
            tess.addVertexWithUV(-half, half, -90.0D, 0.0D, 1.0D);
            tess.addVertexWithUV(half, half, -90.0D, 1.0D, 1.0D);
            tess.addVertexWithUV(half, -half, -90.0D, 1.0D, 0.0D);
            tess.addVertexWithUV(-half, -half, -90.0D, 0.0D, 0.0D);
            tess.draw();

            GL11.glPopMatrix();
        }

        GL11.glDepthMask(true);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
    }

    @Unique
    private void renderVignetteNightmare(float brightness, int width, int height) {
        float vanillaTarget = 1.0F - brightness;
        boolean paused = this.mc.getIsGamePaused();

        if (vanillaTarget < 0.0F) {
            vanillaTarget = 0.0F;
        } else if (vanillaTarget > 1.0F) {
            vanillaTarget = 1.0F;
        }

        float fear = ((EntityPlayerExt)this.mc.thePlayer).nightmareMode$getFear();

        float vignetteFadeSpeed = fear > 0.2f ? 8.0F : 2.0f;

        ResourceLocation texture = vignette;


        if (Math.abs(fear) > 0.001f) {
            float lc = fear > 0.5f ? 0.0015f : 0.005f;
            if (!paused) {
                fear = NMUtils.lerp(lc, fear, 0f);
            }
            ((EntityPlayerExt)this.mc.thePlayer).nightmareMode$setFear(fear);
//            System.out.println(fear);
        } else {
            fear = 0f;
        }
        float vanillaContribution = vanillaTarget * 0.20F;

        long worldTime = this.mc.theWorld != null
                ? this.mc.theWorld.getTotalWorldTime()
                : 0L;

        float blink = (float)((Math.sin(worldTime * 0.08D) + 1.0D) * 0.1D);

        float blinkDarkness = blink * (fear > 0.2 ? 1 : 0);

        float target = 0.4F + vanillaContribution + fear * 0.5F + blinkDarkness;

        if(brightness >= 1.0f || fear == 0f) {
            target = Math.max(target / 2, 0.2f );
        }
        if (target < 0.0F) {
            target = 0.0F;
        } else if (target > 1.0F) {
            target = 1.0F;
        }

        long now = System.nanoTime();
        float dt = (now - this.vignetteLastUpdate) * 1.0E-9F;
        this.vignetteLastUpdate = now;

        float blend = 1.0F - (float)Math.exp(-vignetteFadeSpeed * dt);

        this.vignetteCurrent += (target - this.vignetteCurrent) * blend;

        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(false);
        GL11.glBlendFunc(GL11.GL_ZERO, GL11.GL_ONE_MINUS_SRC_COLOR);

        GL11.glColor4f(
                this.vignetteCurrent,
                this.vignetteCurrent,
                this.vignetteCurrent,
                1.0F
        );

        this.mc.getTextureManager().bindTexture(texture);

        Tessellator tess = Tessellator.instance;

        tess.startDrawingQuads();
        tess.addVertexWithUV(0.0D, height, -90.0D, 0.0D, 1.0D);
        tess.addVertexWithUV(width, height, -90.0D, 1.0D, 1.0D);
        tess.addVertexWithUV(width, 0.0D, -90.0D, 1.0D, 0.0D);
        tess.addVertexWithUV(0.0D, 0.0D, -90.0D, 0.0D, 0.0D);
        tess.draw();

        GL11.glDepthMask(true);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
    }
    @Unique private long blinkStartNano = -1L;

    @Unique private static final float BLINK_CLOSE_SECS = 0.85f;
    @Unique private static final float DROWNING_BLINK_CLOSE_SECS = 0.4f;
    @Unique private static final float BLINK_HOLD_SECS  = 1.0f;
    @Unique private static final float BLINK_OPEN_SECS  = 0.9f;
    @Unique private void renderBlink(int width, int height) {
        int blinkLength = ((EntityPlayerExt)this.mc.thePlayer).nightmareMode$getBlinkLength();
        if (blinkLength <= 0) {
            blinkStartNano = -1L;
            return;
        }
        if (this.mc.getIsGamePaused()) return;

        if (blinkLength > 0 && blinkStartNano < 0) {
            blinkStartNano = System.nanoTime();
        }

        if (blinkStartNano < 0) return;

        float elapsed = (System.nanoTime() - blinkStartNano) * 1.0E-9F;
        float closeSecs = blinkLength == 80 ? DROWNING_BLINK_CLOSE_SECS : BLINK_CLOSE_SECS;
        float totalSecs = closeSecs + BLINK_HOLD_SECS + BLINK_OPEN_SECS;
        float blinkAlpha;

        if (elapsed < closeSecs) {
            blinkAlpha = smootherstep(elapsed / closeSecs);

        } else if (elapsed < closeSecs + BLINK_HOLD_SECS) {
            blinkAlpha = 1.0f;

        } else if (elapsed < totalSecs) {
            float t = (elapsed - closeSecs - BLINK_HOLD_SECS) / BLINK_OPEN_SECS;
            blinkAlpha = 1.0f - smootherstep(t);

        } else {
            blinkStartNano = -1L;
            ((EntityPlayerExt)this.mc.thePlayer).nightmareMode$setBlinkLength(0);
            return;
        }

        if (blinkAlpha < 0.001f) return;

        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(false);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

        GL11.glColor4f(0.0f, 0.0f, 0.0f, blinkAlpha);

        Tessellator tess = Tessellator.instance;
        tess.startDrawingQuads();
        tess.addVertexWithUV(0.0D, height, -90.0D, 0.0D, 1.0D);
        tess.addVertexWithUV(width,  height, -90.0D, 1.0D, 1.0D);
        tess.addVertexWithUV(width,  0.0D,   -90.0D, 1.0D, 0.0D);
        tess.addVertexWithUV(0.0D,   0.0D,   -90.0D, 0.0D, 0.0D);
        tess.draw();

        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glDepthMask(true);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
    }


    /** Ken Perlin's smootherstep - C2 continuous, no velocity pop at endpoints */
    private float smootherstep(float t) {
        t = Math.max(0.0f, Math.min(1.0f, t));
        return t * t * t * (t * (t * 6.0f - 15.0f) + 10.0f);
    }

    @Unique private String getBloodMoonText(World world){
        long deltaToNextBM = NMUtils.getNextBloodMoonTime(world.getWorldTime()) - world.getWorldTime();
        deltaToNextBM /= 24000;
        deltaToNextBM = (long) Math.floor(deltaToNextBM);

        String when = null;
        if(deltaToNextBM == 16){
            when = I18n.getString("gui.bloodmoon.tonight");
        }

        if(deltaToNextBM == 1 || deltaToNextBM == 0){
            when = I18n.getString("gui.bloodmoon.tomorrow");
        }
        String text;

        if(when == null){
            text = "\247c" + I18n.getString("gui.bloodmoon.in") +" "+ deltaToNextBM + " " + I18n.getString("gui.bloodmoon.days");
        } else{
            text = "\247c" + I18n.getString("gui.bloodmoon") +" " + I18n.getString(when);
        }
        return text;
    }

    @Unique private boolean shouldShowBloodMoonCountdown(World world){
        if(NMUtils.getWorldProgress() > PREHARDMODE) return true;

        long portalTime = world.worldInfo.getData(NightmareMode.PORTAL_TIME);
        if(portalTime > world.getWorldTime()){
            long timeToNextBloodMoon = NMUtils.getNextBloodMoonTime(world.getWorldTime());
            return portalTime < timeToNextBloodMoon;
        }
        return false;
    }

    @Unique int heightField = 13;
    @Unique int widthField = 6;

    @Redirect(
            method = "renderGameOverlay",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/src/GuiIngame;drawTexturedModalRect(IIIIII)V",
                    ordinal = 0
            )
    )
    private void drawCenteredUnlockedHotbar(GuiIngame instance, int x, int y, int u, int v, int width, int height) {
        if (this.mc.thePlayer == null || this.mc.playerController.enableEverythingIsScrewedUpMode()) {
            return;
        }

        int unlockedSlots = NMInventoryLocks.getUnlockedHotbarSlots(this.mc.thePlayer);
        int offset = 1;
        if(unlockedSlots >= 9){
            offset = 3;
        }
        int unlockedWidth = unlockedSlots * 20 + offset;
        instance.drawTexturedModalRect(this.nightmareMode$getHotbarLeft(unlockedSlots), y, u, v, unlockedWidth, height);
    }

    @Redirect(
            method = "renderGameOverlay",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/src/GuiIngame;drawTexturedModalRect(IIIIII)V",
                    ordinal = 1
            )
    )
    private void drawCenteredUnlockedHotbarSelection(GuiIngame instance, int x, int y, int u, int v, int width, int height) {
        if (this.mc.thePlayer == null) {
            return;
        }

        int unlockedSlots = NMInventoryLocks.getUnlockedHotbarSlots(this.mc.thePlayer);
        int currentItem = Math.min(this.mc.thePlayer.inventory.currentItem, unlockedSlots - 1);
        instance.drawTexturedModalRect(this.nightmareMode$getHotbarLeft(unlockedSlots) - 1 + currentItem * 20, y, u, v, width, height);
    }

    @Redirect(
            method = "renderGameOverlay",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/src/GuiIngame;renderInventorySlot(IIIF)V"
            )
    )
    private void renderOnlyUnlockedHotbarItems(GuiIngame instance, int slot, int x, int y, float partialTicks) {
        if (this.mc.thePlayer == null) {
            return;
        }

        int unlockedSlots = NMInventoryLocks.getUnlockedHotbarSlots(this.mc.thePlayer);
        if (slot >= unlockedSlots) {
            return;
        }
        ItemStack stack = this.mc.thePlayer.inventory.mainInventory[slot];
        if (!com.itlesports.nightmaremode.util.NMItemStackUtils.isValid(stack)) return;
        int offset = 3;

        this.renderInventorySlot(slot, this.nightmareMode$getHotbarLeft(unlockedSlots) + slot * 20 + offset, y, partialTicks);
    }

    @Unique
    private int nightmareMode$getHotbarLeft(int unlockedSlots) {
        ScaledResolution scaledResolution = new ScaledResolution(this.mc.gameSettings, this.mc.displayWidth, this.mc.displayHeight);
        int offset = 1;
        if(unlockedSlots >= 9){
            offset = 3;
        }
        return scaledResolution.getScaledWidth() / 2 - (unlockedSlots * 20 + offset) / 2;
    }

    @Inject(method = "renderGameOverlay", at = @At("TAIL"))
    private void drawTamingArrow(float partialTicks, boolean hasScreen, int mouseX, int mouseY, CallbackInfo ci) {
        Minecraft mc = Minecraft.getMinecraft();

        if (mc.thePlayer == null || mc.theWorld == null
                || !(mc.thePlayer.ridingEntity instanceof EntityHorse horse)) return;


        // only show for untamed horses while riding
        if (!horse.isDead && !horse.isTame() && horse.riddenByEntity == mc.thePlayer) {
            // read the required direction stored by the horse (updated from packets)
            byte ordinal = ((IHorseTamingClient) horse).nm$getRequiredDirection();
            if (ordinal < 0 || ordinal >= EnumFacing.values().length) return;


            EnumFacing required = EnumFacing.values()[ordinal];

//            System.out.println("horse direction: " + ordinal + " | " + required + "| " + (horse.worldObj.isRemote ? "client" : "server"));

            float transparency = this.calcTransparencyForAngles(horse, mc.thePlayer);

            drawArrow(required, horse, transparency);

            FontRenderer fontRenderer = this.mc.fontRenderer;
            String textToShow = I18n.getString("gui.nm.horseTaming");
            int stringWidth = fontRenderer.getStringWidth(textToShow);

            ScaledResolution var5 = new ScaledResolution(this.mc.gameSettings, this.mc.displayWidth, this.mc.displayHeight);
            int iScreenX = var5.getScaledWidth();
            int iScreenY = var5.getScaledHeight();

            int textX = iScreenX / 2;
            int textY = iScreenY * 8 / 11;

            fontRenderer.drawStringWithShadow(textToShow, textX - stringWidth / 2, textY, 0XFFFFFF);
        }
//        if(Keyboard.isKeyDown(Keyboard.KEY_L)){
//            heightField -= 1;
//            System.out.println("height: " + heightField);
//        }
//        if(Keyboard.isKeyDown(Keyboard.KEY_K)){
//            widthField -= 1;
//            System.out.println("width: "+ widthField);
//        }
//        if(Keyboard.isKeyDown(Keyboard.KEY_O)){
//            heightField += 1;
//            System.out.println("height: " + heightField);
//        }
//        if(Keyboard.isKeyDown(Keyboard.KEY_P)){
//            widthField += 1;
//            System.out.println("width: "+ widthField);
//        }
//        if(Keyboard.isKeyDown(Keyboard.KEY_R)){
//            widthField = 6;
//            heightField = 14;
//        }
    }
    @Unique
    private int times_added = 0;

    @ModifyVariable(method = "drawFoodOverlay", ordinal = 1,
            at = @At(value = "LOAD", ordinal = 0), slice = @Slice(from = @At(value = "CONSTANT", args = "intValue=10", ordinal = 0)))
    private int modifyFoodOverlay2(int original_y) {
        return original_y - (times_added / 10) * 10;
    }

    @ModifyVariable(method = "drawFoodOverlay", ordinal = 0,
            at = @At(value = "LOAD", ordinal = 0), slice = @Slice(from = @At(value = "CONSTANT", args = "intValue=10", ordinal = 0)))
    private int modifyFoodOverlay3(int original_x) {
        int ret = original_x + (times_added++ / 10) * 80;
        times_added = ((times_added - 1) % 10) + 1;
        return ret;
    }

    @Inject(method = "drawFoodOverlay", at = @At("RETURN"))
    private void resetTimesAdded(CallbackInfo ci) {
        times_added = 0;
    }

    @Inject(method = "func_110327_a", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/Profiler;endStartSection(Ljava/lang/String;)V", ordinal = 1))
    private void resetTimesAdded2(CallbackInfo ci) {
        times_added = 0;
    }
    @ModifyConstant(method = "drawFoodOverlay", constant = @Constant(intValue = 10, ordinal = 0))
    private int modifyNiteFoodOverlay(int original) {
        if(mc.thePlayer == null) return original;
        if(!NightmareMode.nite){
            return (int) (((FoodStatsExt)mc.thePlayer.getFoodStats()).nightmareMode$getMaxFoodLevel() / 6F);
        }
        return (int) (NMUtils.getFoodShanksFromLevel(mc.thePlayer) / 6F);
    }

    @Unique private void drawVerticalProgressBar(int x, int y, int width, int height, int progress, int max, float transparency) {
        Tessellator tess = Tessellator.instance;

//        System.out.println("progress: " + progress);

        // Clamp progress
        float pct = Math.max(0f, Math.min(1f, (float) progress / (float) max));
        int filledHeight = (int) (pct * height);



        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

        // Draw background (dark gray)
        tess.startDrawingQuads();
        tess.setColorRGBA_F(0.2f, 0.2f, 0.2f, transparency);
        tess.addVertex(x, y + height, 0.0);
        tess.addVertex(x + width, y + height, 0.0);
        tess.addVertex(x + width, y, 0.0);
        tess.addVertex(x, y, 0.0);
        tess.draw();

        // Draw filled portion (green)
        tess.startDrawingQuads();
        tess.setColorRGBA_F(0f, 0.8f, 0f, transparency);
        tess.addVertex(x, y + height, 0.0);
        tess.addVertex(x + width, y + height, 0.0);
        tess.addVertex(x + width, y + height - filledHeight, 0.0);
        tess.addVertex(x, y + height - filledHeight, 0.0);
        tess.draw();

        // Optional: white outline
        GL11.glLineWidth(1.5f);
        tess.startDrawing(GL11.GL_LINE_LOOP);
        tess.setColorRGBA_F(1f, 1f, 1f, transparency);
        tess.addVertex(x, y + height, 0.0);
        tess.addVertex(x + width, y + height, 0.0);
        tess.addVertex(x + width, y, 0.0);
        tess.addVertex(x, y, 0.0);
        tess.draw();

        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
    }

    @Unique private void drawArrow(EnumFacing dir, EntityHorse horse, float transparency) {
        if (dir == null) return;

        Minecraft mc = Minecraft.getMinecraft();
        ScaledResolution sr = new ScaledResolution(mc.gameSettings, mc.displayWidth, mc.displayHeight);
        int sw = sr.getScaledWidth();
        int sh = sr.getScaledHeight();

        int cx = sw / 2;
        int cy = sh / 2 + 40; // below crosshair
        int arrowSize = 24;
        int shaftLength = heightField; // length of the arrow shaft
        int shaftWidth = widthField;   // width of the arrow shaft



        float angleDeg;
        // enum switches in mixins create a helper class that the production loader cannot load.
        if (dir == EnumFacing.SOUTH) angleDeg = 180f;
        else if (dir == EnumFacing.EAST) angleDeg = 90f;
        else if (dir == EnumFacing.WEST) angleDeg = -90f;
        else angleDeg = 0f;

        GL11.glPushMatrix();
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glTranslatef(cx, cy, 0f);
        GL11.glRotatef(angleDeg, 0f, 0f, 1f);

        Tessellator tess = Tessellator.instance;

        // ---- draw black fill first ----
        tess.startDrawingQuads();
        tess.setColorRGBA_F(0f, 0f, 0f, transparency);

        // shaft (centered vertically)
        tess.addVertex(-shaftWidth / 2f, shaftLength / 2f, 0.0);
        tess.addVertex(shaftWidth / 2f, shaftLength / 2f, 0.0);
        tess.addVertex(shaftWidth / 2f, -shaftLength / 2f, 0.0);
        tess.addVertex(-shaftWidth / 2f, -shaftLength / 2f, 0.0);
        tess.draw();

        // arrowhead (triangle tip)
        tess.startDrawing(GL11.GL_TRIANGLES);
        tess.setColorRGBA_F(0f, 0f, 0f, transparency);
        tess.addVertex(-arrowSize / 2.0, -shaftLength / 2.0, 0.0);
        tess.addVertex(arrowSize / 2.0, -shaftLength / 2.0, 0.0);
        tess.addVertex(0.0, -arrowSize / 2.0 - 6.0, 0.0); // tip
        tess.draw();

        // ---- draw white outline ----
        GL11.glLineWidth(2f);
        tess.startDrawing(GL11.GL_LINE_LOOP);
        tess.setColorRGBA_F(1f, 1f, 1f, transparency);
        // outline shaft
        tess.addVertex(-shaftWidth / 2f, shaftLength / 2f, 0.0);
        tess.addVertex(shaftWidth / 2f, shaftLength / 2f, 0.0);
        tess.addVertex(shaftWidth / 2f, -shaftLength / 2f, 0.0);
        tess.addVertex(-shaftWidth / 2f, -shaftLength / 2f, 0.0);
        tess.draw();

        tess.startDrawing(GL11.GL_LINE_LOOP);
        tess.setColorRGBA_F(1f, 1f, 1f, transparency);
        // outline arrowhead
        tess.addVertex(-arrowSize / 2.0, -shaftLength / 2.0, 0.0);
        tess.addVertex(arrowSize / 2.0, -shaftLength / 2.0, 0.0);
        tess.addVertex(0.0, -arrowSize / 2.0 - 6.0, 0.0);
        tess.draw();

        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glPopMatrix();

        int barX = cx + 20;
        int barY = cy - (32/2); // top of bar
        int barWidth = 6;
        int barHeight = 32;
        drawVerticalProgressBar(barX, barY, barWidth, barHeight, ((IHorseTamingClient)horse).nm$getTamingProgress(), 1000, transparency);

    }

    @Unique private float calcTransparencyForAngles(EntityHorse horseHost, EntityPlayer player){
        double horseYawRad = Math.toRadians(horseHost.rotationYawHead);
        Vec3 horseForward = Vec3.createVectorHelper(
                -Math.sin(horseYawRad), // x
                0.0,
                Math.cos(horseYawRad)  // z
        ).normalize();

        double playerYawRad = Math.toRadians(player.rotationYawHead);
        Vec3 playerForward = Vec3.createVectorHelper(
                -Math.sin(playerYawRad), // x
                0.0,
                Math.cos(playerYawRad)  // z
        ).normalize();


        double dotProduct = horseForward.dotProduct(playerForward);

        if (dotProduct <= 0.15f){
            return 0.15f;
        }
        return (float) Math.min(dotProduct, 1.0f);
    }




    @Unique
    private void renderText(String text, int stringWidth, int iScreenX, int iScreenY, FontRenderer fontRenderer, ArrayList<StatusEffect> activeStatuses){
        fontRenderer.drawStringWithShadow(text, iScreenX - stringWidth, iScreenY-(10 * (activeStatuses.size()+amountRendered)), 0XFFFFFF);
        amountRendered++;
    }

    @Unique
    String secToTime(int sec) {
        int seconds = sec % 60;
        int minutes = sec / 60;
        if (minutes > 0){
            if (minutes >= 60) {
                int hours = minutes / 60;
                minutes %= 60;
                if(hours >= 24) {
                    int days = hours / 24;
                    return String.format("%02d:%02d:%02d:%02d", days,hours%24, minutes, seconds);
                }
                return String.format("%02d:%02d:%02d", hours, minutes, seconds);
            }
            return String.format("%02d:%02d", minutes, seconds);
        }
        return String.format("0:%02d", seconds);
    }

}
