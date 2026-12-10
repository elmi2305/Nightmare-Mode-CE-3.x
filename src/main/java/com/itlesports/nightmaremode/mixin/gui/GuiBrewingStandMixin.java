package com.itlesports.nightmaremode.mixin.gui;

import com.itlesports.nightmaremode.crafting.BrewingStandRecipeHelper;
import com.itlesports.nightmaremode.crafting.recipe.types.CisternCompoundRecipe;
import com.itlesports.nightmaremode.util.interfaces.CompoundBrewingAccess;
import com.itlesports.nightmaremode.integration.emi.EmiCompoundStack;
import emi.dev.emi.emi.api.EmiApi;
import net.minecraft.src.ResourceLocation;
import java.util.List;
import net.minecraft.src.Container;
import net.minecraft.src.GuiContainer;
import net.minecraft.src.GuiBrewingStand;
import net.minecraft.src.TileEntityBrewingStand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiBrewingStand.class)
public abstract class GuiBrewingStandMixin extends GuiContainer {
    protected GuiBrewingStandMixin(Container container) { super(container); }
    @Shadow private TileEntityBrewingStand brewingStand;
    @Unique private static final ResourceLocation FURNACE_TEXTURE = new ResourceLocation("textures/gui/container/furnace.png");
    @Unique private static final ResourceLocation BREWING_TEXTURE = new ResourceLocation("textures/gui/container/brewing_stand.png");

    @Inject(method = "drawGuiContainerBackgroundLayer", at = @At("RETURN"))
    private void drawChemicalControls(float partialTicks, int mouseX, int mouseY, CallbackInfo ci) {
        CompoundBrewingAccess stand = (CompoundBrewingAccess)this.brewingStand;
        int x = this.guiLeft;
        int y = this.guiTop;
        drawRect(x + 18, y + 28, x + 36, y + 46, 0xff55504a);
        drawRect(x + 19, y + 29, x + 35, y + 45, 0xffa8a398);
        drawRect(x + 36, y + 23, x + 55, y + 63, 0xff69645c);
        drawRect(x + 38, y + 25, x + 53, y + 61, 0xff242935);
        int fill = stand.nm$getCompoundUnits() * 36 / CisternCompoundRecipe.STAND_CAPACITY;
        if (fill > 0) {
            int tint = CisternCompoundRecipe.tint(stand.nm$getCompound());
            drawRect(x + 38, y + 61 - fill, x + 53, y + 61, 0xff000000 | tint);
            drawRect(x + 38, y + 61 - fill, x + 53, y + 62 - fill, 0xff000000 | (tint | 0x404040));
        }
        for (int slotY : new int[]{23, 43}) {
            drawRect(x + 138, y + slotY, x + 156, y + slotY + 18, 0xff615b54);
            drawRect(x + 139, y + slotY + 1, x + 155, y + slotY + 17, 0xffa8a398);
        }
        drawRect(x + 128, y + 65, x + 165, y + 80, 0xff615b54);
        drawRect(x + 129, y + 66, x + 164, y + 79, 0xffc5beb0);

        int flame = (stand.nm$getBlazeCharge() * 13 + 7) / 8;
        if (flame > 0) {
            this.mc.getTextureManager().bindTexture(FURNACE_TEXTURE);
            this.drawTexturedModalRect(x + 20, y + 61 - flame, 176, 13 - flame, 14, flame);
        }
        int arrow = stand.nm$getCompoundProgress() * 28 / 400;
        if (arrow > 0) {
            this.mc.getTextureManager().bindTexture(BREWING_TEXTURE);
            this.drawTexturedModalRect(x + 97, y + 16, 176, 0, 9, arrow);
        }
    }

    @Inject(method = "drawGuiContainerForegroundLayer", at = @At("TAIL"))
    private void labelChemicalControls(int mouseX, int mouseY, CallbackInfo ci) {
        this.fontRenderer.drawString("Fuel", 16, 19, 0x262624);
        this.fontRenderer.drawString("Add", 137, 14, 0x262624);
        this.fontRenderer.drawString("Empty", 131, 69, 0x262624);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float delta) {
        super.drawScreen(mouseX, mouseY, delta);
        if (this.isOverTank(mouseX, mouseY)) {
            CompoundBrewingAccess stand = (CompoundBrewingAccess)this.brewingStand;
            this.func_102021_a(List.of(stand.nm$getCompoundUnits() == 0 ? "Empty tank"
                    : CisternCompoundRecipe.displayName(stand.nm$getCompound())), mouseX, mouseY);
        }
    }

    @Unique
    private boolean isOverTank(int mouseX, int mouseY) {
        int x = mouseX - this.guiLeft;
        int y = mouseY - this.guiTop;
        return x >= 36 && x < 55 && y >= 23 && y < 63;
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        int x = mouseX - this.guiLeft;
        int y = mouseY - this.guiTop;
        if (button == 0 && x >= 128 && x < 165 && y >= 65 && y < 80) {
            this.mc.playerController.sendEnchantPacket(this.inventorySlots.windowId, 81);
            return;
        }
        CompoundBrewingAccess stand = (CompoundBrewingAccess)this.brewingStand;
        if (button == 0 && this.isOverTank(mouseX, mouseY) && stand.nm$getCompoundUnits() > 0) {
            EmiApi.displayRecipes(new EmiCompoundStack(stand.nm$getCompound(), 1));
            return;
        }
        super.mouseClicked(mouseX, mouseY, button);
    }

    @ModifyConstant(method = "drawGuiContainerBackgroundLayer", constant = @Constant(floatValue = 400.0F))
    private float reduceBrewTimeVisual(float constant){
        return BrewingStandRecipeHelper.getBrewTime(this.brewingStand);
    }
}
