package net.tiew.operationWild.entity.client.render;

import java.lang.reflect.Method;

public final class OWShaderCompat {

    private static final String IRIS_API = "net.irisshaders.iris.api.v0.IrisApi";

    private static boolean resolved;
    private static Object irisApi;
    private static Method shaderPackInUse;
    private static Method packName;

    private OWShaderCompat() {
    }

    public static boolean isShaderPackInUse() {
        if (!resolved) resolve();
        if (shaderPackInUse == null) return false;
        try {
            return (boolean) shaderPackInUse.invoke(irisApi);
        } catch (ReflectiveOperationException | RuntimeException e) {
            shaderPackInUse = null;
            return false;
        }
    }

    public static boolean isPackNamed(String part) {
        if (!isShaderPackInUse() || packName == null) return false;
        try {
            return packName.invoke(null) instanceof String name && name.toLowerCase(java.util.Locale.ROOT).contains(part);
        } catch (ReflectiveOperationException | RuntimeException e) {
            packName = null;
            return false;
        }
    }

    private static void resolve() {
        resolved = true;
        try {
            Class<?> api = Class.forName(IRIS_API);
            irisApi = api.getMethod("getInstance").invoke(null);
            shaderPackInUse = api.getMethod("isShaderPackInUse");
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            irisApi = null;
            shaderPackInUse = null;
        }
        try {
            packName = Class.forName("net.irisshaders.iris.Iris").getMethod("getCurrentPackName");
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            packName = null;
        }
    }
}
