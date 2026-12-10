package com.itlesports.nightmaremode.network;

import api.AddonHandler;
import api.BTWAddon;
import api.world.data.DataEntry;
import api.world.data.DataSyncManager;
import net.minecraft.src.CompressedStreamTools;
import net.minecraft.src.EntityPlayer;
import net.minecraft.src.EntityPlayerMP;
import net.minecraft.src.NBTTagCompound;
import net.minecraft.src.Packet250CustomPayload;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Map;
import java.util.WeakHashMap;

public final class GlobalDataSync {
    private static final int PACKET_LIMIT = Short.MAX_VALUE - 1;
    private static final int HEADER_SIZE = 2 * Integer.BYTES;
    private static final int FRAGMENT_SIZE = PACKET_LIMIT - HEADER_SIZE;
    private static final int MAX_TRANSFER_SIZE = 64 * 1024 * 1024;
    private static final Map<EntityPlayer, PendingData> PENDING = new WeakHashMap<>();
    private static String channel;

    private GlobalDataSync() {}

    public static void register(BTWAddon addon) {
        channel = addon.getModID() + "|globalData";
        addon.registerPacketHandler(channel, GlobalDataSync::receive);
    }

    public static void send(EntityPlayerMP player, NBTTagCompound tag) throws IOException {
        byte[] payload = CompressedStreamTools.compress(tag);
        if (payload.length <= PACKET_LIMIT) {
            player.playerNetServerHandler.sendPacket(new Packet250CustomPayload(
                    DataSyncManager.GLOBAL_WORLD_DATA_SYNC_CHANNEL, payload));
            return;
        }
        if (payload.length > MAX_TRANSFER_SIZE) {
            AddonHandler.logWarning("Global data exceeds the sync limit: " + tag.getName());
            return;
        }
        for (int offset = 0; offset < payload.length; offset += FRAGMENT_SIZE) {
            int length = Math.min(FRAGMENT_SIZE, payload.length - offset);
            byte[] fragment = ByteBuffer.allocate(HEADER_SIZE + length)
                    .putInt(payload.length).putInt(offset).put(payload, offset, length).array();
            player.playerNetServerHandler.sendPacket(new Packet250CustomPayload(channel, fragment));
        }
    }

    private static void receive(Packet250CustomPayload packet, EntityPlayer player) throws IOException {
        if (!player.worldObj.isRemote || packet.data == null || packet.data.length <= HEADER_SIZE) return;

        ByteBuffer fragment = ByteBuffer.wrap(packet.data);
        int totalLength = fragment.getInt();
        int offset = fragment.getInt();
        int length = fragment.remaining();
        if (totalLength <= PACKET_LIMIT || totalLength > MAX_TRANSFER_SIZE || offset < 0
                || length > FRAGMENT_SIZE || offset > totalLength - length) {
            PENDING.remove(player);
            return;
        }
        if (offset == 0) PENDING.put(player, new PendingData(totalLength, new ByteArrayOutputStream()));
        PendingData pending = PENDING.get(player);
        if (pending == null || pending.length() != totalLength || pending.bytes().size() != offset) {
            PENDING.remove(player);
            return;
        }
        pending.bytes().write(packet.data, HEADER_SIZE, length);
        if (pending.bytes().size() == totalLength) {
            PENDING.remove(player);
            NBTTagCompound tag = CompressedStreamTools.readCompressed(new ByteArrayInputStream(pending.bytes().toByteArray()));
            DataEntry.WorldDataEntry<?> entry = DataEntry.getGlobalFromName(tag.getName());
            if (entry != null) apply(player, entry, tag);
        }
    }

    private static <T> void apply(EntityPlayer player, DataEntry.WorldDataEntry<T> entry, NBTTagCompound tag) {
        try {
            player.worldObj.setData(entry, entry.reader.apply(tag));
        } catch (RuntimeException exception) {
            AddonHandler.logWarning("Error parsing global data entry " + entry.name + ": " + exception.getMessage());
        }
    }

    private record PendingData(int length, ByteArrayOutputStream bytes) {}
}
