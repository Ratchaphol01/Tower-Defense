package ui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import utils.AssetLoader;

final class GameOverPopup extends StackPane {
    private static final String POPUP_ASSETS = "ui/popups/";
    private static final Color VICTORY_TEXT = Color.web("#352619");
    private static final Color DEFEAT_TEXT = Color.web("#FFF0CA");

    GameOverPopup(boolean victory, int wave, int baseHp, int gold, Button replay, Button menu) {
        String result = victory ? "victory" : "defeat";
        Color textColor = victory ? VICTORY_TEXT : DEFEAT_TEXT;
        Label title = banner(victory ? "VICTORY" : "DEFEAT", result + "_banner.png", 290);
        VBox stats = new VBox(13);
        stats.setAlignment(Pos.CENTER);
        stats.getChildren().add(stat(victory ? "COMPLETED WAVES" : "REACHED WAVE", wave, textColor));
        if (victory) {
            stats.getChildren().add(stat("REMAINING BASE HP", baseHp, textColor));
        }
        stats.getChildren().add(stat("REMAINING GOLD", gold, textColor));

        HBox buttons = new HBox(14, replay, menu);
        buttons.setAlignment(Pos.CENTER);
        VBox body = new VBox(24, title, stats, buttons);
        setPanel(this, result + "_panel.png", 560, body);
    }

    static Label banner(String title, String filename, double width) {
        Label banner = GameScreen.pixelLabel(title, 20, DEFEAT_TEXT);
        banner.setGraphic(AssetLoader.imageView(POPUP_ASSETS + filename, width, 0));
        banner.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        return banner;
    }

    static void setPanel(StackPane panel, String filename, double width, VBox body) {
        ImageView artwork = AssetLoader.imageView(POPUP_ASSETS + filename, width, 0);
        artwork.setMouseTransparent(true);
        body.setAlignment(Pos.CENTER);
        panel.setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
        panel.getChildren().setAll(artwork, body);
    }

    private HBox stat(String caption, int value, Color color) {
        HBox row = new HBox(15, GameScreen.pixelLabel(caption, 12, color),
                GameScreen.pixelLabel(Integer.toString(value), 15, color));
        row.setAlignment(Pos.CENTER);
        return row;
    }
}
