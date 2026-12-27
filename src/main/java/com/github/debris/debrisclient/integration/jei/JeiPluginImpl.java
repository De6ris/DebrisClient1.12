package com.github.debris.debrisclient.integration.jei;

import com.github.debris.debrisclient.gui.screen.DesiredItemEditScreen;
import com.github.debris.debrisclient.util.JeiUtil;
import mezz.jei.api.IJeiRuntime;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.IModRegistry;
import mezz.jei.api.JEIPlugin;

@JEIPlugin
public class JeiPluginImpl implements IModPlugin {
    @Override
    public void register(IModRegistry registry) {
        ItemTemplateHandler handler = new ItemTemplateHandler();
        registry.addGhostIngredientHandler(DesiredItemEditScreen.class, handler);
        registry.addAdvancedGuiHandlers(handler);
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        JeiUtil.jeiRuntime = jeiRuntime;
    }
}
