package com.itlesports.nightmaremode.expansion;

import com.itlesports.nightmaremode.item.JourneyAlloys;
import net.minecraft.src.*;

import java.util.UUID;

public final class CobaltField {
    private static final UUID STEADFAST = UUID.fromString("521eb9dd-f32f-48e9-94db-7f035e258192");

    private CobaltField() {}

    public static void tick(EntityPlayer player) {
        if (player.worldObj == null || player.worldObj.isRemote) return;
        boolean equipped = player.isEntityAlive() && JourneyAlloys.hasMagneticDraw(player);
        AttributeInstance resistance = player.getEntityAttribute(SharedMonsterAttributes.knockbackResistance);
        if (resistance != null) {
            AttributeModifier modifier = resistance.getModifier(STEADFAST);
            if (modifier != null && !equipped) resistance.removeModifier(modifier);
            if (modifier == null && equipped) {
                resistance.applyModifier(new AttributeModifier(STEADFAST, "Cobalt steadfast", .65, 0).setSaved(false));
            }
        }
        if (!equipped || player.isSneaking() || player.ticksExisted % 4 != 0) return;

        // apply motion only: the native pickup delay, inventory limits and item identity still apply.
        for (Object candidate : player.worldObj.getEntitiesWithinAABB(EntityItem.class, player.boundingBox.expand(6.5, 6.5, 6.5))) {
            if (!(candidate instanceof EntityItem item) || item.isDead || item.delayBeforeCanPickup > 0) continue;
            double dx = player.posX - item.posX;
            double dy = player.boundingBox.minY + .55 - item.posY;
            double dz = player.posZ - item.posZ;
            double r2 = dx * dx + dy * dy + dz * dz;
            if (r2 < .36 || r2 > 42.25 || !player.canEntityBeSeen(item)) continue;
            double scale = .16 / Math.sqrt(r2);
            item.addVelocity(dx * scale, dy * scale + .04, dz * scale);
        }
    }
}
