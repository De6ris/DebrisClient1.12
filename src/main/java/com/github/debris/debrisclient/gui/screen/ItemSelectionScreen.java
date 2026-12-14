package com.github.debris.debrisclient.gui.screen;

import com.github.debris.debrisclient.DebrisClient;
import com.github.debris.debrisclient.ModReference;
import com.github.debris.debrisclient.feat.DesiredItem;
import com.github.debris.debrisclient.integration.jei.ItemTemplateHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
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

import java.util.List;

@Mod.EventBusSubscriber(modid = DebrisClient.MOD_ID, value = Side.CLIENT)
public class ItemSelectionScreen extends GuiContainer {
    private static final ResourceLocation TEXTURE = new ResourceLocation(DebrisClient.MOD_ID, "textures/gui/terminal.png");
    private final GuiScreen parent;
    private ItemStack draggedTemplate = ItemStack.EMPTY;

    public ItemSelectionScreen(GuiScreen parent) {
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
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        if (this.draggedTemplate.isEmpty()) {
            this.renderHoveredToolTip(mouseX, mouseY);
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
        this.fontRenderer.drawString(I18n.format("gui.debrisclient.navigation.items"), 8, 5, 0x303047);
        this.fontRenderer.drawString(status, 168 - this.fontRenderer.getStringWidth(status), 5, 0x303047);
        this.fontRenderer.drawString(I18n.format("container.inventory"), 8, 128, 0x303047);
        String hint = I18n.format("gui.debrisclient.items.copy");
        this.fontRenderer.drawString(hint, 168 - this.fontRenderer.getStringWidth(hint), 128, 0x454561);
    }

    // JEI consumes presses before GuiScreen.mouseClicked, including bookmark recipe clicks.
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onMouseInput(GuiScreenEvent.MouseInputEvent.Pre event) {
        if (!(event.getGui() instanceof ItemSelectionScreen) || Mouse.getEventButton() != 0) return;
        if (!Mouse.getEventButtonState() || !ModReference.hasMod(ModReference.JEI)) return;
        ItemSelectionScreen screen = (ItemSelectionScreen) event.getGui();
        int x = Mouse.getEventX() * screen.width / screen.mc.displayWidth;
        int y = screen.height - Mouse.getEventY() * screen.height / screen.mc.displayHeight - 1;
        if (screen.beginDrag(x, y)) event.setCanceled(true);
    }

    boolean beginDrag(int mouseX, int mouseY) {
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
        if (button != 0) return;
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

    private static class SelectionContainer extends Container {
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
