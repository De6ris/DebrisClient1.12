package com.github.debris.debrisclient.localization;

import com.github.debris.debrisclient.util.StringUtil;

// TODO make language keys
public enum TooltipText implements ITranslatable {
    ENCHANTMENT_COST("附魔成本: %d级"),
    ANVIL_PUNISHMENT("铁砧惩罚: %d级(%d次操作)"),
    ENCHANTMENT_CONFLICT("冲突附魔: %s"),
    EQUIVALENT_LEVEL("折合等级: %d"),
    MAX_ENCHANTABILITY("最高附魔能力: %d"),
    ENCHANTMENT_OBTAINING("获取方式: %s"),
    ENCHANTMENT_OBTAINING_ENCHANTMENT_TABLE("附魔台"),
    ENCHANTMENT_OBTAINING_LIBRARIAN("图书管理员"),
    ENCHANTMENT_OBTAINING_RANDOM_LEVEL_ENCHANTS("随机等级附魔"),
    RELATIVE_DIRECTION("相对方向: %s"),
    ;

    private final String chinese;

    TooltipText(String chinese) {
        this.chinese = chinese;
    }

    public String formatChinese(Object... objects) {
        return StringUtil.translate(this.chinese, objects);
    }

    @Override
    public String getKey() {
        return "dummy";
    }
}
