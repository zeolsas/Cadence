package dev.cadence.metal.backend;

import com.mojang.renderpearl.api.commands.RenderPassDescriptor;
import com.mojang.renderpearl.api.commands.RenderPassDescriptor.Attachment;
import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import java.util.*;

public final class PassLayout {
    private PassLayout() {}

    public static List<Attachment> colorAttachments(RenderPassDescriptor descriptor) {
        var colors = new ArrayList<Attachment>();
        for (int slot : descriptor.layout().subpass(0).colorAttachments())
            colors.add(slot < 0 ? null : descriptor.attachments().get(slot));
        return colors;
    }

    public static Attachment depthAttachment(RenderPassDescriptor descriptor) {
        int slot = descriptor.layout().subpass(0).depthStencilAttachment();
        return slot < 0 ? null : descriptor.attachments().get(slot);
    }

    public static RenderPassLayout single(GpuTextureView view) {
        return RenderPassLayout.simple("Cadence", view.texture().getFormat(), 1);
    }

    public static Builder builder(java.util.function.Supplier<String> label) { return new Builder(label); }

    public static final class Builder {
        private final java.util.function.Supplier<String> label;
        private final RenderPassLayout.Builder layout;
        private final RenderPassLayout.Builder.Subpass pass;
        private final List<Attachment> attachments = new ArrayList<>();
        private int slot;
        private Builder(java.util.function.Supplier<String> label) {
            this.label = label;
            layout = RenderPassLayout.builder(label.get());
            pass = layout.withSubpass(label.get());
        }

        public Builder withUnusedColorAttachment() { slot++; return this; }
        public Builder color(com.mojang.renderpearl.api.GpuFormat format) {
            pass.withColorAttachment(layout.withAttachment(format), slot++);
            return this;
        }
        public Builder depth(com.mojang.renderpearl.api.GpuFormat format) {
            pass.withDepthAttachment(layout.withAttachment(format));
            return this;
        }
        public Builder withColorAttachment(GpuTextureView view) { return withColorAttachment(view, Optional.empty()); }
        public Builder withColorAttachment(GpuTextureView view, Optional<? extends org.joml.Vector4fc> clear) {
            color(view.texture().getFormat());
            attachments.add(new Attachment(view, clear.isEmpty(), true, clear.isPresent() ? new Attachment.ClearValue(clear.get(), 0, (byte)0) : null));
            return this;
        }
        public Builder withDepthAttachment(GpuTextureView view) { return withDepthAttachment(view, OptionalDouble.empty()); }
        public Builder withDepthAttachment(GpuTextureView view, OptionalDouble clear) {
            depth(view.texture().getFormat());
            attachments.add(new Attachment(view, clear.isEmpty(), true, clear.isPresent() ? new Attachment.ClearValue(new org.joml.Vector4f(), (float)clear.getAsDouble(), (byte)0) : null));
            return this;
        }
        public RenderPassLayout.Subpass subpass() { return layout.build().subpass(0); }
        public RenderPassDescriptor build() {
            var result = RenderPassDescriptor.builder(label, layout.build());
            attachments.forEach(result::withAttachment);
            return result.build();
        }
    }

}
