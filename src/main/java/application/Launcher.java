package application;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class Launcher {
    private static final String[] JAVAFX_MODULES = {"base", "graphics", "controls", "media"};

    private Launcher() {
    }

    public static void main(String[] args) throws Exception {
        Path moduleDirectory = Files.createTempDirectory("tower-javafx-");
        moduleDirectory.toFile().deleteOnExit();
        for (String module : JAVAFX_MODULES) {
            extractModule(moduleDirectory, "javafx-" + module + ".jar");
        }

        boolean windows = System.getProperty("os.name").startsWith("Windows");
        Path java = Path.of(System.getProperty("java.home"), "bin", windows ? "java.exe" : "java");
        Path gameJar = Path.of(Launcher.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        List<String> command = new ArrayList<>();
        Collections.addAll(command, java.toString(),
                "--module-path", moduleDirectory.toString(),
                "--add-modules", "javafx.controls,javafx.graphics,javafx.media",
                "--enable-native-access=javafx.graphics,javafx.media",
                "-cp", gameJar.toString(), "application.Main");
        Collections.addAll(command, args);

        // JavaFX needs real JAR files on the module path to load its native libraries.
        Process game = new ProcessBuilder(command).inheritIO().start();
        System.exit(game.waitFor());
    }

    private static void extractModule(Path moduleDirectory, String filename) throws IOException {
        Path target = moduleDirectory.resolve(filename);
        target.toFile().deleteOnExit();
        try (InputStream source = Launcher.class.getResourceAsStream("/META-INF/javafx/" + filename)) {
            if (source == null) {
                throw new IOException("Missing bundled JavaFX module: " + filename);
            }
            Files.copy(source, target);
        }
    }
}
