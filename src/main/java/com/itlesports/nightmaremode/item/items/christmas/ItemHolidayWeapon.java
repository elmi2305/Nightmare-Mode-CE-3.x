package com.itlesports.nightmaremode.item.items.christmas;

import api.item.items.SwordItem;
import com.itlesports.nightmaremode.entity.EntityHolidayProjectile;
import com.itlesports.nightmaremode.item.NMItems;
import net.minecraft.src.*;

public class ItemHolidayWeapon extends SwordItem {
    public static final int WEAPON_ICICLE = 0;
    public static final int WEAPON_CANDY_SWORD = 1;
    public static final int WEAPON_CANDY_HAMMER = 2;
    public static final int WEAPON_MISTLETOE = 3;

    private final int weaponType;

    public ItemHolidayWeapon(int itemId, int weaponType, EnumToolMaterial mat, int durability, String unlocalizedName, String textureName) {
        super(itemId, mat);
        this.weaponType = weaponType;
        this.maxStackSize = 1;
        this.setMaxDamage(durability);
        this.setCreativeTab(CreativeTabs.tabCombat);
        this.setUnlocalizedName(unlocalizedName);
        this.setTextureName(textureName);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (this.weaponType == WEAPON_ICICLE) {
            world.playSoundAtEntity(player, "random.bow", 0.6F, 1.35F);
            if (!world.isRemote) {
                world.spawnEntityInWorld(new EntityHolidayProjectile(world, player, EntityHolidayProjectile.TYPE_ICICLE));
                stack.damageItem(2, player);
            }
            return stack;
        }
        return super.onItemRightClick(stack, world, player);
    }

    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
        if (!attacker.worldObj.isRemote && target != null) {
            if (this.weaponType == WEAPON_ICICLE) {
                boolean hotTarget = target.isBurning() || target.isImmuneToFire() || target instanceof EntityBlaze || target instanceof EntityMagmaCube || target instanceof EntityGhast || target instanceof EntityPigZombie;
                if (hotTarget) {
                    target.hurtResistantTime = 0;
                    target.attackEntityFrom(DamageSource.magic, 5.0F);
                }
                target.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 60, 1));
            } else if (this.weaponType == WEAPON_CANDY_SWORD) {
                double dx = attacker.posX - target.posX;
                double dz = attacker.posZ - target.posZ;
                double dist = Math.max(0.2D, Math.sqrt(dx * dx + dz * dz));
                target.motionX += (dx / dist) * 0.42D;
                target.motionZ += (dz / dist) * 0.42D;
                target.velocityChanged = true;
                if (target.getHealth() <= 0.0F && attacker.worldObj.rand.nextInt(4) == 0) {
                    target.dropItem(NMItems.candyCane.itemID, 1);
                }
            } else if (this.weaponType == WEAPON_CANDY_HAMMER) {
                double dx = target.posX - attacker.posX;
                double dz = target.posZ - attacker.posZ;
                double dist = Math.max(0.2D, Math.sqrt(dx * dx + dz * dz));
                target.motionX += (dx / dist) * 1.45D;
                target.motionZ += (dz / dist) * 1.45D;
                target.motionY = Math.max(target.motionY, 0.48D);
                target.velocityChanged = true;
                if (target instanceof EntitySkeleton || target.getTotalArmorValue() > 0) {
                    target.hurtResistantTime = 0;
                    target.attackEntityFrom(DamageSource.causeMobDamage(attacker), 4.5F);
                }
            } else if (this.weaponType == WEAPON_MISTLETOE) {
                if (target.getHealth() <= 0.0F) {
                    attacker.heal(1.0F);
                }
            }
        }
        return super.hitEntity(stack, target, attacker);
    }
}
