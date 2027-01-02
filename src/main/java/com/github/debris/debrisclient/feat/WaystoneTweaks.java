package com.github.debris.debrisclient.feat;

import com.github.debris.debrisclient.config.DCConfig;
import com.github.debris.debrisclient.gui.button.GuiBetterButton;
import com.github.debris.debrisclient.localization.TooltipText;
import com.github.debris.debrisclient.util.GeographicDirection;
import com.google.common.collect.ImmutableList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.client.config.GuiUtils;

public class WaystoneTweaks {
    public static final int SORT_BUTTON_ID = "sort_waystones".hashCode();

    public static boolean isActive() {
        return DCConfig.WaystonesTweak.getBooleanValue();
    }

    public static GuiButton createSortButton(GuiScreen screen) {
        return new GuiBetterButton(SORT_BUTTON_ID,
                0,
                0,
                50,
                16,
                "排序");
    }

    public static void renderTooltip(Minecraft mc, int mouseX, int mouseY, BlockPos destination) {
        BlockPos current = mc.player.getPosition();
        BlockPos vector = destination.subtract(current);
        GeographicDirection direction = GeographicDirection.from(vector.getX(), vector.getZ());
        GuiUtils.drawHoveringText(
                ImmutableList.of(TooltipText.RELATIVE_DIRECTION.formatChinese(direction.chinese())),
                mouseX, mouseY,
                mc.displayWidth, mc.displayHeight,
                300,
                mc.fontRenderer
        );
    }
}
