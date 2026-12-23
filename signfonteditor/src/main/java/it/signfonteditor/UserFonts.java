package it.signfonteditor;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.*;
import net.minecraft.server.packs.repository.*;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.AddPackFindersEvent;

/** Legge i .ttf dell'utente e ne ricava un resource pack generato. */
public class UserFonts {
    public static final String NAMESPACE = "signfonteditor_user";
    // id del font -> nome del file
    private static final Map<String, String> FONTS = new LinkedHashMap<>();

    public static List<String> ids() {
        return List.copyOf(FONTS.keySet());
    }

    public static String label(String id) {
        return FONTS.getOrDefault(id, id);
    }

    public static void addPack(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) return;
        event.addRepositorySource(consumer -> {
            Path pack = FMLPaths.GAMEDIR.get().resolve("signfonteditor-cache");
            try {
                generate(pack);
            } catch (IOException e) {
                System.err.println("[SignFontEditor] Errore nella lettura dei font: " + e);
                return;
            }
            PackLocationInfo info = new PackLocationInfo("signfonteditor_fonts",
                    Component.literal("Font di SignFont Editor"), PackSource.BUILT_IN, Optional.empty());
            Pack.ResourcesSupplier supplier = new Pack.ResourcesSupplier() {
                @Override
                public PackResources openPrimary(PackLocationInfo location) {
                    return new PathPackResources(location, pack);
                }

                @Override
                public PackResources openFull(PackLocationInfo location, Pack.Metadata metadata) {
                    return openPrimary(location);
                }
            };
            Pack result = Pack.readMetaAndCreate(info, supplier, PackType.CLIENT_RESOURCES,
                    new PackSelectionConfig(true, Pack.Position.TOP, false));
            if (result != null) consumer.accept(result);
        });
    }

    private static void generate(Path pack) throws IOException {
        Path source = FMLPaths.GAMEDIR.get().resolve("resourcepacks").resolve("SignFontEditor-Font");
        Path target = pack.resolve("assets").resolve(NAMESPACE).resolve("font");
        Files.createDirectories(source);
        Files.createDirectories(target);
        Files.writeString(pack.resolve("pack.mcmeta"),
                "{\"pack\":{\"pack_format\":34,\"description\":\"SignFont Editor\"}}");
        try (DirectoryStream<Path> old = Files.newDirectoryStream(target)) {
            for (Path file : old) Files.delete(file);
        }
        FONTS.clear();
        List<Path> files;
        try (var stream = Files.list(source)) {
            files = stream.filter(p -> p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".ttf"))
                    .sorted().toList();
        }
        for (Path file : files) {
            String fileName = file.getFileName().toString();
            String name = fileName.substring(0, fileName.length() - 4);
            String safe = name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_]", "_");
            while (FONTS.containsKey(NAMESPACE + ":" + safe)) safe += "_";
            Files.copy(file, target.resolve(safe + ".ttf"), StandardCopyOption.REPLACE_EXISTING);
            Files.writeString(target.resolve(safe + ".json"), """
                    {"providers":[
                    {"type":"ttf","file":"%s:%s.ttf","size":11.0,"oversample":4.0,"shift":[0.0,0.0]},
                    {"type":"reference","id":"minecraft:default"}]}
                    """.formatted(NAMESPACE, safe));
            FONTS.put(NAMESPACE + ":" + safe, name);
        }
    }
}
