package trinity.datagen;

import net.neoforged.neoforge.common.data.LanguageProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import trinity.Trinity;
import trinity.config.TrinityConfig;

/** Generates en_us.json for the creative tab and config screen from legacy descriptions. */
public final class TrinityLangProvider extends LanguageProvider {

    public TrinityLangProvider(GatherDataEvent event) {
        super(event.getGenerator().getPackOutput(), Trinity.MOD_ID, "en_us");
    }

    @Override
    protected void addTranslations() {
        add("itemGroup.trinity", "Trinity");
        add("trinity.configuration.nuclear_weapons.title", "Nuclear Weapons");
        TrinityConfig.descriptions().forEach(this::add);
    }
}
