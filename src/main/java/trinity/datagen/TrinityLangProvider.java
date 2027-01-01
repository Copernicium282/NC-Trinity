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
    }
}
