package com.lulan.shincolle.client.visual;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/**
 * Whether an Iris-API shader pack (Oculus on Forge) is drawing the world.
 * Packs replace only vanilla core shaders; geometry submitted through a
 * mod-registered shader is dropped from their pipeline, so callers fall back
 * to vanilla render types while a pack is active. Resolved reflectively once,
 * so the mod loads without Oculus.
 */
public final class ShaderPackState {
    private static final MethodHandle IN_USE = resolve();

    private ShaderPackState() { }

    private static MethodHandle resolve() {
        try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            var lookup = MethodHandles.publicLookup();
            Object instance = lookup.findStatic(api, "getInstance", MethodType.methodType(api)).invoke();
            return lookup.findVirtual(api, "isShaderPackInUse", MethodType.methodType(boolean.class)).bindTo(instance);
        } catch (Throwable absent) {
            return null;
        }
    }

    public static boolean active() {
        if (IN_USE == null) return false;
        try {
            return (boolean) IN_USE.invokeExact();
        } catch (Throwable broken) {
            return false;
        }
    }
}
