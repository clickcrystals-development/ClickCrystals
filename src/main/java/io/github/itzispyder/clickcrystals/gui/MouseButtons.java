package io.github.itzispyder.clickcrystals.gui;

import com.mojang.blaze3d.platform.InputConstants;

/**
 * Minecraft reports SDL mouse buttons since 26.3 (left 1, middle 2, right 3). Modules, screens and
 * scripts use left 0, right 1, middle 2.
 */
public final class MouseButtons {

    private MouseButtons() {}

    public static int fromSdl(int button) {
        return switch (button) {
            case InputConstants.MOUSE_BUTTON_LEFT -> 0;
            case InputConstants.MOUSE_BUTTON_RIGHT -> 1;
            case InputConstants.MOUSE_BUTTON_MIDDLE -> 2;
            default -> button - 1;
        };
    }
}
