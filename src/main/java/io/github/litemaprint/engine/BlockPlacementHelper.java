package io.github.litemaprint.engine;

import io.github.litemaprint.config.PlacementProtocolMode;
import io.github.litemaprint.config.PrinterConfig;
import net.minecraft.block.BlockState;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.block.enums.SlabType;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.state.property.Properties;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/**
 * Tính toán mặt click, vector va chạm và góc yaw/pitch để đặt đúng hướng
 * (Cầu thang, Gỗ trục, Observer, Piston, Dispenser, Hopper, Phiến đá, Trapdoor).
 */
public class BlockPlacementHelper {
    public record PlacementPlan(
            BlockHitResult hitResult,
            float yaw,
            float pitch,
            int hotbarSlot,
            String debugLabel
    ) {}

    public static PlacementPlan buildPlan(
            ClientWorld world,
            ClientPlayerEntity player,
            BlockPos targetPos,
            BlockState desiredState,
            PrinterConfig config
    ) {
        int slot = findHotbarSlotForBlock(player, desiredState);
        if (slot < 0) {
            return null;
        }

        Direction clickSide = Direction.UP;
        double hitX = targetPos.getX() + 0.5;
        double hitY = targetPos.getY() + 0.5;
        double hitZ = targetPos.getZ() + 0.5;
        float yaw = player.getYaw();
        float pitch = player.getPitch();
        String label = desiredState.getBlock().getName().getString();

        // 1. Xử lý nửa trên/dưới cho Cầu thang (Stairs) và Cửa sập (Trapdoor)
        if (desiredState.contains(Properties.BLOCK_HALF)) {
            BlockHalf half = desiredState.get(Properties.BLOCK_HALF);
            hitY = targetPos.getY() + (half == BlockHalf.TOP ? 0.85 : 0.15);
            clickSide = (half == BlockHalf.TOP) ? Direction.DOWN : Direction.UP;
        }

        // 2. Xử lý Phiến đá (Slab)
        if (desiredState.contains(Properties.SLAB_TYPE)) {
            SlabType slabType = desiredState.get(Properties.SLAB_TYPE);
            if (slabType == SlabType.TOP) {
                hitY = targetPos.getY() + 0.85;
                clickSide = Direction.DOWN;
            } else {
                hitY = targetPos.getY() + 0.15;
                clickSide = Direction.UP;
            }
        }

        // 3. Xử lý Trục gỗ / Pillar (Axis X/Y/Z)
        if (desiredState.contains(Properties.AXIS)) {
            Direction.Axis axis = desiredState.get(Properties.AXIS);
            clickSide = switch (axis) {
                case X -> Direction.EAST;
                case Z -> Direction.SOUTH;
                case Y -> Direction.UP;
            };
        }

        // 4. Xử lý hướng 4 chiều (HORIZONTAL_FACING: Stairs, Chest, Repeater, Trapdoor...)
        Direction targetFacing = null;
        if (desiredState.contains(Properties.HORIZONTAL_FACING)) {
            targetFacing = desiredState.get(Properties.HORIZONTAL_FACING);
            if (config.autoAlign) {
                yaw = facingToYaw(targetFacing);
            }
        }

        // 5. Xử lý hướng 6 chiều (FACING: Observer, Piston, Dispenser, Hopper...)
        if (desiredState.contains(Properties.FACING)) {
            targetFacing = desiredState.get(Properties.FACING);
            Direction lookDir = targetFacing.getOpposite();
            if (config.autoAlign) {
                yaw = facingToYaw(lookDir);
                pitch = facingToPitch(lookDir);
            }
            clickSide = lookDir;
        }

        // 6. Giao thức Carpet / Servux Accurate Block Placement (mã hóa hướng vào hitX)
        if (targetFacing != null
                && config.strictFacing
                && config.placementProtocol != PlacementProtocolMode.VANILLA_ROTATION) {
            int encoded = 2 + (targetFacing.getId() * 2);
            hitX = targetPos.getX() + encoded;
            label = label + " [" + targetFacing.getName().toUpperCase() + "]";
        }

        Vec3d hitVec = new Vec3d(hitX, hitY, hitZ);
        BlockPos neighborPos = targetPos.offset(clickSide.getOpposite());
        BlockPos hitPos = !world.getBlockState(neighborPos).isReplaceable() ? neighborPos : targetPos;

        BlockHitResult hitResult = new BlockHitResult(hitVec, clickSide, hitPos, false);
        return new PlacementPlan(hitResult, yaw, pitch, slot, label);
    }

    public static int findHotbarSlotForBlock(ClientPlayerEntity player, BlockState desiredState) {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (!stack.isEmpty() && stack.getItem() instanceof BlockItem blockItem) {
                if (blockItem.getBlock() == desiredState.getBlock()) {
                    return i;
                }
            }
        }
        return -1;
    }

    public static float facingToYaw(Direction dir) {
        return switch (dir) {
            case SOUTH -> 0.0f;
            case WEST -> 90.0f;
            case NORTH -> 180.0f;
            case EAST -> -90.0f;
            default -> 0.0f;
        };
    }

    public static float facingToPitch(Direction dir) {
        return switch (dir) {
            case UP -> -90.0f;
            case DOWN -> 90.0f;
            default -> 0.0f;
        };
    }
}
