package net.coderbot.iris.compat.dh;

import java.nio.file.Path;
import java.util.jar.JarFile;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/** Check injection targets directly in the supported DH jars without loading Minecraft. */
public final class DhMixinContractCheck {
    private static ClassNode read(JarFile jar, String name) throws Exception {
        var entry = jar.getJarEntry(name + ".class");
        if (entry == null) throw new AssertionError("Missing " + name + " in " + jar.getName());
        var node = new ClassNode();
        try (var stream = jar.getInputStream(entry)) {
            new ClassReader(stream).accept(node, 0);
        }
        return node;
    }

    private static MethodNode method(ClassNode owner, String name, String descriptor) {
        return owner.methods.stream().filter(m -> m.name.equals(name) && m.desc.equals(descriptor))
            .findFirst().orElseThrow(() -> new AssertionError(owner.name + "." + name + descriptor));
    }

    private static boolean hasRenderPass(JarFile jar, ClassNode node) throws Exception {
        if (node.fields.stream().anyMatch(f -> f.name.equals("renderPass")
                && f.desc.equals("Lcom/seibel/distanthorizons/api/enums/rendering/EDhApiRenderPass;"))) return true;
        return node.superName != null && !node.superName.equals("java/lang/Object")
            && hasRenderPass(jar, read(jar, node.superName));
    }

    public static void main(String[] args) throws Exception {
        for (String version : new String[]{"3.3.3", "3.4.0", "3.4.1"}) {
            try (var jar = new JarFile(Path.of(args[0], "deps", "DistantHorizons-" + version
                    + "-1.18.2-fabric-forge.jar").toFile())) {
                String param = version.equals("3.3.3") ? "com/seibel/distanthorizons/core/render/RenderParams"
                    : "com/seibel/distanthorizons/api/methods/events/sharedParameterObjects/DhApiRenderParam";
                var renderer = read(jar, "com/seibel/distanthorizons/common/render/openGl/GlDhMetaRenderer_forge");
                method(renderer, "runRenderPassSetup", "(L" + param + ";)V");
                method(renderer, "copyToMcTexture", "(L" + param + ";)V");
                var params = read(jar, param);
                if (!hasRenderPass(jar, params)) {
                    throw new AssertionError("Missing renderPass field in " + param);
                }
                for (String name : new String[]{"setGLState", "clearDhDepthAndColorTextures"}) {
                    int calls = 0;
                    for (var m : renderer.methods) {
                        if (!m.name.equals(name)) continue;
                        for (var instruction : m.instructions) {
                            if (instruction instanceof MethodInsnNode call
                                    && call.owner.equals("com/seibel/distanthorizons/lwjgl/ILWJGLService")
                                    && call.name.equals("glClear") && call.desc.equals("(I)V")) calls++;
                        }
                    }
                    if (calls == 0) throw new AssertionError("Missing glClear injection target in " + name);
                }
                var client = read(jar, "com/seibel/distanthorizons/core/api/internal/ClientApi");
                for (String name : new String[]{"renderLods", "renderDeferredLodsForShaders",
                        "renderFadeOpaque", "renderFadeTransparent"}) method(client, name, "()V");
                var accessor = read(jar, "com/seibel/distanthorizons/forge/wrappers/modAccessor/OculusAccessor");
                method(accessor, "getModName", "()Ljava/lang/String;");
                method(accessor, "isShaderPackInUse", "()Z");
                method(accessor, "isRenderingShadowPass", "()Z");
                System.out.println("DH " + version + " mixin target contracts passed");
            }
        }
    }
}
