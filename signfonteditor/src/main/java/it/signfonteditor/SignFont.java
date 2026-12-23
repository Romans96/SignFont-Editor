package it.signfonteditor;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.fml.event.config.ModConfigEvent;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayList;
import java.util.List;

@Mod(value = "signfonteditor", dist = Dist.CLIENT)
public class SignFont {
    private static final KeyMapping BIGGER = key("bigger", GLFW.GLFW_KEY_PAGE_UP);
    private static final KeyMapping SMALLER = key("smaller", GLFW.GLFW_KEY_PAGE_DOWN);
    private static final KeyMapping MENU = key("menu", GLFW.GLFW_KEY_END);
    private static final KeyMapping NEXT_FONT = key("next_font", InputConstants.UNKNOWN.getValue());

    private static KeyMapping key(String name, int code) {
        return new KeyMapping("key.signfonteditor." + name, InputConstants.Type.KEYSYM, code, "key.categories.signfonteditor");
    }

    public SignFont(IEventBus bus, ModContainer container) {
        bus.addListener(UserFonts::addPack);
        NeoForge.EVENT_BUS.addListener(SignFont::commands);
        container.registerConfig(ModConfig.Type.CLIENT, Config.SPEC);

        bus.addListener((ModConfigEvent.Loading event) -> {
            if (event.getConfig().getSpec() == Config.SPEC) {
                System.out.println("[SignFontEditor] Config Loaded correctly!");
            }
        });

        container.registerExtensionPoint(
            IConfigScreenFactory.class,
            (c, parent) -> new SettingsScreen(parent)
        );

        bus.addListener((RegisterKeyMappingsEvent e) -> {
            e.register(BIGGER);
            e.register(SMALLER);
            e.register(MENU);
            e.register(NEXT_FONT);
        });

        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> {
            while (BIGGER.consumeClick()) resize(0.1);
            while (SMALLER.consumeClick()) resize(-0.1);

            while (MENU.consumeClick()) {
                Minecraft.getInstance().setScreen(new SettingsScreen(null));
            }

            while (NEXT_FONT.consumeClick()) nextFont();
        });
    }

    private static void commands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("signfonteditor")
                .then(Commands.literal("config").then(Commands.literal("reload").executes(context -> {
                    Minecraft mc = Minecraft.getInstance();
                    mc.reloadResourcePacks().thenRun(() -> mc.execute(() -> {
                        if (mc.player != null) mc.player.displayClientMessage(
                                Component.literal("Font trovati: " + UserFonts.ids().size()), false);
                    }));
                    return 1;
                }))));
    }

    private static void resize(double step) {
        Config.SCALE.set(Math.clamp(Math.round((Config.SCALE.get() + step) * 10) / 10.0, 0.5, 2.0));
        Config.SPEC.save();
    }

    private static void nextFont() {
        List<String> fonts = new ArrayList<>(List.of("minecraft:default", "minecraft:uniform",
                "minecraft:alt", "minecraft:illageralt"));
        fonts.addAll(UserFonts.ids());

        String next = fonts.get((fonts.indexOf(Config.FONT.get()) + 1) % fonts.size());
        Config.FONT.set(next);
        Config.SPEC.save();

        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.displayClientMessage(Component.literal("Font: " + UserFonts.label(next)), true);
        }
    }
}
