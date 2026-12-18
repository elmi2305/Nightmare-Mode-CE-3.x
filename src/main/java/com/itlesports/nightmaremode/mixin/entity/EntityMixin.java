package com.itlesports.nightmaremode.mixin.entity;

import api.entity.mob.KickingAnimal;
import btw.community.nightmaremode.NightmareMode;
import com.itlesports.nightmaremode.block.NMBlocks;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.item.items.bloodItems.ItemBloodOrb;
import com.itlesports.nightmaremode.util.NMUtils;
import com.itlesports.nightmaremode.util.interfaces.PhaseTransitEntity;
import com.itlesports.nightmaremode.worldgen.OverworldTierHelper;
import net.minecraft.src.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin implements PhaseTransitEntity {
    @Inject(method = "travelToDimension", at = @At("HEAD"), cancellable = true)
    private void blockEarlyNetherContainerTransport(int dimension, CallbackInfo ci) {
        Entity entity = (Entity)(Object)this;
        if (dimension == -1 && entity.worldObj.provider.dimensionId != -1
                && entity instanceof EntityMinecartContainer
                && !com.itlesports.nightmaremode.util.NetherPostProgress.worldData(entity.worldObj).netherVillagerTier1Complete) {
            ci.cancel();
        }
    }

    // event mobs roll one orb at a time. filter before easy-mode duplication,
    // leaving inventory drops and condenser pickup alone.
    @Inject(method = "dropItem", at = @At("HEAD"), cancellable = true)
    private void rollBloodOrbDrop(int id, int count, CallbackInfoReturnable<EntityItem> cir) {
        Entity entity = (Entity)(Object)this;
        if (NMItems.bloodOrb != null && id == NMItems.bloodOrb.itemID && entity instanceof EntityLivingBase
                && !(entity instanceof EntityPlayer) && !entity.worldObj.isRemote
                && entity.worldObj.rand.nextFloat() >= ItemBloodOrb.dropRate(entity.worldObj)) {
            cir.setReturnValue(null);
        }
    }

    @Unique private boolean expandingEasyLoot;

    @Inject(method = "entityDropItem", at = @At("HEAD"), cancellable = true)
    private void improveEasyMobDrops(ItemStack stack, float offset, CallbackInfoReturnable<EntityItem> cir) {
        Entity entity = (Entity)(Object)this;
        if (this.expandingEasyLoot || stack == null || entity.worldObj.isRemote || !com.itlesports.nightmaremode.world.BalanceProfile.isEasy()
                || !(entity instanceof EntityLivingBase) || entity instanceof EntityPlayer
                || !(entity instanceof IMob || entity instanceof EntityAnimal || entity instanceof EntitySquid || entity instanceof IBossDisplayData)
                || stack.getItem().getMaxDamage() > 0 && !(stack.getItem() instanceof ItemFood)
                    && stack.getItem() != Item.netherStar
                || stack.getItem() instanceof ItemBlock && !(entity instanceof IBossDisplayData)) return;
        com.itlesports.nightmaremode.util.interfaces.EasyMobLoot loot = (com.itlesports.nightmaremode.util.interfaces.EasyMobLoot)entity;
        int multiplier = loot.nm$getDeathLootMultiplier();
        if (multiplier <= 1) return;
        int remaining = stack.stackSize * multiplier;
        loot.nm$recordDeathDrop(stack.itemID);
        EntityItem firstDrop = null;
        this.expandingEasyLoot = true;
        try {
            while (remaining > 0) {
                ItemStack result = stack.copy();
                result.stackSize = Math.min(remaining, stack.getMaxStackSize());
                remaining -= result.stackSize;
                EntityItem dropped = entity.entityDropItem(result, offset);
                if (firstDrop == null) firstDrop = dropped;
            }
        } finally {
            this.expandingEasyLoot = false;
        }
        cir.setReturnValue(firstDrop);
    }

    @Unique private int nm$phaseOrigin = -1;
    @Unique private boolean nm$mustLeavePhasePortal;

    @Shadow public abstract void flingAwayFromEntity(Entity repulsingEntity, double dForceMultiplier);

    @Override public int nightmareMode$getPhaseOrigin() { return this.nm$phaseOrigin; }
    @Override public void nightmareMode$setPhaseOrigin(int origin) { this.nm$phaseOrigin = origin; }
    @Override public boolean nm$mustLeavePhasePortal() { return this.nm$mustLeavePhasePortal; }
    @Override public void nm$setMustLeavePhasePortal(boolean mustLeave) { this.nm$mustLeavePhasePortal = mustLeave; }

    @Inject(method = "writeToNBT", at = @At("TAIL"))
    private void writePhaseOrigin(NBTTagCompound tag, CallbackInfo ci) {
        if (this.nm$phaseOrigin >= 0) tag.setInteger("NmPhaseOrigin", this.nm$phaseOrigin);
        if (this.nm$mustLeavePhasePortal) tag.setBoolean("NmMustLeavePhasePortal", true);
    }

    @Inject(method = "readFromNBT", at = @At("TAIL"))
    private void readPhaseOrigin(NBTTagCompound tag, CallbackInfo ci) {
        this.nm$phaseOrigin = tag.hasKey("NmPhaseOrigin") ? tag.getInteger("NmPhaseOrigin") : -1;
        this.nm$mustLeavePhasePortal = tag.getBoolean("NmMustLeavePhasePortal");
    }

    @Inject(method = "onEntityUpdate", at = @At("TAIL"))
    private void releasePhasePortalExitLock(CallbackInfo ci) {
        Entity entity = (Entity)(Object)this;
        // retain the birthplace of deadzone endermen and ghasts after they travel.
        if (!entity.worldObj.isRemote && this.nm$phaseOrigin < 0
                && (entity.getClass() == EntityEnderman.class || entity.getClass() == EntityGhast.class)) {
            this.nm$phaseOrigin = OverworldTierHelper.getRegion(entity.worldObj, entity.posX, entity.posZ).ordinal();
        }
        if (entity.worldObj.isRemote || !this.nm$mustLeavePhasePortal) return;
        AxisAlignedBB box = entity.boundingBox;
        int minX = MathHelper.floor_double(box.minX);
        int maxX = MathHelper.floor_double(box.maxX - 1.0E-7D);
        int minY = MathHelper.floor_double(box.minY);
        int maxY = MathHelper.floor_double(box.maxY - 1.0E-7D);
        int minZ = MathHelper.floor_double(box.minZ);
        int maxZ = MathHelper.floor_double(box.maxZ - 1.0E-7D);

        for (int x = minX; x <= maxX; ++x) for (int y = minY; y <= maxY; ++y) for (int z = minZ; z <= maxZ; ++z) {
            int id = entity.worldObj.getBlockId(x, y, z);
            if (id == NMBlocks.phasePortal.blockID || (Block.blocksList[id] != null
                    && Block.blocksList[id].blockMaterial == Material.portal)) return;
        }
        this.nm$mustLeavePhasePortal = false;
    }


    @Inject(method = "setInPortal", at = @At("HEAD"), cancellable = true)
    private void preventPortalReentry(CallbackInfo ci) {
        if (this.nm$mustLeavePhasePortal) {
            Entity entity = (Entity)(Object)this;
            entity.timeUntilPortal = entity.getPortalCooldown();
            ci.cancel();
        }
    }

    @Inject(method = "tryToSetFireToBlocksInContact", at = @At("HEAD"), cancellable = true)
    private void manageFireSpreadFromBurningEntities(CallbackInfo ci){
        Entity self = (Entity) (Object) this;
        int prog = NMUtils.getWorldProgress();

        if(prog > 0 && self instanceof EntityZombie) return;

        if (prog > 1) return;

        ci.cancel();
    }

    @Inject(method = "getBlockExplosionResistance", at = @At("HEAD"),cancellable = true)
    private void injectCorrectlyParameterizedExplosionMethod(Explosion par1Explosion, World par2World, int par3, int par4, int par5, Block par6Block, CallbackInfoReturnable<Float> cir){
        Entity thisObj = (Entity) (Object) this;
        cir.setReturnValue(par6Block.getExplosionResistance(thisObj, par2World, par3, par4, par5));
        return;
    }


    @Inject(method = "updateRiderPosition", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/Entity;setPosition(DDD)V", shift = At.Shift.AFTER))
    private void riderHeightOffset(CallbackInfo ci) {
        Entity thisObj = (Entity) (Object) this;
        if (thisObj.riddenByEntity instanceof EntityEnderCrystal) {
            thisObj.riddenByEntity.setPosition(thisObj.posX, thisObj.posY - 0.5125D + thisObj.riddenByEntity.getYOffset(), thisObj.posZ);
        }
    }

    @Redirect(method = "onStruckByLightning", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/Entity;dealFireDamage(I)V"))
    private void endermenImmuneToLightning(Entity instance, int par1) {
        Entity thisObj = (Entity) (Object) this;
        if (!thisObj.isImmuneToFire() && !(thisObj instanceof EntityEnderman)) {
            thisObj.attackEntityFrom(DamageSource.inFire, par1);
        }
    }

    @Redirect(method = "moveEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/Entity;isSneaking()Z"))
    private boolean manageAprilFoolsSneaking(Entity instance){
        if(NightmareMode.isAprilFools){
            return false;
        }
        return instance.isSneaking();
    }

    @Inject(method = "onKickedByAnimal", at = @At("HEAD"),cancellable = true)
    private void increaseKickKnockbackOnEclipse(KickingAnimal kickingAnimal, CallbackInfo ci){
        if(NMUtils.getIsMobEclipsed(kickingAnimal)){
            this.flingAwayFromEntity(kickingAnimal, 3);
            ci.cancel();
        }
    }
}
