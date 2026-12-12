package br.com.ovigia;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import net.minecraft.SharedConstants;
import net.minecraft.Bootstrap;
import net.minecraft.registry.BuiltinRegistries;
import net.minecraft.registry.RegistryOps;
import net.minecraft.world.dimension.DimensionOptions;

/** Parse the shipped dimension with Minecraft 1.21.1's actual codec and vanilla registries. */
public final class RealmDataValidation {
    public static void validate() {
        try (var stream = RealmDataValidation.class.getResourceAsStream("/data/ovigia/dimension/mundo_miguel.json")) {
            if (stream == null) throw new AssertionError("Dimension resource missing");
            var json = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
            var options = DimensionOptions.CODEC.parse(RegistryOps.of(JsonOps.INSTANCE,
                BuiltinRegistries.createWrapperLookup()), json).getOrThrow();
            if (options.dimensionTypeEntry().value().height() != 384)
                throw new AssertionError("Expected Overworld dimension height");
            System.out.println("Dimensão validada pelo codec real do Minecraft 1.21.1.");
        } catch (java.io.IOException exception) {
            throw new IllegalStateException("Não foi possível validar a dimensão", exception);
        }
    }
}
