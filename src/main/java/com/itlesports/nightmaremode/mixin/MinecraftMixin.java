package com.itlesports.nightmaremode.mixin;

import api.AddonHandler;
import btw.BTWMod;
import com.itlesports.nightmaremode.util.JourneyThirst;
import com.itlesports.nightmaremode.util.NMFields;
import com.itlesports.nightmaremode.util.NightmareKeyBindings;
import com.itlesports.nightmaremode.nmgui.GuiJoiningWorld;
import com.itlesports.nightmaremode.util.interfaces.ZoomStateAccessor;
import com.itlesports.nightmaremode.client.CarcassHarvestClient;
import com.itlesports.nightmaremode.client.EnderArmorClient;
import com.itlesports.nightmaremode.util.FenceGateShape;
import com.itlesports.nightmaremode.util.VineGrowthRules;
import com.itlesports.nightmaremode.integration.emi.RecipeIndexExporter;
import com.itlesports.nightmaremode.integration.emi.RecipeCardExporter;
import com.itlesports.nightmaremode.network.StorageColorNet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.src.*;
import api.item.items.PlaceAsBlockItem;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Inject(method = "runTick", at = @At("TAIL"))
    private void tickScaryEvents(CallbackInfo ci) {
        com.itlesports.nightmaremode.client.ScaryEvents.tick();
        com.itlesports.nightmaremode.client.FishingClient.tick();
    }

    @Inject(method = "displayGuiScreen", at = @At("HEAD"), cancellable = true)
    private void clearScaryScreenState(GuiScreen next, CallbackInfo ci) {
        if (VineGrowthRules.isCanopyPending()) {
            if (this.currentScreen instanceof GuiJoiningWorld joining && joining.isStaged()
                    && !(next instanceof GuiJoiningWorld nextJoining && nextJoining.isStaged())) {
                ci.cancel();
                return;
            }
            if (next instanceof GuiConnecting) {
                ((Minecraft)(Object)this).displayGuiScreen(new GuiJoiningWorld(true));
                ci.cancel();
                return;
            }
        }
        if (currentScreen instanceof com.itlesports.nightmaremode.nmgui.GuiFishing fishing) {
            boolean leavingWorld = next instanceof GuiGameOver || next instanceof GuiDisconnected
                    || next instanceof GuiScreenDisconnectedOnline || next instanceof GuiDownloadTerrain || next instanceof GuiMainMenu;
            if (leavingWorld) fishing.allowClose();
            else if (!fishing.canClose() && thePlayer != null && !thePlayer.isDead && thePlayer.getHealth() > 0
                    && ((Minecraft)(Object)this).theWorld != null) {
                ci.cancel();
                return;
            }
        }
        com.itlesports.nightmaremode.client.ScaryEvents.screenChanging(next);
    }

    @Inject(method = "loadWorld(Lnet/minecraft/src/WorldClient;Ljava/lang/String;)V", at = @At("HEAD"))
    private void unloadScaryEvents(WorldClient next, String message, CallbackInfo ci) {
        FenceGateShape.invalidateCornerCache();
        if (currentScreen instanceof com.itlesports.nightmaremode.nmgui.GuiFishing fishing) fishing.allowClose();
        com.itlesports.nightmaremode.client.FishingClient.clear();
        if (next != null) com.itlesports.nightmaremode.skill.NMSkillNodes.refreshSlabItems();
        if (next == null) com.itlesports.nightmaremode.client.ScaryEvents.unload();
        else com.itlesports.nightmaremode.client.ScaryEvents.clear();
    }

    @Inject(method = "shutdownMinecraftApplet", at = @At("HEAD"))
    private void shutdownScaryEvents(CallbackInfo ci) {
        com.itlesports.nightmaremode.client.ScaryEvents.unload();
    }
    @Shadow public GameSettings gameSettings;
    @Shadow public GuiScreen currentScreen;
    @Shadow public EntityRenderer entityRenderer;
    @Shadow public EntityClientPlayerMP thePlayer;
    @Shadow public WorldClient theWorld;
    @Shadow public MovingObjectPosition objectMouseOver;
    @Shadow public PlayerControllerMP playerController;
    @Shadow private int rightClickDelayTimer;
    @Shadow private IntegratedServer theIntegratedServer;

    @Unique private boolean wasZooming = false;
    @Unique private float originalFov = 0.0f;
    @Unique private boolean nightmareMode$railExtensionActive;
    @Unique private boolean nightmareMode$automatedRailClick;
    @Unique private int nightmareMode$borrowedRailSlot = -1;
    /**
     * Vanilla drops its reference to an integrated server before its thread has
     * necessarily finished. Keep this reference until that thread confirms
     * it has stopped so a subsequent world launch cannot overlap it.
     */
    @Unique private MinecraftServer nightmareMode$serverAwaitingShutdown;

    @Inject(method = "loadWorld(Lnet/minecraft/src/WorldClient;Ljava/lang/String;)V", at = @At("HEAD"))
    private void nightmareMode$stopIntegratedServerBeforeUnloading(WorldClient world, String message, CallbackInfo ci) {
        if (world != null) {
            return;
        }
        if (this.theIntegratedServer != null) {
            this.nightmareMode$serverAwaitingShutdown = this.theIntegratedServer;
        }
        this.nightmareMode$waitForIntegratedServerShutdown();
    }

    @Inject(method = "launchIntegratedServer", at = @At("HEAD"), cancellable = true)
    private void nightmareMode$preventOverlappingIntegratedServers(String folderName, String worldName,
                                                                     WorldSettings settings, CallbackInfo ci) {
        if (VineGrowthRules.isCanopyPending()) {
            ((Minecraft)(Object)this).displayGuiScreen(new GuiJoiningWorld(false));
            ci.cancel();
            return;
        }
        WorldInfo info = ((Minecraft)(Object)this).getSaveLoader().getWorldInfo(folderName);
        if (info != null) {
            String profile = ((com.itlesports.nightmaremode.util.interfaces.BalanceWorldInfo)info).nm$getBalanceProfile();
            if (!com.itlesports.nightmaremode.world.BalanceProfile.active().equals(profile)) {
                ((Minecraft)(Object)this).displayGuiScreen(new com.itlesports.nightmaremode.nmgui.GuiBalanceMessage(
                        com.itlesports.nightmaremode.world.BalanceProfile.mismatch(profile)));
                ci.cancel();
                return;
            }
        }
        if (!this.nightmareMode$waitForIntegratedServerShutdown()) {
            // starting a second server after a failed shutdown corrupts the singleton used by login and packet handling.
            // returning to the menu is preferable to starting a server that will inevitably crash.
            // some call it code, I call it a cry for help
            ((Minecraft) (Object) this).displayGuiScreen(new GuiMainMenu());
            ci.cancel();
        }
    }

    @Inject(method = "launchIntegratedServerHostile", at = @At("HEAD"), cancellable = true)
    private void rejectGlobalWorldDifficultyMismatch(String folderName, String worldName, WorldSettings settings, CallbackInfo ci) {
        Minecraft minecraft = (Minecraft)(Object)this;
        WorldInfo info = minecraft.getSaveLoader().getSaveLoader2(folderName, false).loadWorldInfo();
        if (info == null) return;
        String profile = ((com.itlesports.nightmaremode.util.interfaces.BalanceWorldInfo)info).nm$getBalanceProfile();
        if (!com.itlesports.nightmaremode.world.BalanceProfile.matches(profile)) {
            minecraft.displayGuiScreen(new com.itlesports.nightmaremode.nmgui.GuiBalanceMessage(
                    com.itlesports.nightmaremode.world.BalanceProfile.mismatch(profile)));
            ci.cancel();
        }
    }

    /**
     * Vanilla closes the current screen as soon as the integrated server enters
     * its run loop. The client world does not exist until the login packet is
     * processed, so displayGuiScreen(null) immediately substitutes the main
     * menu for a few frames. Keep a non-interactive loading screen in place
     * until NetClientHandler replaces it with GuiDownloadTerrain.
     */
    @Redirect(method = "launchIntegratedServer", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/src/Minecraft;displayGuiScreen(Lnet/minecraft/src/GuiScreen;)V"))
    private void nightmareMode$keepLoadingScreenUntilLogin(Minecraft minecraft, GuiScreen ignored) {
        minecraft.displayGuiScreen(new GuiJoiningWorld());
    }

    @Unique
    private boolean nightmareMode$waitForIntegratedServerShutdown() {
        MinecraftServer server = this.nightmareMode$serverAwaitingShutdown;
        if (server == null && this.theIntegratedServer != null) {
            server = this.theIntegratedServer;
            this.nightmareMode$serverAwaitingShutdown = server;
        }
        if (server == null || server.isServerStopped()) {
            this.nightmareMode$serverAwaitingShutdown = null;
            return true;
        }

        server.initiateShutdown();
        long deadline = Minecraft.getSystemTime() + 10000L;
        while (!server.isServerStopped() && Minecraft.getSystemTime() < deadline) {
            try {
                Thread.sleep(25L);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        if (server.isServerStopped()) {
            this.nightmareMode$serverAwaitingShutdown = null;
            return true;
        }
        return false;
    }

    @Redirect(method = "runTick", at = @At(value = "INVOKE", target = "Lorg/lwjgl/input/Mouse;getEventDWheel()I", remap = false))
    private int nmBlockHotbarScrollWhenZoom() {
        if (entityRenderer instanceof ZoomStateAccessor accessor) {
            if (accessor.nightmareMode$isToggleZoomActive() && accessor.nightmareMode$isToggleZoomKeyHeld()) {
                return 0;
            }
        }
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0 && this.thePlayer != null) {
            com.itlesports.nightmaremode.util.NMInventoryLocks.cycleHotbar(this.thePlayer.inventory, wheel);
        }
        // consume the wheel once, before downstream nine-slot scrolling can clamp the result.
        return 0;
    }

    @ModifyArg(method = "startGame", at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/Display;setTitle(Ljava/lang/String;)V"))
    private String changeWindowText(String newTitle){
        return newTitle + " | Journey Mode v"+ AddonHandler.getModByID(NMFields.modID).getVersionString();
    }

    @Inject(method = "startGame", at = @At("TAIL"))
    private void startAutomatedRecipeExport(CallbackInfo ci) {
        VineGrowthRules.syncCanopySeed((Minecraft)(Object)this);
        RecipeIndexExporter.startAutomatedExport((Minecraft)(Object)this);
    }

    @Inject(method = "runGameLoop", at = @At("TAIL"))
    private void nightmareMode$refreshGateCornerCache(CallbackInfo ci) {
        FenceGateShape.refreshCornerCache((Minecraft)(Object)this);
    }

    @Inject(method = "screenshotListener", at = @At(value = "HEAD"))
    private void manageKeybinds(CallbackInfo ci) {
        if (Keyboard.isKeyDown(NightmareKeyBindings.nmZoomHold.keyCode) && this.currentScreen == null) {
            if (!this.wasZooming) {
                this.originalFov = this.gameSettings.fovSetting;
                this.wasZooming = true;
            }
            this.gameSettings.fovSetting = -1.2f;
        } else if (this.wasZooming) {
            this.gameSettings.fovSetting = originalFov;
            this.wasZooming = false;
        }
    }

    @Inject(method = "clickMouse", at = @At("HEAD"), cancellable = true)
    private void startOrBlockCarcassHarvest(int mouseButton, CallbackInfo ci) {
        if (mouseButton == 1 && StorageColorNet.tryDyeTarget((Minecraft) (Object) this)) {
            this.thePlayer.swingItem();
            this.rightClickDelayTimer = 4;
            ci.cancel();
            return;
        }
        if (mouseButton == 1 && !this.nightmareMode$automatedRailClick && GuiScreen.isCtrlKeyDown()
                && this.nightmareMode$isRailTarget()) {
            this.nightmareMode$railExtensionActive = !this.nightmareMode$railExtensionActive;
            if (!this.nightmareMode$railExtensionActive) {
                this.nightmareMode$restoreBorrowedRailSlot();
            }
        }
        if (mouseButton == 1 && EnderArmorClient.consumeEmptyHandUse((Minecraft)(Object)this)) {
            ci.cancel();
            return;
        }
        if (mouseButton == 1 && CarcassHarvestClient.consumeCarcassRightClick((Minecraft)(Object)this)) {
            ci.cancel();
            return;
        }
        if (mouseButton == 1 && this.currentScreen == null && this.thePlayer != null
                && (this.objectMouseOver == null || this.objectMouseOver.typeOfHit != EnumMovingObjectType.ENTITY)
                && JourneyThirst.canDrinkByHand(this.thePlayer)) {
            this.thePlayer.sendQueue.addToSendQueue(new Packet250CustomPayload(JourneyThirst.DRINK_CHANNEL, new byte[0]));
            this.rightClickDelayTimer = 4;
            ci.cancel();
        }
    }

    @Inject(method = "runTick", at = @At("TAIL"))
    private void tickCarcassHarvest(CallbackInfo ci) {
        CarcassHarvestClient.tick((Minecraft)(Object)this);
        this.nightmareMode$tickAutomaticRailExtension();
        boolean stopRequested = RecipeIndexExporter.consumeDevelopmentStopRequest()
                || RecipeIndexExporter.consumeAutomatedStopRequest();
        RecipeCardExporter.exportPending();
        if (stopRequested) {
            ((Minecraft)(Object)this).shutdown();
        }
    }

    @Unique
    private void nightmareMode$tickAutomaticRailExtension() {
        if (!this.nightmareMode$railExtensionActive) {
            return;
        }
        if (this.currentScreen != null || this.thePlayer == null || this.theWorld == null
                || !(this.thePlayer.ridingEntity instanceof EntityMinecartFurnace)
                || !this.nightmareMode$isRailTarget() || !this.nightmareMode$ensureRailInHand()) {
            this.nightmareMode$railExtensionActive = false;
            this.nightmareMode$restoreBorrowedRailSlot();
            return;
        }

        ItemStack held = this.thePlayer.inventory.getCurrentItem();
        if (this.playerController.onPlayerRightClick(this.thePlayer, this.theWorld, held,
                this.objectMouseOver.blockX, this.objectMouseOver.blockY, this.objectMouseOver.blockZ,
                this.objectMouseOver.sideHit, this.objectMouseOver.hitVec)) {
            this.thePlayer.swingItem();
        }
        if (held.stackSize == 0) {
            this.thePlayer.inventory.mainInventory[this.thePlayer.inventory.currentItem] = null;
        }
    }

    @Unique
    private boolean nightmareMode$isRailTarget() {
        return this.objectMouseOver != null && this.objectMouseOver.typeOfHit == EnumMovingObjectType.TILE
                && BlockRailBase.isRailBlock(this.theWorld.getBlockId(this.objectMouseOver.blockX,
                this.objectMouseOver.blockY, this.objectMouseOver.blockZ));
    }

    @Unique
    private boolean nightmareMode$ensureRailInHand() {
        ItemStack held = this.thePlayer.inventory.getCurrentItem();
        if (this.nightmareMode$isRailStack(held)) {
            return true;
        }
        if (this.nightmareMode$borrowedRailSlot >= 0) {
            return false;
        }
        for (int slot = 0; slot < this.thePlayer.inventory.mainInventory.length; ++slot) {
            if (!this.nightmareMode$isRailStack(this.thePlayer.inventory.mainInventory[slot])) {
                continue;
            }
            int activeSlot = this.thePlayer.inventory.currentItem;
            ItemStack activeStack = this.thePlayer.inventory.mainInventory[activeSlot];
            this.thePlayer.inventory.mainInventory[activeSlot] = this.thePlayer.inventory.mainInventory[slot];
            this.thePlayer.inventory.mainInventory[slot] = activeStack;
            this.nightmareMode$borrowedRailSlot = slot;
            return true;
        }
        return false;
    }

    @Unique
    private boolean nightmareMode$isRailStack(ItemStack stack) {
        if (stack == null || !(stack.getItem() instanceof PlaceAsBlockItem railItem)) {
            return false;
        }
        int railId = railItem.getBlockIDToPlace(this.theWorld, stack.getItemDamage(), 1, 0.5F, 0.5F, 0.5F);
        return railId > 0 && Block.blocksList[railId] instanceof BlockRailBase;
    }

    @Unique
    private void nightmareMode$restoreBorrowedRailSlot() {
        if (this.nightmareMode$borrowedRailSlot < 0 || this.thePlayer == null) {
            return;
        }
        int activeSlot = this.thePlayer.inventory.currentItem;
        ItemStack activeStack = this.thePlayer.inventory.mainInventory[activeSlot];
        this.thePlayer.inventory.mainInventory[activeSlot] = this.thePlayer.inventory.mainInventory[this.nightmareMode$borrowedRailSlot];
        this.thePlayer.inventory.mainInventory[this.nightmareMode$borrowedRailSlot] = activeStack;
        this.nightmareMode$borrowedRailSlot = -1;
    }
}
