package ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.skin.SliderSkin;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import utils.AssetLoader;
import utils.SoundManager;
import utils.SoundManager.Effect;

/**
 * Shows navigation, gameplay instructions and audio settings before a session begins. It extends
 * {@link StackPane} to layer the menu and its popup over a background. It delegates game startup
 * and exit through callbacks and shares its volume controls with the pause menu.
 */
public final class MainMenu extends StackPane {
    /** Relative directory for main menu artwork. */
    private static final String MENU_ASSETS = "ui/main_menu/";
    /** Relative directory for menu button states. */
    private static final String BUTTON_ASSETS = MENU_ASSETS + "buttons/";
    /** Relative directory for popup artwork. */
    private static final String POPUP_ASSETS = "ui/popups/";
    /** Relative directory for control icons. */
    private static final String ICON_ASSETS = "ui/icons/";
    /** Base appearance shared by menu buttons. */
    private static final String BUTTON_STYLE =
            "-fx-background-color: transparent; -fx-border-width: 0; -fx-padding: 0; -fx-opacity: 1;";
    /** Border added when keyboard focus is visible. */
    private static final String FOCUS_STYLE =
            "-fx-border-color: #fff0ca; -fx-border-width: 2; -fx-border-insets: -4;";
    /** Appearance of the volume slider thumb. */
    private static final String THUMB_STYLE =
            "-fx-background-color: #35281b, #dca343, #ffd77d; -fx-background-insets: 0, 2, 4;"
                    + "-fx-background-radius: 0; -fx-padding: 11 8;";
    /** Fixed menu button width in JavaFX units. */
    private static final double BUTTON_WIDTH = 248;
    /** Fixed menu button height in JavaFX units. */
    private static final double BUTTON_HEIGHT = 71;
    /** Display width of the slider artwork. */
    private static final double SLIDER_WIDTH = 300;
    /** Text color used by menu labels and buttons. */
    private static final Color CREAM = Color.web("#fff0ca");
    /** Family name of the bundled pixel font. */
    private static final String PIXEL_FONT = Font.loadFont(MainMenu.class.getResource("/assets/fonts/PressStart2P-Regular.ttf").toExternalForm(), 16).getFamily();

    /** Shared audio settings and playback manager. */
    private final SoundManager sound;
    /** Menu artwork cropped to fit the view. */
    private final ImageView background = AssetLoader.imageView(MENU_ASSETS + "background.png", 0, 0);
    /** Menu button artwork for the default state. */
    private final Image normal = AssetLoader.loadImage(BUTTON_ASSETS + "button_normal.png");
    /** Menu button artwork while pointed at. */
    private final Image hover = AssetLoader.loadImage(BUTTON_ASSETS + "button_hover.png");
    /** Menu button artwork while armed. */
    private final Image pressed = AssetLoader.loadImage(BUTTON_ASSETS + "button_pressed.png");
    /** Menu button artwork when interaction is disabled. */
    private final Image disabled = AssetLoader.loadImage(BUTTON_ASSETS + "button_disabled.png");
    /** Main navigation content disabled while a popup is open. */
    private final VBox menu;
    /** Popup layer above the navigation controls. */
    private final StackPane overlay = new StackPane();

    /**
     * Builds the main menu, wiring the buttons to navigation callbacks or local popups.
     *
     * @param startNewGame action invoked by New Game
     * @param exit action invoked by Exit
     * @param sound shared manager for button sounds and audio settings
     */
    public MainMenu(Runnable startNewGame, Runnable exit, SoundManager sound) {
        this.sound = sound;
        background.setManaged(false);
        background.setMouseTransparent(true);
        setStyle("-fx-background-color: transparent;");

        ImageView logo = AssetLoader.imageView(MENU_ASSETS + "game_logo.png", 470, 0);
        logo.setAccessibleText("Tower Defense");
        logo.setMouseTransparent(true);

        Button newGame = createMenuButton("NEW GAME");
        newGame.setDefaultButton(true);
        // | ตรงนี้จะมี codeอยู่ด้านล่างจะsetว่าถ้ามาคลิกจะมี effect
        // V
        setButtonAction(newGame, startNewGame);
        Button howToPlay = createMenuButton("HOW TO PLAY");
        //showInstructions code อยู่ข้างล่าง showSettings ด้วย
        setButtonAction(howToPlay, () -> showInstructions(howToPlay));
        Button settings = createMenuButton("SETTINGS");
        setButtonAction(settings, () -> showSettings(settings));
        Button exitButton = createMenuButton("EXIT");
        setButtonAction(exitButton, exit);

        VBox buttons = new VBox(12, newGame, howToPlay, settings, exitButton);
        buttons.setAlignment(Pos.CENTER);
        menu = new VBox(25, logo, buttons);
        menu.setAlignment(Pos.TOP_CENTER);
        menu.setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
        StackPane.setAlignment(menu, Pos.TOP_CENTER);
        StackPane.setMargin(menu, new Insets(54, 0, 0, 0));

        overlay.setStyle("-fx-background-color: rgba(10, 9, 13, 0.64);");
        overlay.setVisible(false);
        getChildren().addAll(background, menu, overlay);
    }

    /**
     * Lays out the menu normally and crops the background around its center to fill the available
     * space without stretching.
     */
    @Override
    protected void layoutChildren() {
        super.layoutChildren();
        double width = getWidth();
        double height = getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }

        // Crop to the window's aspect ratio so the background fills the scene without stretching.
        Image image = background.getImage();
        double scale = Math.max(width / image.getWidth(), height / image.getHeight());
        double cropWidth = width / scale;
        double cropHeight = height / scale;
        background.setViewport(new Rectangle2D((image.getWidth() - cropWidth) / 2,
                (image.getHeight() - cropHeight) / 2, cropWidth, cropHeight));
        background.setFitWidth(width);
        background.setFitHeight(height);
    }

    /**
     * Configures a fixed-size menu button and listens for state changes to refresh its artwork.
     *
     * @param text button caption
     * @return the styled menu button
     */
    private Button createMenuButton(String text) {
        ImageView texture = AssetLoader.imageView(BUTTON_ASSETS + "button_normal.png", BUTTON_WIDTH, BUTTON_HEIGHT);
        Button button = createButton(text, texture);
        button.setMinSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        button.setPrefSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        button.setMaxSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        button.setFont(Font.font(PIXEL_FONT, 18));
        button.setTextFill(CREAM);
        button.hoverProperty().addListener(observable -> updateButtonTexture(button, texture));
        button.armedProperty().addListener(observable -> updateButtonTexture(button, texture));
        button.disabledProperty().addListener(observable -> updateButtonTexture(button, texture));
        return button;
    }

    /**
     * Creates a centered control with an input-transparent graphic and visible keyboard focus.
     *
     * @param text button text
     * @param image artwork shown with the text
     * @return the base button used by the menu and its popups
     */
    private Button createButton(String text, ImageView image) {
        image.setMouseTransparent(true);
        Button button = new Button(text, image);
        button.setContentDisplay(ContentDisplay.CENTER);
        button.setAlignment(Pos.CENTER);
        button.setStyle(BUTTON_STYLE);
        button.setCursor(Cursor.HAND);
        button.focusVisibleProperty().addListener((observable, before, focused) ->
                button.setStyle(focused ? BUTTON_STYLE + FOCUS_STYLE : BUTTON_STYLE));
        return button;
    }

    /**
     * Connects a button action so it plays the click sound before running the callback.
     *
     * @param button control to wire
     * @param action operation to run on activation
     */
    private void setButtonAction(Button button, Runnable action) {
        button.setOnAction(event -> {
            sound.playEffect(Effect.CLICK);
            action.run();
        });
    }

    /**
     * Applies disabled, pressed, hovered or normal artwork in that order of priority.
     *
     * @param button control whose state is inspected
     * @param texture view whose image is updated
     */
    private void updateButtonTexture(Button button, ImageView texture) {
        if (button.isDisabled()) {
            texture.setImage(disabled);
        } else if (button.isArmed()) {
            texture.setImage(pressed);
        } else if (button.isHover()) {
            texture.setImage(hover);
        } else {
            texture.setImage(normal);
        }
    }

    /**
     * Opens the instructions popup with placement, upgrade, wave and outcome rules.
     *
     * @param opener button that receives focus on dismissal
     */
    private void showInstructions(Button opener) {
        VBox instructions = new VBox(12,
                instruction("Choose a hero in the Hero Shop, then click an empty platform to deploy them."),
                instruction("Select a deployed hero. In Hero Info, choose Upgrade to spend gold and improve them."),
                instruction("Click Start Wave when ready. Defeat enemies to earn gold."),
                instruction("Stop enemies before they reach the base. Each enemy that gets through costs base HP."),
                instruction("Clear all five waves to win. You lose if the base reaches 0 HP."));
        instructions.setMaxWidth(470);
        showPopup("How to Play", "how_to_play_banner.png", instructions, 682, opener);
    }

    /**
     * Creates one wrapped instruction line at the popup's text size.
     *
     * @param text instruction to display
     * @return label ready to add to the instructions
     */
    private Label instruction(String text) {
        Label label = pixelLabel(text, 13);
        label.setWrapText(true);
        label.setLineSpacing(4);
        label.setMaxWidth(Double.MAX_VALUE);
        return label;
    }

    /**
     * Opens a popup with controls linked to the shared audio manager.
     *
     * @param opener button that receives focus on dismissal
     */
    private void showSettings(Button opener) {
        showPopup("Settings", "settings_banner.png", createSettingsControls(sound), 554, opener);
    }

    /**
     * Builds music and effect sliders initialized from the audio manager. Slider changes apply
     * immediately in both menu and pause settings.
     *
     * @param sound manager that supplies and receives the volume values
     * @return the settings control group
     */
    static VBox createSettingsControls(SoundManager sound) {
        Slider music = createVolumeSlider("Music Volume", sound.getMusicVolume());
        music.valueProperty().addListener((observable, before, volume) -> sound.setMusicVolume(volume.doubleValue()));
        Slider effects = createVolumeSlider("Sound Effects Volume", sound.getEffectsVolume());
        effects.valueProperty().addListener((observable, before, volume) -> sound.setEffectsVolume(volume.doubleValue()));

        VBox controls = new VBox(19, volumeControl("Music Volume", "music.png", music),
                volumeControl("Sound Effects Volume", "sound_on.png", effects));
        controls.setAlignment(Pos.CENTER);
        controls.setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
        return controls;
    }

    /**
     * Configures a standard slider over the range zero to one with a styled thumb and an accessible
     * name.
     *
     * @param name accessible control name
     * @param volume initial slider value
     * @return slider ready for its volume row
     */
    private static Slider createVolumeSlider(String name, double volume) {
        Slider slider = new Slider(0, 1, volume);
        slider.setBlockIncrement(0.05);
        slider.setAccessibleText(name);
        slider.setMaxWidth(SLIDER_WIDTH - 14);
        slider.setSkin(new SliderSkin(slider));

        // Keep the standard slider behavior and let the supplied artwork show through its track.
        slider.lookup(".track").setStyle("-fx-background-color: transparent; -fx-padding: 16 0;");
        Node thumb = slider.lookup(".thumb");
        thumb.setStyle(THUMB_STYLE);
        slider.focusVisibleProperty().addListener((observable, before, focused) ->
                thumb.setStyle(focused ? THUMB_STYLE + FOCUS_STYLE : THUMB_STYLE));
        return slider;
    }

    /**
     * Combines a label, icon and artwork track with the slider.
     *
     * @param heading visible label text
     * @param icon icon image filename
     * @param slider control associated with the label
     * @return the complete volume row
     */
    private static HBox volumeControl(String heading, String icon, Slider slider) {
        Label label = pixelLabel(heading, 13);
        label.setLabelFor(slider);
        ImageView track = AssetLoader.imageView("ui/additional/bar.png", SLIDER_WIDTH, 0);
        track.setMouseTransparent(true);
        StackPane sliderTrack = new StackPane(track, slider);
        VBox fields = new VBox(5, label, sliderTrack);
        HBox row = new HBox(15, AssetLoader.imageView(ICON_ASSETS + icon, 37, 37), fields);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /**
     * Creates cream-colored text using the game's pixel font.
     *
     * @param text label content
     * @param size font size
     * @return styled label
     */
    private static Label pixelLabel(String text, double size) {
        Label label = new Label(text);
        label.setFont(Font.font(PIXEL_FONT, size));
        label.setTextFill(CREAM);
        return label;
    }

    /**
     * Displays a popup above the disabled menu, focuses its close button and wires Escape to
     * dismiss it.
     *
     * @param heading popup title used for accessibility
     * @param banner banner artwork filename
     * @param content popup body controls or instructions
     * @param width panel artwork width
     * @param opener button that receives focus when the popup closes
     */
    private void showPopup(String heading, String banner, VBox content, double width, Button opener) {
        ImageView panelImage = AssetLoader.imageView(POPUP_ASSETS + "pause_panel.png", width, 0);
        panelImage.setMouseTransparent(true);
        Label title = pixelLabel(heading, 20);
        title.setGraphic(AssetLoader.imageView(POPUP_ASSETS + banner, width * 0.47, 0));
        title.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);

        VBox body = new VBox(22, title, content);
        body.setAlignment(Pos.TOP_CENTER);
        body.setPadding(new Insets(47, 64, 40, 64));

        Button close = createButton("", AssetLoader.imageView(ICON_ASSETS + "close.png", 30, 30));
        close.setAccessibleText("Close " + heading);
        setButtonAction(close, () -> closePopup(opener));
        StackPane.setAlignment(close, Pos.TOP_RIGHT);
        StackPane.setMargin(close, new Insets(34, 34, 0, 0));

        StackPane panel = new StackPane(panelImage, body, close);
        panel.setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
        overlay.getChildren().setAll(panel);
        overlay.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                closePopup(opener);
                event.consume();
            }
        });
        menu.setDisable(true);
        overlay.setVisible(true);
        close.requestFocus();
    }

    /**
     * Hides and clears the popup, re-enables the menu and returns focus.
     *
     * @param opener menu button originally used to open the popup
     */
    private void closePopup(Button opener) {
        overlay.setVisible(false);
        overlay.getChildren().clear();
        overlay.setOnKeyPressed(null);
        menu.setDisable(false);
        opener.requestFocus();
    }
}
