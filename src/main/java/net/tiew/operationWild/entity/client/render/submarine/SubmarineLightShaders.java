package net.tiew.operationWild.entity.client.render.submarine;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.tiew.operationWild.OperationWild;

import java.io.IOException;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class SubmarineLightShaders {

    public static final VertexFormat FORMAT = VertexFormat.builder()
            .add("Position", VertexFormatElement.POSITION)
            .add("UV0", VertexFormatElement.UV0)
            .add("Color", VertexFormatElement.COLOR)
            .add("UV2", VertexFormatElement.UV2)
            .add("Normal", VertexFormatElement.NORMAL)
            .padding(1)
            .build();

    static ShaderInstance shadow;
    static ShaderInstance surface;
    static ShaderInstance volume;
    static ShaderInstance sonar;
    static ShaderInstance lure;

    private SubmarineLightShaders() {
    }

    static boolean ready() {
        return shadow != null && surface != null && volume != null;
    }

    @SubscribeEvent
    public static void onRegisterShaders(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(), id("submarine_shadow"), FORMAT), shader -> shadow = shader);
        event.registerShader(new ShaderInstance(event.getResourceProvider(), id("submarine_surface"), FORMAT), shader -> surface = shader);
        event.registerShader(new ShaderInstance(event.getResourceProvider(), id("submarine_volume"), DefaultVertexFormat.POSITION), shader -> volume = shader);
        event.registerShader(new ShaderInstance(event.getResourceProvider(), id("submarine_sonar"), DefaultVertexFormat.POSITION), shader -> sonar = shader);
        event.registerShader(new ShaderInstance(event.getResourceProvider(), id("lure_glow"), FORMAT), shader -> lure = shader);
    }

    @SubscribeEvent
    public static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) manager -> SubmarineLightGeometry.INSTANCE.clear());
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, path);
    }
}
