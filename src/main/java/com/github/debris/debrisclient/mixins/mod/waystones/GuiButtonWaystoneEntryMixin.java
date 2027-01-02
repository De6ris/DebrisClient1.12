package com.github.debris.debrisclient.mixins.mod.waystones;

import com.github.debris.debrisclient.feat.WaystoneTweaks;
import net.blay09.mods.waystones.client.gui.GuiButtonWaystoneEntry;
import net.blay09.mods.waystones.util.WaystoneEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GuiButtonWaystoneEntry.class, remap = false)
public abstract class GuiButtonWaystoneEntryMixin extends GuiButton {
    @Shadow
    @Final
    private WaystoneEntry waystone;

    public GuiButtonWaystoneEntryMixin(int buttonId, int x, int y, String buttonText) {
        super(buttonId, x, y, buttonText);
    }

    @Inject(method = "drawButton", at = @At("RETURN"), remap = true)
    private void addTooltip(Minecraft mc, int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (WaystoneTweaks.isActive() && this.hovered && mouseX > this.x + 16) {
            WaystoneTweaks.renderTooltip(mc, mouseX, mouseY, this.waystone.getPos());
        }
    }

}
