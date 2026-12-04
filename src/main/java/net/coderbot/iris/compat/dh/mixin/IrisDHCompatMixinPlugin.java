package net.coderbot.iris.compat.dh.mixin;

import net.minecraftforge.fml.loading.FMLLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * Non-critical mixin config plugin, just disables mixins if Distant Horizons isn't present,
 * since otherwise the log gets spammed with warnings.
 */
public class IrisDHCompatMixinPlugin implements IMixinConfigPlugin {
	public static boolean isDistantHorizonsLoaded;
	private boolean usesApiRenderParam;

	@Override
	public void onLoad(String mixinPackage) {
		isDistantHorizonsLoaded = FMLLoader.getLoadingModList().getModFileById("distanthorizons") != null;
		if (isDistantHorizonsLoaded) {
			var dh = FMLLoader.getLoadingModList().getModFileById("distanthorizons");
			usesApiRenderParam = dh.getMods().stream().anyMatch(mod ->
				"distanthorizons".equals(mod.getModId()) && mod.getVersion().compareTo(
					new org.apache.maven.artifact.versioning.DefaultArtifactVersion("3.4.0")) >= 0);
		}
	}

	@Override
	public String getRefMapperConfig() {
		return null;
	}

	@Override
	public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
		// DH 3.4 replaced the internal RenderParams argument with DhApiRenderParam.
		// Do not prepare the legacy mixin when its internal parameter class is absent.
		if (mixinClassName.endsWith(".MixinDHRenderPassState")) {
			return isDistantHorizonsLoaded && !usesApiRenderParam;
		}
		if (mixinClassName.endsWith(".MixinDHRenderPassStateApi")) {
			return isDistantHorizonsLoaded && usesApiRenderParam;
		}
		return isDistantHorizonsLoaded;
	}

	@Override
	public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {

	}

	@Override
	public List<String> getMixins() {
		return null;
	}

	@Override
	public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {

	}

	@Override
	public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {

	}
}
