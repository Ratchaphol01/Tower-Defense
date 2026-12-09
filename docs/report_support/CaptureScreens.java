package controller;

import java.nio.file.Path;
import java.util.List;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.event.Event;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javax.imageio.ImageIO;
import enemy.Enemy;
import logic.WaveManager;
import ui.MainMenu;
import utils.SoundManager;

class CaptureScreens {
    private static Path output;

    public static void main(String[] args) {
        output = Path.of(args[0]);
        Platform.startup(() -> {
            try {
                run();
                System.out.println("Captured all current JavaFX views offscreen.");
                System.exit(0);
            } catch (Throwable error) {
                error.printStackTrace();
                System.exit(1);
            }
        });
    }

    private static void run() throws Exception {
        try (var sound = new SoundManager()) {
            sound.setEffectsVolume(0);
            var menu = new MainMenu(() -> {}, () -> {}, sound);
            new Scene(menu, 1280, 720);
            capture(menu, "menu");
            button(menu, "HOW TO PLAY").fire();
            capture(menu, "instructions");
            menu = new MainMenu(() -> {}, () -> {}, sound);
            new Scene(menu, 1280, 720);
            menu.applyCss();
            button(menu, "SETTINGS").fire();
            capture(menu, "settings");
            sound.setEffectsVolume(0);

            var game = new GameController(() -> {}, () -> {}, sound);
            var view = game.getGameScreen();
            var root = view.getRoot();
            new Scene(root, 1280, 720);
            capture(root, "battlefield");
            var first = pad(view, 0);
            button(root, "ARCHER\n100 GOLD").fire();
            fire(first, MouseEvent.MOUSE_ENTERED);
            capture(root, "placement-valid");
            fire(first, MouseEvent.MOUSE_CLICKED);
            capture(root, "inspection");
            button(root, "ARCHER\n100 GOLD").fire();
            capture(root, "placement-invalid");
            fire(first, MouseEvent.MOUSE_CLICKED);
            button(root, "UPGRADE").fire();
            button(root, "START WAVE").fire();
            for (int i = 0; i < 30; i++) {
                game.update(0.1);
            }
            capture(root, "combat");
            button(root, "PAUSE").fire();
            capture(root, "pause");
            button(root, "SETTINGS").fire();
            capture(root, "pause-settings");
            game.close();

            var victory = new GameController(() -> {}, () -> {}, sound);
            new Scene(victory.getGameScreen().getRoot(), 1280, 720);
            for (int wave = 1; wave <= WaveManager.getTotalWaves(); wave++) {
                victory.startWave();
                WaveManager waves = field(victory, "waveManager");
                for (int frame = 0; frame < 100 && waves.isWaveActive(); frame++) {
                    victory.update(0.8);
                    List<Enemy> enemies = field(victory, "enemies");
                    for (Enemy enemy : enemies) {
                        enemy.takeDamage(enemy.getHp());
                    }
                }
            }
            requireState(victory, "VICTORY");
            capture(victory.getGameScreen().getRoot(), "victory");
            victory.close();

            var defeat = new GameController(() -> {}, () -> {}, sound);
            new Scene(defeat.getGameScreen().getRoot(), 1280, 720);
            for (int wave = 0; wave < 2; wave++) {
                defeat.startWave();
                WaveManager waves = field(defeat, "waveManager");
                for (int frame = 0; frame < 500 && waves.isWaveActive(); frame++) {
                    defeat.update(0.8);
                }
            }
            requireState(defeat, "DEFEAT");
            capture(defeat.getGameScreen().getRoot(), "defeat");
            defeat.close();
        }
    }

    private static void requireState(GameController game, String state) throws Exception {
        if (!field(game, "state").toString().equals(state)) {
            throw new AssertionError("Expected " + state);
        }
    }

    private static <T> T field(Object object, String name) throws Exception {
        var field = object.getClass().getDeclaredField(name);
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        T value = (T) field.get(object);
        return value;
    }

    private static Node pad(Object screen, int index) throws Exception {
        Pane map = field(screen, "map");
        return ((Pane) map.getChildren().get(1)).getChildren().get(index);
    }

    private static Button button(Region root, String label) {
        return root.lookupAll(".button").stream().map(Button.class::cast)
                .filter(button -> button.getText().equals(label) && !button.isDisabled())
                .findFirst().orElseThrow(() -> new AssertionError(label));
    }

    private static void fire(Node node, javafx.event.EventType<MouseEvent> type) {
        Event.fireEvent(node, new MouseEvent(type, 0, 0, 0, 0, MouseButton.PRIMARY, 1,
                false, false, false, false, false, false, false, false, false, true, null));
    }

    private static void capture(Region root, String name) throws Exception {
        root.resize(1280, 720);
        root.applyCss();
        root.layout();
        ImageIO.write(SwingFXUtils.fromFXImage(root.snapshot(null, null), null),
                "png", output.resolve(name + ".png").toFile());
    }
}
