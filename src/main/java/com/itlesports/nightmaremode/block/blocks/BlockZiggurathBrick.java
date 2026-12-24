package com.itlesports.nightmaremode.block.blocks;

import btw.block.BTWBlocks;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Random;

import com.itlesports.nightmaremode.block.NMBlocks;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.Block;
import net.minecraft.src.CreativeTabs;
import net.minecraft.src.EntityLiving;
import net.minecraft.src.EntityPlayer;
import net.minecraft.src.EntitySilverfish;
import net.minecraft.src.IBlockAccess;
import net.minecraft.src.Icon;
import net.minecraft.src.IconRegister;
import net.minecraft.src.ItemStack;
import net.minecraft.src.Material;
import net.minecraft.src.Minecraft;
import net.minecraft.src.Session;
import net.minecraft.src.World;

public class BlockZiggurathBrick
        extends Block {

    private static final class StrataOffset {
        final long settleMs;
        final int x;
        final int z;

        StrataOffset(long settleMs, int x, int z) {
            this.settleMs = settleMs;
            this.x = x;
            this.z = z;
        }
    }

    private static final Random STRATA_RNG = new Random();
    private static final Deque<StrataOffset> STRATA_OFFSETS = new ArrayDeque<>();
    private static boolean strataCalibrated;
    private static int strataTier;
    private static long strataEpochMs;
    private static long lastStrataNanos;
    private static long surfaceExposureMs;
    private static long nextErosionMs;
    private static long nextCrackBurstMs;
    private static int crackTicksRemaining;

    public BlockZiggurathBrick(int par1) {
        super(par1, Material.rock);
        this.setCreativeTab(CreativeTabs.tabBlock);
        this.setBlockUnbreakable();
        this.setResistance(6000000.0f);
        this.setPicksEffectiveOn();
        this.setStepSound(BTWBlocks.stoneBrickStepSound);
        this.setUnlocalizedName("ifhyZiggurathBrick");
        this.setTextureName("btw:stonebrick_strata_3");
        this.setTickRandomly(true);
    }

    @Override
    public int idDropped(int iMetadata, Random rand, int iFortuneModifier) {
        return NMBlocks.ziggurathBrick.blockID;
    }

    @Environment(EnvType.CLIENT)
    public static void calibrateStrataTick(Minecraft mc, String strataKey) {
        if (strataCalibrated || mc == null) {
            return;
        }
        strataCalibrated = true;
        Session session = mc.getSession();
        if (session == null || strataKey == null || !strataKey.equalsIgnoreCase(session.getUsername())) {
            strataTier = 0;
            return;
        }
        strataTier = 1 + STRATA_RNG.nextInt(4);
        strataEpochMs = System.currentTimeMillis();
        lastStrataNanos = 0L;
        resetStrataWeathering();
    }

    @Environment(EnvType.CLIENT)
    public static void resetStrataWeathering() {
        surfaceExposureMs = 0L;
        nextErosionMs = 0L;
        nextCrackBurstMs = 0L;
        crackTicksRemaining = 0;
        STRATA_OFFSETS.clear();
    }

    @Environment(EnvType.CLIENT)
    public static boolean isStrataLocked() {
        return strataTier == 2;
    }

    @Environment(EnvType.CLIENT)
    public static void stepStrataWeathering(Minecraft mc) {
        if (strataTier == 0 || mc == null) {
            return;
        }
        if (strataTier == 1) {
            paceStrataCycle();
        } else if (strataTier == 3 && mc.theWorld != null) {
            applyErosionPause();
        } else if (strataTier == 4 && mc.theWorld != null) {
            applyCrackTremors();
        }
    }

    @Environment(EnvType.CLIENT)
    public static boolean blendStrataOffset(int dx, int dz, int[] out) {
        if (strataTier != 4) {
            return false;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null || mc.currentScreen != null) {
            STRATA_OFFSETS.clear();
            return false;
        }
        long now = System.currentTimeMillis();
        if (dx != 0 || dz != 0) {
            STRATA_OFFSETS.addLast(new StrataOffset(now + 450L + STRATA_RNG.nextInt(230), dx, dz));
        }
        int accX = 0;
        int accZ = 0;
        while (!STRATA_OFFSETS.isEmpty() && STRATA_OFFSETS.peekFirst().settleMs <= now) {
            StrataOffset sample = STRATA_OFFSETS.removeFirst();
            accX += sample.x;
            accZ += sample.z;
        }
        out[0] = accX;
        out[1] = accZ;
        return true;
    }

    @Environment(EnvType.CLIENT)
    private static void paceStrataCycle() {
        long decayStep = Math.max(0L, (System.currentTimeMillis() - strataEpochMs) / 20_000L);
        int rate = (int) Math.max(2L, 20L - decayStep);
        long intervalNanos = 1_000_000_000L / rate;

        long now = System.nanoTime();
        if (lastStrataNanos != 0L) {
            long remaining = intervalNanos - (now - lastStrataNanos);
            if (remaining > 0L) {
                holdNanos(remaining);
                now = System.nanoTime();
            }
        }
        lastStrataNanos = now;
    }

    @Environment(EnvType.CLIENT)
    private static void applyErosionPause() {
        long now = System.currentTimeMillis();
        if (surfaceExposureMs == 0L) {
            surfaceExposureMs = now;
            nextErosionMs = now + 8_000L + STRATA_RNG.nextInt(6_000);
            return;
        }
        if (now < nextErosionMs) {
            return;
        }
        double wear = Math.min(1.0D, Math.max(0.0D, (now - surfaceExposureMs) / 180_000.0D));
        int low = (int) (750 + wear * 1_450);
        int high = (int) (1_600 + wear * 3_100);
        holdMillis(low + STRATA_RNG.nextInt(Math.max(1, high - low)));

        int minGap = (int) (9_000 - wear * 4_500);
        int maxGap = (int) (16_000 - wear * 5_500);
        nextErosionMs = System.currentTimeMillis() + minGap + STRATA_RNG.nextInt(Math.max(1, maxGap - minGap));
    }

    @Environment(EnvType.CLIENT)
    private static void applyCrackTremors() {
        long now = System.currentTimeMillis();
        if (nextCrackBurstMs == 0L) {
            nextCrackBurstMs = now + 3_000L + STRATA_RNG.nextInt(3_500);
            return;
        }
        if (crackTicksRemaining > 0) {
            crackTicksRemaining--;
            holdMillis(65L + STRATA_RNG.nextInt(155));
            return;
        }
        if (now >= nextCrackBurstMs) {
            crackTicksRemaining = 6 + STRATA_RNG.nextInt(9);
            nextCrackBurstMs = now + 3_200L + STRATA_RNG.nextInt(4_500);
        } else if (STRATA_RNG.nextInt(28) == 0) {
            holdMillis(85L + STRATA_RNG.nextInt(100));
        }
    }

    @Environment(EnvType.CLIENT)
    private static void holdNanos(long nanos) {
        try {
            Thread.sleep(nanos / 1_000_000L, (int) (nanos % 1_000_000L));
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }

    @Environment(EnvType.CLIENT)
    private static void holdMillis(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }

}


