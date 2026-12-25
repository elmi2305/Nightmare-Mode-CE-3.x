package com.itlesports.nightmaremode.item.items.christmas;

import com.itlesports.nightmaremode.entity.EntityHolidayProjectile;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.util.NMChristmasUtils;
import net.minecraft.src.*;

import java.util.List;

public class ItemHolidayGadget extends Item {
    public static final int GADGET_COAL = 0;
    public static final int GADGET_TINSEL_WHIP = 1;
    public static final int GADGET_POPPER = 2;

    private final int gadgetType;

    public ItemHolidayGadget(int itemId, int gadgetType, String unlocalizedName, String textureName) {
        super(itemId);
        this.gadgetType = gadgetType;
        if (gadgetType == GADGET_TINSEL_WHIP) {
            this.maxStackSize = 1;
            this.setMaxDamage(48);
        } else {
            this.maxStackSize = 16;
        }
        this.setCreativeTab(CreativeTabs.tabCombat);
        this.setUnlocalizedName(unlocalizedName);
        this.setTextureName(textureName);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (this.gadgetType == GADGET_COAL) {
            if (!player.capabilities.isCreativeMode) --stack.stackSize;
            world.playSoundAtEntity(player, "random.bow", 0.5F, 0.7F);
            if (!world.isRemote) {
                world.spawnEntityInWorld(new EntityHolidayProjectile(world, player, EntityHolidayProjectile.TYPE_COAL));
            }
            return stack;
        }

        if (this.gadgetType == GADGET_TINSEL_WHIP) {
            world.playSoundAtEntity(player, "random.bow", 0.8F, 1.4F);
            if (!world.isRemote) {
                Vec3 look = player.getLookVec();
                AxisAlignedBB box = player.boundingBox.expand(8.5D, 4.0D, 8.5D);
                List<EntityLivingBase> list = world.getEntitiesWithinAABB(EntityLivingBase.class, box);
                EntityLivingBase best = null;
                double bestDot = 0.82D;
                for (EntityLivingBase e : list) {
                    if (e == player) continue;
                    Vec3 to = Vec3.createVectorHelper(e.posX - player.posX, (e.posY + e.height * 0.5D) - (player.posY + player.getEyeHeight()), e.posZ - player.posZ).normalize();
                    double dot = look.xCoord * to.xCoord + look.yCoord * to.yCoord + look.zCoord * to.zCoord;
                    if (dot > bestDot) {
                        bestDot = dot;
                        best = e;
                    }
                }
                if (best != null) {
                    best.attackEntityFrom(DamageSource.causePlayerDamage(player), 2.5F);
                    double dx = player.posX - best.posX;
                    double dz = player.posZ - best.posZ;
                    double dist = Math.max(0.2D, Math.sqrt(dx * dx + dz * dz));
                    best.motionX = (dx / dist) * 1.05D;
                    best.motionZ = (dz / dist) * 1.05D;
                    best.motionY = 0.35D;
                    best.velocityChanged = true;
                    stack.damageItem(1, player);
                }
            } else {
                Vec3 look = player.getLookVec();
                for (int i = 1; i <= 7; i++) {
                    world.spawnParticle("fireworksSpark",
                            player.posX + look.xCoord * i,
                            player.posY + player.getEyeHeight() + look.yCoord * i,
                            player.posZ + look.zCoord * i,
                            0.0D, 0.02D, 0.0D);
                }
            }
            return stack;
        }

        if (this.gadgetType == GADGET_POPPER) {
            if (!player.capabilities.isCreativeMode) --stack.stackSize;
            Vec3 look = player.getLookVec();
            player.motionX -= look.xCoord * 0.55D;
            player.motionZ -= look.zCoord * 0.55D;
            player.motionY = Math.max(player.motionY, 0.22D);
            player.velocityChanged = true;
            world.playSoundAtEntity(player, "fireworks.blast", 1.1F, 1.2F);
            if (!world.isRemote) {
                NMChristmasUtils.spawnPresentFireworkBurst(world, player.posX + look.xCoord, player.posY + 1.0D, player.posZ + look.zCoord, 0xE63939, 0xFFD83D);
                ItemStack[] treats = new ItemStack[]{
                        new ItemStack(Item.cookie, 1 + itemRand.nextInt(2)),
                        new ItemStack(NMItems.candyCane, 1),
                        new ItemStack(Item.goldNugget, 1 + itemRand.nextInt(2)),
                        new ItemStack(NMItems.lumpOfCoal, 1)
                };
                ItemStack drop = treats[itemRand.nextInt(treats.length)];
                EntityItem ei = new EntityItem(world, player.posX, player.posY + 0.8D, player.posZ, drop);
                ei.motionY = 0.25D;
                world.spawnEntityInWorld(ei);
            }
            return stack;
        }

        return stack;
    }
}
