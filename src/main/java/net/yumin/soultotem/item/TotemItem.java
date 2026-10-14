package net.yumin.soultotem.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public class TotemItem extends Item {
    public TotemItem(Item.Properties properties) {
        super(properties);
    }

    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Language language = Language.getInstance();

        for(int i = 1; i <= 8; ++i) {
            String key = this.getDescriptionId() + ".tooltip." + i;
            if (!language.has(key)) {
                break;
            }

            tooltip.add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
        }

    }
}
