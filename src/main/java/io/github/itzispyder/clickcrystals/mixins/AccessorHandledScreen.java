package io.github.itzispyder.clickcrystals.mixins;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(AbstractContainerScreen.class)
public interface AccessorHandledScreen {

    @Invoker("isHovering")
    boolean isHovered(int left, int top, int width, int height, double mouseX, double mouseY);
}
