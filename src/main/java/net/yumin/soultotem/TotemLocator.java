package net.yumin.soultotem;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.yumin.soultotem.compat.CuriosCompat;
import net.yumin.soultotem.compat.ModCompat;

public final class TotemLocator {
    private TotemLocator() {
    }

    public static List<TotemLocator.Slot> find(ServerPlayer player, Item item) {
        Set<String> locations = Config.lowerSet(Config.SEARCH_LOCATIONS);
        List<TotemLocator.Slot> result = new ArrayList();
        Set<String> seen = new HashSet();
        Inventory inv = player.getInventory();
        if (locations.contains("mainhand")) {
            add(result, seen, inv.items, "items", inv.selected, item);
        }

        if (locations.contains("offhand")) {
            add(result, seen, inv.offhand, "offhand", 0, item);
        }

        if (locations.contains("inventory")) {
            for(int i = 0; i < inv.items.size(); ++i) {
                add(result, seen, inv.items, "items", i, item);
            }
        }

        if (locations.contains("armor")) {
            for(int i = 0; i < inv.armor.size(); ++i) {
                add(result, seen, inv.armor, "armor", i, item);
            }
        }

        if (locations.contains("curios") && ModCompat.curiosLoaded()) {
            CuriosCompat.collect(player, Config.lowerSet(Config.CURIOS_SLOTS), item, result);
        }

        return result;
    }

    public static int count(List<TotemLocator.Slot> slots) {
        int total = 0;

        for(TotemLocator.Slot slot : slots) {
            total += slot.count();
        }

        return total;
    }

    public static void consume(List<TotemLocator.Slot> slots, int amount) {
        int remaining = amount;

        for(TotemLocator.Slot slot : slots) {
            if (remaining <= 0) {
                break;
            }

            remaining -= slot.take(remaining);
        }

    }

    private static void add(List<TotemLocator.Slot> out, Set<String> seen, NonNullList<ItemStack> list, String tag, int index, Item item) {
        ItemStack stack = (ItemStack)list.get(index);
        if (!stack.isEmpty() && stack.is(item) && seen.add(tag + ":" + index)) {
            out.add(new TotemLocator.Slot(stack, (replacement) -> list.set(index, replacement)));
        }

    }

    public static final class Slot {
        private final ItemStack stack;
        private final Consumer<ItemStack> setter;

        public Slot(ItemStack stack, Consumer<ItemStack> setter) {
            this.stack = stack;
            this.setter = setter;
        }

        public int count() {
            return this.stack.getCount();
        }

        public int take(int amount) {
            int taken = Math.min(amount, this.stack.getCount());
            this.stack.shrink(taken);
            this.setter.accept(this.stack.isEmpty() ? ItemStack.EMPTY : this.stack);
            return taken;
        }
    }
}
