package io.github.itzispyder.clickcrystals.mixins;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.itzispyder.clickcrystals.Global;
import io.github.itzispyder.clickcrystals.events.events.client.MouseClickEvent;
import io.github.itzispyder.clickcrystals.events.events.client.MouseScrollEvent;
import io.github.itzispyder.clickcrystals.gui.ClickType;
import io.github.itzispyder.clickcrystals.gui.MouseButtons;
import io.github.itzispyder.clickcrystals.mixininterfaces.AccessorMouseHandler;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MixinMouseHandlerHandler implements Global, AccessorMouseHandler {

    @Shadow private double accumulatedDY;
    @Shadow private double accumulatedDX;
    @Shadow private double xpos;
    @Shadow private double ypos;
    @Unique private boolean leftPressed, rightPressed, middlePressed;
    @Shadow public abstract void onButton(long window, MouseButtonInfo input, int action);
    @Shadow public abstract void onScroll(long window, double horizontal, double vertical);

    @Inject(method = "onButton", at = @At("HEAD"), cancellable = true)
    public void onButton(long window, MouseButtonInfo input, int action, CallbackInfo ci) {
        ClickType click = ClickType.of(action);
        MouseClickEvent event = new MouseClickEvent(MouseButtons.fromSdl(input.button()), click);
        system.eventBus.passWithCallbackInfo(ci, event);

        if (ci.isCancelled())
            return;
        switch (input.button()) {
            case InputConstants.MOUSE_BUTTON_LEFT -> leftPressed = click.isDown();
            case InputConstants.MOUSE_BUTTON_RIGHT -> rightPressed = click.isDown();
            case InputConstants.MOUSE_BUTTON_MIDDLE -> middlePressed = click.isDown();
        }
    }

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    public void onScroll(long window, double horizontal, double vertical, CallbackInfo ci) {
        MouseScrollEvent event = new MouseScrollEvent(horizontal, vertical);
        system.eventBus.passWithCallbackInfo(ci, event);
    }

    @Inject(method = "turnPlayer", at = @At("HEAD"), cancellable = true)
    public void onCursorPos(double movement, CallbackInfo ci) {
        if (system.cameraRotator.isRunningTicket()) {
            accumulatedDY = accumulatedDX = 0;
            ci.cancel();
        }

        if (system.cameraRotator.isCursorLocked()) {
            accumulatedDY = accumulatedDX = 0;
            ci.cancel();
        }
    }

    @Override
    public void clickCrystals$toggleLeft(boolean toggle) {
        onButton(mc.getWindow().handle(), new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0), toggle ? 1 : 0);
    }

    @Override
    public void clickCrystals$toggleRight(boolean toggle) {
        onButton(mc.getWindow().handle(), new MouseButtonInfo(InputConstants.MOUSE_BUTTON_RIGHT, 0), toggle ? 1 : 0);
    }

    @Override
    public void clickCrystals$toggleMiddle(boolean toggle) {
        onButton(mc.getWindow().handle(), new MouseButtonInfo(InputConstants.MOUSE_BUTTON_MIDDLE, 0), toggle ? 1 : 0);
    }

    @Override
    public void clickCrystals$leftClick() {
        onButton(mc.getWindow().handle(), new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0), 1);
        system.scheduler.runDelayedTask(self -> mc.execute(() -> {
            onButton(mc.getWindow().handle(), new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0), 0);
        }), 50);
    }

    @Override
    public void clickCrystals$rightClick() {
        onButton(mc.getWindow().handle(), new MouseButtonInfo(InputConstants.MOUSE_BUTTON_RIGHT, 0), 1);
        system.scheduler.runDelayedTask(self -> mc.execute(() -> {
            onButton(mc.getWindow().handle(), new MouseButtonInfo(InputConstants.MOUSE_BUTTON_RIGHT, 0), 0);
        }), 50);
    }

    @Override
    public void clickCrystals$middleClick() {
        onButton(mc.getWindow().handle(), new MouseButtonInfo(InputConstants.MOUSE_BUTTON_MIDDLE, 0), 1);
        system.scheduler.runDelayedTask(self -> mc.execute(() -> {
            onButton(mc.getWindow().handle(), new MouseButtonInfo(InputConstants.MOUSE_BUTTON_MIDDLE, 0), 0);
        }), 50);
    }

    @Override
    public void clickCrystals$scroll(double amount) {
        onScroll(mc.getWindow().handle(), 0, amount);
    }

    @Override
    public void clickCrystals$setCursorPos(double x, double y) {
        this.xpos = x;
        this.ypos = y;
    }

    @Override
    public double clickCrystals$getCursorX() {
        return xpos;
    }

    @Override
    public double clickCrystals$getCursorY() {
        return ypos;
    }

    @Override
    public boolean clickCrystals$isLeftPressed() {
        return leftPressed;
    }

    @Override
    public boolean clickCrystals$isRightPressed() {
        return rightPressed;
    }

    @Override
    public boolean clickCrystals$isMiddlePressed() {
        return middlePressed;
    }
}