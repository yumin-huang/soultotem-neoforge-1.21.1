package net.yumin.soultotem;

import net.minecraft.world.entity.player.Player;

public final class XpHelper {
    private XpHelper() {
    }

    public static long pointsAtLevel(int level) {
        if (level <= 16) {
            return (long)level * (long)level + 6L * (long)level;
        } else {
            return level <= 31 ? Math.round(2.5D * (double)level * (double)level - 40.5D * (double)level + 360.0D) : Math.round(4.5D * (double)level * (double)level - 162.5D * (double)level + 2220.0D);
        }
    }

    public static int neededForNextLevel(int level) {
        if (level >= 30) {
            return 112 + (level - 30) * 9;
        } else {
            return level >= 15 ? 37 + (level - 15) * 5 : 7 + level * 2;
        }
    }

    public static int getTotalPoints(Player player) {
        long total = pointsAtLevel(player.experienceLevel) + (long)Math.round(player.experienceProgress * (float)neededForNextLevel(player.experienceLevel));
        return (int)Math.min(2147483647L, Math.max(0L, total));
    }

    public static int applyLoss(int totalPoints, double lossPercent) {
        double clamped = Math.max(0.0D, Math.min(100.0D, lossPercent));
        long kept = (long)Math.floor((double)totalPoints * (100.0D - clamped) / 100.0D);
        return (int)Math.max(0L, Math.min((long)totalPoints, kept));
    }

    public static void setTotalPoints(Player player, int points) {
        int level = 0;

        int remaining;
        for(remaining = Math.max(0, points); level < 100000; ++level) {
            int need = neededForNextLevel(level);
            if (remaining < need) {
                break;
            }

            remaining -= need;
        }

        player.experienceLevel = level;
        player.experienceProgress = (float)remaining / (float)neededForNextLevel(level);
        player.totalExperience = Math.max(0, points);
    }
}
