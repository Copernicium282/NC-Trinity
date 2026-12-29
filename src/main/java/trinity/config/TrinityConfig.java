package trinity.config;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Common configuration ported from legacy trinity.cfg with unchanged keys and defaults.
 */
public final class TrinityConfig {

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue CUSTOM_NUKES;
    public static final ModConfigSpec.BooleanValue THERMONUCLEAR;
    public static final ModConfigSpec.BooleanValue FALLOUT_RENDERING;
    public static final ModConfigSpec.BooleanValue LAVA_GEN;
    public static final ModConfigSpec.DoubleValue SALTED_BURST;
    public static final ModConfigSpec.DoubleValue FALLOUT_MULTIPLIER;
    public static final ModConfigSpec.IntValue U233_RADIUS;
    public static final ModConfigSpec.IntValue U235_RADIUS;
    public static final ModConfigSpec.IntValue NP237_RADIUS;
    public static final ModConfigSpec.IntValue PU239_RADIUS;
    public static final ModConfigSpec.IntValue AM242_RADIUS;
    public static final ModConfigSpec.IntValue CM247_RADIUS;
    public static final ModConfigSpec.IntValue BK248_RADIUS;
    public static final ModConfigSpec.IntValue CF249_RADIUS;
    public static final ModConfigSpec.IntValue CF251_RADIUS;
    public static final ModConfigSpec.IntValue CUSTOM_1_RADIUS;
    public static final ModConfigSpec.IntValue CUSTOM_2_RADIUS;
    public static final ModConfigSpec.IntValue CUSTOM_3_RADIUS;
    public static final ModConfigSpec.IntValue CUSTOM_4_RADIUS;
    public static final ModConfigSpec.IntValue ICBM_RADIUS;
    public static final ModConfigSpec.IntValue ANTIMATTER_RADIUS;
    public static final ModConfigSpec.IntValue MAX_RADIUS;
    public static final ModConfigSpec.IntValue FALLOUT_SPEED;

    private static final Map<String, String> DESCRIPTIONS = new LinkedHashMap<>();

    /** Config key to legacy English description, for datagen language output. */
    public static Map<String, String> descriptions() {
        return Collections.unmodifiableMap(DESCRIPTIONS);
    }

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("nuclear_weapons");

        CUSTOM_NUKES = bool(builder, "custom_nukes", false,
                "Enable Custom Nukes (Four different types available + salted versions of each type) (Default:false)");
        THERMONUCLEAR = bool(builder, "thermonuclear", true,
                "Enable Thermonuclear Bombs (Default:true)");
        FALLOUT_RENDERING = bool(builder, "fallout_rendering", true,
                "Enable Fallout Rendering (Default:true)");
        LAVA_GEN = bool(builder, "lava_gen", true,
                "Generate Lava During Fallout Generation (CAUSES HEAVY LAGS WITH BIG EXPLOSIONS) (Default:true)");
        SALTED_BURST = doubleRange(builder, "salted_burst", 50.0,
                "Salted Bomb Initial Radiation Strength (Rads/t) (Default:50)");
        FALLOUT_MULTIPLIER = doubleRange(builder, "fallout_multiplier", 5.0,
                "Fallout Radius Multiplier (Default:5)");
        U233_RADIUS = intRange(builder, "u233_radius", 65, "Uranium-233 Blast Radius (default:65)");
        U235_RADIUS = intRange(builder, "u235_radius", 54, "Uranium-235 Blast Radius (default:54)");
        NP237_RADIUS = intRange(builder, "np237_radius", 40, "Neptunium-237 Blast Radius (default:40)");
        PU239_RADIUS = intRange(builder, "pu239_radius", 70, "Plutonium-239 Blast Radius (default:70)");
        AM242_RADIUS = intRange(builder, "am242_radius", 86, "Americium-242 Blast Radius (default:86)");
        CM247_RADIUS = intRange(builder, "cm247_radius", 62, "Curium-247 Blast Radius (default:62)");
        BK248_RADIUS = intRange(builder, "bk248_radius", 61, "Berkelium-248 Blast Radius (default:61)");
        CF249_RADIUS = intRange(builder, "cf249_radius", 97, "Californium-249 Blast Radius (default:97)");
        CF251_RADIUS = intRange(builder, "cf251_radius", 101, "Californium-251 Blast Radius (default:101)");
        CUSTOM_1_RADIUS = intRange(builder, "custom1_radius", 50, "1st Custom Nuke Blast Radius (default:50)");
        CUSTOM_2_RADIUS = intRange(builder, "custom2_radius", 50, "2nd Custom Nuke Blast Radius (default:50)");
        CUSTOM_3_RADIUS = intRange(builder, "custom3_radius", 50, "3rd Custom Nuke Blast Radius (default:50)");
        CUSTOM_4_RADIUS = intRange(builder, "custom4_radius", 50, "4th Custom Nuke Blast Radius (default:50)");
        ICBM_RADIUS = intRange(builder, "icbm_radius", 50, "ICBM Nuclear Missile Blast Radius (default:50)");
        ANTIMATTER_RADIUS = intRange(builder, "antimatter_radius", 25, "Antimatter Blast Radius (default:25)");
        MAX_RADIUS = intRange(builder, "max_radius", 1000, "Maximum Radius Of Thermonuclear Explosion (Default:1000)");
        FALLOUT_SPEED = intRange(builder, "speed", 512, "Fallout Block Update Speed (Default:512)");

        builder.pop();
        SPEC = builder.build();
    }

    private static void describe(String name, String comment) {
        DESCRIPTIONS.put("trinity.configuration." + name, comment);
    }

    private static ModConfigSpec.BooleanValue bool(ModConfigSpec.Builder builder, String name,
                                                   boolean defaultValue, String comment) {
        describe(name, comment);
        return builder.comment(comment)
                .translation("trinity.configuration." + name)
                .define(name, defaultValue);
    }

    private static ModConfigSpec.DoubleValue doubleRange(ModConfigSpec.Builder builder, String name,
                                                         double defaultValue, String comment) {
        describe(name, comment);
        return builder.comment(comment)
                .translation("trinity.configuration." + name)
                .defineInRange(name, defaultValue, 1.0, Double.MAX_VALUE);
    }

    private static ModConfigSpec.IntValue intRange(ModConfigSpec.Builder builder, String name,
                                                   int defaultValue, String comment) {
        describe(name, comment);
        return builder.comment(comment)
                .translation("trinity.configuration." + name)
                .defineInRange(name, defaultValue, 1, Integer.MAX_VALUE);
    }

    private TrinityConfig() {
    }
}
