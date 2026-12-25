package com.itlesports.nightmaremode.item.items.christmas;

import api.item.items.SwordItem;
import net.minecraft.src.*;

public class ItemCreeperOysterSword extends SwordItem {
    public ItemCreeperOysterSword(int itemId) {
        super(itemId, EnumToolMaterial.IRON);
        this.maxStackSize = 1;
        this.setMaxDamage(240);
        this.setCreativeTab(CreativeTabs.tabCombat);
        this.setUnlocalizedName("nmCreeperOysterSword");
        this.setTextureName("nightmare:nmCreeperOysterSword");
    }

    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
        if (!attacker.worldObj.isRemote && target != null) {
            double dx = target.posX - attacker.posX;
            double dz = target.posZ - attacker.posZ;
            double dist = Math.max(0.2D, Math.sqrt(dx * dx + dz * dz));
            target.motionX += (dx / dist) * 2.2D;
            target.motionZ += (dz / dist) * 2.2D;
            target.motionY = Math.max(target.motionY, 1.35D);
            target.isAirBorne = true;
            target.onGround = false;
            target.velocityChanged = true;
            attacker.worldObj.playSoundEffect(target.posX, target.posY, target.posZ, "random.explode", 0.35F, 1.25F);
        }
        return super.hitEntity(stack, target, attacker);
    }
}
