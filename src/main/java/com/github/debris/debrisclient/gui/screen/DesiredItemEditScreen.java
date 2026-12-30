package com.github.debris.debrisclient.gui.screen;

import com.github.debris.debrisclient.DebrisClient;
import com.github.debris.debrisclient.ModReference;
import com.github.debris.debrisclient.feat.DesiredItem;
import com.github.debris.debrisclient.integration.jei.ItemTemplateHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.items.SlotItemHandler;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.awt.Rectangle;
import java.util.Arrays;
import java.util.List;

@Mod.EventBusSubscriber(modid = DebrisClient.MOD_ID, value = Side.CLIENT)
public class DesiredItemEditScreen extends GuiContainer {
    private static final ResourceLocation TEXTURE = new ResourceLocation(DebrisClient.MOD_ID, "textures/gui/terminal.png");
    private static final int BUTTON_SIZE = 18;
    private static final int BUTTON_GAP = 6;
    private static final int LIST_MODE = 0;
    private static final int MATCH_NBT = 1;
    private final GuiScreen parent;
    private ItemStack draggedTemplate = ItemStack.EMPTY;

    public DesiredItemEditScreen(GuiScreen parent) {
        super(new SelectionContainer(Minecraft.getMinecraft().player.inventory));
        this.parent = parent;
        this.ySize = 224;
    }

    @Override
    public void initGui() {
        this.draggedTemplate = ItemStack.EMPTY;
        // GuiContainer.initGui would replace the player's server-backed openContainer.
        this.guiLeft = (this.width - this.xSize) / 2;
        this.guiTop = (this.height - this.ySize) / 2;
        Rectangle area = this.getSidebarArea();
        int x = area.x + 1;
        int y = area.y + 2;
        this.addButton(new FilterButton(LIST_MODE, x, y, new ItemStack(Items.PAPER)));
        this.addButton(new FilterButton(MATCH_NBT, x, y + BUTTON_SIZE + BUTTON_GAP, new ItemStack(Items.NAME_TAG)));
    }

    public Rectangle getSidebarArea() {
        int width = BUTTON_SIZE + 2;
        return new Rectangle(this.guiLeft - width, this.guiTop + 1, width, 2 * BUTTON_SIZE + BUTTON_GAP + 4);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        if (this.draggedTemplate.isEmpty()) {
            this.renderHoveredToolTip(mouseX, mouseY);
            for (GuiButton button : this.buttonList) {
                if (button instanceof FilterButton && button.isMouseOver()) {
                    this.drawHoveringText(((FilterButton) button).getTooltip(), mouseX, mouseY);
                }
            }
            return;
        }
        RenderHelper.enableGUIStandardItemLighting();
        this.itemRender.zLevel = 200;
        this.itemRender.renderItemAndEffectIntoGUI(this.draggedTemplate, mouseX - 8, mouseY - 8);
        this.itemRender.zLevel = 0;
        RenderHelper.disableStandardItemLighting();
    }

    @Override
    public List<String> getItemToolTip(ItemStack stack) {
        List<String> lines = super.getItemToolTip(stack);
        Slot slot = this.getSlotUnderMouse();
        if (slot != null && slot.slotNumber < DesiredItem.CAPACITY) {
            lines.add(TextFormatting.YELLOW + I18n.format("gui.debrisclient.items.remove"));
        }
        return lines;
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1, 1, 1, 1);
        this.mc.getTextureManager().bindTexture(TEXTURE);
        // Repeat the interior row of the AE2 terminal so the grid has only one outer border.
        this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, 174, 53);
        for (int row = 0; row < 3; row++) {
            this.drawTexturedModalRect(this.guiLeft, this.guiTop + 53 + row * 18, 0, 35, 174, 18);
        }
        this.drawTexturedModalRect(this.guiLeft, this.guiTop + 107, 0, 53, 174, 27);
        // Keep the right edge without the scrollbar.
        this.drawTexturedModalRect(this.guiLeft + 174, this.guiTop, 193, 0, 2, 71);
        this.drawTexturedModalRect(this.guiLeft + 174, this.guiTop + 71, 193, 8, 2, 63);
        this.drawTexturedModalRect(this.guiLeft, this.guiTop + 134, 0, 80, 176, 90);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        int count = DesiredItem.size();
        String status = count == 0 ? I18n.format("gui.debrisclient.items.all") : count + "/" + DesiredItem.CAPACITY;
        String title = DesiredItem.isBlacklist() ? "gui.debrisclient.items.blacklist" : "gui.debrisclient.items.whitelist";
        this.fontRenderer.drawString(I18n.format(title), 8, 5, 0x303047);
        this.fontRenderer.drawString(status, 168 - this.fontRenderer.getStringWidth(status), 5, 0x303047);
        this.fontRenderer.drawString(I18n.format("container.inventory"), 8, 128, 0x303047);
        String hint = I18n.format("gui.debrisclient.items.copy");
        this.fontRenderer.drawString(hint, 168 - this.fontRenderer.getStringWidth(hint), 128, 0x454561);
    }

    // JEI consumes presses before GuiScreen.mouseClicked, including bookmark recipe clicks.
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onMouseInput(GuiScreenEvent.MouseInputEvent.Pre event) {
        if (!(event.getGui() instanceof DesiredItemEditScreen) || Mouse.getEventButton() != 0) return;
        if (!Mouse.getEventButtonState() || !ModReference.hasMod(ModReference.JEI)) return;
        DesiredItemEditScreen screen = (DesiredItemEditScreen) event.getGui();
        int x = Mouse.getEventX() * screen.width / screen.mc.displayWidth;
        int y = screen.height - Mouse.getEventY() * screen.height / screen.mc.displayHeight - 1;
        if (screen.beginDrag(x, y)) event.setCanceled(true);
    }

    boolean beginDrag(int mouseX, int mouseY) {
        if (this.getSidebarArea().contains(mouseX, mouseY)) return false;
        this.draggedTemplate = ItemTemplateHandler.getStackAt(mouseX, mouseY);
        return !this.draggedTemplate.isEmpty();
    }

    private Slot slotAt(int mouseX, int mouseY) {
        for (Slot slot : this.inventorySlots.inventorySlots) {
            if (this.isPointInRegion(slot.xPos, slot.yPos, 16, 16, mouseX, mouseY)) return slot;
        }
        return null;
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        // GuiContainer's default click handler would also send inventory clicks.
        if (button == 0) {
            for (GuiButton control : this.buttonList) {
                if (control instanceof FilterButton && control.mousePressed(this.mc, mouseX, mouseY)) {
                    control.playPressSound(this.mc.getSoundHandler());
                    if (control.id == LIST_MODE) DesiredItem.toggleBlacklist();
                    else DesiredItem.toggleMatchNbt();
                    return;
                }
            }
        }
        Slot slot = this.slotAt(mouseX, mouseY);
        if (slot == null) return;
        if (slot.slotNumber < DesiredItem.CAPACITY) {
            DesiredItem.set(slot.slotNumber, ItemStack.EMPTY);
        } else if (slot.getHasStack()) {
            DesiredItem.add(slot.getStack());
        }
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        if (state != 0 || this.draggedTemplate.isEmpty()) return;
        Slot slot = this.slotAt(mouseX, mouseY);
        if (slot != null && slot.slotNumber < DesiredItem.CAPACITY) {
            DesiredItem.set(slot.slotNumber, this.draggedTemplate);
        }
        this.draggedTemplate = ItemStack.EMPTY;
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        if (keyCode == Keyboard.KEY_ESCAPE || this.mc.gameSettings.keyBindInventory.isActiveAndMatches(keyCode)) {
            this.mc.displayGuiScreen(this.parent);
        }
    }

    @Override
    public void updateScreen() {
        if (this.mc.player == null || !this.mc.player.isEntityAlive()) this.mc.displayGuiScreen(null);
    }

    private static class FilterButton extends GuiButton {
        private final ItemStack icon;

        FilterButton(int id, int x, int y, ItemStack icon) {
            super(id, x, y, BUTTON_SIZE, BUTTON_SIZE, "");
            this.icon = icon;
        }

        private boolean isPositive() {
            return this.id == LIST_MODE ? !DesiredItem.isBlacklist() : DesiredItem.isMatchingNbt();
        }

        List<String> getTooltip() {
            String mode;
            if (this.id == LIST_MODE) mode = this.isPositive() ? "whitelist" : "blacklist";
            else mode = this.isPositive() ? "match_nbt" : "ignore_nbt";
            String key = "gui.debrisclient.items." + mode;
            return Arrays.asList(I18n.format(key), TextFormatting.GRAY + I18n.format(key + ".hint"));
        }

        @Override
        public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
            this.hovered = this.mousePressed(mc, mouseX, mouseY);
            int right = this.x + this.width;
            int bottom = this.y + this.height;
            if (this.hovered) {
                drawRect(this.x - 1, this.y - 1, right + 1, bottom + 1, 0xFFF2F2F2);
            }
            drawRect(this.x, this.y, right, bottom, 0xFF413F54);
            drawRect(this.x + 1, this.y + 1, right - 1, bottom - 1, this.hovered ? 0xFFBFC4DB : 0xFF9A9FB4);
            GlStateManager.enableDepth();
            RenderHelper.enableGUIStandardItemLighting();
            mc.getRenderItem().renderItemAndEffectIntoGUI(this.icon, this.x + 1, this.y + 1);
            RenderHelper.disableStandardItemLighting();
            GlStateManager.disableDepth();

            // A plus or minus keeps the state readable without relying on colour.
            int x = right - 8;
            int y = bottom - 8;
            boolean positive = this.isPositive();
            drawRect(x, y, x + 7, y + 7, positive ? 0xFF176344 : 0xFF962E41);
            drawRect(x + 1, y + 3, x + 6, y + 4, 0xFFFFFFFF);
            if (positive) drawRect(x + 3, y + 1, x + 4, y + 6, 0xFFFFFFFF);
        }
    }

    private static class SelectionContainer extends Container implements ClientOnlyContainer {
        SelectionContainer(InventoryPlayer inventory) {
            for (int i = 0; i < DesiredItem.CAPACITY; i++) {
                this.addSlotToContainer(new SlotItemHandler(DesiredItem.templates(), i, 8 + i % 9 * 18, 18 + i / 9 * 18));
            }
            for (int i = 0; i < 27; i++) {
                this.addSlotToContainer(new Slot(inventory, i + 9, 8 + i % 9 * 18, 140 + i / 9 * 18));
            }
            for (int i = 0; i < 9; i++) {
                this.addSlotToContainer(new Slot(inventory, i, 8 + i * 18, 198));
            }
        }

        @Override
        public boolean canInteractWith(EntityPlayer player) {
            return true;
        }

        @Override
        public void onContainerClosed(EntityPlayer player) {
            // Leave the real cursor stack untouched.
        }
    }
}
