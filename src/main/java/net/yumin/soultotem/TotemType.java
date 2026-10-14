package net.yumin.soultotem;

import net.minecraft.world.item.Item;

public enum TotemType {
    SOUL,
    ETERNAL;

    public Item item() {
        return this == SOUL ? (Item)ModItems.SOUL_TOTEM.get() : (Item)ModItems.ETERNAL_SOUL_TOTEM.get();
    }

    public Config.TotemSettings settings() {
        return this == SOUL ? Config.SOUL : Config.ETERNAL;
    }

    public String id() {
        return this == SOUL ? "soul_totem" : "eternal_soul_totem";
    }
}
