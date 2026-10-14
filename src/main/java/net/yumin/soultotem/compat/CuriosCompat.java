package net.yumin.soultotem.compat;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.yumin.soultotem.TotemLocator;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

public final class CuriosCompat {
    public static final String DEDICATED_SLOT = "soul_totem";

    private CuriosCompat() {
    }

    public static void collect(ServerPlayer player, Set<String> slotFilter, Item item, List<TotemLocator.Slot> out) {
        CuriosApi.getCuriosInventory(player).ifPresent((handler) -> {
            boolean all = slotFilter.contains("*");

            for(Map.Entry<String, ICurioStacksHandler> entry : handler.getCurios().entrySet()) {
                String slotId = (String)entry.getKey();
                String lower = slotId.toLowerCase(Locale.ROOT);
                if (all || lower.equals("soul_totem") || slotFilter.contains(lower)) {
                    IDynamicStackHandler stacks = ((ICurioStacksHandler)entry.getValue()).getStacks();

                    for(int i = 0; i < stacks.getSlots(); ++i) {
                        int index = i;
                        ItemStack stack = stacks.getStackInSlot(i);
                        if (!stack.isEmpty() && stack.is(item)) {
                            out.add(new TotemLocator.Slot(stack, (replacement) -> stacks.setStackInSlot(index, replacement)));
                        }
                    }
                }
            }

        });
    }

    public static ListTag saveAndClear(ServerPlayer player) {
        return (ListTag)CuriosApi.getCuriosInventory(player).map((handler) -> handler.saveInventory(true)).orElseGet(ListTag::new);
    }

    public static void load(ServerPlayer player, ListTag saved) {
        CuriosApi.getCuriosInventory(player).ifPresent((handler) -> handler.loadInventory(saved));
    }
}
