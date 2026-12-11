package net.coderbot.iris.compat.dh;

import com.electronwill.nightconfig.core.Config;
import com.electronwill.nightconfig.toml.TomlParser;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import org.apache.maven.artifact.versioning.VersionRange;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.List;
import java.util.Map;
import java.util.jar.JarFile;

/** Validate the remapped release artifact against the actual downloaded mod metadata. */
public final class DependencyMetadataCheck {
    private static Config readMetadata(JarFile jar) throws Exception {
        var entry = jar.getJarEntry("META-INF/mods.toml");
        if (entry == null) throw new AssertionError("Missing Forge metadata: " + jar.getName());
        try (var reader = new InputStreamReader(jar.getInputStream(entry), StandardCharsets.UTF_8)) {
            return new TomlParser().parse(reader);
        }
    }

    public static void main(String[] args) throws Exception {
        Map<String, Set<String>> installed = new HashMap<>();
        installed.put("minecraft", Set.of(args[2]));
        installed.put("forge", Set.of(args[3]));
        try (var files = Files.list(Path.of(args[0], "deps"))) {
            for (Path file : files.filter(p -> p.toString().endsWith(".jar")).toList()) {
                try (var jar = new JarFile(file.toFile())) {
                    List<Config> mods = readMetadata(jar).get("mods");
                    for (Config mod : mods) {
                        String version = mod.get("version");
                        if ("${file.jarVersion}".equals(version)) {
                            version = jar.getManifest().getMainAttributes().getValue("Implementation-Version");
                        }
                        if (version == null || version.contains("${")) {
                            throw new AssertionError("Unresolved version in " + file);
                        }
                        installed.computeIfAbsent(mod.get("modId"), key -> new HashSet<>()).add(version);
                    }
                }
            }
        }
        try (var jar = new JarFile(args[1])) {
            List<Config> dependencies = readMetadata(jar).get("dependencies.oculus");
            for (Config dependency : dependencies) {
                String id = dependency.get("modId");
                Set<String> actual = installed.get(id);
                if (actual == null) throw new AssertionError("Missing test fixture for dependency " + id);
                String spec = dependency.get("versionRange");
                VersionRange range = VersionRange.createFromVersionSpec(spec);
                for (String version : actual) {
                    if (!range.containsVersion(new DefaultArtifactVersion(version))) {
                        throw new AssertionError(id + " " + version + " rejected by packaged range " + spec);
                    }
                }
                if ("distanthorizons".equals(id)) {
                    if (!actual.containsAll(Set.of("3.3.3", "3.4.0", "3.4.1"))) {
                        throw new AssertionError("All supported DH fixtures must be checked");
                    }
                    if (!range.containsVersion(new DefaultArtifactVersion("3.4.2"))) {
                        throw new AssertionError("A DH 3.4 patch must pass the Forge version gate");
                    }
                    for (String unsupported : List.of("3.3.2", "3.4.0-alpha", "3.5.0-alpha", "3.5.0-beta", "3.5.0", "4.0.0")) {
                        if (range.containsVersion(new DefaultArtifactVersion(unsupported))) {
                            throw new AssertionError("Unexpectedly accepts DH outside the supported range: " + unsupported);
                        }
                    }
                }
                if ("embeddium".equals(id)) {
                    for (String unsupported : List.of("0.3.17+mc1.18.2", "0.3.19+mc1.18.2", "0.3.18+mc1.20.1")) {
                        if (range.containsVersion(new DefaultArtifactVersion(unsupported))) {
                            throw new AssertionError("Unexpectedly accepts untested Embeddium " + unsupported);
                        }
                    }
                }
                System.out.println("Accepted packaged dependency: " + id + " " + actual + " in " + spec);
            }
        }
    }
}
