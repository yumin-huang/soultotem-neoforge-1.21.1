package net.yumin.soultotem;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.neoforged.neoforge.common.util.INBTSerializable;

public class SoulStash implements INBTSerializable<CompoundTag> {
    private boolean active;
    private int xp;
    private ListTag inventory = new ListTag();
    private ListTag curios = new ListTag();

    public boolean isActive() {
        return this.active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public int getXp() {
        return this.xp;
    }

    public void setXp(int xp) {
        this.xp = Math.max(0, xp);
    }

    public ListTag getInventory() {
        return this.inventory;
    }

    public void setInventory(ListTag inventory) {
        this.inventory = inventory;
    }

    public ListTag getCurios() {
        return this.curios;
    }

    public void setCurios(ListTag curios) {
        this.curios = curios;
    }

    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("Active", this.active);
        tag.putInt("Xp", this.xp);
        tag.put("Inventory", this.inventory);
        tag.put("Curios", this.curios);
        return tag;
    }

    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        this.active = tag.getBoolean("Active");
        this.xp = tag.getInt("Xp");
        this.inventory = tag.getList("Inventory", 10);
        this.curios = tag.getList("Curios", 10);
    }
}
