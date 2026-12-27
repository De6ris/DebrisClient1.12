package com.github.debris.debrisclient.gui.screen;

import com.github.debris.debrisclient.config.DCConfig;
import com.github.debris.debrisclient.util.Predicates;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.input.Keyboard;

public class NavigationScreen extends GuiScreen {
    private static final int MAIN_CONFIG = 0;
    private static final int INVENTORY_CONFIG = 1;
    private static final int GLOW_ENTITIES = 2;
    private static final int ITEMS = 3;
    private static final int DONE = 4;
    @Nullable
    private final GuiScreen parent;
    private GuiButton itemsButton;

    public NavigationScreen(@Nullable GuiScreen parent) {
        this.parent = parent;
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void initGui() {
        int buttonWidth = Math.min(200, this.width - 24);
        int x = (this.width - buttonWidth) / 2;
        int y = this.height / 2 - 52;
        this.addButton(new GuiButton(MAIN_CONFIG, x, y, buttonWidth, 20, I18n.format("gui.debrisclient.navigation.main")));
        this.addButton(new GuiButton(INVENTORY_CONFIG, x, y + 24, buttonWidth, 20, I18n.format("gui.debrisclient.navigation.inventory")));
        this.addButton(new GuiButton(GLOW_ENTITIES, x, y + 48, buttonWidth, 20, I18n.format("gui.debrisclient.navigation.glow")));
        this.itemsButton = this.addButton(new GuiButton(ITEMS, x, y + 72, buttonWidth, 20,
                I18n.format("gui.debrisclient.navigation.items")));
        this.itemsButton.enabled = !Predicates.notInGame(this.mc);
        this.addButton(new GuiButton(DONE, x, y + 104, buttonWidth, 20, I18n.format("gui.done")));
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
            case ITEMS:
                if (Predicates.notInGame(this.mc)) return;
                this.mc.displayGuiScreen(new DesiredItemEditScreen(this));
                break;
            case DONE:
                this.mc.displayGuiScreen(this.parent);
                break;
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRenderer, I18n.format("gui.debrisclient.navigation.title"),
                this.width / 2, this.height / 2 - 75, 0xFFFFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);
        if (!this.itemsButton.enabled && this.itemsButton.isMouseOver()) {
            this.drawHoveringText(I18n.format("gui.debrisclient.navigation.items.disabled"), mouseX, mouseY);
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        if (keyCode == Keyboard.KEY_ESCAPE) {
            this.mc.displayGuiScreen(this.parent);
        }
    }
}
