package com.itlesports.nightmaremode.integration.emi;

import com.itlesports.nightmaremode.crafting.recipe.types.CisternCompoundRecipe;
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
    private final String compound;

    public EmiCompoundStack(String compound, int units) {
        this.compound = compound;
        this.id = new ResourceLocation("nightmare", "compound/" + compound);
        this.icon = new ResourceLocation("nightmare", "textures/gui/" + compound + ".png");
        this.amount = units;
    }

    @Override public EmiStack copy() { return new EmiCompoundStack(this.compound, (int)this.amount); }
    @Override public boolean isEmpty() { return false; }
    @Override public NBTTagCompound getNbt() { return null; }
    @Override public Object getKey() { return this.id; }
    @Override public ResourceLocation getId() { return this.id; }
    @Override public Text getName() { return EmiPort.literal(CisternCompoundRecipe.displayName(this.compound)); }
    @Override public List<Text> getTooltipText() { return List.of(this.getName()); }
    @Override public List<TooltipComponent> getTooltip() { return List.of(TooltipComponent.of(this.getName())); }
    @Override public boolean isEqual(EmiStack stack) {
        return stack instanceof EmiCompoundStack other && this.id.equals(other.id);
    }
    @Override public boolean isEqual(EmiStack stack, Comparison comparison) { return this.isEqual(stack); }

    @Override
    public void render(DrawContext draw, int x, int y, float delta, int flags) {
        EmiDrawContext context = EmiDrawContext.wrap(draw);
        if ((flags & 1) != 0) context.drawTexture(this.icon, x, y, 0, 0.0F, 0.0F, 16, 16, 16, 16);
        if ((flags & 2) != 0 && this.amount > 1) {
            context.drawTextWithShadow(EmiPort.literal(Long.toString(this.amount)), x + 10, y + 9);
        }
    }
}
