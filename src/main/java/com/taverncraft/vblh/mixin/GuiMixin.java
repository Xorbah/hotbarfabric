package com.taverncraft.vblh.mixin;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.taverncraft.vblh.HudConfig;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiMixin {
    private static final Identifier HOTBAR_SELECTION = Identifier.withDefaultNamespace("hud/hotbar_selection");
    private static final Identifier OFFHAND_LEFT = Identifier.withDefaultNamespace("hud/hotbar_offhand_left");
    private static final Identifier XP_BACKGROUND = Identifier.withDefaultNamespace("hud/experience_bar_background");
    private static final Identifier XP_PROGRESS = Identifier.withDefaultNamespace("hud/experience_bar_progress");

    @Shadow @Final private Minecraft minecraft;
    @Shadow protected abstract Player getCameraPlayer();

    /**
     * Replaces only the in-game hotbar/decorations extraction pass.
     * This prevents vanilla HP/hunger/armor/air and XP from ever entering the render state,
     * avoiding the framebuffer/shader artifacts caused by the resource-pack approach.
     */
    @Inject(method = "extractHotbarAndDecorations", at = @At("HEAD"), cancellable = true)
    private void vblh$replaceHotbarAndDecorations(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (minecraft.options.hideGui || minecraft.player == null || minecraft.gameMode == null) {
            ci.cancel();
            return;
        }

        Player cameraPlayer = getCameraPlayer();
        if (cameraPlayer == null) {
            ci.cancel();
            return;
        }

        renderVerticalHotbar(graphics, deltaTracker, cameraPlayer);
        renderVerticalXp(graphics);

        ci.cancel();
    }

    private void renderVerticalHotbar(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, Player player) {
        HudConfig c = HudConfig.get();
        Inventory inventory = player.getInventory();
        int x = c.hotbarX;
        int totalHeight = c.slotStep * 9;
        int top = graphics.guiHeight() - c.bottomMargin - totalHeight;
        int selected = inventory.getSelectedSlot();

        for (int slot = 0; slot < 9; slot++) {
            int y = top + slot * c.slotStep;
            drawSlot(graphics, x, y, c.slotSize, slot == selected);

            ItemStack stack = inventory.getItem(slot);
            if (!stack.isEmpty()) {
                int itemX = x + c.itemInset;
                int itemY = y + c.itemInset;
                graphics.item(player, stack, itemX, itemY, slot + 1);
                graphics.itemDecorations(minecraft.font, stack, itemX, itemY);
            }
        }

        ItemStack offhand = player.getOffhandItem();
        if (c.showOffhandSlot && !offhand.isEmpty()) {
            int offhandX = x;
            int offhandY = top - c.slotStep - 4;
            drawSlot(graphics, offhandX, offhandY, c.slotSize, false);
            graphics.item(player, offhand, offhandX + c.itemInset, offhandY + c.itemInset, 20);
            graphics.itemDecorations(minecraft.font, offhand, offhandX + c.itemInset, offhandY + c.itemInset);
        }
    }

    private void drawSlot(GuiGraphicsExtractor graphics, int x, int y, int size, boolean selected) {
        HudConfig c = HudConfig.get();
        graphics.fill(x, y, x + size, y + size, c.slotFillColor);
        graphics.outline(x, y, size, size, selected ? c.slotSelectedBorderColor : c.slotBorderColor);
        if (selected) {
            // Keep the vanilla selection sprite as a subtle overlay so the selected slot still feels native.
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HOTBAR_SELECTION, x - 1, y - 1, 24, 23);
        }
    }

    private void renderVerticalXp(GuiGraphicsExtractor graphics) {
        if (!(minecraft.player instanceof LocalPlayer player) || minecraft.gameMode == null || !minecraft.gameMode.hasExperience()) {
            return;
        }

        int needed = player.getXpNeededForNextLevel();
        if (needed <= 0) {
            return;
        }

        HudConfig c = HudConfig.get();
        int hotbarTop = graphics.guiHeight() - c.bottomMargin - c.slotStep * 9;
        int hotbarBottom = graphics.guiHeight() - c.bottomMargin;
        int xpX = c.hotbarX + c.slotSize + c.xpGap;
        int xpTop = hotbarTop;
        int xpHeight = hotbarBottom - hotbarTop;
        int xpBottom = xpTop + xpHeight;

        graphics.fill(xpX, xpTop, xpX + c.xpWidth, xpBottom, c.xpBackgroundColor);
        graphics.outline(xpX, xpTop, c.xpWidth, xpHeight, c.xpBorderColor);

        int filled = Math.max(0, Math.min(xpHeight - 2, (int) ((xpHeight - 2) * player.experienceProgress)));
        if (filled > 0) {
            int fillTop = xpBottom - 1 - filled;
            graphics.fill(xpX + 1, fillTop, xpX + c.xpWidth - 1, xpBottom - 1, c.xpFillColor);
        }

        if (player.experienceLevel > 0) {
            Font font = minecraft.font;
            String level = Integer.toString(player.experienceLevel);
            int textX = xpX + c.xpWidth / 2 - font.width(level) / 2;
            int textY = xpTop + c.xpLevelYOffset;
            graphics.text(font, level, textX, textY, c.xpLevelColor, true);
        }
    }
}
