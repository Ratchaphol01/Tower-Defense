package application;

import controller.GameController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ui.MainMenu;
import utils.SoundManager;

/**
 * Owns the JavaFX stage, the shared audio manager and the current game session. It replaces the
 * root of a single scene when moving between the menu and gameplay, and creates a fresh
 * {@link GameController} for each new game or restart. JavaFX calls the lifecycle methods on its
 * Application Thread.
 */
public class Main extends Application {
    /** Initial scene width in JavaFX layout units. */
    private static final int WIDTH = 1280;
    /** Initial scene height in JavaFX layout units. */
    private static final int HEIGHT = 720;
    /** Audio manager shared by the menu and every game session. */
    private final SoundManager sound = new SoundManager();
    /** Single scene whose root changes during navigation. */
    private Scene scene;
    /** Menu view kept for reuse after a session ends. */
    private MainMenu mainMenu;
    /** Current session controller, or {@code null} when no session is active. */
    private GameController controller;

    /**
     * Builds the main menu, displays the fixed-size game window, starts menu music and arranges
     * session cleanup when the stage is hidden.
     *
     * @param stage primary stage supplied by JavaFX
     */
    @Override
    public void start(Stage stage) {
        mainMenu = new MainMenu(this::startNewGame, stage::close, sound);
        scene = new Scene(mainMenu, WIDTH, HEIGHT);

        stage.setTitle("Tower Defense");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.setOnHidden(event -> stopCurrentGame());
        stage.show();
        sound.playMenuMusic();
    }

    /**
     * Closes the current session and releases shared audio resources when JavaFX shuts down.
     */
    @Override
    public void stop() {
        stopCurrentGame();
        sound.close();
    }

    /**
     * Handles New Game, Restart and replay. Closes the old session, installs a fresh game screen,
     * selects battle music and starts the new timer. The existing scene and audio volume settings
     * are reused.
     */
    private void startNewGame() {
        stopCurrentGame();
        controller = new GameController(this::startNewGame, this::showMainMenu, sound);
        scene.setRoot(controller.getGameScreen().getRoot());
        sound.playGameMusic();
        controller.start();
    }

    /**
     * Closes the current session, restores the existing menu view and selects menu music.
     */
    private void showMainMenu() {
        stopCurrentGame();
        scene.setRoot(mainMenu);
        sound.playMenuMusic();
    }

    /**
     * Closes and drops the current controller when one exists.
     */
    private void stopCurrentGame() {
        if (controller != null) {
            controller.close();
            controller = null;
        }
    }

    /**
     * Hands control to the JavaFX runtime, which starts the application lifecycle.
     *
     * @param args command-line arguments passed to JavaFX
     */
    public static void main(String[] args) {
        launch(args);
    }
}
