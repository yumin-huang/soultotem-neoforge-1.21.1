package net.yumin.soultotem;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.yumin.soultotem.item.EternalSoulTotemItem;
import net.yumin.soultotem.item.TotemItem;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("soultotem");
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "soultotem");
    public static final DeferredItem<Item> NETHER_ESSENCE = ITEMS.registerSimpleItem("nether_essence", essenceProps());
    public static final DeferredItem<Item> END_ESSENCE = ITEMS.registerSimpleItem("end_essence", essenceProps());
    public static final DeferredItem<Item> ARCANE_ESSENCE = ITEMS.registerSimpleItem("arcane_essence", essenceProps());
    public static final DeferredItem<Item> OCEAN_ESSENCE = ITEMS.registerSimpleItem("ocean_essence", essenceProps());
    public static final DeferredItem<Item> OVERWORLD_ESSENCE = ITEMS.registerSimpleItem("overworld_essence", essenceProps());
    public static final DeferredItem<TotemItem> SOUL_TOTEM = ITEMS.registerItem("soul_totem", TotemItem::new, (new Item.Properties()).stacksTo(16).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<EternalSoulTotemItem> ETERNAL_SOUL_TOTEM = ITEMS.registerItem("eternal_soul_totem", EternalSoulTotemItem::new, (new Item.Properties()).stacksTo(1).rarity(Rarity.EPIC).fireResistant());
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> SOUL_TOTEM_TAB = CREATIVE_MODE_TABS.register("soultotem", () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.soultotem")).withTabsBefore(new ResourceKey[]{CreativeModeTabs.COMBAT}).icon(() -> ((EternalSoulTotemItem)ETERNAL_SOUL_TOTEM.get()).getDefaultInstance()).displayItems((parameters, output) -> {
            output.accept((ItemLike)NETHER_ESSENCE.get());
            output.accept((ItemLike)END_ESSENCE.get());
            output.accept((ItemLike)ARCANE_ESSENCE.get());
            output.accept((ItemLike)OCEAN_ESSENCE.get());
            output.accept((ItemLike)OVERWORLD_ESSENCE.get());
            output.accept((ItemLike)SOUL_TOTEM.get());
            output.accept((ItemLike)ETERNAL_SOUL_TOTEM.get());
        }).build());

    private ModItems() {
    }

    private static Item.Properties essenceProps() {
        return (new Item.Properties()).rarity(Rarity.RARE);
    }
}
