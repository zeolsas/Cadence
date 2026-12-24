package dev.cadence.metal.mixin;

import com.mojang.renderpearl.backend.api.GpuSurfaceBackend;
import com.mojang.renderpearl.frontend.FrontendGpuSurface;
import dev.cadence.metal.backend.MetalSurface;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Cadence acquires no drawable until blit. A cancelled final frame has no drawable to present. */
@Mixin(FrontendGpuSurface.class)
abstract class SurfaceCloseMixin {
    @Shadow @Final private GpuSurfaceBackend backend;
    @Shadow private boolean hasImageAcquired;
    @Shadow private boolean hasBlittedTexture;

    @Inject(method = "close", at = @At("HEAD"))
    private void cadence$finishFrame(CallbackInfo ci) {
        if (backend instanceof MetalSurface && hasImageAcquired) {
            if (hasBlittedTexture) backend.present();
            hasImageAcquired = false;
            hasBlittedTexture = false;
        }
    }
}
