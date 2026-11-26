package com.technopigcrown;

import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.data.PigVariantRegistryEntry;
import io.papermc.paper.registry.data.client.ClientTextureAsset;
import io.papermc.paper.registry.event.RegistryEvents;
import net.kyori.adventure.key.Key;
import org.bukkit.entity.Pig;

import java.lang.reflect.Method;

public final class TechnoPigCrownBootstrap implements PluginBootstrap {

    public static final Key VARIANT_TECHNO_KEY = Key.key("technopigcrown", "technoblade");
    private static final Key TEXTURE_TECHNO = Key.key("technopigcrown", "entity/pig/technoblade_pig");

    @Override
    public void bootstrap(BootstrapContext context) {
        context.getLifecycleManager().registerEventHandler(RegistryEvents.PIG_VARIANT.compose(), event -> {
            TypedKey<Pig.Variant> technoKey = TypedKey.create(RegistryKey.PIG_VARIANT, VARIANT_TECHNO_KEY);
            ClientTextureAsset technoAsset = ClientTextureAsset.clientTextureAsset(TEXTURE_TECHNO);

            event.registry().register(technoKey, builder -> {
                builder.model(PigVariantRegistryEntry.Model.NORMAL)
                        .clientTextureAsset(technoAsset);
                // babyClientTextureAsset was introduced in Paper 26.1+; invoke reflectively for 1.21.6-1.21.11 compatibility.
                trySetBabyClientTextureAsset(builder, technoAsset);
            });
        });
    }

    private static void trySetBabyClientTextureAsset(PigVariantRegistryEntry.Builder builder, ClientTextureAsset asset) {
        try {
            Method method = builder.getClass().getMethod("babyClientTextureAsset", ClientTextureAsset.class);
            method.invoke(builder, asset);
        } catch (NoSuchMethodException ignored) {
            // Pre-26.1 Paper versions automatically reuse the adult texture for baby pigs.
        } catch (ReflectiveOperationException ignored) {
            // Safe fallback if signature differs on a future version.
        }
    }
}
