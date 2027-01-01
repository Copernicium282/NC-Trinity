package trinity.datagen;

import com.google.gson.JsonObject;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;

/**
 * Generates Nuclear Radiation datapack bindings for Trinity blocks and items.
 *
 * Atom mapping convention: K = 5.5e13 Bq per legacy rad/t.
 * atoms = R * K * (half_life_ticks / 20.0) / ln(2), using NR isotope half_life_ticks.
 */
public final class TrinityRadiationBindingProvider implements DataProvider {
    private static final double CS137_1E_4 = 7.554400249842969E18D;
    private static final double CS137_9E_4 = 6.798960224858672E19D;
    private static final double CS137_1 = 7.554400249842969E22D;
    private static final double CS137_5 = 3.777200124921484E23D;
    private static final double PO210_INITIATOR = 3.8649213834150715E15D;
    private static final double PO210_PIT = 4.771507880759348E11D;

    private final PackOutput.PathProvider pathProvider;

    public TrinityRadiationBindingProvider(PackOutput output) {
        this.pathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK,
                "nuclear_radiation/bindings");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cachedOutput) {
        List<CompletableFuture<?>> futures = new ArrayList<>();

        // Blocks and their block items share the same atoms.
        addBlockAndItem(futures, cachedOutput, "trinitite", "nr:cs_137", CS137_1E_4);
        addBlockAndItem(futures, cachedOutput, "solid_trinitite", "nr:cs_137", CS137_9E_4);
        addBlockAndItem(futures, cachedOutput, "radioactive_earth", "nr:cs_137", CS137_1);
        addBlockAndItem(futures, cachedOutput, "radioactive_earth2", "nr:cs_137", CS137_5);
        addBlockAndItem(futures, cachedOutput, "salted_sand", "nr:cs_137", CS137_1);
        addBlockAndItem(futures, cachedOutput, "salted_sand2", "nr:cs_137", CS137_5);

        addItem(futures, cachedOutput, "trinitite_shard", Map.of("nr:cs_137", CS137_1E_4));
        addItem(futures, cachedOutput, "neutron_initiator", Map.of("nr:po_210", PO210_INITIATOR));
        addPit(futures, cachedOutput, "u233_pit", "nr:u_233", 2.232316510023203E21D);
        addPit(futures, cachedOutput, "u235_pit", "nr:u_235", 2.2720235038602594E21D);
        addPit(futures, cachedOutput, "np237_pit", "nr:np_237", 2.242821947854532E21D);
        addPit(futures, cachedOutput, "pu239_pit", "nr:pu_239", 2.226985890615145E21D);
        addPit(futures, cachedOutput, "am242_pit", "nr:am_242", 4.011211583886038E14D);
        addPit(futures, cachedOutput, "cm247_pit", "nr:cm_247", 2.2395278698904711E21D);
        addPit(futures, cachedOutput, "bk248_pit", "nr:bk_248", 2.1700851452427045E21D);
        addPit(futures, cachedOutput, "cf249_pit", "nr:cf_249", 2.226507359019015E21D);
        addPit(futures, cachedOutput, "cf251_pit", "nr:cf_251", 2.2985096712739905E21D);

        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    private void addBlockAndItem(List<CompletableFuture<?>> futures, CachedOutput cachedOutput,
                                 String id, String isotope, double atoms) {
        Map<String, Double> isotopes = Map.of(isotope, atoms);
        add(futures, cachedOutput, "block_" + id, "block", "trinity:" + id, isotopes);
        add(futures, cachedOutput, "item_" + id, "item", "trinity:" + id, isotopes);
    }

    private void addItem(List<CompletableFuture<?>> futures, CachedOutput cachedOutput,
                         String id, Map<String, Double> isotopes) {
        add(futures, cachedOutput, "item_" + id, "item", "trinity:" + id, isotopes);
    }

    private void addPit(List<CompletableFuture<?>> futures, CachedOutput cachedOutput,
                        String id, String fuelIsotope, double fuelAtoms) {
        Map<String, Double> isotopes = new LinkedHashMap<>();
        isotopes.put(fuelIsotope, fuelAtoms);
        isotopes.put("nr:po_210", PO210_PIT);
        addItem(futures, cachedOutput, id, isotopes);
    }

    private void add(List<CompletableFuture<?>> futures, CachedOutput cachedOutput,
                     String fileId, String type, String target, Map<String, Double> isotopes) {
        JsonObject json = new JsonObject();
        json.addProperty("type", type);
        json.addProperty("target", target);
        JsonObject isotopeJson = new JsonObject();
        for (Map.Entry<String, Double> entry : isotopes.entrySet()) {
            JsonObject value = new JsonObject();
            value.addProperty("atoms", entry.getValue());
            isotopeJson.add(entry.getKey(), value);
        }
        json.add("isotopes", isotopeJson);
        Path path = pathProvider.json(ResourceLocation.fromNamespaceAndPath("trinity", fileId));
        futures.add(DataProvider.saveStable(cachedOutput, json, path));
    }

    @Override
    public String getName() {
        return "Trinity Radiation Bindings";
    }
}
