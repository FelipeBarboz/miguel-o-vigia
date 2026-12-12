package br.com.ovigia;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import net.minecraft.advancement.Advancement;
import net.minecraft.loot.LootTable;
import net.minecraft.recipe.Recipe;
import net.minecraft.registry.BuiltinRegistries;
import net.minecraft.registry.RegistryOps;
import net.minecraft.world.gen.feature.PlacedFeature;

/** Optional build-time smoke check using the actual 1.21.1 data codecs, without accepting EULA. */
public final class EquipmentDataValidation {
    private EquipmentDataValidation() {}
    public static void validate() {
        var lookup = BuiltinRegistries.createWrapperLookup();
        var ops = RegistryOps.of(JsonOps.INSTANCE, lookup);
        for (String name : new String[]{"bloco_de_miguel", "barras_do_bloco_de_miguel", "capacete_de_miguel",
            "peitoral_de_miguel", "calcas_de_miguel", "botas_de_miguel"}) {
            var recipe = Recipe.CODEC.parse(ops, json("recipe/" + name)).getOrThrow();
            if (recipe.getResult(lookup).isEmpty()) throw new AssertionError("Empty recipe: " + name);
            Advancement.CODEC.parse(ops, json("advancement/recipes/miguel/" + name)).getOrThrow();
        }
        for (String name : new String[]{"blocks/bloco_de_miguel", "blocks/minerio_de_miguel",
            "blocks/minerio_de_miguel_de_ardosia", "entities/vigia"})
            LootTable.CODEC.parse(ops, json("loot_table/" + name)).getOrThrow();
        var placed = json("worldgen/placed_feature/minerio_de_miguel");
        if (!placed.get("feature").getAsString().equals("ovigia:minerio_de_miguel")) throw new AssertionError("Incorrect feature reference");
        // Resolve the shipped feature locally; the vanilla lookup does not contain custom dynamic entries yet.
        placed.add("feature", json("worldgen/configured_feature/minerio_de_miguel"));
        PlacedFeature.CODEC.parse(ops, placed).getOrThrow();
        if (MiguelEquipment.MATERIAL.value().getProtection(net.minecraft.item.ArmorItem.Type.CHESTPLATE) != 8)
            throw new AssertionError("Incorrect chestplate protection");
        System.out.println("Equipamento Miguel: 6 receitas, 6 avanços, 4 tabelas de loot e geração de minério validados pelos codecs 1.21.1.");
    }
    private static JsonObject json(String path) {
        try (var stream = EquipmentDataValidation.class.getResourceAsStream("/data/ovigia/" + path + ".json")) {
            if (stream == null) throw new AssertionError("Missing resource: " + path);
            return JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (java.io.IOException error) { throw new IllegalStateException(error); }
    }
}
