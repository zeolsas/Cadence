package dev.cadence.metal.mixin;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.ShaderSource;
import com.mojang.renderpearl.backend.api.BackendRenderPipeline;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Cadence (NativeShaders): which RenderPipeline each backend CreateInfo is made from. The CreateInfo carries only the
 * pipeline's name, and names aren't unique (the glint and special-glint item pipelines share one, with different defines).
 */
@Mixin(targets = "com.mojang.blaze3d.pipeline.PipelineBuilder")
abstract class NativePipelineSourceMixin {
	@Inject(method = "generateBackendCreateInfo", at = @At("RETURN"))
	private void cadence$madeFrom(RenderPipeline pipeline, com.mojang.renderpearl.api.pipeline.RenderPassLayout.Subpass pass, ShaderSource source, CallbackInfoReturnable<com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline.CreateInfo> cir) {
		dev.cadence.metal.backend.NativeShaders.madeFrom(cir.getReturnValue(), pipeline);
	}
}
