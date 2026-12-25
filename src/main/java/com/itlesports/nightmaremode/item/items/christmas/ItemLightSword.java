package com.itlesports.nightmaremode.item.items.christmas;

import api.item.items.SwordItem;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.src.*;

import java.util.List;

public class ItemLightSword extends SwordItem {
    public ItemLightSword(int itemId) {
        super(itemId, EnumToolMaterial.IRON);
        this.maxStackSize = 1;
        this.setMaxDamage(360);
        this.setCreativeTab(CreativeTabs.tabCombat);
        this.setUnlocalizedName("nmLightSword");
        this.setTextureName("nightmare:nmLightSword");
    }

    @Override
    public Multimap getItemAttributeModifiers() {
        return HashMultimap.create();
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        list.add("");
        list.add(EnumChatFormatting.BLUE + "? Attack Damage");
    }

    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
        if (!attacker.worldObj.isRemote && target != null) {
            int bx = MathHelper.floor_double(attacker.posX);
            int by = MathHelper.floor_double(attacker.posY);
            int bz = MathHelper.floor_double(attacker.posZ);
            boolean broadDaylight = attacker.worldObj.isDaytime()
                    && attacker.worldObj.canBlockSeeTheSky(bx, by, bz);
            float targetDmg = broadDaylight ? 6.0F : 2.0F;
            if (broadDaylight && target.isEntityUndead()) {
                target.setFire(3);
            }
            DamageSource src = attacker instanceof EntityPlayer p
                    ? DamageSource.causePlayerDamage(p)
                    : DamageSource.causeMobDamage(attacker);
            target.hurtResistantTime = 0;
            target.attackEntityFrom(src, targetDmg);
        }
        return super.hitEntity(stack, target, attacker);
    }
}
