package net.yumin.soultotem.compat;

import net.neoforged.fml.ModList;

public final class ModCompat {
    private ModCompat() {
    }

    public static boolean curiosLoaded() {
        return ModList.get().isLoaded("curios");
    }
}
