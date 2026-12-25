package com.itlesports.nightmaremode.item.items.christmas;

import net.minecraft.src.*;

import java.util.HashMap;
import java.util.Map;

public class ItemHolidayDrink extends ItemFood {
    public static final int DRINK_EGGNOG = 0;
    public static final int DRINK_COCOA = 1;
    public static final int FOOD_PEPPERMINT_BARK = 2;
    private static final Map<Integer, Long> LAST_PEPPERMINT_HEAL = new HashMap<>();

    private final int drinkType;

    public ItemHolidayDrink(int itemId, int drinkType, int hunger, float sat, String unlocalizedName, String textureName) {
        super(itemId, hunger, sat, false);
        this.drinkType = drinkType;
        this.setAlwaysEdible();
        this.maxStackSize = (drinkType == FOOD_PEPPERMINT_BARK) ? 16 : 8;
        this.setCreativeTab(CreativeTabs.tabFood);
        this.setUnlocalizedName(unlocalizedName);
        this.setTextureName(textureName);
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return this.drinkType == FOOD_PEPPERMINT_BARK ? EnumAction.eat : EnumAction.drink;
    }

    @Override
    protected void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
        if (!world.isRemote) {
            if (this.drinkType == DRINK_EGGNOG) {
                player.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 400, 0));
            } else if (this.drinkType == DRINK_COCOA) {
                player.removePotionEffect(Potion.poison.id);
                player.removePotionEffect(Potion.moveSlowdown.id);
                player.removePotionEffect(Potion.weakness.id);
            } else if (this.drinkType == FOOD_PEPPERMINT_BARK) {
                long now = world.getTotalWorldTime();
                long lastHeal = LAST_PEPPERMINT_HEAL.getOrDefault(player.entityId, -1000L);
                if (now - lastHeal >= 100L || now < lastHeal) {
                    player.heal(2.0F);
                    LAST_PEPPERMINT_HEAL.put(player.entityId, now);
                }
            }
        }
        super.onFoodEaten(stack, world, player);
    }
}
