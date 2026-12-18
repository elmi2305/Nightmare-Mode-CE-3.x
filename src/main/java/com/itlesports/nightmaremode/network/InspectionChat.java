package com.itlesports.nightmaremode.network;

import net.minecraft.src.ChatMessageComponent;
import net.minecraft.src.EntityPlayer;
import net.minecraft.src.EntityPlayerMP;
import net.minecraft.src.Packet250CustomPayload;

import java.nio.charset.StandardCharsets;

public final class InspectionChat {
    public static final String CHANNEL = "nm|inspect";
    public static final int LINE_ID = 0x4E4D494E;

    private InspectionChat() {}

    public static void send(EntityPlayer player, String text) {
        send(player, ChatMessageComponent.createFromText(text));
    }

    public static void send(EntityPlayer player, ChatMessageComponent message) {
        if (!(player instanceof EntityPlayerMP server) || server.getChatVisibility() == 2) return;
        byte[] data = message.toJson().getBytes(StandardCharsets.UTF_8);
        server.playerNetServerHandler.sendPacketToPlayer(new Packet250CustomPayload(CHANNEL, data));
    }
}
