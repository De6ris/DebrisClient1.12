package com.github.debris.debrisclient.forge;

import com.github.debris.debrisclient.DebrisClient;
import com.github.debris.debrisclient.gui.screen.NavigationScreen;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.fml.client.DefaultGuiFactory;

public class NavigationScreenFactory extends DefaultGuiFactory {
    public NavigationScreenFactory() {
        super(DebrisClient.MOD_ID, DebrisClient.MOD_NAME + " navigation");
    }

    @Override
    public GuiScreen createConfigGui(GuiScreen parentScreen) {
        return new NavigationScreen(parentScreen);
    }
}
