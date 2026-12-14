package com.itlesports.nightmaremode.integration.emi;

import com.itlesports.nightmaremode.block.tileEntities.CisternTileEntity;
import com.itlesports.nightmaremode.crafting.recipe.types.CisternCompoundRecipe;
import com.itlesports.nightmaremode.item.NMItems;
import net.minecraft.src.Gui;
import net.minecraft.src.Icon;
import net.minecraft.src.Item;
import net.minecraft.src.Minecraft;
import net.minecraft.src.TextureMap;
import emi.dev.emi.emi.EmiPort;
import emi.dev.emi.emi.api.stack.Comparison;
import emi.dev.emi.emi.api.stack.EmiStack;
import emi.dev.emi.emi.runtime.EmiDrawContext;
import emi.shims.java.net.minecraft.client.gui.DrawContext;
import emi.shims.java.net.minecraft.client.gui.tooltip.TooltipComponent;
import emi.shims.java.net.minecraft.text.Text;
import net.minecraft.src.NBTTagCompound;
import net.minecraft.src.ResourceLocation;

import java.util.List;

public final class EmiCompoundStack extends EmiStack {
    private final ResourceLocation id;
    private final ResourceLocation icon;
    private final String name;
    private final int fluid;

    public EmiCompoundStack(String compound, int units) {
        this.name = CisternCompoundRecipe.displayName(compound);
        this.fluid = CisternTileEntity.FLUID_EMPTY;
        this.id = new ResourceLocation("nightmare", "compound/" + compound);
        this.icon = new ResourceLocation("nightmare", "textures/gui/" + compound + ".png");
        this.amount = units;
    }

    private EmiCompoundStack(int fluid, String key) {
        this.fluid = fluid;
        this.name = CisternTileEntity.getFluidDisplayName(fluid);
        this.id = new ResourceLocation("nightmare", "cistern_fluid/" + key);
        this.icon = null;
    }

    static EmiStack basicFluid(int fluid) {
        return switch (fluid) {
            case CisternTileEntity.FLUID_WATER -> EmiStack.of(Item.bucketWater);
            case CisternTileEntity.FLUID_LAVA -> EmiStack.of(NMItems.tungstenLavaBucket);
            case CisternTileEntity.FLUID_BRINE -> new EmiCompoundStack(fluid, "brine");
            case CisternTileEntity.FLUID_SLURRY -> new EmiCompoundStack(fluid, "slurry");
            case CisternTileEntity.FLUID_ACIDIC_WASH -> new EmiCompoundStack(fluid, "acidic_wash");
            default -> EmiStack.EMPTY;
        };
    }

    private EmiCompoundStack(EmiCompoundStack source) {
        this.id = source.id;
        this.name = source.name;
        this.icon = source.icon;
        this.fluid = source.fluid;
        this.amount = source.amount;
        this.chance = source.chance;
        if (!source.getRemainder().isEmpty()) this.setRemainder(source.getRemainder().copy());
    }

    @Override public EmiStack copy() { return new EmiCompoundStack(this); }
    @Override public boolean isEmpty() { return false; }
    @Override public NBTTagCompound getNbt() { return null; }
    @Override public Object getKey() { return this.id; }
    @Override public ResourceLocation getId() { return this.id; }
    @Override public Text getName() { return EmiPort.literal(this.name); }
    @Override public List<Text> getTooltipText() { return List.of(this.getName()); }
    @Override public List<TooltipComponent> getTooltip() { return List.of(TooltipComponent.of(this.getName())); }
    @Override public boolean isEqual(EmiStack stack) {
        return stack instanceof EmiCompoundStack other && this.id.equals(other.id);
    }
    @Override public boolean isEqual(EmiStack stack, Comparison comparison) { return this.isEqual(stack); }

    @Override
    public void render(DrawContext draw, int x, int y, float delta, int flags) {
        EmiDrawContext context = EmiDrawContext.wrap(draw);
        if ((flags & 1) != 0) {
            if (this.icon != null) {
                context.drawTexture(this.icon, x, y, 0, 0.0F, 0.0F, 16, 16, 16, 16);
            } else {
                Icon sprite = EmiCisternRecipe.getFluidIcon(this.fluid);
                if (sprite != null) {
                    Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
                    new Gui().drawTexturedModelRectFromIcon(x, y, sprite, 16, 16);
                }
            }
        }
        if ((flags & 2) != 0 && this.amount > 1) {
            context.drawTextWithShadow(EmiPort.literal(Long.toString(this.amount)), x + 10, y + 9);
        }
    }
}
