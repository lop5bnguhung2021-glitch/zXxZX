package io.github.litemaprint.engine;

import io.github.litemaprint.config.PrinterConfig;
import fi.dy.masa.litematica.world.SchematicWorldHandler;
import fi.dy.masa.litematica.world.WorldSchematic;
import net.minecraft.block.BlockState;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.Registries;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Quét và kiểm tra sơ đồ Litematica trong bán kính cấu hình (mặc định 5.0 block).
 * So sánh cả loại block LẪN thuộc tính hướng (FACING, HORIZONTAL_FACING, BLOCK_HALF, SLAB_TYPE, AXIS).
 */
public class SchematicScanner {
    public record TargetBlock(BlockPos pos, BlockState targetState, double distance, boolean wrongOrientation) {}

    public static List<TargetBlock> findTargets(
            ClientWorld world,
            ClientPlayerEntity player,
            PrinterConfig config
    ) {
        // Bắt buộc người chơi phải ở trạng thái ngồi (sneaking) mới quét đặt block
        if (config.requireSneak && !player.isSneaking()) {
            return List.of();
        }

        WorldSchematic schematicWorld = SchematicWorldHandler.getSchematicWorld();
        if (schematicWorld == null) {
            return List.of();
        }

        Vec3d eyePos = player.getEyePos();
        double effectiveRange = Math.min(config.range, 5.0);
        int r = (int) Math.ceil(effectiveRange);
        double maxDistSq = effectiveRange * effectiveRange;
        BlockPos origin = BlockPos.ofFloored(eyePos);

        List<TargetBlock> candidates = new ArrayList<>();
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int dy = -r; dy <= r; dy++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    mutable.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);

                    double distSq = eyePos.squaredDistanceTo(
                            mutable.getX() + 0.5,
                            mutable.getY() + 0.5,
                            mutable.getZ() + 0.5
                    );
                    // Kiểm tra khoảng cách hình cầu <= 5 block
                    if (distSq > maxDistSq) {
                        continue;
                    }

                    BlockState schematicState = schematicWorld.getBlockState(mutable);
                    if (schematicState.isAir()) {
                        continue;
                    }

                    BlockState realState = world.getBlockState(mutable);
                    boolean sameBlock = realState.getBlock() == schematicState.getBlock();
                    if (sameBlock) {
                        // Đã đúng loại block -> kiểm tra tiếp xem hướng có khớp sơ đồ không
                        if (isOrientationMatching(realState, schematicState)) {
                            continue;
                        }
                        // Sai hướng: ghi nhận cảnh báo nếu cần thay thế thủ công
                        continue;
                    }

                    if (!canReplace(realState, config)) {
                        continue;
                    }

                    Identifier id = Registries.BLOCK.getId(schematicState.getBlock());
                    if (config.blacklist.contains(id.toString())) {
                        continue;
                    }

                    if (config.supportOnly && !hasAdjacentSolidBlock(world, mutable)) {
                        continue;
                    }

                    candidates.add(new TargetBlock(
                            mutable.toImmutable(),
                            schematicState,
                            Math.sqrt(distSq),
                            false
                    ));
                }
            }
        }

        // Ưu tiên đặt từ dưới lên (tầng Y thấp trước) rồi đến block gần nhất
        candidates.sort(Comparator
                .comparingInt((TargetBlock t) -> t.pos().getY())
                .thenComparingDouble(TargetBlock::distance));

        return candidates;
    }

    /**
     * Đối chiếu đầy đủ hướng block giữa thế giới thật và bản vẽ Litematica.
     */
    public static boolean isOrientationMatching(BlockState actual, BlockState expected) {
        if (actual.getBlock() != expected.getBlock()) return false;
        if (expected.contains(Properties.FACING) && actual.contains(Properties.FACING)) {
            if (actual.get(Properties.FACING) != expected.get(Properties.FACING)) return false;
        }
        if (expected.contains(Properties.HORIZONTAL_FACING) && actual.contains(Properties.HORIZONTAL_FACING)) {
            if (actual.get(Properties.HORIZONTAL_FACING) != expected.get(Properties.HORIZONTAL_FACING)) return false;
        }
        if (expected.contains(Properties.BLOCK_HALF) && actual.contains(Properties.BLOCK_HALF)) {
            if (actual.get(Properties.BLOCK_HALF) != expected.get(Properties.BLOCK_HALF)) return false;
        }
        if (expected.contains(Properties.SLAB_TYPE) && actual.contains(Properties.SLAB_TYPE)) {
            if (actual.get(Properties.SLAB_TYPE) != expected.get(Properties.SLAB_TYPE)) return false;
        }
        if (expected.contains(Properties.AXIS) && actual.contains(Properties.AXIS)) {
            if (actual.get(Properties.AXIS) != expected.get(Properties.AXIS)) return false;
        }
        return true;
    }

    private static boolean canReplace(BlockState state, PrinterConfig config) {
        if (state.isAir() || state.isReplaceable()) {
            return config.ignoreFluids || state.getFluidState().isEmpty();
        }
        return false;
    }

    private static boolean hasAdjacentSolidBlock(ClientWorld world, BlockPos pos) {
        for (Direction dir : Direction.values()) {
            BlockPos neighbor = pos.offset(dir);
            if (!world.getBlockState(neighbor).isReplaceable()) {
                return true;
            }
        }
        return false;
    }
}
