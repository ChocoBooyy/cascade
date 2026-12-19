package dev.chocoboy.cascade.fabric.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.chocoboy.cascade.client.CascadeClientHandler;
import dev.chocoboy.cascade.client.CascadeRenderTypes;
import dev.chocoboy.cascade.client.CoreRenderTypes;
import dev.chocoboy.cascade.client.PostFx;
import dev.chocoboy.cascade.client.ScreenVfxManager;
import dev.chocoboy.cascade.client.VfxRenderManager;
import dev.chocoboy.cascade.net.BeamPayload;
import dev.chocoboy.cascade.net.DomePayload;
import dev.chocoboy.cascade.net.EffectPayload;
import dev.chocoboy.cascade.net.EmitterPayload;
import dev.chocoboy.cascade.net.LightPayload;
import dev.chocoboy.cascade.net.SdfPayload;
import dev.chocoboy.cascade.net.ShakePayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

// on 26.1 the render types and pipelines are shared vanilla-api code (CoreRenderTypes/CorePipelines), so
// this glue only installs the provider and feeds the shared managers fabric's tick, level and hud hooks.
// pipelines compile lazily on first draw, so no registration hook is needed here
public final class CascadeFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        CascadeRenderTypes.install(new CoreRenderTypes.Provider());
        registerReceivers();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            VfxRenderManager.get().clientTick();
            ScreenVfxManager.get().tick();
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("cascade", "screen_vfx"),
                gui -> ScreenVfxManager.get().render(gui));
        // the other level events fire inside the main render pass, where uploads, depth copies and passes of
        // our own cannot run. AFTER_RENDER_PASS fires once that pass has closed. it hands out no pose stack,
        // but the view rotation is still on the modelview stack, so an identity pose is enough
        LevelRenderEvents.AFTER_RENDER_PASS.register(context -> {
            Camera camera = Minecraft.getInstance().gameRenderer.mainCamera();
            PoseStack pose = new PoseStack();
            VfxRenderManager.get().render(pose, camera.rotation(), camera.position());
            // the bloom capture re-renders now and post fx runs after the effects so it captures them
            PostFx.captureVfx(pose, camera.rotation(), camera.position());
            PostFx.process(Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false));
        });
    }

    private static void registerReceivers() {
        ClientPlayNetworking.registerGlobalReceiver(EmitterPayload.TYPE,
                (payload, context) -> CascadeClientHandler.handleEmitter(payload));
        ClientPlayNetworking.registerGlobalReceiver(EffectPayload.TYPE,
                (payload, context) -> CascadeClientHandler.handleEffect(payload));
        ClientPlayNetworking.registerGlobalReceiver(BeamPayload.TYPE,
                (payload, context) -> CascadeClientHandler.handleBeam(payload));
        ClientPlayNetworking.registerGlobalReceiver(LightPayload.TYPE,
                (payload, context) -> CascadeClientHandler.handleLight(payload));
        ClientPlayNetworking.registerGlobalReceiver(DomePayload.TYPE,
                (payload, context) -> CascadeClientHandler.handleDome(payload));
        ClientPlayNetworking.registerGlobalReceiver(SdfPayload.TYPE,
                (payload, context) -> CascadeClientHandler.handleSdf(payload));
        // shake is descoped on fabric v1: accept the payload so the server send stays valid, then ignore it
        ClientPlayNetworking.registerGlobalReceiver(ShakePayload.TYPE, (payload, context) -> {
        });
    }
}
