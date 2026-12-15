package fuzs.statuemenus.common.impl.client.gui.components;

import fuzs.puzzleslib.common.api.client.gui.v3.tooltip.TooltipBuilder;
import fuzs.statuemenus.common.api.v1.client.gui.screens.StatuePosesScreen;
import fuzs.statuemenus.common.api.v1.world.inventory.data.StatuePose;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.inventory.tooltip.BelowOrAboveWidgetTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.network.chat.Component;

import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

public final class TooltipSuppliers {

    private TooltipSuppliers() {
        // NO-OP
    }

    public static void applyPosesTooltip(AbstractWidget abstractWidget, int index) {
        TooltipBuilder.create()
                .positioner(TooltipSuppliers::createPosesTooltipPositioner)
                .messages(() -> {
                    return StatuePosesScreen.getPoseAt(index)
                            .map(StatuePose::getTooltipLines)
                            .orElse(Collections.emptyList());
                })
                .build(abstractWidget);
    }

    private static ClientTooltipPositioner createPosesTooltipPositioner(ScreenRectangle screenRectangle, boolean isKeyboard, boolean besideCursor) {
        if (!isKeyboard) {
            return DefaultTooltipPositioner.INSTANCE;
        } else {
            return new BelowOrAboveWidgetTooltipPositioner(screenRectangle);
        }
    }

    public static void applyRotationsTooltip(AbstractWidget abstractWidget, boolean isLeft, Supplier<List<Component>> supplier) {
        TooltipBuilder.create()
                .positioner(createRotationsTooltipPositioner(isLeft))
                .messages(supplier)
                .build(abstractWidget);
    }

    private static TooltipBuilder.PositionerFactory createRotationsTooltipPositioner(boolean isLeft) {
        return (ScreenRectangle screenRectangle, boolean isKeyboard, boolean besideCursor) -> {
            if (!isKeyboard) {
                return (int screenWidth, int screenHeight, int mouseX, int mouseY, int tooltipWidth, int tooltipHeight) -> {
                    return DefaultTooltipPositioner.INSTANCE.positionTooltip(screenWidth,
                            screenHeight,
                            isLeft ? mouseX - 24 - tooltipWidth : mouseX,
                            mouseY,
                            tooltipWidth,
                            tooltipHeight);
                };
            } else {
                return new BelowOrAboveWidgetTooltipPositioner(screenRectangle);
            }
        };
    }
}
