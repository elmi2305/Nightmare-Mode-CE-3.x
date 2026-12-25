package com.itlesports.nightmaremode.mixin.entity;

import btw.item.items.ArcaneScrollItem;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.item.items.template.NMItem;
import net.minecraft.src.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.*;

@Mixin(EntityItem.class)
public abstract class EntityItemMixin extends Entity {
    @Shadow public abstract ItemStack getEntityItem();

    public EntityItemMixin(World par1World) {
        super(par1World);
    }

    @Inject(method = "onUpdate", at = @At("HEAD"), cancellable = true)
    private void nm$guardNullItemStack(org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
        ItemStack stack = this.getEntityItem();
        if (stack == null || stack.getItem() == null) {
            this.setDead();
            ci.cancel();
            return;
        }
        if (!this.worldObj.isRemote) {
            // Infinite Crude Torch dies permanently in rain or water -> becomes regular unlit torch
            if (stack.itemID == NMItems.infiniteCrudeTorch.itemID) {
                int bx = MathHelper.floor_double(this.posX);
                int by = MathHelper.floor_double(this.posY);
                int bz = MathHelper.floor_double(this.posZ);
                if (this.isInWater() || (this.worldObj.isRaining() && this.worldObj.canLightningStrikeAt(bx, by, bz))) {
                    this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "random.fizz", 0.6F, 2.2F);
                    ((EntityItem) (Object) this).setEntityItemStack(new ItemStack(btw.block.BTWBlocks.finiteUnlitTorch, 1));
                }
            }
            // Lightning Bolt item spawns lightning 3 seconds (60 ticks) after contacting ground!
            if (stack.itemID == NMItems.lightningBolt.itemID && this.onGround) {
                NBTTagCompound tag = stack.getTagCompound();
                if (tag == null) {
                    tag = new NBTTagCompound();
                    stack.setTagCompound(tag);
                }
                int groundTicks = tag.getInteger("GroundTicks") + 1;
                if (groundTicks >= 60) {
                    this.worldObj.addWeatherEffect(new EntityLightningBolt(this.worldObj, this.posX, this.posY, this.posZ));
                    this.setDead();
                    ci.cancel();
                } else {
                    tag.setInteger("GroundTicks", groundTicks);
                }
            }
        }
    }

    @Inject(method = "attackEntityFrom", at = @At("HEAD"),cancellable = true)
    private void bloodOrbImmunity(DamageSource par1DamageSource, float par2, CallbackInfoReturnable<Boolean> cir){
        if(this.getEntityItem() != null && !this.getIsItemBurnable(this.getEntityItem())){
            cir.setReturnValue(false);
        }
    }
    @Unique private static Set<Integer> nonFlammableItems = null;

    @Unique private Set<Integer> getNonFlammableItems() {
        if(nonFlammableItems != null) return nonFlammableItems;
        nonFlammableItems = new HashSet<>(Arrays.asList(
                NMItems.bloodOrb.itemID,
                Item.netherStar.itemID,
                NMItems.starOfTheBloodGod.itemID,
                Item.blazeRod.itemID,
                Item.blazePowder.itemID,
                Block.obsidian.blockID,
                NMItems.obsidianShard.itemID
        ));
        return nonFlammableItems;
    }

    @Unique
    private boolean getIsItemBurnable(ItemStack item){
        if(item == null) return false;

        if(getNonFlammableItems().contains(item.itemID)) return false;

        if(item.getItem() instanceof ArcaneScrollItem) return false;

        if(item.getItem() instanceof NMItem && ((NMItem) item.getItem()).isIndestructible()) return false;

        return true;
    }
}
