package com.github.debris.debrisclient.gui.screen;

import com.github.debris.debrisclient.config.DCConfig;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;

public class NavigationScreen extends GuiScreen {
    private static final int MAIN_CONFIG = 0;
    private static final int INVENTORY_CONFIG = 1;
    private static final int GLOW_ENTITIES = 2;
    private static final int DONE = 3;

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void initGui() {
        int buttonWidth = Math.min(200, this.width - 24);
        int x = (this.width - buttonWidth) / 2;
        int y = this.height / 2 - 40;
        this.addButton(new GuiButton(MAIN_CONFIG, x, y, buttonWidth, 20, I18n.format("gui.debrisclient.navigation.main")));
        this.addButton(new GuiButton(INVENTORY_CONFIG, x, y + 24, buttonWidth, 20, I18n.format("gui.debrisclient.navigation.inventory")));
        this.addButton(new GuiButton(GLOW_ENTITIES, x, y + 48, buttonWidth, 20, I18n.format("gui.debrisclient.navigation.glow")));
        this.addButton(new GuiButton(DONE, x, y + 80, buttonWidth, 20, I18n.format("gui.done")));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        switch (button.id) {
            case MAIN_CONFIG:
                this.mc.displayGuiScreen(new DCConfigScreen(this));
                break;
            case INVENTORY_CONFIG:
                this.mc.displayGuiScreen(new InventoryConfigScreen(this));
                break;
            case GLOW_ENTITIES:
                this.mc.displayGuiScreen(new EntityTypeSelectionScreen(this,
                        I18n.format("gui.debrisclient.navigation.glow"), DCConfig.ID, DCConfig.GlowEntityList));
                break;
            case DONE:
                this.mc.displayGuiScreen(null);
                break;
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRenderer, I18n.format("gui.debrisclient.navigation.title"),
                this.width / 2, this.height / 2 - 63, 0xFFFFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }
}
