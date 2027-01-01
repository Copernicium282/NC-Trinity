package trinity.datagen;

import net.neoforged.neoforge.common.data.LanguageProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import trinity.Trinity;
import trinity.config.TrinityConfig;

/** Generates en_us.json for the creative tab, config screen and ported blocks/items. */
public final class TrinityLangProvider extends LanguageProvider {

    public TrinityLangProvider(GatherDataEvent event) {
        super(event.getGenerator().getPackOutput(), Trinity.MOD_ID, "en_us");
    }

    @Override
    protected void addTranslations() {
        add("itemGroup.trinity", "Trinity");
        add("trinity.configuration.nuclear_weapons.title", "Nuclear Weapons");
        TrinityConfig.descriptions().forEach(this::add);

        add("block.trinity.light_container", "Lightly-shielded Nuclear Pig");
        add("block.trinity.medium_container", "Medium-shielded Nuclear Pig");
        add("block.trinity.heavy_container", "Heavily-shielded Nuclear Pig");
        add("item.trinity.light_shielded_pig", "Lightly-shielded PIG");
        add("item.trinity.medium_shielded_pig", "Medium-shielded PIG");
        add("item.trinity.heavy_shielded_pig", "Heavily-shielded PIG");
        add("container.nuclear_pig.name", "Nuclear Pig");
        add("tooltip.trinity.shielded.radiation", "Shielded emission: %s");
        add("tooltip.trinity.shielded.radiation_estimate", "Estimated shielded emission: %s");

        add("block.trinity.trinitite", "Trinitite-covered Sand");
        add("block.trinity.solid_trinitite", "Block of Trinitite");
        add("block.trinity.radioactive_earth", "Radioactive Wasteland Earth");
        add("block.trinity.radioactive_earth2", "Highly Radioactive Wasteland Earth");
        add("block.trinity.salted_sand", "Radioactive Sand");
        add("block.trinity.salted_sand2", "Highly Radioactive Sand");
        add("item.trinity.u233_pit", "Subcritical Uranium-233 Sphere");
        add("item.trinity.u235_pit", "Subcritical Uranium-235 Spheres");
        add("item.trinity.np237_pit", "Subcritical Neptunium-237 Sphere");
        add("item.trinity.pu239_pit", "Subcritical Plutonium-239 Sphere");
        add("item.trinity.am242_pit", "Subcritical Americium-242 Sphere");
        add("item.trinity.cm247_pit", "Subcritical Curium-247 Sphere");
        add("item.trinity.bk248_pit", "Subcritical Berkelium-248 Sphere");
        add("item.trinity.cf249_pit", "Subcritical Californium-249 Sphere");
        add("item.trinity.cf251_pit", "Subcritical Californium-251 Sphere");
        add("item.trinity.gem_witherite", "Witherite");
        add("item.trinity.gem_dust_witherite", "Crushed Witherite");
        add("item.trinity.barium", "Barium Dust");
        add("item.trinity.compound_barium_oxide", "Barium Oxide");
        add("item.trinity.compound_barium_nitrate", "Barium Nitrate");
        add("item.trinity.compound_lithium_deuteride", "Lithium Deuteride");
        add("item.trinity.trinitite_shard", "Trinitite Shard");
        add("item.trinity.neutron_initiator", "Polonium-Beryllium Neutron Initiator");
        add("item.trinity.dust_au_198", "Gold-198 Dust");
        add("item.trinity.ingot_au_198", "Gold-198");
        add("item.trinity.source_au_198", "Gold-198 Source");
    }
}
