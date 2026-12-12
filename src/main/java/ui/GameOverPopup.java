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

/**
 * Builds the victory or defeat panel shown by {@link GameScreen}. It extends {@link StackPane} to
 * layer artwork behind session statistics and navigation buttons. Its banner and panel helpers are
 * also used for the pause menu.
 */
final class GameOverPopup extends StackPane {
    /** Relative directory of panel and banner artwork. */
    private static final String POPUP_ASSETS = "ui/popups/";
    /** Text color used on the victory panel. */
    private static final Color VICTORY_TEXT = Color.web("#352619");
    /** Text color used on the defeat panel and banner labels. */
    private static final Color DEFEAT_TEXT = Color.web("#FFF0CA");

    /**
     * Builds the result banner, applicable statistics and supplied buttons. Remaining base HP is
     * shown on victory.
     *
     * @param victory whether to use the victory artwork and statistics
     * @param wave last wave started
     * @param baseHp remaining health of the base
     * @param gold remaining gold balance
     * @param replay button for starting another game
     * @param menu button for returning to the main menu
     */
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

    //Label มีทั้งข้อความและ graphic ได้ ตรงนี้ setGraphic(...)
    // เอา ImageView จาก AssetLoader มาใส่ แล้ว GRAPHIC_ONLY สั่งให้แสดงเฉพาะรูปแบนเนอร์
    // ดังนั้นคำว่า VICTORY ที่เห็นบนจอจึงมาจากตัวรูป ส่วนค่า width กำหนดความกว้าง และส่งความสูงเป็น 0 เพื่อให้
    // JavaFX คำนวณความสูงตามสัดส่วนภาพ
    /**
     * Creates an artwork banner with a text label for the title.
     *
     * @param title label text identifying the banner
     * @param filename banner image filename
     * @param width display width in JavaFX units
     * @return graphic-only label containing the banner artwork
     */
    static Label banner(String title, String filename, double width) {
        Label banner = GameScreen.pixelLabel(title, 20, DEFEAT_TEXT);
        banner.setGraphic(AssetLoader.imageView(POPUP_ASSETS + filename, width, 0));
        banner.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        return banner;
    }

    //- new HBox(14, replay, menu) วางปุ่มเรียงกันโดยเว้นระยะ 14 พิกเซล ปุ่มทั้งสองถูกส่งเข้ามาจากโค้ดฝั่งเกม คลาสนี้เอาปุ่มมาจัดวาง
    //- new VBox(24, title, stats, buttons) เรียงหัวข้อ สถิติ และแถวปุ่มจากบนลงล่าง โดยเว้นระยะ 24 พิกเซลระหว่างแต่ละส่วน
    //- setPanel(this, ...) ส่ง popup ตัวที่กำลังสร้าง เข้าไป เพราะ this เป็น GameOverPopup และ GameOverPopup สืบทอดจาก
    // StackPane จึงส่งให้พารามิเตอร์ StackPane panel ได้
    /**
     * Replaces the panel contents with an input-transparent background and centered body.
     *
     * @param panel container to populate
     * @param filename panel background image filename
     * @param width background display width
     * @param body content placed over the background
     */
    static void setPanel(StackPane panel, String filename, double width, VBox body) {
        ImageView artwork = AssetLoader.imageView(POPUP_ASSETS + filename, width, 0);
        artwork.setMouseTransparent(true);
        body.setAlignment(Pos.CENTER);
        panel.setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
        panel.getChildren().setAll(artwork, body);
    }

    //stat("REMAINING GOLD", 120, textColor)
    /**
     * Presents a result statistic as a centered label and value.
     *
     * @param caption statistic name
     * @param value integer value to display
     * @param color text color
     * @return row for the statistic
     */
    private HBox stat(String caption, int value, Color color) {
        HBox row = new HBox(15, GameScreen.pixelLabel(caption, 12, color),
                GameScreen.pixelLabel(Integer.toString(value), 15, color));
        row.setAlignment(Pos.CENTER);
        return row;
    }
}
