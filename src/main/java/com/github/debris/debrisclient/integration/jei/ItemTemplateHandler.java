package com.github.debris.debrisclient.integration.jei;

import com.github.debris.debrisclient.feat.DesiredItem;
import com.github.debris.debrisclient.gui.screen.DesiredItemEditScreen;
import com.github.debris.debrisclient.util.JeiUtil;
import mezz.jei.api.IJeiRuntime;
import mezz.jei.api.gui.IAdvancedGuiHandler;
import mezz.jei.api.gui.IGhostIngredientHandler;
import mezz.jei.input.IClickedIngredient;
import mezz.jei.input.IShowsRecipeFocuses;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ItemTemplateHandler implements IGhostIngredientHandler<DesiredItemEditScreen>, IAdvancedGuiHandler<DesiredItemEditScreen> {
    @Override
    public Class<DesiredItemEditScreen> getGuiContainerClass() {
        return DesiredItemEditScreen.class;
    }

    @Override
    public List<Rectangle> getGuiExtraAreas(DesiredItemEditScreen screen) {
        return Collections.singletonList(screen.getSidebarArea());
    }

    public static ItemStack getStackAt(int x, int y) {
        IJeiRuntime runtime = JeiUtil.jeiRuntime;
        if (runtime == null) return ItemStack.EMPTY;
        // Use the press coordinates, even if the cursor has already moved by the next frame.
        ItemStack bookmark = stackAt(runtime.getBookmarkOverlay(), x, y);
        return bookmark.isEmpty() ? stackAt(runtime.getIngredientListOverlay(), x, y) : bookmark;
    }

    private static ItemStack stackAt(Object overlay, int x, int y) {
        if (!(overlay instanceof IShowsRecipeFocuses)) return ItemStack.EMPTY;
        IClickedIngredient<?> ingredient = ((IShowsRecipeFocuses) overlay).getIngredientUnderMouse(x, y);
        if (ingredient == null || !(ingredient.getValue() instanceof ItemStack)) return ItemStack.EMPTY;
        return ((ItemStack) ingredient.getValue()).copy();
    }

    @Override
    public <I> List<Target<I>> getTargets(DesiredItemEditScreen screen, I ingredient, boolean doStart) {
        if (!(ingredient instanceof ItemStack) || ((ItemStack) ingredient).isEmpty()) return Collections.emptyList();
        List<Target<I>> targets = new ArrayList<>();
        for (int i = 0; i < DesiredItem.CAPACITY; i++) {
            Slot slot = screen.inventorySlots.getSlot(i);
            Rectangle area = new Rectangle(screen.getGuiLeft() + slot.xPos, screen.getGuiTop() + slot.yPos, 16, 16);
            targets.add(new Target<I>() {
                @Override
                public Rectangle getArea() {
                    return area;
                }

                @Override
                public void accept(I stack) {
                    DesiredItem.set(slot.slotNumber, (ItemStack) stack);
                }
            });
        }
        return targets;
    }

    @Override
    public void onComplete() {
    }
}
