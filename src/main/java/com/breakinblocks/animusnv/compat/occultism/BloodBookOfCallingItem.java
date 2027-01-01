package com.breakinblocks.animusnv.compat.occultism;

import com.klikli_dev.occultism.common.entity.spirit.SpiritEntity;
import com.klikli_dev.occultism.common.item.spirit.BookOfCallingItem;
import com.klikli_dev.occultism.common.item.spirit.calling.ItemMode;
import com.klikli_dev.occultism.common.item.spirit.calling.ItemModes;
import com.klikli_dev.occultism.registry.OccultismDataComponents;
import com.klikli_dev.occultism.util.TextUtil;

import java.util.List;
import java.util.function.Predicate;

public class BloodBookOfCallingItem extends BookOfCallingItem {

    public BloodBookOfCallingItem(Properties properties, String translationKey, Predicate<SpiritEntity> canLink) {
        super(properties.stacksTo(1)
            .component(OccultismDataComponents.SPIRIT_NAME, TextUtil.SPIRIT_NAME_NOT_YET_KNOWN), translationKey, canLink);
    }

    @Override
    public List<ItemMode> getItemModes() {
        return List.of(ItemModes.SET_BASE, ItemModes.SET_DEPOSIT);
    }
}
