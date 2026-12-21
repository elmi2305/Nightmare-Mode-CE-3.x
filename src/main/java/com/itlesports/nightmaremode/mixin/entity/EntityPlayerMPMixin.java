package com.itlesports.nightmaremode.mixin.entity;

import api.world.WorldUtils;
import com.itlesports.nightmaremode.mixin.interfaces.DataSyncManagerAccess;

import btw.community.nightmaremode.NightmareMode;
import btw.item.BTWItems;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.skill.SkillHandler;
import com.itlesports.nightmaremode.skill.NMSkillNodes;
import com.itlesports.nightmaremode.skill.SkillRewardActions;
import com.itlesports.nightmaremode.skill.SkillTreeData;
import com.itlesports.nightmaremode.util.ArmorSetHelper;
import com.itlesports.nightmaremode.util.NetherRecall;
import com.itlesports.nightmaremode.util.NMInventoryLocks;
import com.itlesports.nightmaremode.util.NMUtils;
import com.itlesports.nightmaremode.util.interfaces.PhaseTransitEntity;
import com.itlesports.nightmaremode.util.interfaces.NetherPortalRespawnPlayer;
import com.itlesports.nightmaremode.world.JourneyProfile;
import com.itlesports.nightmaremode.util.interfaces.IPlayerDirectionTracker;
import com.itlesports.nightmaremode.world.PhasePortalManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.src.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static com.itlesports.nightmaremode.util.NMFields.PREHARDMODE;

@Mixin(EntityPlayerMP.class)
public abstract class EntityPlayerMPMixin extends EntityPlayer implements IPlayerDirectionTracker, NetherPortalRespawnPlayer {
    @Inject(method = "onItemPickup", at = @At("TAIL"))
    private void syncPickupIntoProgressiveRefillSlot(Entity item, int amount, CallbackInfo ci) {
        com.itlesports.nightmaremode.util.ProgressiveCraftingInventory.syncRefilledSlots((EntityPlayerMP)(Object)this);
    }

    @Inject(method = "onUpdate", at = @At("HEAD"))
    private void validateSkillRewardVersion(CallbackInfo ci) {
        com.itlesports.nightmaremode.skill.SkillRewardReload.validatePlayer(this);
    }

    @Unique private Boolean lastScaryEventsState;
    @Unique private int lastSentThirst = -1;

    @Inject(method = "onUpdateEntity", at = @At("TAIL"))
    private void syncThirstOnChange(CallbackInfo ci) {
        int thirst = this.getData(NightmareMode.THIRST);
        if (thirst == this.lastSentThirst) return;
        DataSyncManagerAccess.nm$syncPlayerData((EntityPlayerMP)(Object)this, this, NightmareMode.THIRST);
        this.lastSentThirst = thirst;
    }

    @Unique private int lastTesterSettings = -1;
    @Unique private NBTTagCompound lastOverworldPortal;

    @Override
    public NBTTagCompound nm$getLastOverworldPortal() {
        return this.lastOverworldPortal;
    }

    @Inject(method = "travelToDimension", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/src/ServerConfigurationManager;transferPlayerToDimension(Lnet/minecraft/src/EntityPlayerMP;I)V"))
    private void rememberOverworldPortal(int destination, CallbackInfo ci) {
        if (!this.inPortal || this.dimension != 0 || destination != -1
                || PhasePortalManager.getTransferTarget() != null) return;

        NBTTagCompound portal = new NBTTagCompound();
        portal.setDouble("X", this.posX);
        portal.setDouble("Y", this.boundingBox.minY);
        portal.setDouble("Z", this.posZ);
        portal.setFloat("Yaw", this.rotationYaw);
        this.lastOverworldPortal = portal;
    }

    @Inject(method = "writeEntityToNBT", at = @At("TAIL"))
    private void saveOverworldPortal(NBTTagCompound tag, CallbackInfo ci) {
        if (this.lastOverworldPortal != null) tag.setCompoundTag("NmLastOverworldPortal", this.lastOverworldPortal);
    }

    @Inject(method = "readEntityFromNBT", at = @At("TAIL"))
    private void loadOverworldPortal(NBTTagCompound tag, CallbackInfo ci) {
        this.lastOverworldPortal = tag.hasKey("NmLastOverworldPortal") ? tag.getCompoundTag("NmLastOverworldPortal") : null;
    }

    @Inject(method = "onUpdate", at = @At("TAIL"))
    private void syncScaryEventsState(CallbackInfo ci) {
        if (this.ticksExisted % 20 == 0) {
            com.itlesports.nightmaremode.world.SandboxRules.recordSurvivalInventory(this);
        }
        NMInventoryLocks.dropLockedItems(this, false);
        if (lastScaryEventsState == null || lastScaryEventsState != NightmareMode.scaryEvents) {
            com.itlesports.nightmaremode.network.ScaryEventNet.sendState((EntityPlayerMP)(Object)this);
            lastScaryEventsState = NightmareMode.scaryEvents;
        }
        int testerSettings = com.itlesports.nightmaremode.network.TesterSettingsNet.currentMask();
        if (lastTesterSettings != testerSettings) {
            com.itlesports.nightmaremode.network.TesterSettingsNet.sendState((EntityPlayerMP)(Object)this);
            lastTesterSettings = testerSettings;
        }
    }
    @Shadow public MinecraftServer mcServer;
    @Shadow public NetServerHandler playerNetServerHandler;
    @Shadow public abstract void sendChatToPlayer(ChatMessageComponent par1ChatMessageComponent);

    public EntityPlayerMPMixin(World par1World, String par2Str) {
        super(par1World, par2Str);
    }

    @Inject(method = "travelToDimension", at = @At("HEAD"), cancellable = true)
    private void gateNetherAccessBehindSkill(int par1, CallbackInfo ci) {
        if (PhasePortalManager.getTransferTarget() == null
                && ((PhaseTransitEntity)this).nm$mustLeavePhasePortal()) {
            ci.cancel();
            return;
        }
        if (NightmareMode.devMode) return;
        if (par1 == -1 && !SkillHandler.hasNetherAccess((EntityPlayer)(Object)this)) {
            SkillHandler.sendStatus((EntityPlayer)(Object)this,
                    "Nether access requires " + SkillRewardActions.NETHER_ACCESS_PROGRESS_REQUIRED + " Nether access progress nodes.");
            ci.cancel();
        }
        if (par1 == 1 && !SkillHandler.isUnlocked((EntityPlayer)(Object)this, NMSkillNodes.BRING_END_ACCORD)) {
            SkillHandler.sendStatus((EntityPlayer)(Object)this, "End access requires the End Accord skill.");
            ci.cancel();
        }
    }
    @Inject(method = "clonePlayer", at = @At("TAIL"))
    private void retainPreHardmodeIfhyDeathInventory(EntityPlayer oldPlayer, boolean playerLeavingTheEnd, CallbackInfo ci) {
        this.lastOverworldPortal = ((NetherPortalRespawnPlayer)oldPlayer).nm$getLastOverworldPortal();
        SkillTreeData progress = SkillHandler.getPlayerData(this);
        progress.netherPostCompletedTiers |= com.itlesports.nightmaremode.util.NetherPostProgress.completedTiers(oldPlayer);
        this.setData(NightmareMode.SKILL_TREE, progress);
        if (!playerLeavingTheEnd) {
            this.setData(NightmareMode.THIRST, 100);
            this.setData(NightmareMode.TEMPERATURE, 0);
            this.setData(NightmareMode.OUTER_COLD_EXPOSURE, 0);
            progress.thirstProgress = 0;
            progress.dehydrationTicks = 0;
        }
        if (!playerLeavingTheEnd && (NMUtils.getWorldProgress() == PREHARDMODE
                || com.itlesports.nightmaremode.world.BalanceProfile.isCombatEasy())) {
            this.inventory.copyInventory(oldPlayer.inventory);
        }
        if (!playerLeavingTheEnd && oldPlayer.dimension == -1) {
            for (int slot = 0; slot < this.inventory.armorInventory.length; ++slot) {
                ItemStack armor = oldPlayer.inventory.armorInventory[slot];
                this.inventory.armorInventory[slot] = armor == null ? null : armor.copy();
            }
        }
        if (!playerLeavingTheEnd) {
            for (int slot = 0; slot < oldPlayer.inventory.mainInventory.length; ++slot) {
                ItemStack stack = oldPlayer.inventory.mainInventory[slot];
                if (NMInventoryLocks.isSoulbound(stack)) this.inventory.mainInventory[slot] = stack.copy();
            }
            NMInventoryLocks.relocateSkillBooks(this);
        }
    }

    @Inject(method = "displayGUIEnchantment", at = @At("HEAD"), cancellable = true)
    private void gateEnchantmentTable(int x, int y, int z, String name, CallbackInfo ci) {
        if (!SkillHandler.getPlayerData((EntityPlayer)(Object)this).canUseEnchantmentTable
                && !SkillHandler.isUnlocked(this, NMSkillNodes.BRING_ANCIENT_MANUSCRIPT)) {
            SkillHandler.sendStatus((EntityPlayer)(Object)this, "Requires skill: Ancient Enchanting - Bring an ancient manuscript.");
            ci.cancel();
        }
    }

    @Inject(method = "displayGUIBrewingStand", at = @At("HEAD"), cancellable = true)
    private void gateBrewingStand(TileEntityBrewingStand brewingStand, CallbackInfo ci) {
        if (!SkillHandler.getPlayerData((EntityPlayer)(Object)this).canUseBrewingStand) {
            SkillHandler.sendStatus((EntityPlayer)(Object)this, "Requires skill: Witch Wart Alchemy - Bring 64 witch warts.");
            ci.cancel();
        }
    }


    @Inject(method = "updateGloomState", at = @At(value = "FIELD", target = "Lnet/minecraft/src/EntityPlayerMP;inGloomCounter:I",ordinal = 0))
    private void increaseGloomRate(CallbackInfo ci){
        this.inGloomCounter += 5; // gloom goes up 6x faster
    }

    @Unique public boolean isChickenTired(EntityChicken chicken){
        return chicken.isPotionActive(Potion.damageBoost);
        // mirror of isTired() in EntityChickenMixin
    }

    @Unique public boolean isChickenAirborne(EntityChicken chicken){
        return chicken.motionY != 0;
    }
    @Unique private EnumFacing serverHeldDirection;

    @Override
    public EnumFacing nm$getHeldDirection() {
        return serverHeldDirection;
    }

    @Override
    public void nm$setHeldDirectionServer(EnumFacing dir) {
        this.serverHeldDirection = dir;
    }

    @Inject(method = "onUpdate", at = @At("HEAD"))
    private void manageChickenRider(CallbackInfo ci){
        NetherRecall.tick((EntityPlayerMP)(Object)this);
        if(this.ridingEntity instanceof EntityChicken chicken && NMUtils.getIsMobEclipsed(chicken)) {
            // Allow chicken to fly up if the player is holding jump

            if(chicken.motionY < -0.1){
                chicken.motionY = -0.1;
            }

            if(this.isChickenTired(chicken)) return;
            if (this.isJumping) {
                chicken.motionY = 0.12;
            }

            chicken.rotationYaw = this.rotationYaw;
            chicken.rotationPitch = this.rotationPitch * 0.5F;


            float strafe = this.moveStrafing;
            float forward = this.moveForward;
            float speed = 0.024f;

            // Increase speed when sprinting
            if (this.isSprinting()) {
                speed = 0.035f;
            }

            // Move the chicken
            if (this.isChickenAirborne(chicken)) {
                chicken.moveFlying(strafe, forward, speed);
            } else {
                if (!this.worldObj.isRemote) {
                    chicken.moveEntityWithHeading(strafe / 6, forward / 6);
                }
            }

            this.prevLimbSwingAmount = this.limbSwingAmount;
            double var8 = this.posX - this.prevPosX;
            double var5 = this.posZ - this.prevPosZ;
            float var7 = MathHelper.sqrt_double(var8 * var8 + var5 * var5) * 4.0F;

            if (var7 > 1.0F) {
                var7 = 1.0F;
            }

            this.limbSwingAmount += (var7 - this.limbSwingAmount) * 0.4F;
            this.limbSwing += this.limbSwingAmount;
        }
    }



    @Inject(method = "isInGloom", at = @At("HEAD"),cancellable = true)
    private void noGloomIfWearingEnderSpectacles(CallbackInfoReturnable<Boolean> cir){
        if((this.getCurrentItemOrArmor(4) != null && this.getCurrentItemOrArmor(4).itemID == BTWItems.enderSpectacles.itemID)
                || ArmorSetHelper.isWearingCompleteDarkSet(this)
                || ArmorSetHelper.isWearingCompleteQuicksilverSet(this)){
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "onUpdate", at = @At("TAIL"))
    private void manageNetherThreeDayPeriod(CallbackInfo ci){
        if(this.ticksExisted % 20 != 0) return;

        long targetTime = this.worldObj.worldInfo.getNBTTagCompound().getLong("PortalTime");
        if(targetTime != 0 && this.worldObj.getWorldTime() > targetTime && !WorldUtils.gameProgressHasNetherBeenAccessedServerOnly()) {
            ChatMessageComponent text2 = new ChatMessageComponent();
            text2.addKey("world.hardmodeBegin");
            text2.setColor(EnumChatFormatting.DARK_RED);
            this.sendChatToPlayer(text2);
            this.playSound("mob.wither.death", 0.9f, 0.905f);
            WorldUtils.gameProgressSetNetherBeenAccessedServerOnly();
            NightmareMode.sendNetherLightmapUpdateToClients();
            ((WorldProviderHell)this.worldObj.provider).generateLightBrightnessTable();

        }
    }

    @Inject(method = "onUpdate", at = @At("TAIL"))
    private void keepUnprotectedPlayerBurningInNether(CallbackInfo ci) {
        if (this.dimension == -1 && !ArmorSetHelper.isProtectedFromNetherAmbientHeat(this) && !NightmareMode.devMode) {
            // refreshing every tick pins shortened burn timers between damage ticks.
            if (!this.isBurning()) this.setFire(2);
        }
    }

    @Inject(method = "onDeath", at = @At("TAIL"))
    private void clearFatigueOnDeath(DamageSource source, CallbackInfo ci) {
        this.setData(NightmareMode.FATIGUE, 0);
    }

    @Inject(method = "onDeath", at = @At("HEAD"))
    private void dropCursorStackOnDeath(DamageSource source, CallbackInfo ci) {
        if (this.worldObj.getGameRules().getGameRuleBooleanValue("keepInventory")) return;
        ItemStack cursorStack = this.inventory.getItemStack();
        if (cursorStack == null) return;
        this.inventory.setItemStack(null);
        this.dropPlayerItem(cursorStack);
        this.playerNetServerHandler.sendPacketToPlayer(new Packet103SetSlot(-1, -1, null));
    }

    @Inject(method = "onDeath", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/EntityPlayerMP;addStat(Lnet/minecraft/src/StatBase;I)V", shift = At.Shift.AFTER))
    private void recordPlayerDeath(DamageSource par1DamageSource, CallbackInfo ci){
        if (!this.worldObj.isRemote) {
            JourneyProfile profile = JourneyProfile.getOrCreate(this.worldObj);
            profile.deaths++;
            this.worldObj.setData(NightmareMode.JOURNEY_PROFILE, profile);
        }
    }

    @Redirect(method = "onStruckByLightning", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/EntityPlayerMP;dealFireDamage(I)V"))
    private void dealMagicDamage(EntityPlayerMP instance, int i){
        this.attackEntityFrom(DamageSource.magic, 2 + this.rand.nextInt(2));
        // makes fire resistance not bypass the lightning damage
    }

    @Inject(method = "onStruckByLightning",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/src/EntityPlayerMP;addPotionEffect(Lnet/minecraft/src/PotionEffect;)V", ordinal = 1, shift = At.Shift.AFTER))
    private void addLightningEffects(EntityLightningBolt boltEntity, CallbackInfo ci){
        this.addPotionEffect(new PotionEffect(Potion.moveSlowdown.getId(), 40, 0, true));
        this.addPotionEffect(new PotionEffect(Potion.digSlowdown.getId(), 160, 0, true));
        this.addPotionEffect(new PotionEffect(Potion.confusion.getId(), 60, 0, true));
        this.addPotionEffect(new PotionEffect(Potion.blindness.getId(), 60, 0, true));
        this.addPotionEffect(new PotionEffect(Potion.weakness.getId(), 160, 0, true));
    }

    @Inject(method = "travelToDimension", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/EntityPlayerMP;triggerAchievement(Lnet/minecraft/src/StatBase;)V",ordinal = 1))
    private void manageEndDialogue(int par1, CallbackInfo ci){
        ChatMessageComponent text2 = new ChatMessageComponent();
        text2.addKey("bosses.dragons.journeyEnd");
        text2.setColor(EnumChatFormatting.LIGHT_PURPLE);
        this.mcServer.getConfigurationManager().sendChatMsg(text2);
    }

}
