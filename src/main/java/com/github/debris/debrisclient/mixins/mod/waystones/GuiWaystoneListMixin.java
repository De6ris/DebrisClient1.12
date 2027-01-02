package com.github.debris.debrisclient.mixins.mod.waystones;

import com.github.debris.debrisclient.feat.WaystoneTweaks;
import com.github.debris.debrisclient.unsafe.mod.WaystonesAccess;
import net.blay09.mods.waystones.client.ClientWaystones;
import net.blay09.mods.waystones.client.gui.GuiButtonWaystoneEntry;
import net.blay09.mods.waystones.client.gui.GuiWaystoneList;
import net.blay09.mods.waystones.util.WaystoneEntry;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GuiWaystoneList.class, remap = false)
public abstract class GuiWaystoneListMixin extends GuiScreen {
    @Shadow
    @Final
    private WaystoneEntry fromWaystone;

    @Shadow
    private WaystoneEntry[] entries;

    @Shadow
    public abstract void updateList();

    @Inject(method = "initGui",
            at = @At(value = "INVOKE",
                    target = "Lnet/blay09/mods/waystones/client/gui/GuiWaystoneList;updateList()V",
                    remap = false),
            remap = true)
    private void addButton(CallbackInfo ci) {
        if (WaystoneTweaks.isActive()) {
            this.buttonList.add(WaystoneTweaks.createSortButton(this));
        }
    }

    @Inject(method = "drawScreen", at = @At("RETURN"), remap = true)
    private void onRender(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (WaystoneTweaks.isActive() && this.fromWaystone != null) {
            for (GuiButton guiButton : this.buttonList) {
                if (guiButton.isMouseOver() && guiButton instanceof GuiButtonWaystoneEntry) {
                    BlockPos current = this.fromWaystone.getPos();
                    BlockPos destination = ((GuiButtonWaystoneEntry) guiButton).getWaystone().getPos();
                    BlockPos vector = destination.subtract(current);
                    WaystoneTweaks.renderTooltip(this, mouseX, mouseY, vector);
                    return;
                }
            }
        }
    }

    @Inject(method = "actionPerformed", at = @At("HEAD"), remap = true)
    private void onClick(GuiButton button, CallbackInfo ci) {
        if (button.id == WaystoneTweaks.SORT_BUTTON_ID) {
            WaystonesAccess.sort(this.entries);
            this.entries = ClientWaystones.getKnownWaystones();
            this.updateList();
        }
    }

}
