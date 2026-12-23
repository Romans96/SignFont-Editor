package it.signfonteditor;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class SettingsScreen extends Screen {
    private final Screen parent;

    public SettingsScreen(Screen parent) {
        super(Component.literal("SignFont Editor"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 100, y = 40;
        addRenderableWidget(CycleButton.<Double>builder(v -> Component.literal(Math.round(v * 100) + "%"))
                .withValues(List.of(0.5, 0.75, 1.0, 1.1, 1.2, 1.3, 1.5, 1.75, 2.0))
                .withInitialValue(Config.SCALE.get())
                .create(x, y, 200, 20, Component.translatable("signfonteditor.scale"), (b, v) -> Config.SCALE.set(v)));
        List<String> fonts = new java.util.ArrayList<>(List.of("minecraft:default", "minecraft:uniform", "minecraft:alt", "minecraft:illageralt"));
        fonts.addAll(UserFonts.ids());
        addRenderableWidget(CycleButton.<String>builder(v -> Component.literal(UserFonts.label(v)))
                .withValues(fonts)
                .withInitialValue(Config.FONT.get())
                .create(x, y + 24, 200, 20, Component.literal("Font"), (b, v) -> Config.FONT.set(v)));
        addRenderableWidget(CycleButton.<String>builder(Component::literal)
                .withValues(List.of("ORIGINAL", "000000", "FFFFFF", "FFFF00", "00FFFF", "FF5555", "55FF55"))
                .withInitialValue(Config.COLOR.get())
                .create(x, y + 48, 200, 20, Component.translatable("signfonteditor.color"), (b, v) -> Config.COLOR.set(v)));
        addRenderableWidget(CycleButton.onOffBuilder(Config.BOLD.get())
                .create(x, y + 72, 200, 20, Component.translatable("signfonteditor.bold"), (b, v) -> Config.BOLD.set(v)));
        addRenderableWidget(CycleButton.onOffBuilder(Config.ITALIC.get())
                .create(x, y + 96, 200, 20, Component.translatable("signfonteditor.italic"), (b, v) -> Config.ITALIC.set(v)));
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
                .bounds(x, y + 128, 200, 20).build());
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 1) { // tasto destro: valore precedente
            for (var child : children()) {
                if (child instanceof CycleButton<?> cycle && cycle.isMouseOver(mouseX, mouseY)) {
                    cycle.playDownSound(minecraft.getSoundManager());
                    return cycle.mouseScrolled(mouseX, mouseY, 0, 1);
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, title, width / 2, 20, 0xFFFFFF);
    }

    @Override
    public void onClose() {
        if (minecraft != null) {
                Config.SPEC.save();
                minecraft.setScreen(parent);
        }
    }
}
