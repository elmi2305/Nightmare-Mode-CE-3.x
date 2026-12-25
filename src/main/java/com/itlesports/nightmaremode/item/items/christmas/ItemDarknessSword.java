package com.itlesports.nightmaremode.item.items.christmas;

import api.item.items.SwordItem;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.src.*;

import java.util.List;

public class ItemDarknessSword extends SwordItem {
    public ItemDarknessSword(int itemId) {
        super(itemId, EnumToolMaterial.IRON);
        this.maxStackSize = 1;
        this.setMaxDamage(360);
        this.setCreativeTab(CreativeTabs.tabCombat);
        this.setUnlocalizedName("nmDarknessSword");
        this.setTextureName("nightmare:nmDarknessSword");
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
            boolean isNightOrDark = !attacker.worldObj.isDaytime() || attacker.worldObj.getBlockLightValue(bx, by, bz) <= 7;
            // base punch is 1.0F; total 6.0F in darkness/night, 2.0F in daylight
            float targetDmg = isNightOrDark ? 6.0F : 2.0F;
            DamageSource src = attacker instanceof EntityPlayer p
                    ? DamageSource.causePlayerDamage(p)
                    : DamageSource.causeMobDamage(attacker);
            target.hurtResistantTime = 0;
            target.attackEntityFrom(src, targetDmg);
        }
        return super.hitEntity(stack, target, attacker);
    }
}
