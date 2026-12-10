package com.itlesports.nightmaremode.mixin.blocks;

import btw.block.tileentity.CampfireTileEntity;
import btw.crafting.manager.CampfireCraftingManager;
import com.itlesports.nightmaremode.skill.CampfireSkillGates;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.item.items.ItemWaterVessel;
import com.itlesports.nightmaremode.util.elements.NMDifficultyParam;
import net.minecraft.src.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CampfireTileEntity.class)
public class CampfireTileEntityMixin {
    @Redirect(method = {"updateCookState", "getIsCooking"}, at = @At(value = "INVOKE",
            target = "Lbtw/crafting/manager/CampfireCraftingManager;getRecipeResult(I)Lnet/minecraft/src/ItemStack;"))
    private ItemStack enforceWorldCookingSkill(CampfireCraftingManager manager, int inputId) {
        if (this.cookStack != null
                && this.cookStack.getItem() instanceof ItemWaterVessel vessel
                && vessel.isDirty()) return vessel.purify(this.cookStack);
        return CampfireSkillGates.isLocked(((CampfireTileEntity)(Object)this).worldObj, inputId)
                ? null : manager.getRecipeResult(inputId);
    }

    @ModifyVariable(method = "addBurnTime", at = @At("HEAD"), argsOnly = true, remap = false)
    private int economicalEasyCampfires(int burnTime) {
        return com.itlesports.nightmaremode.world.BalanceProfile.isEasy() ? burnTime * 2 : burnTime;
    }
    @Shadow(remap = false) private int cookBurningCounter;
    @Shadow(remap = false) private ItemStack cookStack;

    @ModifyVariable(method = "updateCookState", at = @At(value = "STORE"), ordinal = 0, remap = false)
    private int keepSapFromBurning(int fireLevel) {
        return this.cookStack != null && (this.cookStack.itemID == NMItems.cupOfSap.itemID
                || this.cookStack.itemID == NMItems.thickenedSap.itemID || this.cookStack.getItem() instanceof ItemWaterVessel)
                ? Math.min(fireLevel, 2) : fireLevel;
    }

    @Inject(method = "getIsFoodBurning", at = @At("HEAD"), cancellable = true, remap = false)
    private void sapIsNotFood(CallbackInfoReturnable<Boolean> cir) {
        if (this.cookStack != null && (this.cookStack.itemID == NMItems.cupOfSap.itemID
                || this.cookStack.itemID == NMItems.thickenedSap.itemID || this.cookStack.getItem() instanceof ItemWaterVessel)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "updateCookState", at = @At(value = "FIELD", target ="Lbtw/item/BTWItems;burnedMeat:Lnet/minecraft/src/Item;", shift = At.Shift.AFTER))
    private void incrementBurnTimer(CallbackInfo ci){
        this.cookBurningCounter += (((CampfireTileEntity)(Object)this).worldObj.getDifficultyParameter(NMDifficultyParam.ShouldMobsBeBuffed.class) ? 5 : 1);
        // food burns 6x faster, taking 20 seconds to burn instead of 2 minutes
    }

    @ModifyConstant(method = "updateEntity", constant = @Constant(floatValue = 0.05f, ordinal = 0))
    private float modifyChanceOfFireSpread(float constant) {
        return 10000f;
    }

    @ModifyConstant(method = "updateCookState", constant = @Constant(intValue = 4800), remap = false)
    private int increaseCookTime(int constant) {
        if (this.cookStack != null && this.cookStack.getItem() instanceof ItemWaterVessel vessel && vessel.isDirty()) {
            return com.itlesports.nightmaremode.util.EasyBalance.processingTicks(400);
        }
        return com.itlesports.nightmaremode.util.EasyBalance.processingTicks(7000);
    }
}
