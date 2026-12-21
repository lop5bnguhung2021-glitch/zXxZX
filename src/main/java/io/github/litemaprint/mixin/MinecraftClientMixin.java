package io.github.litemaprint.mixin;

import io.github.litemaprint.AutoPrinterMod;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin nhẹ giữ điểm móc an toàn cho mở rộng điều khiển tốc độ đặt block.
 */
@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    @Inject(method = "stop", at = @At("HEAD"))
    private void onClientStop(CallbackInfo ci) {
        if (AutoPrinterMod.getConfig() != null) {
            AutoPrinterMod.getConfig().save();
        }
    }
}
