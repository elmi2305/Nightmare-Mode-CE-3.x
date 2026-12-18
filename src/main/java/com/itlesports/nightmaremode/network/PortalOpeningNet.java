package com.itlesports.nightmaremode.network;

import com.itlesports.nightmaremode.client.NetherPortalRenderer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.Block;
import net.minecraft.src.Packet250CustomPayload;
import net.minecraft.src.World;
import net.minecraft.src.WorldServer;

import java.nio.ByteBuffer;

public final class PortalOpeningNet {
    public static final String CHANNEL = "nm|portal";
    private static final int LENGTH = 19;

    private PortalOpeningNet() {}

    // ignition starts on the bottom row, anywhere between the two uprights
    public static void send(WorldServer world, int x, int y, int z) {
        int id = Block.portal.blockID;
        boolean alongX = world.getBlockId(x - 1, y, z) == id || world.getBlockId(x + 1, y, z) == id;
        int dx = alongX ? 1 : 0;
        int dz = alongX ? 0 : 1;
        int left = 0, right = 0, height = 1;
        while (left < 20 && world.getBlockId(x - dx * (left + 1), y, z - dz * (left + 1)) == id) ++left;
        while (right < 20 && world.getBlockId(x + dx * (right + 1), y, z + dz * (right + 1)) == id) ++right;
        while (height < 21 && world.getBlockId(x, y + height, z) == id) ++height;
        int dimension = world.provider.dimensionId;
        ByteBuffer data = ByteBuffer.allocate(LENGTH);
        data.putInt(dimension).putInt(x - dx * left).putInt(y).putInt(z - dz * left);
        data.put((byte) dx).put((byte) (left + right + 1)).put((byte) height);
        world.getMinecraftServer().getConfigurationManager().sendToAllNear(x, y, z, 96, dimension,
                new Packet250CustomPayload(CHANNEL, data.array()));
    }

    @Environment(EnvType.CLIENT)
    public static void receive(World world, byte[] payload) {
        if (payload == null || payload.length != LENGTH) return;
        ByteBuffer data = ByteBuffer.wrap(payload);
        if (data.getInt() != world.provider.dimensionId) return;
        int x = data.getInt(), y = data.getInt(), z = data.getInt();
        int axis = data.get(), width = data.get(), height = data.get();
        if (axis < 0 || axis > 1 || width < 2 || width > 21 || height < 3 || height > 21) return;
        NetherPortalRenderer.start(world, x, y, z, axis == 1, width, height);
    }
}
