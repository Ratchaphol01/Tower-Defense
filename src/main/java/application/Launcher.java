package application;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Starts the game from the self-contained JAR. It extracts the bundled JavaFX modules so a separate
 * JVM can load their native libraries from real files. The launcher waits for that operating system
 * process. {@link Main} runs the JavaFX application inside the child JVM.
 */
public final class Launcher {
    /** Module names used to locate the four bundled JavaFX JARs. */
    private static final String[] JAVAFX_MODULES = {"base", "graphics", "controls", "media"};

    /**
     * Prevents creation of a launcher instance. Startup is performed by the static entry point.
     */
    private Launcher() {
    }

    /**
     * Extracts the modules to a temporary directory and starts {@link Main} with
     * {@link ProcessBuilder}. The child inherits standard input, output and error. The launcher
     * waits for the child and exits with its exit code. Temporary files are registered for deletion
     * on launcher exit.
     *
     * @param args arguments forwarded unchanged to the JavaFX application
     * @throws Exception if module extraction, JAR location, process startup or waiting fails
     */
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

    /**
     * Copies one bundled module resource to a file and registers it for deletion on launcher exit.
     *
     * @param moduleDirectory temporary directory that will hold the module
     * @param filename bundled JAR filename
     * @throws IOException if the resource is missing or the file cannot be copied
     */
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
