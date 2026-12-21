package io.github.litemaprint.gui;

import io.github.litemaprint.AutoPrinterMod;
import io.github.litemaprint.config.PrinterConfig;
import io.github.litemaprint.engine.PrinterEngine;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class PrinterHudRenderer {
    public static void renderHud(DrawContext context, PrinterConfig config, PrinterEngine engine) {
        if (!config.showHudStatus) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;

        String line = AutoPrinterMod.MOD_NAME + " | "
                + (config.enabled ? "§aBẬT" : "§cTẮT")
                + " §7· " + engine.getStatusText()
                + " §7(" + String.format("%.1f", config.range) + "m)";

        int x = 10;
        int y = 10;
        int width = client.textRenderer.getWidth(line) + 12;
        context.fill(x - 4, y - 3, x + width, y + 12, 0x9910161E);
        context.drawTextWithShadow(client.textRenderer, line, x, y, 0xEEF2F6);
    }

    public static void renderTargetBox(WorldRenderContext context, PrinterConfig config, PrinterEngine engine) {
        if (!config.renderTargetBox || !config.enabled) return;
        BlockPos pos = engine.getActiveTargetPos();
        if (pos == null || context.consumers() == null) return;

        Vec3d cam = context.camera().getPos();
        MatrixStack matrices = context.matrixStack();
        if (matrices == null) return;

        matrices.push();
        matrices.translate(pos.getX() - cam.x, pos.getY() - cam.y, pos.getZ() - cam.z);

        VertexConsumer buffer = context.consumers().getBuffer(RenderLayer.getLines());
        WorldRenderer.drawBox(
                matrices, buffer,
                0.0, 0.0, 0.0, 1.0, 1.0, 1.0,
                0.22f, 0.74f, 0.97f, 0.9f
        );
        matrices.pop();
    }
}
