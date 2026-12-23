package it.signfonteditor;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    public static final ModConfigSpec.DoubleValue SCALE = B.defineInRange("scale", 1.0, 0.5, 2.0);
    public static final ModConfigSpec.ConfigValue<String> FONT = B.define("font", "minecraft:default");
    public static final ModConfigSpec.ConfigValue<String> COLOR = B.comment("ORIGINAL o RRGGBB").define("color", "ORIGINAL");
    public static final ModConfigSpec.BooleanValue BOLD = B.define("bold", false);
    public static final ModConfigSpec.BooleanValue ITALIC = B.define("italic", false);
    public static final ModConfigSpec SPEC = B.build();
}
