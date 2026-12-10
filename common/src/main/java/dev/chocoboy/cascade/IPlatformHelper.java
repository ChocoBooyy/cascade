package dev.chocoboy.cascade;

import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;

public interface IPlatformHelper {
    RenderType createRenderType(String name, RenderSetup renderSetup);
}
