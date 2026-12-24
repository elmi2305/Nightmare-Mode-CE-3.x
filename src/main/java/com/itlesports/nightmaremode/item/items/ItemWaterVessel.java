package com.itlesports.nightmaremode.item.items;

import api.util.MiscUtils;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.item.items.template.NMItem;
import com.itlesports.nightmaremode.util.JourneyThirst;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.*;

import java.util.List;

public final class ItemWaterVessel extends NMItem {
    private static final String DRINKS = "WaterDrinks";
    private static final String INFUSION = "WaterInfusion";
    private final boolean dirty;
    private final int capacity;
    private final boolean fireproof;
    private final boolean infusable;
    private final int hydration;
    private ItemWaterVessel clean;
    private ItemWaterVessel unclean;
    private int placedBlockId;
    @Environment(EnvType.CLIENT) private Icon filledIcon;

    public ItemWaterVessel(int id, String name, int capacity, boolean fireproof, boolean infusable,
                           boolean dirty, int hydration) {
        super(id);
        this.capacity = capacity;
        this.fireproof = fireproof;
        this.infusable = infusable;
        this.dirty = dirty;
        this.hydration = hydration;
        this.setHasSubtypes(true);
        this.setMaxStackSize(1);
        this.setUnlocalizedName(name);
        this.setTextureName("nightmare:" + name);
        this.setCreativeTab(CreativeTabs.tabFood);
    }

    public void setPair(ItemWaterVessel dirtyVessel) {
        this.clean = this;
        this.unclean = dirtyVessel;
        dirtyVessel.clean = this;
        dirtyVessel.unclean = dirtyVessel;
    }

    public ItemWaterVessel placeAsBlock(int blockId) {
        this.placedBlockId = blockId;
        return this;
    }

    public ItemStack stackWithDrinks(int drinks) {
        int min = this.dirty || this == NMItems.waterleafTea ? 1 : 0;
        return this.withWater(new ItemStack(this), Math.max(min, Math.min(this.capacity, drinks)));
    }

    public boolean isFireproof() { return this.fireproof; }
    public boolean canInfuse(ItemStack stack) { return this.infusable && isPlainEmpty(stack); }
    public boolean isDirty() { return this.dirty; }
    public ItemWaterVessel dirtyVariant() { return this.unclean; }

    public ItemStack fillEmptyWithDirty(ItemStack previous, int amount) {
        if (previous == null || previous.getItem() != this || previous.stackSize != 1
                || this.unclean == null || !isPlainEmpty(previous) || amount <= 0) return null;
        return this.unclean.withWater(previous, Math.min(this.capacity, amount));
    }

    public static boolean isPlainEmpty(ItemStack stack) {
        return stack != null && stack.getItem() instanceof ItemWaterVessel vessel && !vessel.dirty
                && vessel.drinks(stack) == 0 && !isInfused(stack);
    }

    public static boolean isInfused(ItemStack stack) {
        return stack.hasTagCompound() && stack.getTagCompound().hasKey(INFUSION);
    }

    public int drinks(ItemStack stack) {
        if (stack.hasTagCompound() && stack.getTagCompound().hasKey(DRINKS)) {
            return Math.max(0, Math.min(this.capacity, stack.getTagCompound().getInteger(DRINKS)));
        }
        return this.dirty || stack.getItemDamage() == 1 ? this.capacity : 0;
    }

    public ItemStack filled() { return this.withWater(new ItemStack(this), this.capacity); }

    public int cleanRoom(ItemStack stack) {
        return this.dirty || this.clean == null ? 0 : this.capacity - this.drinks(stack);
    }

    public ItemStack fillClean(ItemStack stack, int amount) {
        return this.withWater(stack, this.drinks(stack) + Math.min(amount, this.cleanRoom(stack)));
    }

    public ItemStack purify(ItemStack stack) {
        if (this == NMItems.dirtyWoodCup) return new ItemStack(NMItems.woodCup, 1, 1);
        return this.clean.withWater(stack, this.drinks(stack));
    }

    private ItemStack withWater(ItemStack previous, int remaining) {
        ItemStack result = new ItemStack(this, 1, remaining > 0 ? 1 : isInfused(previous) ? 2 : 0);
        NBTTagCompound tag = previous.hasTagCompound() ? (NBTTagCompound)previous.getTagCompound().copy()
                : new NBTTagCompound();
        if (remaining > 0 && remaining < this.capacity) {
            tag.setInteger(DRINKS, remaining);
        } else {
            tag.removeTag(DRINKS);
        }
        if (!tag.hasNoTags()) result.setTagCompound(tag);
        return result;
    }

    public ItemStack infuse(ItemStack bottle, List<?> sourceEffects) {
        ItemStack result = this.withWater(bottle, 0);
        NBTTagList infusion = new NBTTagList();
        for (Object effect : sourceEffects) {
            PotionEffect original = (PotionEffect)effect;
            int id = original.getPotionID();
            int duration = Math.max(1, Math.min(1200, original.getDuration() / 2));
            if (id == Potion.heal.id) {
                id = Potion.regeneration.id;
                duration = 100;
            } else if (id == Potion.harm.id) {
                id = Potion.wither.id;
                duration = 80;
            }
            infusion.appendTag(new PotionEffect(id, duration, 0).writeCustomPotionEffectToNBT(new NBTTagCompound()));
        }
        if (!result.hasTagCompound()) result.setTagCompound(new NBTTagCompound());
        result.getTagCompound().setTag(INFUSION, infusion);
        result.setItemDamage(2);
        return result;
    }

    @Override public int getMaxItemUseDuration(ItemStack stack) { return 24; }
    @Override public String getUnlocalizedName(ItemStack stack) {
        return super.getUnlocalizedName(stack) + (!this.dirty && this.clean != null && this.drinks(stack) > 0 ? ".filled" : "");
    }
    @Override public EnumAction getItemUseAction(ItemStack stack) { return EnumAction.drink; }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
                             int side, float hitX, float hitY, float hitZ) {
        if (this.placedBlockId <= 0 || stack == null || stack.stackSize <= 0
                || (player != null && player.isUsingSpecialKey())) return false;
        int remaining = this.drinks(stack);
        if (player != null && this.unclean != null
                && (remaining == 0 || (player.isSneaking() && remaining < this.capacity))) {
            MovingObjectPosition hit = MiscUtils.getMovingObjectPositionFromPlayerHitWaterAndLava(world, player, true);
            if (hit != null && hit.typeOfHit == EnumMovingObjectType.TILE
                    && world.getBlockMaterial(hit.blockX, hit.blockY, hit.blockZ) == Material.water) {
                return false;
            }
        }
        int blockId = world.getBlockId(x, y, z);
        if (blockId == Block.snow.blockID && (world.getBlockMetadata(x, y, z) & 7) < 1) {
            side = 1;
        } else if (blockId != Block.vine.blockID && blockId != Block.tallGrass.blockID
                && blockId != Block.deadBush.blockID) {
            if (side == 0) --y;
            if (side == 1) ++y;
            if (side == 2) --z;
            if (side == 3) ++z;
            if (side == 4) --x;
            if (side == 5) ++x;
        }
        if (player != null && !player.canPlayerEdit(x, y, z, side, stack)) return false;
        Block target = Block.blocksList[this.placedBlockId];
        if (target == null || world.getBlockMaterial(x, y, z).isLiquid()
                || !world.canPlaceEntityOnSide(this.placedBlockId, x, y, z, false, side, player, stack)
                || !target.canPlaceBlockAt(world, x, y, z)) {
            return false;
        }
        if (world.setBlock(x, y, z, this.placedBlockId, remaining, 3)) {
            if (world.getBlockId(x, y, z) == this.placedBlockId) {
                if (player != null) target.onBlockPlacedBy(world, x, y, z, player, stack);
                target.onPostBlockPlaced(world, x, y, z, remaining);
            }
            world.playSoundEffect(x + 0.5F, y + 0.5F, z + 0.5F, target.stepSound.getPlaceSound(),
                    (target.stepSound.getVolume() + 1.0F) / 2.0F, target.stepSound.getPitch() * 0.8F);
            if (player == null || !player.capabilities.isCreativeMode) --stack.stackSize;
            return true;
        }
        return false;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        MovingObjectPosition hit = MiscUtils.getMovingObjectPositionFromPlayerHitWaterAndLava(world, player, true);
        if (hit != null && hit.typeOfHit == EnumMovingObjectType.TILE
                && world.getBlockMaterial(hit.blockX, hit.blockY, hit.blockZ) == Material.water) {
            int remaining = this.drinks(stack);
            if (this.unclean != null && (remaining == 0 || player.isSneaking() && remaining < this.capacity)
                    && world.getBlockMetadata(hit.blockX, hit.blockY, hit.blockZ) == 0
                    && MiscUtils.doesWaterHaveValidSource(world, hit.blockX, hit.blockY, hit.blockZ, 128)) {
                return this.unclean.withWater(stack, this.capacity);
            }
            return stack;
        }
        if (this.drinks(stack) > 0 && (JourneyThirst.level(player) < 100 || isInfused(stack))) {
            player.setItemInUse(stack, this.getMaxItemUseDuration(stack));
        }
        return stack;
    }

    @Override
    public ItemStack onEaten(ItemStack stack, World world, EntityPlayer player) {
        int remaining = this.drinks(stack);
        if (remaining == 0) return stack;
        if (!world.isRemote) {
            JourneyThirst.restore(player, this.hydration);
            if (this.dirty) JourneyThirst.riskDirtyWater(player, false);
            if (isInfused(stack)) {
                com.itlesports.nightmaremode.expansion.ExpeditionInfusions.sip(stack, player);
                NBTTagList effects = stack.getTagCompound().getTagList(INFUSION);
                for (int i = 0; i < effects.tagCount(); i++) {
                    PotionEffect effect = PotionEffect.readCustomPotionEffectFromNBT((NBTTagCompound)effects.tagAt(i));
                    if (effect != null) player.addPotionEffect(effect);
                }
            }
        }
        if (player.capabilities.isCreativeMode) return stack;
        if (remaining > 1) return this.withWater(stack, remaining - 1);
        if (this == NMItems.waterleafTea || this == NMItems.dirtyWoodCup) return new ItemStack(NMItems.woodCup);
        return this.clean.withWater(stack, 0);
    }

    @Override @Environment(EnvType.CLIENT)
    public void getSubItems(int id, CreativeTabs tab, List stacks) {
        if (!this.dirty && this.clean == this) stacks.add(new ItemStack(this));
        stacks.add(this.filled());
    }

    @Override @Environment(EnvType.CLIENT)
    public void registerIcons(IconRegister register) {
        super.registerIcons(register);
        this.filledIcon = register.registerIcon(this.getIconString() + "_filled");
    }

    @Override @Environment(EnvType.CLIENT)
    public Icon getIconFromDamage(int metadata) {
        return metadata == 1 ? this.filledIcon : this.itemIcon;
    }

    @Override @Environment(EnvType.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        lines.add((this.dirty ? "Dirty water" : "Drinks") + ": " + this.drinks(stack) + "/" + this.capacity);
        if (isInfused(stack)) {
            String expedition = com.itlesports.nightmaremode.expansion.ExpeditionInfusions.label(stack);
            if (expedition != null) lines.add(expedition + " (90s per sip)");
            NBTTagList effects = stack.getTagCompound().getTagList(INFUSION);
            for (int i = 0; i < effects.tagCount(); i++) {
                PotionEffect effect = PotionEffect.readCustomPotionEffectFromNBT((NBTTagCompound)effects.tagAt(i));
                if (effect != null) lines.add(StatCollector.translateToLocal(effect.getEffectName()) + " I");
            }
        }
    }
}
