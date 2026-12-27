package io.github.itzispyder.clickcrystals.gui;

import io.github.itzispyder.clickcrystals.Global;
import io.github.itzispyder.clickcrystals.gui.elements.common.Typeable;
import io.github.itzispyder.clickcrystals.gui.elements.common.interactive.ScrollPanelElement;
import io.github.itzispyder.clickcrystals.gui.misc.Tex;
import io.github.itzispyder.clickcrystals.gui.misc.callbacks.*;
import io.github.itzispyder.clickcrystals.modules.Module;
import io.github.itzispyder.clickcrystals.modules.modules.clickcrystals.GuiBorders;
import io.github.itzispyder.clickcrystals.util.minecraft.PlayerUtils;
import io.github.itzispyder.clickcrystals.util.minecraft.render.RenderUtils;
import io.github.itzispyder.clickcrystals.util.misc.Pair;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import com.mojang.blaze3d.platform.InputConstants;

import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.List;
import java.util.function.Consumer;

public abstract class GuiScreen extends Screen implements Global {

    public final List<MouseMoveCallback> mouseMoveListeners;
    public final List<MouseClickCallback> mouseClickListeners;
    public final List<MouseDragCallback> mouseDragListeners;
    public final List<MouseScrollCallback> mouseScrollListeners;
    public final List<ScreenRenderCallback> screenRenderListeners;
    public final List<KeyPressCallback> keyActionListeners;
    public final List<GuiElement> children;
    public GuiElement selected, hovered, mostRecentlyAdded;
    public long lastHover;
    public boolean shiftKeyPressed, altKeyPressed, ctrlKeyPressed;
    public Pair<Integer, Integer> cursor;

    public GuiScreen(String title) {
        super(Component.literal(title));

        this.lastHover = System.currentTimeMillis();
        this.mouseMoveListeners = new ArrayList<>();
        this.mouseClickListeners = new ArrayList<>();
        this.mouseDragListeners = new ArrayList<>();
        this.mouseScrollListeners = new ArrayList<>();
        this.screenRenderListeners = new ArrayList<>();
        this.keyActionListeners = new ArrayList<>();
        this.children = new ArrayList<>();
        this.selected = null;
        this.mostRecentlyAdded = null;
        this.cursor = Pair.of(0, 0);
    }

    public static boolean matchCurrent(Class<? extends GuiScreen> type) {
        return mc.gui.screen() != null && mc.gui.screen().getClass() == type;
    }

    public abstract void baseRender(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta);

    @Override
    public void tick() {
        for (GuiElement child : children) {
            child.onTick();
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        if (selected != null && selected.isDraggable()) {
            int dx = mouseX - cursor.left;
            int dy = mouseY - cursor.right;
            selected.move(dx, dy);
            selected.boundIn(context.guiWidth(), context.guiHeight());
            this.cursor = Pair.of(mouseX, mouseY);
        }

        super.extractRenderState(context, mouseX, mouseY, delta);
        this.baseRender(context, mouseX, mouseY, delta);

        try {
            for (GuiElement guiElement : children) {
                guiElement.render(context, mouseX, mouseY);
            }
            for (ScreenRenderCallback callback : screenRenderListeners) {
                callback.handleScreen(context, mouseX, mouseY, delta);
            }
        }
        catch (ConcurrentModificationException ignore) {}

        Module guiBorders = Module.get(GuiBorders.class);
        GuiElement element = getHoveredElement(mouseX, mouseY);

        if (guiBorders.isEnabled()) {
            if (element != null) {
                tagGuiElement(context, mouseX, mouseY, element);
            }
        }
        if (hovered != element) {
            hovered = element;
            lastHover = System.currentTimeMillis();
        }
        else if (hovered != null && hovered.hasTooltip()) {
            if (System.currentTimeMillis() > lastHover + hovered.getTooltipDelay()) {
                hovered.renderTooltip(context, mouseX, mouseY);
            }
        }
    }

    public void renderOpaqueBackground(GuiGraphicsExtractor context) {
        if (PlayerUtils.invalid()) {
            extractPanorama(context,mc.getDeltaTracker().getGameTimeDeltaPartialTick(true));
            context.blit(RenderPipelines.GUI_TEXTURED, Tex.Defaults.OPTIONS_BACKGROUND, 0, 0, 0, 0.0F, 0, this.width, this.height, 32, 32);
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {

    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        super.mouseMoved(mouseX, mouseY);

        for (MouseMoveCallback callback : mouseMoveListeners) {
            callback.handleMouse(mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        int mouseX = (int) click.x();
        int mouseY = (int) click.y();
        int button = MouseButtons.fromSdl(click.button());

        for (int i = children.size() - 1; i >= 0; i--) {
            GuiElement child = children.get(i);
            if (child.isMouseOver(mouseX, mouseY)) {
                this.selected = child;
                this.cursor = Pair.of(mouseX, mouseY);
                child.mouseClicked(mouseX, mouseY, button);
                break;
            }
        }

        for (MouseClickCallback callback : mouseClickListeners) {
            callback.handleMouse(mouseX, mouseY, button, ClickType.CLICK);
        }

        return true;
    }

    @Override
    public boolean charTyped(CharacterEvent input) {
        if (selected instanceof Typeable typeable) {
            typeable.onChar((char)input.codepoint());
            return true;
        }
        return super.charTyped(input);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent click) {
        super.mouseReleased(click);

        if (!(selected instanceof Typeable)) {
            this.selected = null;
        }

        int mouseX = (int) click.x();
        int mouseY = (int) click.y();
        int button = MouseButtons.fromSdl(click.button());

        for (int i = children.size() - 1; i >= 0; i--) {
            GuiElement child = children.get(i);
            if (child.isMouseOver(mouseX, mouseY)) {
                child.mouseReleased(mouseX, mouseY, button);
                break;
            }
        }

        for (MouseClickCallback callback : mouseClickListeners) {
            callback.handleMouse(mouseX, mouseY, button, ClickType.RELEASE);
        }

        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent click, double offsetX, double offsetY) {
        super.mouseDragged(click, offsetX, offsetY);

        for (MouseDragCallback callback : mouseDragListeners) {
            callback.handleMouse(click.x(), click.y(), MouseButtons.fromSdl(click.button()), offsetX, offsetY);
        }

        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);

        for (MouseScrollCallback callback : mouseScrollListeners) {
            callback.handleMouse(mouseX, mouseY, verticalAmount);
        }

        for (GuiElement child : children) {
            if (child.isMouseOver((int)mouseX, (int)mouseY)) {
                child.mouseScrolled(mouseX, mouseY, (int)verticalAmount);
                if (child instanceof ScrollPanelElement panel) {
                    panel.onScroll(verticalAmount);
                }
            }
            scrollAt(child, (int)mouseX, (int)mouseY, verticalAmount);
        }

        return true;
    }

    private void scrollAt(GuiElement element, int mouseX, int mouseY, double amount) {
        if (element instanceof ScrollPanelElement panel && panel.isMouseOver(mouseX, mouseY)) {
            panel.onScroll(amount);
            return;
        }

        for (GuiElement child : element.getChildren()) {
            scrollAt(child, mouseX, mouseY, amount);
        }
    }

    @Override
    public boolean keyPressed(KeyEvent input) {
        int keyCode = input.input();
        int scanCode = input.keycode();
        int modifiers = input.modifiers();

        if (keyCode == InputConstants.KEY_LSHIFT || keyCode == InputConstants.KEY_RSHIFT) {
            this.shiftKeyPressed = true;
        }
        else if (keyCode == InputConstants.KEY_LALT || keyCode == InputConstants.KEY_RALT) {
            this.altKeyPressed = true;
        }
        else if (keyCode == InputConstants.KEY_LCONTROL || keyCode == InputConstants.KEY_RCONTROL) {
            this.ctrlKeyPressed = true;
        }

        if (selected instanceof Typeable typeable && typeable.onKey(keyCode, scanCode)) {
            return true;
        }

        for (KeyPressCallback callback : keyActionListeners) {
            callback.handleKey(keyCode, ClickType.CLICK, scanCode, modifiers);
        }

        return super.keyPressed(input);
    }

    @Override
    public boolean keyReleased(KeyEvent input) {
        int keyCode = input.input();
        int scanCode = input.keycode();
        int modifiers = input.modifiers();

        if (keyCode == InputConstants.KEY_LSHIFT || keyCode == InputConstants.KEY_RSHIFT) {
            this.shiftKeyPressed = false;
        }
        else if (keyCode == InputConstants.KEY_LALT || keyCode == InputConstants.KEY_RALT) {
            this.altKeyPressed = false;
        }
        else if (keyCode == InputConstants.KEY_LCONTROL || keyCode == InputConstants.KEY_RCONTROL) {
            this.ctrlKeyPressed = false;
        }

        super.keyReleased(input);

        for (KeyPressCallback callback : keyActionListeners) {
            callback.handleKey(keyCode, ClickType.RELEASE, scanCode, modifiers);
        }

        return true;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return !(selected instanceof Typeable);
    }

    public List<GuiElement> getChildren() {
        return children;
    }

    public void clearWidgets() {
        children.clear();
    }

    public void forEachChild(Consumer<GuiElement> action) {
        children.forEach(action);
    }

    public void addChild(GuiElement child) {
        if (child != null) {
            mostRecentlyAdded = child;
            children.add(child);
        }
    }

    public void removeChild(GuiElement child) {
        children.remove(child);
    }

    public void tagGuiElement(GuiGraphicsExtractor context, int mouseX, int mouseY, GuiElement element) {
        String name = element.getClass().getSimpleName();
        double textScale = 0.7;
        int width = mc.font.width(name) + 2;
        RenderUtils.fillRect(context, mouseX, mouseY, (int)(width * textScale), 9, 0xFF000000);
        RenderUtils.drawText(context, name, mouseX + 2, mouseY + (int)(9 * 0.33), 0.7F, true);
    }

    public GuiElement getHoveredElement(double mouseX, double mouseY) {
        for (int i = children.size() - 1; i >= 0; i--) {
            GuiElement child = children.get(i);
            if (child.isContainer() ? child.isMouseOver((int)mouseX, (int)mouseY) : child.isHovered((int)mouseX, (int)mouseY)) {
                if (child.isContainer()) {
                    GuiElement deepChild = child.getHoveredElement(mouseX, mouseY);
                    return deepChild != null ? deepChild : child;
                }
                return child;
            }
        }
        return null;
    }
}
