package io.github.litemaprint.engine;

import io.github.litemaprint.config.PrinterConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

import java.util.List;

public class PrinterEngine {
    private final PrinterConfig config;
    private int cooldown = 0;
    private BlockPos activeTargetPos = null;
    private String statusText = "Chờ...";
    private int sessionPlacedCount = 0;

    public PrinterEngine(PrinterConfig config) {
        this.config = config;
    }

    public void tick(MinecraftClient client) {
        if (client.player == null || client.world == null || client.interactionManager == null) {
            activeTargetPos = null;
            statusText = "Chưa vào thế giới";
            return;
        }

        if (!config.enabled) {
            activeTargetPos = null;
            statusText = "ĐÃ TẮT";
            return;
        }

        if (client.currentScreen != null) {
            statusText = "Đang mở menu";
            return;
        }

        // Điều kiện an toàn bắt buộc: phải ngồi xuống (Sneak / Shift) mới đặt block
        if (config.requireSneak && !client.player.isSneaking()) {
            activeTargetPos = null;
            statusText = "Chờ ngồi xuống (Shift)";
            return;
        }

        if (cooldown > 0) {
            cooldown--;
            return;
        }

        ClientWorld world = client.world;
        ClientPlayerEntity player = client.player;
        List<SchematicScanner.TargetBlock> targets = SchematicScanner.findTargets(world, player, config);

        if (targets.isEmpty()) {
            activeTargetPos = null;
            statusText = "Không có block thiếu trong " + String.format("%.1f", config.range) + "m";
            return;
        }

        int placedThisTick = 0;
        for (SchematicScanner.TargetBlock target : targets) {
            if (placedThisTick >= config.blocksPerTick) {
                break;
            }

            BlockPlacementHelper.PlacementPlan plan = BlockPlacementHelper.buildPlan(
                    world, player, target.pos(), target.targetState(), config
            );
            if (plan == null) {
                continue;
            }

            activeTargetPos = target.pos();
            int prevSlot = player.getInventory().selectedSlot;

            if (config.autoSwitch && plan.hotbarSlot() != prevSlot) {
                player.getInventory().selectedSlot = plan.hotbarSlot();
            }

            // Tự chỉnh góc nhìn gửi gói tin hướng chính xác về server
            if (config.autoAlign) {
                player.networkHandler.sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(
                        plan.yaw(), plan.pitch(), player.isOnGround()
                ));
            }

            ActionResult result = client.interactionManager.interactBlock(
                    player, Hand.MAIN_HAND, plan.hitResult()
            );

            if (result.isAccepted()) {
                player.swingHand(Hand.MAIN_HAND);
                placedThisTick++;
                sessionPlacedCount++;
                statusText = "Đặt: " + plan.debugLabel();
            }

            if (config.autoSwitch && plan.hotbarSlot() != prevSlot) {
                player.getInventory().selectedSlot = prevSlot;
            }
        }

        if (placedThisTick > 0) {
            cooldown = config.delayTicks;
        } else {
            statusText = "Thiếu block trên hotbar";
        }
    }

    public BlockPos getActiveTargetPos() {
        return activeTargetPos;
    }

    public String getStatusText() {
        return statusText;
    }

    public int getSessionPlacedCount() {
        return sessionPlacedCount;
    }
}
