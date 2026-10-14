package net.yumin.soultotem.item;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;
import net.yumin.soultotem.Config;

public class EternalSoulTotemItem extends TotemItem {
    public EternalSoulTotemItem(Item.Properties properties) {
        super(properties);
    }

    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        Level level = entity.level();
        if (level.isClientSide) {
            return false;
        } else {
            if (Config.ETERNAL_INDESTRUCTIBLE.get()) {
                entity.setInvulnerable(true);
                entity.setUnlimitedLifetime();
            }

            if (Config.ETERNAL_VOID_RESCUE.get() && entity.getY() < (double)(level.getMinBuildHeight() - 8)) {
                rescueFromVoid(entity, level);
            }

            return false;
        }
    }

    private static void rescueFromVoid(ItemEntity entity, Level level) {
        int x = entity.getBlockX();
        int z = entity.getBlockZ();
        int groundY = level.getHeight(Types.MOTION_BLOCKING, x, z);
        double targetY;
        if (groundY > level.getMinBuildHeight()) {
            targetY = (double)groundY + 0.25D;
            entity.setNoGravity(false);
        } else {
            targetY = (double)level.getSeaLevel() + 1.0D;
            entity.setNoGravity(true);
        }

        entity.setDeltaMovement(Vec3.ZERO);
        entity.setPos(entity.getX(), targetY, entity.getZ());
        entity.fallDistance = 0.0F;
    }
}
