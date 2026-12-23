package it.signfonteditor;

import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;

public class TextStyler {
    public static FormattedCharSequence apply(FormattedCharSequence text) {
        return sink -> text.accept((index, style, codePoint) -> sink.accept(index, style(style), codePoint));
    }

    private static Style style(Style style) {
        ResourceLocation font = ResourceLocation.tryParse(Config.FONT.get());
        if (font != null && !Config.FONT.get().equals("minecraft:default")) style = style.withFont(font);
        if (Config.BOLD.get()) style = style.withBold(true);
        if (Config.ITALIC.get()) style = style.withItalic(true);
        String color = Config.COLOR.get();
        if (color.matches("[0-9A-Fa-f]{6}")) style = style.withColor(TextColor.fromRgb(Integer.parseInt(color, 16)));
        return style;
    }
}
