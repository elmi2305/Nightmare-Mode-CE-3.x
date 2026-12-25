package com.itlesports.nightmaremode.item.items.christmas;

import btw.community.nightmaremode.NightmareMode;
import com.itlesports.nightmaremode.item.items.template.NMFoodItem;
import net.minecraft.src.*;

public class ItemStatFruit extends NMFoodItem {
    public static final int STAT_SPEED = 0;
    public static final int STAT_DAMAGE = 1;
    public static final int STAT_JUMP = 2;
    public static final int STAT_RESIST = 3;

    private final int statType;

    public ItemStatFruit(int itemId, int statType, String unlocalizedName, String textureName) {
        super(itemId, 2, 0.3F, false, unlocalizedName, false);
        this.statType = statType;
        this.setAlwaysEdible();
        this.maxStackSize = 4;
        this.setTextureName(textureName);
        this.setCreativeTab(CreativeTabs.tabFood);
    }

    @Override
    protected void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
        if (!world.isRemote) {
            switch (this.statType) {
                case STAT_SPEED -> {
                    int v = player.getData(NightmareMode.FRUIT_SPEED_BONUS) + 1;
                    player.setData(NightmareMode.FRUIT_SPEED_BONUS, v);
                    player.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setAttribute(0.1D + v * 0.008D);
                }
                case STAT_DAMAGE -> {
                    int v = player.getData(NightmareMode.FRUIT_DAMAGE_BONUS) + 1;
                    player.setData(NightmareMode.FRUIT_DAMAGE_BONUS, v);
                    player.getEntityAttribute(SharedMonsterAttributes.attackDamage).setAttribute(1.0D + v * 0.5D);
                }
                case STAT_JUMP -> {
                    int v = player.getData(NightmareMode.FRUIT_JUMP_BONUS) + 1;
                    player.setData(NightmareMode.FRUIT_JUMP_BONUS, v);
                }
                case STAT_RESIST -> {
                    int v = player.getData(NightmareMode.FRUIT_RESIST_BONUS) + 1;
                    player.setData(NightmareMode.FRUIT_RESIST_BONUS, v);
                }
            }
            world.playSoundAtEntity(player, "random.levelup", 0.8F, 1.2F);
        }
        super.onFoodEaten(stack, world, player);
    }
}
