package io.github.litemaprint.gui;

import io.github.litemaprint.AutoPrinterMod;
import io.github.litemaprint.config.PrinterConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/**
 * Menu cấu hình trong game mở bằng:
 * - Giữ Shift + Click chuột phải (tay trống)
 * - Hoặc phím tắt Shift phải (Right Shift)
 */
public class PrinterConfigScreen extends Screen {
    private final Screen parent;
    private final PrinterConfig config;

    public PrinterConfigScreen(Screen parent, PrinterConfig config) {
        super(Text.translatable("screen." + AutoPrinterMod.MOD_ID + ".title"));
        this.parent = parent;
        this.config = config;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int startY = this.height / 2 - 102;
        int w = 250;
        int h = 20;
        int gap = 24;

        // 1. Bật / Tắt Auto Printer
        addDrawableChild(ButtonWidget.builder(
                Text.literal("Auto Printer: " + (config.enabled ? "§aBẬT" : "§cTẮT")),
                btn -> {
                    config.enabled = !config.enabled;
                    btn.setMessage(Text.literal("Auto Printer: " + (config.enabled ? "§aBẬT" : "§cTẮT")));
                }
        ).dimensions(centerX - w / 2, startY, w, h).build());

        // 2. Bắt buộc ngồi xuống (Sneak) mới đặt block
        addDrawableChild(ButtonWidget.builder(
                Text.literal("Bắt buộc ngồi (Shift): " + (config.requireSneak ? "§aCÓ" : "§7KHÔNG")),
                btn -> {
                    config.requireSneak = !config.requireSneak;
                    btn.setMessage(Text.literal("Bắt buộc ngồi (Shift): " + (config.requireSneak ? "§aCÓ" : "§7KHÔNG")));
                }
        ).dimensions(centerX - w / 2, startY + gap, w, h).build());

        // 3. Tự chỉnh hướng & đổi block hotbar
        addDrawableChild(ButtonWidget.builder(
                Text.literal("Tự chỉnh hướng: " + (config.autoAlign ? "§aBẬT" : "§cTẮT")),
                btn -> {
                    config.autoAlign = !config.autoAlign;
                    btn.setMessage(Text.literal("Tự chỉnh hướng: " + (config.autoAlign ? "§aBẬT" : "§cTẮT")));
                }
        ).dimensions(centerX - w / 2, startY + gap * 2, w / 2 - 2, h).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Tự đổi ô: " + (config.autoSwitch ? "§aBẬT" : "§cTẮT")),
                btn -> {
                    config.autoSwitch = !config.autoSwitch;
                    btn.setMessage(Text.literal("Tự đổi ô: " + (config.autoSwitch ? "§aBẬT" : "§cTẮT")));
                }
        ).dimensions(centerX + 2, startY + gap * 2, w / 2 - 2, h).build());

        // 4. Phạm vi hoạt động (1.5 - 5.0 / 6.0 block)
        addDrawableChild(ButtonWidget.builder(
                Text.literal("Phạm vi: " + String.format("%.1f", config.range) + " block"),
                btn -> {
                    config.range = config.range >= 5.0 ? 2.0 : Math.round((config.range + 0.5) * 10.0) / 10.0;
                    btn.setMessage(Text.literal("Phạm vi: " + String.format("%.1f", config.range) + " block"));
                }
        ).dimensions(centerX - w / 2, startY + gap * 3, w, h).build());

        // 5. Tốc độ đặt block (Độ trễ tick & Số block mỗi tick)
        addDrawableChild(ButtonWidget.builder(
                Text.literal("Tốc độ trễ: " + config.delayTicks + " tick"),
                btn -> {
                    config.delayTicks = (config.delayTicks + 1) > 10 ? 0 : config.delayTicks + 1;
                    btn.setMessage(Text.literal("Tốc độ trễ: " + config.delayTicks + " tick"));
                }
        ).dimensions(centerX - w / 2, startY + gap * 4, w / 2 - 2, h).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Block/tick: " + config.blocksPerTick),
                btn -> {
                    config.blocksPerTick = config.blocksPerTick >= 4 ? 1 : config.blocksPerTick + 1;
                    btn.setMessage(Text.literal("Block/tick: " + config.blocksPerTick));
                }
        ).dimensions(centerX + 2, startY + gap * 4, w / 2 - 2, h).build());

        // 6. Giao thức đặt hướng chính xác
        addDrawableChild(ButtonWidget.builder(
                Text.literal("Giao thức: " + config.placementProtocol.getLabel()),
                btn -> {
                    config.placementProtocol = config.placementProtocol.next();
                    btn.setMessage(Text.literal("Giao thức: " + config.placementProtocol.getLabel()));
                }
        ).dimensions(centerX - w / 2, startY + gap * 5, w, h).build());

        // 7. Lưu & Đóng
        addDrawableChild(ButtonWidget.builder(
                Text.literal("§aLưu & Đóng"),
                btn -> close()
        ).dimensions(centerX - w / 2, startY + gap * 6 + 6, w, h).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 2 - 128, 0xFFFFFF);
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("§7Mở nhanh: Giữ Shift + Chuột phải hoặc Shift phải (Right Shift)"),
                this.width / 2,
                this.height / 2 - 115,
                0x94A3B8
        );
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        config.save();
        if (this.client != null) {
            this.client.setScreen(parent);
        }
    }
}
