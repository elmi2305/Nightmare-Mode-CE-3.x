package com.itlesports.nightmaremode.mixin.gui;

import com.itlesports.nightmaremode.network.InspectionChat;
import net.minecraft.src.ChatLine;
import net.minecraft.src.GuiNewChat;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

@Mixin(GuiNewChat.class)
public abstract class GuiNewChatMixin {
    @Shadow @Final private List<ChatLine> field_96134_d;
    @Shadow @Final private List<ChatLine> chatLines;

    // vanilla deletes just one wrapped line. keep the history intact when chat is reflowed.
    @Redirect(method = "func_96129_a", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/GuiNewChat;deleteChatLine(I)V"))
    private void replaceInspection(GuiNewChat chat, int id, String message, int lineId, int tick, boolean refreshing) {
        if (id != InspectionChat.LINE_ID) {
            chat.deleteChatLine(id);
        } else if (!refreshing) {
            this.field_96134_d.removeIf(line -> line.getChatLineID() == InspectionChat.LINE_ID);
            this.chatLines.removeIf(line -> line.getChatLineID() == InspectionChat.LINE_ID);
        }
    }
}
