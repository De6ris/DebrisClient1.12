package com.github.debris.debrisclient.gui.screen;

import com.github.debris.debrisclient.feat.PinYinSupport;
import com.github.debris.debrisclient.util.IdentifierFilter;
import com.github.debris.debrisclient.util.StringUtil;
import fi.dy.masa.malilib.config.ConfigManager;
import fi.dy.masa.malilib.config.options.ConfigStringList;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSlot;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import org.lwjgl.input.Keyboard;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public class EntityTypeSelectionScreen extends GuiScreen {
    private static final String TEXT_PREFIX = "gui.debrisclient.entity_types.";
    private static final int DONE = 0;
    private static final int CANCEL = 1;
    private static final int LIST_TOP = 56;

    private final GuiScreen parent;
    private final String title;
    private final String configId;
    private final ConfigStringList config;
    private final Set<String> initialSelection;
    private final Set<String> toggledIds = new LinkedHashSet<>();
    private final IdentifierFilter rules;
    private GuiTextField searchField;
    private EntityList entityList;

    public EntityTypeSelectionScreen(GuiScreen parent, String title, String configId, ConfigStringList config) {
        this.parent = parent;
        this.title = title;
        this.configId = configId;
        this.config = config;
        this.initialSelection = new HashSet<>(config.getStrings());
        this.rules = IdentifierFilter.compile(config.getStrings().stream()
                .filter(value -> value.indexOf('*') >= 0)
                .collect(Collectors.toList()));
    }

    @Override
    public void initGui() {
        String query = this.searchField == null ? "" : this.searchField.getText();
        boolean focused = this.searchField == null || this.searchField.isFocused();
        int scroll = this.entityList == null ? 0 : this.entityList.getAmountScrolled();

        this.entityList = new EntityList();
        this.entityList.filter(query);
        this.entityList.scrollBy(scroll);
        int searchWidth = this.entityList.getListWidth();
        this.searchField = new GuiTextField(0, this.fontRenderer, (this.width - searchWidth) / 2, 32, searchWidth, 18);
        this.searchField.setMaxStringLength(256);
        this.searchField.setText(query);
        this.searchField.setFocused(focused);
        Keyboard.enableRepeatEvents(true);

        this.addButton(new GuiButton(DONE, this.width / 2 - 101, this.height - 27, 98, 20, I18n.format("gui.done")));
        this.addButton(new GuiButton(CANCEL, this.width / 2 + 3, this.height - 27, 98, 20, I18n.format("gui.cancel")));
    }

    @Override
    public void updateScreen() {
        this.searchField.updateCursorCounter();
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == Keyboard.KEY_ESCAPE) {
            this.mc.displayGuiScreen(this.parent);
            return;
        }

        String query = this.searchField.getText();
        if (this.searchField.textboxKeyTyped(typedChar, keyCode)) {
            if (!query.equals(this.searchField.getText())) this.entityList.filter(this.searchField.getText());
        } else {
            super.keyTyped(typedChar, keyCode);
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        this.searchField.mouseClicked(mouseX, mouseY, mouseButton);
        if (mouseButton == 0 && this.entityList.clickButton(mouseX, mouseY)) return;
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int mouseButton) {
        if (mouseButton == 0) this.entityList.setEnabled(true);
        super.mouseReleased(mouseX, mouseY, mouseButton);
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        this.entityList.handleMouseInput();
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id == DONE) this.saveSelection();
        this.mc.displayGuiScreen(this.parent);
    }

    private boolean isSelected(String id) {
        return this.initialSelection.contains(id) != this.toggledIds.contains(id);
    }

    private void saveSelection() {
        if (this.toggledIds.isEmpty()) return;

        List<String> strings = new ArrayList<>(this.config.getStrings());
        for (String id : this.toggledIds) {
            if (!this.isSelected(id)) {
                strings.removeIf(id::equals);
            } else if (!strings.contains(id)) {
                strings.add(id);
            }
        }
        if (strings.equals(this.config.getStrings())) return;

        this.config.setStrings(strings);
        ConfigManager.getInstance().onConfigsChanged(this.configId);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        this.entityList.drawScreen(mouseX, mouseY, partialTicks);
        this.drawCenteredString(this.fontRenderer, this.title, this.width / 2, 9, 0xFFFFFF);
        String searchKey = this.entityList.pinyinAvailable ? "search_pinyin" : "search";
        this.drawString(this.fontRenderer, I18n.format(TEXT_PREFIX + searchKey), this.searchField.x, 21, 0xA0A0A0);
        this.searchField.drawTextBox();
        if (this.entityList.getSize() == 0) {
            this.drawCenteredString(this.fontRenderer, I18n.format(TEXT_PREFIX + "empty"), this.width / 2, LIST_TOP + 12, 0xA0A0A0);
        }
        super.drawScreen(mouseX, mouseY, partialTicks);
        this.entityList.drawTooltip(mouseX, mouseY);
    }

    private class EntityList extends GuiSlot {
        private static final int ROW_HEIGHT = 28;
        private static final int BUTTON_WIDTH = 86;
        private static final int SELECTED_COLOR = 0x55FF55;
        private static final int UNSELECTED_COLOR = 0xFF5555;

        private final boolean pinyinAvailable = PinYinSupport.available();
        private final List<EntityEntry> entries = ForgeRegistries.ENTITIES.getValuesCollection().stream()
                .map(entry -> new EntityEntry(entry.getRegistryName(), entry.getName()))
                .sorted(Comparator.comparing(entry -> entry.id))
                .collect(Collectors.toList());
        private final GuiButton selectButton = new GuiButton(0, 0, 0, BUTTON_WIDTH, 20, "");
        private final String selectedText = I18n.format(TEXT_PREFIX + "selected");
        private final String unselectedText = I18n.format(TEXT_PREFIX + "unselected");
        private final String byRuleText = I18n.format(TEXT_PREFIX + "by_rule");
        private List<EntityEntry> visibleEntries;

        EntityList() {
            super(EntityTypeSelectionScreen.this.mc, EntityTypeSelectionScreen.this.width,
                    EntityTypeSelectionScreen.this.height, LIST_TOP, EntityTypeSelectionScreen.this.height - 34, ROW_HEIGHT);
            this.setShowSelectionBox(false);
        }

        void filter(String query) {
            String search = query.trim().toLowerCase(Locale.ROOT);
            this.visibleEntries = this.entries.stream()
                    .filter(entry -> entry.id.contains(search) || entry.name.toLowerCase(Locale.ROOT).contains(search)
                            || this.pinyinAvailable && PinYinSupport.matchesFilter(entry.name, search))
                    .collect(Collectors.toList());
            this.amountScrolled = 0;
        }

        @Override
        protected int getSize() {
            return this.visibleEntries.size();
        }

        @Override
        public int getListWidth() {
            return Math.min(400, this.width - 32);
        }

        @Override
        protected int getScrollBarX() {
            return this.width / 2 + this.getListWidth() / 2 + 5;
        }

        @Override
        protected void elementClicked(int slotIndex, boolean doubleClick, int mouseX, int mouseY) {
        }

        @Override
        protected boolean isSelected(int slotIndex) {
            return false;
        }

        @Override
        protected void drawBackground() {
        }

        @Override
        protected void drawSlot(int slotIndex, int x, int y, int height, int mouseX, int mouseY, float partialTicks) {
            if (y + height < this.top || y >= this.bottom) return;

            EntityEntry entry = this.visibleEntries.get(slotIndex);
            this.positionButton(entry, y);
            int textWidth = this.selectButton.x - x - 8;
            EntityTypeSelectionScreen.this.drawString(fontRenderer, this.trim(entry.name, textWidth), x, y + 3, 0xFFFFFF);
            EntityTypeSelectionScreen.this.drawString(fontRenderer, this.trim(entry.id, textWidth), x, y + 14, 0xA0A0A0);
            this.selectButton.drawButton(this.mc, mouseX, mouseY >= this.top && mouseY < this.bottom ? mouseY : -1, partialTicks);
        }

        private String trim(String text, int width) {
            if (fontRenderer.getStringWidth(text) <= width) return text;
            return fontRenderer.trimStringToWidth(text, width - fontRenderer.getStringWidth("...")) + "...";
        }

        private void positionButton(EntityEntry entry, int y) {
            boolean selected = EntityTypeSelectionScreen.this.isSelected(entry.id);
            this.selectButton.x = this.getScrollBarX() - BUTTON_WIDTH - 9;
            this.selectButton.y = y + 2;
            this.selectButton.enabled = selected || !entry.matchedByRule;
            this.selectButton.displayString = selected ? this.selectedText : entry.matchedByRule ? this.byRuleText : this.unselectedText;
            this.selectButton.packedFGColour = selected || entry.matchedByRule ? SELECTED_COLOR : UNSELECTED_COLOR;
        }

        boolean clickButton(int mouseX, int mouseY) {
            int index = this.getEntryAt(mouseX, mouseY);
            if (index < 0) return false;

            EntityEntry entry = this.visibleEntries.get(index);
            this.positionButton(entry, this.top + 4 - this.getAmountScrolled() + index * ROW_HEIGHT);
            if (!this.selectButton.mousePressed(this.mc, mouseX, mouseY)) return false;

            if (!toggledIds.remove(entry.id)) toggledIds.add(entry.id);
            this.selectButton.playPressSound(this.mc.getSoundHandler());
            this.setEnabled(false);
            return true;
        }

        void drawTooltip(int mouseX, int mouseY) {
            int index = this.getEntryAt(mouseX, mouseY);
            int textStart = this.width / 2 - this.getListWidth() / 2 + 2;
            int textEnd = this.getScrollBarX() - BUTTON_WIDTH - 17;
            if (index < 0 || mouseX < textStart || mouseX >= textEnd) return;

            EntityEntry entry = this.visibleEntries.get(index);
            if (fontRenderer.getStringWidth(entry.name) <= textEnd - textStart
                    && fontRenderer.getStringWidth(entry.id) <= textEnd - textStart) return;
            EntityTypeSelectionScreen.this.drawHoveringText(Arrays.asList(entry.name, entry.id), mouseX, mouseY);
        }

        private int getEntryAt(int mouseX, int mouseY) {
            return mouseY >= this.top && mouseY < this.bottom ? this.getSlotIndexFromScreenCoords(mouseX, mouseY) : -1;
        }
    }

    private class EntityEntry {
        private final String id;
        private final String name;
        private final boolean matchedByRule;

        EntityEntry(ResourceLocation id, String name) {
            this.id = id.toString();
            this.name = StringUtil.translateFallback("entity." + name + ".name", name);
            this.matchedByRule = rules.matches(id);
        }
    }
}
