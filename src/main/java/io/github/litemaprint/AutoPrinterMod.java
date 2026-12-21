package io.github.litemaprint;

import io.github.litemaprint.config.PrinterConfig;
import io.github.litemaprint.engine.PrinterEngine;
import io.github.litemaprint.gui.PrinterConfigScreen;
import io.github.litemaprint.gui.PrinterHudRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AutoPrinterMod implements ClientModInitializer {
    public static final String MOD_ID = "litemaprint";
    public static final String MOD_NAME = "LitemaPrint Auto";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static KeyBinding openMenuKey;
    public static KeyBinding toggleKey;
    private static PrinterConfig config;
    private static PrinterEngine engine;

    @Override
    public void onInitializeClient() {
        config = PrinterConfig.load();
        engine = new PrinterEngine(config);

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key." + MOD_ID + ".open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category." + MOD_ID + ".main"
        ));

        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key." + MOD_ID + ".toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN,
                "category." + MOD_ID + ".main"
        ));

        // 1. Mở menu bằng cách GIỮ SHIFT + CLICK CHUỘT PHẢI (khi tay chính trống)
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (world.isClient && hand == Hand.MAIN_HAND && player.isSneaking()
                    && player.getMainHandStack().isEmpty()) {
                MinecraftClient client = MinecraftClient.getInstance();
                if (client.currentScreen == null) {
                    client.execute(() -> client.setScreen(new PrinterConfigScreen(null, config)));
                    return TypedActionResult.success(player.getMainHandStack());
                }
            }
            return TypedActionResult.pass(player.getStackInHand(hand));
        });

        // 2. Cũng hỗ trợ Shift + Click chuột phải vào block khi tay trống
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (world.isClient && hand == Hand.MAIN_HAND && player.isSneaking()
                    && player.getMainHandStack().isEmpty()) {
                MinecraftClient client = MinecraftClient.getInstance();
                if (client.currentScreen == null) {
                    client.execute(() -> client.setScreen(new PrinterConfigScreen(null, config)));
                    return ActionResult.SUCCESS;
                }
            }
            return ActionResult.PASS;
        });

        // 3. Vòng lặp client tick: phím tắt Shift phải (Right Shift) + động cơ Auto-Printer
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new PrinterConfigScreen(null, config));
                }
            }

            while (toggleKey.wasPressed()) {
                config.enabled = !config.enabled;
                config.save();
                if (client.player != null) {
                    client.player.sendMessage(
                            Text.literal("[" + MOD_NAME + "] " + (config.enabled ? "§aĐÃ BẬT" : "§cĐÃ TẮT")),
                            true
                    );
                }
            }

            engine.tick(client);
        });

        HudRenderCallback.EVENT.register((drawContext, renderTickCounter) ->
                PrinterHudRenderer.renderHud(drawContext, config, engine)
        );

        WorldRenderEvents.LAST.register(context ->
                PrinterHudRenderer.renderTargetBox(context, config, engine)
        );

        LOGGER.info("{} initialized (range={}m, requireSneak={}, autoAlign={}, trigger=Shift+RMB / {})",
                MOD_NAME, config.range, config.requireSneak, config.autoAlign, "Shift phải (Right Shift)");
    }

    public static PrinterConfig getConfig() {
        return config;
    }

    public static PrinterEngine getEngine() {
        return engine;
    }
}
