package application;

import controller.GameController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ui.MainMenu;
import utils.SoundManager;

public class Main extends Application {
    private static final int WIDTH = 1280;
    private static final int HEIGHT = 720;
    private final SoundManager sound = new SoundManager();
    private Scene scene;
    private MainMenu mainMenu;
    private GameController controller;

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

    @Override
    public void stop() {
        stopCurrentGame();
        sound.close();
    }

    private void startNewGame() {
        stopCurrentGame();
        controller = new GameController(this::startNewGame, this::showMainMenu, sound);
        scene.setRoot(controller.getGameScreen().getRoot());
        sound.playGameMusic();
        controller.start();
    }

    private void showMainMenu() {
        stopCurrentGame();
        scene.setRoot(mainMenu);
        sound.playMenuMusic();
    }

    private void stopCurrentGame() {
        if (controller != null) {
            controller.close();
            controller = null;
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
