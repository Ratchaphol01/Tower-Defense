package ui;

import controller.GameController;
import enemy.BossRobot;
import enemy.Enemy;
import enemy.TankRobot;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.DoubleBinding;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Cursor;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polyline;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import javafx.scene.transform.Scale;
import logic.GameMap;
import logic.Projectile;
import logic.Projectile.Type;
import logic.WaveManager;
import tower.Archer;
import tower.Gunner;
import tower.Hero;
import tower.Mage;
import ui.SpriteAnimation.Frame;
import utils.AssetLoader;
import utils.SoundManager;
import utils.SoundManager.Effect;

/**
 * Displays a session's battlefield, status display and hero shop. It extends {@link HBox} for the
 * main layout and exposes a separate root that layers modal panels over it. It delegates placement,
 * upgrades and round state to {@link GameController}. Sprite animation and projectiles respond to
 * the controller's frame updates on the JavaFX Application Thread.
 */
public final class GameScreen extends HBox {
    /** Relative image directory for the gameplay controls and panels. */
    private static final String GAMEPLAY = "ui/gameplay/";
    /** Relative image directory for UI icons. */
    private static final String ICONS = "ui/icons/";
    /** Relative image directory for shared button artwork. */
    private static final String BUTTONS = "ui/main_menu/buttons/";
    /** Controls whether route points and platform outlines are drawn. */
    private static final boolean SHOW_MAP_DEBUG = false;
    /** Spacing shared by the main game layout. */
    private static final double LAYOUT_GAP = 6;
    /** Artwork width used to scale status display controls. */
    private static final double HUD_REFERENCE_WIDTH = 790;
    /** Lower bound for the width of the shop sidebar. */
    private static final double MIN_SIDEBAR_WIDTH = 286;
    /** Fixed shop card width. */
    private static final double CARD_WIDTH = 216;
    /** Fixed shop card height. */
    private static final double CARD_HEIGHT = 64;

    // Battlefield sprite heights are multiples of a placement platform's height.
    /** Hero sprite height relative to the platform height. */
    private static final double HERO_HEIGHT_RATIO = 1.30;
    /** Normal robot sprite height relative to the platform height. */
    private static final double NORMAL_ENEMY_HEIGHT_RATIO = 1.00;
    /** Tank sprite height relative to the platform height. */
    private static final double TANK_ENEMY_HEIGHT_RATIO = 1.20;
    /** Boss sprite height relative to the platform height. */
    private static final double BOSS_ENEMY_HEIGHT_RATIO = 1.55;
    /** Width limit for shop portraits. */
    private static final double SHOP_SPRITE_WIDTH = 28;
    /** Height limit for shop portraits. */
    private static final double SHOP_SPRITE_HEIGHT = 33;
    /** Width limit for the inspected hero portrait. */
    private static final double INFO_SPRITE_WIDTH = 36;
    /** Height limit for the inspected hero portrait. */
    private static final double INFO_SPRITE_HEIGHT = 32;
    /** Bar width relative to the enemy sprite width. */
    private static final double HEALTH_BAR_WIDTH_RATIO = 0.75;
    /** Preferred bar height relative to the enemy sprite height. */
    private static final double HEALTH_BAR_HEIGHT_RATIO = 0.085;
    /** Minimum height of an enemy health bar. */
    private static final double HEALTH_BAR_MIN_HEIGHT = 6;
    /** Border thickness around the health fill. */
    private static final double HEALTH_BAR_INSET = 1.25;
    /** Space between a health bar and the top of its sprite. */
    private static final double HEALTH_BAR_GAP = 4;
    /** Seconds per hero attack frame. */
    private static final double ATTACK_FRAME_SECONDS = 0.08;
    /** Seconds per enemy movement frame. */
    private static final double WALK_FRAME_SECONDS = 0.125;
    /** Seconds per enemy death frame. */
    private static final double DEATH_FRAME_SECONDS = 0.11;
    /** Archer attack crop index that releases the visual arrow. */
    private static final int ARCHER_RELEASE_FRAME = 3;
    /** Gunner attack crop index that releases the explosive shot. */
    private static final int GUNNER_RELEASE_FRAME = 4;
    /** Mage attack crop index that releases the visual bolt. */
    private static final int MAGE_RELEASE_FRAME = 4;
    // Weapon locations within the cropped release poses.
    /** Arrow origin measured in source pixels inside the archer release crop. */
    private static final Point2D BOW_RELEASE = new Point2D(350, 245);
    /** Shot origin measured in source pixels inside the gunner release crop. */
    private static final Point2D GUN_BARREL = new Point2D(350, 215);
    /** Bolt origin measured in source pixels inside the mage release crop. */
    private static final Point2D MAGIC_RELEASE = new Point2D(490, 204);
    /** Idle crop index for the normal robot. */
    private static final int NORMAL_IDLE = 0;
    /** Idle crop index for the tank. */
    private static final int TANK_IDLE = 1;
    /** Idle crop index for the boss. */
    private static final int BOSS_IDLE = 2;

    /** Optional sprite sheet for the archer attack sequence. */
    private static final Image ARCHER_SHEET = AssetLoader.loadOptionalImage("Hero/Bow/archer_attack_sheet_3x2.png");
    /** Optional sprite sheet for the gunner attack sequence. */
    private static final Image GUNNER_SHEET = AssetLoader.loadOptionalImage("Hero/Cannon/cannon_attack_sheet_3x2.png");
    /** Optional sprite sheet for the mage attack sequence. */
    private static final Image MAGE_SHEET = AssetLoader.loadOptionalImage("Hero/Mage/Mage_action.png");
    /** Optional sprite sheet for the normal robot movement sequence. */
    private static final Image NORMAL_SHEET = AssetLoader.loadOptionalImage("enemies/Normal_Unit/robot_movement.png");
    /** Optional sprite sheet for the tank movement sequence. */
    private static final Image TANK_SHEET = AssetLoader.loadOptionalImage("enemies/Tank_Unit/tank_movement.png");
    /** Optional sprite sheet for the boss movement sequence. */
    private static final Image BOSS_SHEET = AssetLoader.loadOptionalImage("enemies/Boss_Unit/boss_movement.png");
    /** Optional sprite sheet for the normal robot death sequence. */
    private static final Image NORMAL_DEATH_SHEET = AssetLoader.loadOptionalImage("enemies/Normal_Unit/robot_death.png");
    /** Optional sprite sheet for the tank death sequence. */
    private static final Image TANK_DEATH_SHEET = AssetLoader.loadOptionalImage("enemies/Tank_Unit/tank_death.png");
    /** Optional sprite sheet for the boss death sequence. */
    private static final Image BOSS_DEATH_SHEET = AssetLoader.loadOptionalImage("enemies/Boss_Unit/boss_death.png");

    // Trimmed source frames in sheet order: x, y, width, height, and foot anchor within the crop.
    // The vertical anchor defaults to the bottom unless effects extend below the feet.
    /** Ordered crops and anchors for the archer attack sequence. */
    private static final Frame[] ARCHER_FRAMES = {
            new Frame(87, 80, 412, 769, 142),
            new Frame(600, 80, 389, 769, 120),
            new Frame(1104, 27, 392, 822, 113),
            new Frame(83, 861, 387, 843, 114),
            new Frame(574, 867, 422, 837, 120),
            new Frame(1086, 935, 345, 769, 112)
    };
    /** Ordered crops and anchors for the gunner attack sequence. */
    private static final Frame[] GUNNER_FRAMES = {
            new Frame(126, 186, 338, 677, 169),
            new Frame(548, 6, 446, 857, 265),
            new Frame(1090, 120, 436, 743, 221),
            new Frame(47, 998, 429, 723, 208),
            new Frame(526, 989, 507, 739, 250),
            new Frame(1047, 1046, 416, 682, 203)
    };
    /** Ordered crops and anchors for the mage attack sequence. */
    private static final Frame[] MAGE_FRAMES = {
            new Frame(176, 331, 511, 781, 260),
            new Frame(930, 177, 562, 935, 263),
            new Frame(1683, 247, 595, 866, 270),
            new Frame(145, 1151, 579, 1092, 267),
            new Frame(833, 1281, 680, 962, 278),
            new Frame(1622, 1461, 507, 782, 260)
    };
    /** Ordered crops and anchors for the normal robot movement sequence. */
    private static final Frame[] NORMAL_FRAMES = {
            new Frame(8, 54, 327, 787, 163.5),
            new Frame(388, 79, 253, 762, 134),
            new Frame(727, 35, 260, 806, 139),
            new Frame(20, 903, 302, 787, 154),
            new Frame(388, 928, 252, 762, 134),
            new Frame(725, 897, 264, 793, 147)
    };
    /** Ordered crops and anchors for the tank movement sequence. */
    private static final Frame[] TANK_FRAMES = {
            new Frame(101, 174, 391, 696, 197),
            new Frame(691, 178, 360, 692, 180),
            new Frame(1356, 181, 292, 689, 146),
            new Frame(113, 1174, 360, 696, 178),
            new Frame(695, 1179, 352, 691, 181),
            new Frame(1349, 1180, 289, 690, 142)
    };
    /** Ordered crops and anchors for the boss movement sequence. */
    private static final Frame[] BOSS_FRAMES = {
            new Frame(38, 40, 731, 516, 313),
            new Frame(788, 92, 638, 468, 256),
            new Frame(1466, 19, 499, 541, 249.5),
            new Frame(62, 587, 661, 520, 306),
            new Frame(818, 634, 604, 464, 253),
            new Frame(1466, 583, 413, 524, 237)
    };
    /** Ordered crops and anchors for the normal robot death sequence. */
    private static final Frame[] NORMAL_DEATH_FRAMES = {
            new Frame(87, 66, 406, 1040, 203),
            new Frame(703, 91, 336, 1015, 170),
            new Frame(1273, 43, 358, 1063, 176),
            new Frame(92, 1301, 397, 902, 198),
            new Frame(589, 2041, 565, 179, 234)
    };
    /** Ordered crops and anchors for the tank death sequence. */
    private static final Frame[] TANK_DEATH_FRAMES = {
            new Frame(100, 182, 396, 688, 195),
            new Frame(686, 105, 366, 764, 183),
            new Frame(1259, 103, 466, 767, 214),
            new Frame(69, 1180, 452, 689, 228),
            new Frame(660, 1547, 457, 351, 205)
    };
    /** Ordered crops and anchors for the boss death sequence. */
    private static final Frame[] BOSS_DEATH_FRAMES = {
            new Frame(38, 28, 731, 528, 313),
            new Frame(787, 92, 639, 468, 256),
            new Frame(1465, 12, 550, 549, 250),
            new Frame(63, 587, 661, 520, 306),
            new Frame(776, 643, 625, 468, 295, 452),
            new Frame(1649, 639, 247, 472, 127, 455)
    };
    /** Family name loaded from the bundled pixel font. */
    private static final String PIXEL_FONT = Font.loadFont(
            GameScreen.class.getResource("/assets/fonts/PressStart2P-Regular.ttf").toExternalForm(), 16).getFamily();
    /** Primary light label color. */
    private static final Color CREAM = Color.web("#FFF0CA");
    /** Accent color for captions and selected items. */
    private static final Color GOLD = Color.web("#FFD57C");
    /** Text color for unavailable hero purchases. */
    private static final Color MUTED = Color.web("#D4B892");
    /** Dark text color for the hero information panel. */
    private static final Color INK = Color.web("#352619");
    /** Base appearance for artwork-backed controls. */
    private static final String BUTTON_STYLE =
            "-fx-background-color: transparent; -fx-border-width: 0; -fx-padding: 0;";
    /** Visible focus indicator for keyboard navigation. */
    private static final String FOCUS_STYLE =
            "-fx-border-color: #fff0ca; -fx-border-width: 2; -fx-border-insets: -3;";
    /** Default gameplay button artwork. */
    private static final Image BUTTON_NORMAL = AssetLoader.loadImage(BUTTONS + "button_normal.png");
    /** Hovered gameplay button artwork. */
    private static final Image BUTTON_HOVER = AssetLoader.loadImage(BUTTONS + "button_hover.png");
    /** Pressed gameplay button artwork. */
    private static final Image BUTTON_PRESSED = AssetLoader.loadImage(BUTTONS + "button_pressed.png");
    /** Disabled gameplay button artwork. */
    private static final Image BUTTON_DISABLED = AssetLoader.loadImage(BUTTONS + "button_disabled.png");
    /** Default hero card artwork. */
    private static final Image CARD_NORMAL = AssetLoader.loadImage(GAMEPLAY + "card_normal.png");
    /** Selected hero card artwork. */
    private static final Image CARD_SELECTED = AssetLoader.loadImage(GAMEPLAY + "card_selected.png");
    /** Unaffordable hero card artwork. */
    private static final Image CARD_DISABLED = AssetLoader.loadImage(GAMEPLAY + "card_disabled.png");

    /** Owner of the simulation and validated gameplay actions. */
    private final GameController controller;
    /** Navigation callback for restarting or replaying the session. */
    private final Runnable restartGame;
    /** Navigation callback for leaving the game view. */
    private final Runnable returnToMainMenu;
    /** Shared manager used by controls and pause settings. */
    private final SoundManager sound;
    /** Reference platform height in map units used to size battlefield sprites. */
    private final double platformHeight;
    /** Outer node containing both the game layout and the overlay. */
    private final StackPane root;
    /** Modal layer above the disabled gameplay controls. */
    private final StackPane overlay = new StackPane();
    /** Viewport that centers and clips the scaled map. */
    private final StackPane battlefield = new StackPane();
    /** Container whose children use logical map coordinates. */
    private final StackPane map = new StackPane();
    /** Uniform view transform from map units to the visible battlefield size. */
    private final Scale mapScale = new Scale();
    /** Enemy sprite nodes kept in active enemy list order. */
    private final Pane enemyLayer = new Pane();
    /** Layer containing deployed hero sprites. */
    private final Pane towerLayer = new Pane();
    /** Layer managing visual shot and impact nodes. */
    private final ProjectileEffects projectileLayer = new ProjectileEffects();
    /** Enemy health bars kept in active enemy list order. */
    private final Pane healthLayer = new Pane();
    /** One-shot enemy death animations. */
    private final Pane effectLayer = new Pane();
    /** Association used to find a deployed hero's animation node. */
    private final Map<Hero, SpriteAnimation> heroSprites = new LinkedHashMap<>();
    /** Circle showing the selected hero's logical attack radius. */
    private final Circle rangeArea = new Circle();
    /** Ring artwork that follows the attack range circle. */
    private final ImageView rangeRing = AssetLoader.imageView(GAMEPLAY + "range_ring.png", 0, 0);
    /** Combined circle and ring shown for preview or inspection. */
    private final Group rangeIndicator = new Group(rangeArea, rangeRing);
    /** Translucent preview of the hero selected for purchase. */
    private final ImageView deploymentPreview;
    /** Idle portrait for the currently inspected hero. */
    private final ImageView heroInfoPortrait = spriteView(INFO_SPRITE_WIDTH, INFO_SPRITE_HEIGHT);
    /** Status display for remaining base health. */
    private final Label baseHpLabel = pixelLabel("", 14, CREAM);
    /** Status display for the player's gold balance. */
    private final Label goldLabel = pixelLabel("", 14, CREAM);
    /** Status display for the current and total wave counts. */
    private final Label waveLabel = pixelLabel("", 14, CREAM);
    /** Instructions or placement feedback when no hero is inspected. */
    private final Label towerHint = pixelLabel("", 8, INK);
    /** Name of the inspected hero. */
    private final Label towerTitle = pixelLabel("", 8, INK);
    /** Current level of the inspected hero. */
    private final Label levelLabel = pixelLabel("", 8, CREAM);
    /** Damage per hit of the inspected hero. */
    private final Label damageLabel = pixelLabel("", 8, CREAM);
    /** Current attack radius of the inspected hero. */
    private final Label rangeLabel = pixelLabel("", 8, CREAM);
    /** Fixed attack interval of the inspected hero. */
    private final Label intervalLabel = pixelLabel("", 8, CREAM);
    /** Current upgrade price or maximum-level message. */
    private final Label upgradeCostLabel = pixelLabel("", 8, INK);
    /** Statistics group shown during hero inspection. */
    private final VBox towerDetails = new VBox(3);
    /** Portrait, name and upgrade cost group shown during hero inspection. */
    private final VBox upgradeDetails = new VBox(2, heroInfoPortrait, towerTitle, upgradeCostLabel);
    /** Control that asks the controller to pause. */
    private final Button pauseButton;
    /** Control that asks the controller to start the next wave. */
    private final Button startWaveButton;
    /** Control that requests an upgrade for the inspected hero. */
    private final Button upgradeButton;
    /** Purchase price of each shop card, used to update affordability. */
    private final Map<Button, Integer> shopPrices = new LinkedHashMap<>();
    /** Undeployed hero chosen in the shop, or {@code null}. */
    private Hero selectedTower;
    /** Deployed hero shown in the information panel, or {@code null}. */
    private Hero inspectedTower;
    /** Shop card highlighted for the current placement selection. */
    private Button selectedTowerButton;
    /** Platform hit target under the pointer, or {@code null}. */
    private Rectangle hoveredPlatform;
    /** Index used to validate placement when a platform is hovered. */
    private int hoveredPlatformIndex;
    /** Latest gold balance supplied by the controller for UI decisions. */
    private int currentGold;

    /**
     * Builds the battlefield and sidebar, connects the controls to the session, and wraps the view
     * in a root with a hidden overlay.
     *
     * @param controller owner of the game state and actions
     * @param gameMap map providing dimensions, route and platforms
     * @param restartGame action that replaces the current session
     * @param returnToMainMenu action that leaves the battlefield
     * @param sound shared sound manager for clicks and settings
     */
    public GameScreen(GameController controller, GameMap gameMap, Runnable restartGame, Runnable returnToMainMenu,
                      SoundManager sound) {
        this.controller = controller;
        this.restartGame = restartGame;
        this.returnToMainMenu = returnToMainMenu;
        this.sound = sound;
        platformHeight = gameMap.getTowerPlatforms().getFirst().getHeight();
        deploymentPreview = createBattlefieldSprite(HERO_HEIGHT_RATIO);
        pauseButton = texturedButton("PAUSE", 109, 9, "pause.png", controller::pause);
        startWaveButton = createStartWaveButton();
        upgradeButton = texturedButton("UPGRADE", 108, 8, null, () -> controller.upgradeTower(inspectedTower));

        setSpacing(LAYOUT_GAP);
        setPadding(new Insets(LAYOUT_GAP));
        setStyle("-fx-background-color: #24232a;");

        VBox left = new VBox(LAYOUT_GAP);
        left.setMinWidth(0);
        left.setPrefWidth(0);
        HBox.setHgrow(left, Priority.ALWAYS);
        VBox.setVgrow(battlefield, Priority.ALWAYS);
        left.getChildren().addAll(createHUD(left), createBattlefield(gameMap));
        getChildren().addAll(left, createSidebar());
        clearTowerSelection();

        overlay.setStyle("-fx-background-color: rgba(19, 12, 8, 0.72);");
        overlay.setVisible(false);
        root = new StackPane(this, overlay);
    }

    /**
     * Provides the outer container that the application installs as its scene root.
     *
     * @return container holding the game view and its overlay
     */
    public StackPane getRoot() {
        return root;
    }

    /**
     * Uniformly scales and centers the logical map when the available battlefield area changes.
     */
    private void layoutBattlefield() {
        double width = battlefield.getWidth();
        double height = battlefield.getHeight();
        double scale = Math.min(width / GameMap.WIDTH, height / GameMap.HEIGHT);
        mapScale.setX(scale);
        mapScale.setY(scale);
        map.resizeRelocate((width - GameMap.WIDTH * scale) / 2, (height - GameMap.HEIGHT * scale) / 2,
                GameMap.WIDTH, GameMap.HEIGHT);
    }

    /**
     * Builds the map artwork, placement hit targets and visual layers. Keeps gameplay coordinates
     * in map units and clears selection on a primary click outside the platforms.
     *
     * @param gameMap map geometry used by the placement and optional debug layers
     * @return battlefield container with resize and click handling
     */
    private StackPane createBattlefield(GameMap gameMap) {
        ImageView terrain = AssetLoader.imageView("maps/battlefield/battlefield.png", GameMap.WIDTH, GameMap.HEIGHT);
        terrain.setMouseTransparent(true);

        Pane placements = createPlacementLayer(gameMap);
        rangeArea.setFill(Color.web("#FFD57C", 0.12));
        rangeArea.setStroke(Color.web("#FFD57C", 0.55));
        rangeArea.setStrokeWidth(1);
        rangeRing.setOpacity(0.62);
        deploymentPreview.setOpacity(0.55);
        deploymentPreview.setVisible(false);
        Pane ranges = new Pane(rangeIndicator, deploymentPreview);
        for (Pane layer : new Pane[]{ranges, enemyLayer, towerLayer, projectileLayer, healthLayer, effectLayer}) {
            layer.setMouseTransparent(true);
        }

        map.getChildren().addAll(terrain, placements, ranges, enemyLayer, towerLayer, effectLayer, projectileLayer, healthLayer);
        if (SHOW_MAP_DEBUG) {
            map.getChildren().add(createMapDebug(gameMap));
        }
        map.setManaged(false);
        map.setPickOnBounds(false);
        map.setClip(new Rectangle(GameMap.WIDTH, GameMap.HEIGHT));
        map.getTransforms().add(mapScale);
        battlefield.getChildren().add(map);
        battlefield.setMinSize(0, 0);
        battlefield.widthProperty().addListener(observable -> layoutBattlefield());
        battlefield.heightProperty().addListener(observable -> layoutBattlefield());
        battlefield.setStyle("-fx-background-color: #24232a; -fx-border-color: #806b47; -fx-border-width: 2;");
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(battlefield.widthProperty());
        clip.heightProperty().bind(battlefield.heightProperty());
        battlefield.setClip(clip);
        battlefield.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                clearTowerSelection();
            }
        });
        return battlefield;
    }

    /**
     * Creates one transparent hit target per platform. Mouse entry and exit update the preview, and
     * a primary click handles placement or inspection.
     *
     * @param gameMap map defining the platform bounds and centers
     * @return layer containing the clickable platform rectangles
     */
    private Pane createPlacementLayer(GameMap gameMap) {
        Pane layer = new Pane();
        layer.setPickOnBounds(false);
        List<Rectangle2D> platforms = gameMap.getTowerPlatforms();
        for (int i = 0; i < platforms.size(); i++) {
            int padIndex = i;
            Point2D position = gameMap.getTowerPosition(i);
            Rectangle pad = platformShape(platforms.get(i));
            pad.setCursor(Cursor.HAND);
            pad.setOnMouseEntered(event -> {
                hoveredPlatform = pad;
                hoveredPlatformIndex = padIndex;
                updatePlacementPreview();
            });
            pad.setOnMouseExited(event -> {
                pad.setFill(Color.TRANSPARENT);
                if (hoveredPlatform == pad) {
                    hoveredPlatform = null;
                    updatePlacementPreview();
                }
            });
            pad.setOnMouseClicked(event -> {
                if (event.getButton() == MouseButton.PRIMARY) {
                    clickTowerPad(padIndex, position);
                    event.consume();
                }
            });
            layer.getChildren().add(pad);
        }
        return layer;
    }

    /**
     * Creates a transparent rectangle aligned to a platform face.
     *
     * @param bounds platform bounds in map units
     * @return rectangle with the same position and dimensions
     */
    private Rectangle platformShape(Rectangle2D bounds) {
        Rectangle rectangle = new Rectangle(bounds.getMinX(), bounds.getMinY(), bounds.getWidth(), bounds.getHeight());
        rectangle.setFill(Color.TRANSPARENT);
        return rectangle;
    }

    /**
     * Uses the controller's validation to tint the hovered platform and show a preview sprite and
     * range only when the selected hero can be deployed there.
     */
    private void updatePlacementPreview() {
        deploymentPreview.setVisible(false);
        if (selectedTower != null) {
            rangeIndicator.setVisible(false);
        }
        if (hoveredPlatform == null) {
            return;
        }
        if (selectedTower == null) {
            hoveredPlatform.setFill(Color.TRANSPARENT);
            return;
        }

        boolean available = controller.canPlaceTower(hoveredPlatformIndex, selectedTower);
        hoveredPlatform.setFill(available ? Color.web("#69d87b", 0.42) : Color.web("#f05b60", 0.50));
        if (available) {
            double x = hoveredPlatform.getX() + hoveredPlatform.getWidth() / 2;
            double y = hoveredPlatform.getY() + hoveredPlatform.getHeight() / 2;
            positionHero(deploymentPreview, selectedTower, x, y);
            deploymentPreview.setVisible(true);
            showRange(x, y, selectedTower.getRange());
        }
    }

    /**
     * Inspects a hero on an occupied platform or attempts to deploy the selected shop hero on an
     * empty one. It shows feedback when the controller rejects placement.
     *
     * @param padIndex zero-based platform index
     * @param position center of the platform in map units
     */
    private void clickTowerPad(int padIndex, Point2D position) {
        Hero tower = controller.getTowerAt(position);
        if (tower != null) {
            showTowerInfo(tower);
        } else if (selectedTower == null) {
            clearTowerSelection();
        } else if (controller.placeTower(padIndex, selectedTower)) {
            showTowerInfo(selectedTower);
        } else {
            towerHint.setText("Cannot\ndeploy\nhere.");
            updatePlacementPreview();
        }
    }

    /**
     * Adds a hero's animation node to the battlefield and stores the association for future
     * attacks.
     *
     * @param tower deployed hero with its position already assigned
     */
    public void addTower(Hero tower) {
        SpriteAnimation visual = createAnimation(heroSheet(tower), heroFrames(tower), 0,
                HERO_HEIGHT_RATIO, ATTACK_FRAME_SECONDS);
        visual.setTranslateX(tower.getX());
        visual.setTranslateY(tower.getY());
        heroSprites.put(tower, visual);
        towerLayer.getChildren().add(visual);
    }

    /**
     * Selects the projectile type and weapon position, faces the sprite toward the hit location and
     * begins the release animation. If there is no sprite, launches from the hero position
     * immediately. The hit has already been applied by the controller.
     *
     * @param hero deployed hero that attacked
     * @param target snapshot of the hit position in map units
     * @param launch callback that registers the visual shot when released
     */
    public void playHeroAttack(Hero hero, Point2D target, Consumer<Projectile> launch) {
        SpriteAnimation sprite = heroSprites.get(hero);
        Type type;
        int frame;
        Point2D muzzle;
        if (hero instanceof Gunner) {
            type = Type.EXPLOSIVE;
            frame = GUNNER_RELEASE_FRAME;
            muzzle = GUN_BARREL;
        } else if (hero instanceof Mage) {
            type = Type.MAGIC;
            frame = MAGE_RELEASE_FRAME;
            muzzle = MAGIC_RELEASE;
        } else {
            type = Type.ARROW;
            frame = ARCHER_RELEASE_FRAME;
            muzzle = BOW_RELEASE;
        }
        if (sprite == null) {
            launch.accept(new Projectile(type, hero.getX(), hero.getY(), target.getX(), target.getY()));
            return;
        }
        if (target.getX() != hero.getX()) {
            sprite.faceRight(target.getX() > hero.getX());
        }
        sprite.playAttack(frame, () -> {
            Point2D from = sprite.pointOnFrame(frame, muzzle);
            launch.accept(new Projectile(type, from.getX(), from.getY(), target.getX(), target.getY()));
        });
    }

    /**
     * Sets a preview to the hero's resting artwork and translates it to a battlefield coordinate.
     *
     * @param sprite image node to update
     * @param hero hero defining the artwork
     * @param x horizontal map coordinate
     * @param y vertical map coordinate
     */
    private void positionHero(ImageView sprite, Hero hero, double x, double y) {
        setHeroSprite(sprite, hero);
        sprite.setTranslateX(x);
        sprite.setTranslateY(y);
    }

    /**
     * Sizes an empty sprite view relative to placement platform height.
     *
     * @param heightRatio desired sprite height divided by platform height
     * @return view ready to display a battlefield sprite
     */
    private ImageView createBattlefieldSprite(double heightRatio) {
        return spriteView(0, platformHeight * heightRatio);
    }

    /**
     * Scales a sprite from its idle crop so the character's size matches the battlefield art.
     *
     * @param sheet optional sprite sheet image
     * @param frames ordered frame crops
     * @param idle index of the resting crop
     * @param heightRatio idle sprite height relative to a platform
     * @param frameSeconds seconds per animation frame
     * @return animation node showing its initial crop
     */
    private SpriteAnimation createAnimation(Image sheet, Frame[] frames, int idle, double heightRatio,
                                            double frameSeconds) {
        double scale = platformHeight * heightRatio / frames[idle].viewport().getHeight();
        return new SpriteAnimation(sheet, frames, idle, scale, frameSeconds);
    }

    /**
     * Advances hero attack animations and enemy death effects, firing any due release cues and
     * removing completed death effects.
     *
     * @param deltaTime elapsed seconds for sprite playback
     */
    public void updateAnimations(double deltaTime) {
        for (SpriteAnimation sprite : heroSprites.values()) {
            sprite.advance(deltaTime);
        }
        for (int i = effectLayer.getChildren().size() - 1; i >= 0; i--) {
            SpriteAnimation effect = (SpriteAnimation) effectLayer.getChildren().get(i);
            if (effect.advance(deltaTime)) {
                effectLayer.getChildren().remove(i);
            }
        }
    }

    /**
     * Creates an empty, crisp image view that preserves its aspect ratio and lets input pass
     * through.
     *
     * @param width fit width, or zero for no width constraint
     * @param height fit height, or zero for no height constraint
     * @return configured image view
     */
    private static ImageView spriteView(double width, double height) {
        ImageView view = new ImageView();
        view.setFitWidth(width);
        view.setFitHeight(height);
        view.setPreserveRatio(true);
        view.setSmooth(false);
        view.setMouseTransparent(true);
        return view;
    }

    /**
     * Uses the hero's idle crop for a still image and positions the crop around its foot anchor.
     *
     * @param view portrait or preview image node
     * @param hero hero defining the sprite
     */
    private void setHeroSprite(ImageView view, Hero hero) {
        Frame idle = heroFrames(hero)[0];
        view.setImage(heroSheet(hero));
        view.setViewport(idle.viewport());
        view.setX(-view.getLayoutBounds().getWidth() * idle.feetX() / idle.viewport().getWidth());
        view.setY(-view.getLayoutBounds().getHeight());
    }

    /**
     * Selects gunner or mage artwork when applicable, with archer artwork as the fallback.
     *
     * @param hero hero whose artwork is needed
     * @return the matching image, or {@code null} when that optional asset is missing
     */
    private Image heroSheet(Hero hero) {
        if (hero instanceof Gunner) {
            return GUNNER_SHEET;
        }
        return hero instanceof Mage ? MAGE_SHEET : ARCHER_SHEET;
    }

    /**
     * Selects the crop and anchor table matching a hero's sprite sheet.
     *
     * @param hero hero whose frames are needed
     * @return shared array of ordered frame definitions
     */
    private Frame[] heroFrames(Hero hero) {
        if (hero instanceof Gunner) {
            return GUNNER_FRAMES;
        }
        return hero instanceof Mage ? MAGE_FRAMES : ARCHER_FRAMES;
    }

    /**
     * Positions and sizes the circle and ring artwork around a hero or placement preview.
     *
     * @param x horizontal center in map units
     * @param y vertical center in map units
     * @param range attack radius in map units
     */
    private void showRange(double x, double y, double range) {
        rangeArea.setCenterX(x);
        rangeArea.setCenterY(y);
        rangeArea.setRadius(range);
        rangeRing.setFitWidth(range * 2);
        rangeRing.setFitHeight(range * 2);
        rangeRing.setX(x - rangeRing.getLayoutBounds().getWidth() / 2);
        rangeRing.setY(y - rangeRing.getLayoutBounds().getHeight() / 2);
        rangeIndicator.setVisible(true);
    }

    /**
     * Makes a shop hero the placement candidate, clears inspection and updates the card and hover
     * preview.
     *
     * @param tower undeployed hero to use for the next purchase
     * @param button shop card to highlight
     */
    private void selectTower(Hero tower, Button button) {
        clearTowerSelection();
        selectedTower = tower;
        selectedTowerButton = button;
        refreshShop();
        towerHint.setText("Deploy hero\non a pad.");
        updatePlacementPreview();
    }

    /**
     * Clears both the shop candidate and inspected hero and refreshes the range, shop and
     * information panel.
     */
    private void clearTowerSelection() {
        selectedTower = null;
        selectedTowerButton = null;
        inspectedTower = null;
        rangeIndicator.setVisible(false);
        updatePlacementPreview();
        refreshShop();
        updateTowerInfo();
    }

    /**
     * Switches from shop placement to inspection and refreshes the selected hero's details.
     *
     * @param tower deployed hero to inspect
     */
    private void showTowerInfo(Hero tower) {
        selectedTower = null;
        selectedTowerButton = null;
        inspectedTower = tower;
        updatePlacementPreview();
        refreshShop();
        updateTowerInfo();
    }

    /**
     * Shows inspection details and range for the selected hero and enables Upgrade only
     * when the controller allows it. With no hero selected, shows the selection hint.
     */
    private void updateTowerInfo() {
        boolean inspecting = inspectedTower != null;
        towerHint.setVisible(!inspecting);
        towerDetails.setVisible(inspecting);
        upgradeDetails.setVisible(inspecting);
        upgradeButton.setDisable(!inspecting || !controller.canUpgradeTower(inspectedTower));
        if (!inspecting) {
            towerHint.setText("Select a\ndeployed\nhero.");
            return;
        }

        towerTitle.setText(heroName(inspectedTower));
        setHeroSprite(heroInfoPortrait, inspectedTower);
        levelLabel.setText("LVL " + inspectedTower.getLevel());
        damageLabel.setText("DMG " + inspectedTower.getDamage());
        rangeLabel.setText((int) inspectedTower.getRange() + " px");
        rangeLabel.setAccessibleText("Attack range " + rangeLabel.getText());
        intervalLabel.setText(inspectedTower.getAttackInterval() + " s");
        intervalLabel.setAccessibleText("Attack interval " + intervalLabel.getText());
        upgradeCostLabel.setText(inspectedTower.canUpgrade()
                ? inspectedTower.getUpgradeCost() + " GOLD" : "MAX LEVEL");
        showRange(inspectedTower.getX(), inspectedTower.getY(), inspectedTower.getRange());
    }

    /**
     * Maps a hero to the name used in shop and inspection labels.
     *
     * @param tower hero to identify
     * @return display name, using Archer as the fallback
     */
    private String heroName(Hero tower) {
        if (tower instanceof Gunner) {
            return "GUNNER";
        }
        if (tower instanceof Mage) {
            return "MAGE";
        }
        return "ARCHER";
    }

    /**
     * Draws numbered waypoints and platform outlines for optional alignment checks.
     *
     * @param gameMap geometry to display
     * @return input-transparent debug pane
     */
    private Pane createMapDebug(GameMap gameMap) {
        Pane debug = new Pane();
        debug.setMouseTransparent(true);
        Polyline path = new Polyline();
        path.setFill(null);
        path.setStroke(Color.YELLOW);
        path.setStrokeWidth(2);
        debug.getChildren().add(path);
        List<Point2D> waypoints = gameMap.getWaypoints();
        for (int i = 0; i < waypoints.size(); i++) {
            Point2D point = waypoints.get(i);
            path.getPoints().addAll(point.getX(), point.getY());
            Label number = pixelLabel(Integer.toString(i + 1), 12, Color.YELLOW);
            number.relocate(point.getX() + 5, point.getY() - 20);
            debug.getChildren().add(number);
        }
        for (Rectangle2D bounds : gameMap.getTowerPlatforms()) {
            Rectangle outline = platformShape(bounds);
            outline.setStroke(Color.CYAN);
            outline.setStrokeWidth(2);
            debug.getChildren().add(outline);
        }
        return debug;
    }

    /**
     * Appends an enemy sprite and matching health bar at the model's current position.
     *
     * @param enemy enemy just appended to the controller's active list
     */
    public void addEnemy(Enemy enemy) {
        SpriteAnimation sprite = createEnemySprite(enemy);
        sprite.setTranslateX(enemy.getX());
        sprite.setTranslateY(enemy.getY());
        enemyLayer.getChildren().add(sprite);

        double barWidth = sprite.getFitWidth() * HEALTH_BAR_WIDTH_RATIO;
        double barHeight = Math.max(HEALTH_BAR_MIN_HEIGHT, sprite.getFitHeight() * HEALTH_BAR_HEIGHT_RATIO);
        Rectangle track = new Rectangle(barWidth, barHeight, Color.web("#161923"));
        double ratio = (double) enemy.getHp() / enemy.getMaxHp();
        Rectangle fill = new Rectangle(HEALTH_BAR_INSET, HEALTH_BAR_INSET,
                (barWidth - 2 * HEALTH_BAR_INSET) * ratio, barHeight - 2 * HEALTH_BAR_INSET);
        fill.setFill(Color.web("#ff5865"));
        Group bar = new Group(track, fill);
        bar.setLayoutX(-barWidth / 2);
        bar.setLayoutY(sprite.getY() - barHeight - HEALTH_BAR_GAP);
        bar.setTranslateX(enemy.getX());
        bar.setTranslateY(enemy.getY());
        healthLayer.getChildren().add(bar);
    }

    /**
     * Selects robot artwork and starts the looping movement sequence at the matching idle index.
     *
     * @param enemy enemy whose robot type selects the artwork
     * @return configured enemy animation node
     */
    private SpriteAnimation createEnemySprite(Enemy enemy) {
        SpriteAnimation sprite;
        int idle;
        if (enemy instanceof TankRobot) {
            idle = TANK_IDLE;
            sprite = createAnimation(TANK_SHEET, TANK_FRAMES, idle, TANK_ENEMY_HEIGHT_RATIO, WALK_FRAME_SECONDS);
        } else if (enemy instanceof BossRobot) {
            idle = BOSS_IDLE;
            sprite = createAnimation(BOSS_SHEET, BOSS_FRAMES, idle, BOSS_ENEMY_HEIGHT_RATIO, WALK_FRAME_SECONDS);
        } else {
            idle = NORMAL_IDLE;
            sprite = createAnimation(NORMAL_SHEET, NORMAL_FRAMES, idle, NORMAL_ENEMY_HEIGHT_RATIO, WALK_FRAME_SECONDS);
        }
        sprite.play(idle, true);
        return sprite;
    }

    /**
     * Removes the corresponding sprite and health bar, and starts a death animation if the enemy
     * died before reaching the base.
     *
     * @param index enemy index before removal from the controller list
     * @param enemy enemy removed from the battlefield
     */
    public void removeEnemy(int index, Enemy enemy) {
        SpriteAnimation sprite = (SpriteAnimation) enemyLayer.getChildren().remove(index);
        healthLayer.getChildren().remove(index);
        if (enemy.isDead() && !enemy.hasReachedBase()) {
            playEnemyDeath(enemy, sprite.isFacingRight());
        }
    }

    /**
     * Plays the robot's one-shot death animation at its last position if matching artwork is
     * available.
     *
     * @param enemy defeated enemy providing robot type and position
     * @param facingRight direction inherited from the movement sprite
     */
    private void playEnemyDeath(Enemy enemy, boolean facingRight) {
        Image sheet;
        Frame[] frames;
        double scale;
        if (enemy instanceof TankRobot) {
            sheet = TANK_DEATH_SHEET;
            frames = TANK_DEATH_FRAMES;
            scale = platformHeight * TANK_ENEMY_HEIGHT_RATIO / TANK_FRAMES[TANK_IDLE].viewport().getHeight();
        } else if (enemy instanceof BossRobot) {
            sheet = BOSS_DEATH_SHEET;
            frames = BOSS_DEATH_FRAMES;
            scale = platformHeight * BOSS_ENEMY_HEIGHT_RATIO / BOSS_FRAMES[BOSS_IDLE].viewport().getHeight();
        } else {
            sheet = NORMAL_DEATH_SHEET;
            frames = NORMAL_DEATH_FRAMES;
            scale = platformHeight * NORMAL_ENEMY_HEIGHT_RATIO / frames[0].viewport().getHeight();
        }
        if (sheet != null) {
            SpriteAnimation effect = new SpriteAnimation(sheet, frames, 0, scale, DEATH_FRAME_SECONDS);
            effect.setTranslateX(enemy.getX());
            effect.setTranslateY(enemy.getY());
            effect.faceRight(facingRight);
            effect.play(0, false);
            effectLayer.getChildren().add(effect);
        }
    }

    /**
     * Synchronizes sprite and health bar positions with active enemies. Advances movement animation
     * for enemies that moved and changes facing when horizontal movement is large enough.
     *
     * @param enemies active enemies in the same order as their view nodes
     * @param deltaTime elapsed seconds for walking frames
     */
    public void updateEnemies(List<Enemy> enemies, double deltaTime) {
        for (int i = 0; i < enemies.size(); i++) {
            Enemy enemy = enemies.get(i);
            SpriteAnimation sprite = (SpriteAnimation) enemyLayer.getChildren().get(i);
            double deltaX = enemy.getX() - sprite.getTranslateX();
            double deltaY = enemy.getY() - sprite.getTranslateY();
            if (Math.abs(deltaX) > 0.0001) {
                sprite.faceRight(deltaX > 0);
            }
            if (deltaX != 0 || deltaY != 0) {
                sprite.advance(deltaTime);
            }
            sprite.setTranslateX(enemy.getX());
            sprite.setTranslateY(enemy.getY());

            Group bar = (Group) healthLayer.getChildren().get(i);
            bar.setTranslateX(enemy.getX());
            bar.setTranslateY(enemy.getY());
            Rectangle track = (Rectangle) bar.getChildren().getFirst();
            Rectangle fill = (Rectangle) bar.getChildren().getLast();
            fill.setWidth((track.getWidth() - 2 * HEALTH_BAR_INSET) * enemy.getHp() / enemy.getMaxHp());
        }
    }

    /**
     * Adds a flight node in the same order as the controller's projectile list.
     *
     * @param projectile visual shot that was just launched
     */
    public void addProjectile(Projectile projectile) {
        projectileLayer.addShot(projectile);
    }

    /**
     * Removes a flight node and hands the final position to the projectile layer for an impact
     * effect.
     *
     * @param index shot index before removal from the controller list
     * @param projectile completed visual shot
     */
    public void finishProjectile(int index, Projectile projectile) {
        projectileLayer.finishShot(index, projectile);
    }

    /**
     * Updates flight frames, positions and angles from the active model objects.
     *
     * @param projectiles active shots ordered to match the flight nodes
     */
    public void updateProjectiles(List<Projectile> projectiles) {
        projectileLayer.updateShots(projectiles);
    }

    /**
     * Advances and removes completed impact animations independently of the flight nodes.
     *
     * @param deltaTime elapsed seconds for active impacts
     */
    public void updateProjectileImpacts(double deltaTime) {
        projectileLayer.updateImpacts(deltaTime);
    }

    /**
     * Clears flights, impacts and enemy death effects and stops hero animations and pending release
     * cues.
     */
    public void clearCombatVisuals() {
        projectileLayer.clear();
        effectLayer.getChildren().clear();
        for (SpriteAnimation sprite : heroSprites.values()) {
            sprite.stop();
        }
    }

    /**
     * Refreshes the base health value shown in the status display.
     *
     * @param baseHp current base health in hit points
     */
    public void setBaseHp(int baseHp) {
        baseHpLabel.setText(Integer.toString(baseHp));
    }

    /**
     * Refreshes the gold label, shop affordability, placement preview and inspected hero controls.
     *
     * @param gold current gold balance
     */
    public void setGold(int gold) {
        currentGold = gold;
        goldLabel.setText(Integer.toString(gold));
        refreshShop();
        updatePlacementPreview();
        if (inspectedTower != null) {
            updateTowerInfo();
        }
    }

    /**
     * Shows the current wave out of the total and disables Start Wave while a wave is active.
     *
     * @param waveNumber number of the last started wave, or zero before the first
     * @param active whether the current wave is still active
     */
    public void setWaveStatus(int waveNumber, boolean active) {
        waveLabel.setText(waveNumber + " / " + WaveManager.getTotalWaves());
        startWaveButton.setDisable(active);
    }

    /**
     * Builds the top status display and binds its width to the left column.
     *
     * @param left column providing the available display width
     * @return board with the base HP, gold, wave and pause controls
     */
    private StackPane createHUD(VBox left) {
        ImageView texture = AssetLoader.imageView(GAMEPLAY + "top_hud.png", 1, 0);
        texture.fitWidthProperty().bind(Bindings.max(1, left.widthProperty()));
        DoubleBinding scale = texture.fitWidthProperty().divide(HUD_REFERENCE_WIDTH);
        Pane controls = new Pane();
        placeHudItem(controls, hudStatus("BASE HP", baseHpLabel, "health.png"), 53, 211, scale);
        placeHudItem(controls, hudStatus("GOLD", goldLabel, "coin.png"), 315, 160, scale);
        placeHudItem(controls, hudStatus("WAVE", waveLabel, "fast_forward.png"), 508, 116, scale);
        placeHudItem(controls, pauseButton, 633, 114, scale);
        StackPane board = new StackPane(texture, controls);
        board.setAlignment(Pos.TOP_LEFT);
        board.setMinWidth(0);
        return board;
    }

    /**
     * Positions a centered control slot using coordinates scaled from the status artwork.
     *
     * @param controls pane receiving the new slot
     * @param item control to center in the slot
     * @param x horizontal position on the reference artwork
     * @param width slot width on the reference artwork
     * @param scale binding from artwork coordinates to current display units
     */
    private void placeHudItem(Pane controls, Node item, double x, double width, DoubleBinding scale) {
        StackPane slot = new StackPane(item);
        slot.layoutXProperty().bind(scale.multiply(x));
        slot.layoutYProperty().bind(scale.multiply(24));
        slot.prefWidthProperty().bind(scale.multiply(width));
        slot.prefHeightProperty().bind(scale.multiply(49));
        controls.getChildren().add(slot);
    }

    /**
     * Pairs a status icon with its caption and live value label.
     *
     * @param caption status name
     * @param value label updated when the displayed value changes
     * @param icon status icon filename
     * @return the assembled status row
     */
    private HBox hudStatus(String caption, Label value, String icon) {
        VBox text = new VBox(4, pixelLabel(caption, 8, GOLD), value);
        HBox status = new HBox(9, icon(icon, 23), text);
        status.setAlignment(Pos.CENTER_LEFT);
        status.setFillHeight(false);
        return status;
    }

    /**
     * Builds the side panel with the shop, hero information and wave button.
     *
     * @return sidebar sized from the panel artwork and window height
     */
    private VBox createSidebar() {
        ImageView frame = AssetLoader.imageView(GAMEPLAY + "side_panel.png", 0, 0);
        double frameRatio = frame.getImage().getWidth() / frame.getImage().getHeight();
        Pane spacer = new Pane();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        VBox sidebar = new VBox(LAYOUT_GAP, frame, createHeroShop(), createHeroInfoPanel(), spacer, startWaveButton);
        sidebar.setAlignment(Pos.TOP_CENTER);
        sidebar.setPadding(new Insets(96, 0, 16, 0));
        sidebar.setMinWidth(USE_PREF_SIZE);
        sidebar.setMaxWidth(USE_PREF_SIZE);
        sidebar.prefWidthProperty().bind(Bindings.max(MIN_SIDEBAR_WIDTH,
                heightProperty().subtract(2 * LAYOUT_GAP).multiply(frameRatio)));

        frame.setManaged(false);
        frame.setMouseTransparent(true);
        frame.fitWidthProperty().bind(sidebar.widthProperty());
        frame.fitHeightProperty().bind(sidebar.heightProperty());
        frame.xProperty().bind(Bindings.max(0,
                sidebar.widthProperty().subtract(sidebar.heightProperty().multiply(frameRatio))).divide(2));
        return sidebar;
    }

    /**
     * Creates the shop cards for the three available hero subclasses.
     *
     * @return vertical shop layout
     */
    private VBox createHeroShop() {
        VBox shop = new VBox(6, pixelLabel("HERO SHOP", 12, GOLD),
                createHeroCard(() -> new Archer(0, 0)),
                createHeroCard(() -> new Gunner(0, 0)),
                createHeroCard(() -> new Mage(0, 0)));
        shop.setAlignment(Pos.CENTER);
        return shop;
    }

    /**
     * Uses a hero's type and price for the card and creates a fresh candidate whenever the card is
     * activated.
     *
     * @param factory creator for a new hero of the card's type
     * @return purchase selection button
     */
    private Button createHeroCard(Supplier<Hero> factory) {
        Hero hero = factory.get();
        String title = heroName(hero);
        int cost = hero.getCost();
        ImageView art = AssetLoader.imageView(GAMEPLAY + "card_normal.png", 52, CARD_HEIGHT);
        ImageView sprite = spriteView(SHOP_SPRITE_WIDTH, SHOP_SPRITE_HEIGHT);
        setHeroSprite(sprite, hero);
        StackPane portrait = new StackPane(art, sprite);
        portrait.setMouseTransparent(true);
        Button card = new Button(title + "\n" + cost + " GOLD", portrait);
        card.setAccessibleText(title + ", " + cost + " gold");
        card.setContentDisplay(ContentDisplay.LEFT);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setGraphicTextGap(15);
        card.setLineSpacing(5);
        card.setMinSize(CARD_WIDTH, CARD_HEIGHT);
        card.setPrefSize(CARD_WIDTH, CARD_HEIGHT);
        card.setMaxSize(CARD_WIDTH, CARD_HEIGHT);
        card.setFont(Font.font(PIXEL_FONT, 10));
        card.setCursor(Cursor.HAND);
        card.setOnAction(event -> {
            playClick();
            selectTower(factory.get(), card);
        });
        card.hoverProperty().addListener(observable -> updateCard(card));
        card.focusVisibleProperty().addListener(observable -> updateCard(card));
        card.disabledProperty().addListener(observable -> updateCard(card));
        shopPrices.put(card, cost);
        return card;
    }

    /**
     * Disables cards the player cannot afford and refreshes their visual states.
     */
    private void refreshShop() {
        for (Map.Entry<Button, Integer> entry : shopPrices.entrySet()) {
            Button card = entry.getKey();
            card.setDisable(currentGold < entry.getValue());
            updateCard(card);
        }
    }

    /**
     * Renders a card's disabled, selected, hover and keyboard focus states.
     *
     * @param card shop button whose appearance should be refreshed
     */
    private void updateCard(Button card) {
        StackPane portrait = (StackPane) card.getGraphic();
        ImageView art = (ImageView) portrait.getChildren().getFirst();
        boolean disabled = card.isDisabled();
        boolean selected = card == selectedTowerButton;
        art.setImage(disabled ? CARD_DISABLED : selected ? CARD_SELECTED : CARD_NORMAL);
        card.setTextFill(disabled ? MUTED : selected ? GOLD : CREAM);
        String style = BUTTON_STYLE + "-fx-opacity: 1;";
        if (!disabled && (card.isHover() || selected)) {
            style += "-fx-background-color: #4a3d2a; -fx-background-insets: 4 2;";
        }
        if (card.isFocusVisible()) {
            style += FOCUS_STYLE;
        }
        card.setStyle(style);
    }

    /**
     * Places the hero portrait, stats, hint and upgrade control over the hero information artwork.
     *
     * @return complete hero information panel
     */
    private StackPane createHeroInfoPanel() {
        double width = 274;
        ImageView frame = AssetLoader.imageView(GAMEPLAY + "tower_info_panel.png", width, 0);
        double height = frame.getLayoutBounds().getHeight();
        Pane contents = new Pane();
        placeInPanel(contents, pixelLabel("HERO INFO", 11, GOLD), 38, 16, 198, 23);

        towerDetails.setAlignment(Pos.CENTER_LEFT);
        towerDetails.getChildren().addAll(statRow("upgrade.png", levelLabel), statRow("attack.png", damageLabel),
                statRow("target.png", rangeLabel), statRow("clock.png", intervalLabel));
        placeInPanel(contents, towerDetails, 41, 57, 78, 88);

        towerHint.setLineSpacing(4);
        towerHint.setMaxHeight(Double.MAX_VALUE);
        towerHint.setAlignment(Pos.CENTER);
        towerHint.setTextAlignment(TextAlignment.CENTER);
        upgradeDetails.setAlignment(Pos.CENTER);
        towerTitle.setWrapText(true);
        towerTitle.setTextAlignment(TextAlignment.CENTER);
        placeInPanel(contents, towerHint, 143, 54, 93, 54);
        placeInPanel(contents, upgradeDetails, 143, 54, 93, 54);
        placeInPanel(contents, upgradeButton, 135, 121, 108, 35);

        StackPane panel = new StackPane(frame, contents);
        panel.setMinSize(width, height);
        panel.setMaxSize(width, height);
        return panel;
    }

    /**
     * Combines a stat label with its icon.
     *
     * @param icon stat icon filename
     * @param label label displaying the current stat
     * @return aligned row for the information panel
     */
    private HBox statRow(String icon, Label label) {
        HBox row = new HBox(5, icon(icon, 13), label);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /**
     * Creates an image view from the UI icon directory.
     *
     * @param filename icon image filename
     * @param size requested square fit size
     * @return new view of the requested icon
     */
    private ImageView icon(String filename, double size) {
        return AssetLoader.imageView(ICONS + filename, size, size);
    }

    /**
     * Places a centered node in a fixed-size slot over panel artwork.
     *
     * @param panel pane to receive the slot
     * @param node content to center
     * @param x slot's horizontal position
     * @param y slot's vertical position
     * @param width slot width
     * @param height slot height
     */
    private void placeInPanel(Pane panel, Node node, double x, double y, double width, double height) {
        StackPane slot = new StackPane(node);
        slot.setPrefSize(width, height);
        slot.relocate(x, y);
        panel.getChildren().add(slot);
    }

    /**
     * Wires the wave control to the controller's start action.
     *
     * @return styled Start Wave button
     */
    private Button createStartWaveButton() {
        return texturedButton("START WAVE", 186, 13, null, controller::startWave);
    }

    /**
     * Creates an artwork-backed button with state-dependent imagery, visible keyboard focus and a
     * click sound after its callback runs.
     *
     * @param title button label and accessible text
     * @param width button width
     * @param fontSize caption font size
     * @param icon optional icon filename, or {@code null}
     * @param action operation performed when the button is activated
     * @return configured control
     */
    private Button texturedButton(String title, double width, double fontSize, String icon, Runnable action) {
        double height = Math.ceil(width * BUTTON_NORMAL.getHeight() / BUTTON_NORMAL.getWidth());
        ImageView texture = AssetLoader.imageView(BUTTONS + "button_normal.png", width, height);
        Label caption = pixelLabel(title, fontSize, CREAM);
        if (icon != null) {
            caption.setGraphic(icon(icon, 13));
            caption.setGraphicTextGap(5);
        }
        StackPane face = new StackPane(texture, caption);
        face.setMouseTransparent(true);
        Button button = new Button(title, face);
        button.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        button.setMinSize(width, height);
        button.setPrefSize(width, height);
        button.setMaxSize(width, height);
        button.setStyle(BUTTON_STYLE + "-fx-opacity: 1;");
        button.setCursor(Cursor.HAND);
        button.setOnAction(event -> {
            action.run();
            playClick();
        });
        button.focusVisibleProperty().addListener((observable, before, focused) ->
                button.setStyle(BUTTON_STYLE + "-fx-opacity: 1;" + (focused ? FOCUS_STYLE : "")));
        button.disabledProperty().addListener(observable -> updateButtonTexture(button, texture));
        button.hoverProperty().addListener(observable -> updateButtonTexture(button, texture));
        button.armedProperty().addListener(observable -> updateButtonTexture(button, texture));
        return button;
    }

    /**
     * Applies the disabled, pressed, hovered or default button image.
     *
     * @param button control whose current state selects the image
     * @param texture image view to update
     */
    private void updateButtonTexture(Button button, ImageView texture) {
        if (button.isDisabled()) {
            texture.setImage(BUTTON_DISABLED);
        } else if (button.isArmed()) {
            texture.setImage(BUTTON_PRESSED);
        } else {
            texture.setImage(button.isHover() ? BUTTON_HOVER : BUTTON_NORMAL);
        }
    }

    /**
     * Requests playback of the shared button-click effect.
     */
    private void playClick() {
        sound.playEffect(Effect.CLICK);
    }

    /**
     * Opens the pause overlay with focus on Resume.
     */
    public void showPauseMenu() {
        showPauseMenu(false);
    }

    /**
     * Builds the pause panel and wires Escape to resume. When returning from Settings it restores
     * focus to the Settings button.
     *
     * @param returningFromSettings whether the settings panel was previously open
     */
    private void showPauseMenu(boolean returningFromSettings) {
        Button resume = popupButton("RESUME", controller::resume);
        Button settings = popupButton("SETTINGS", this::showPauseSettings);
        VBox buttons = new VBox(8, resume, settings, popupButton("RESTART", restartGame),
                popupButton("MAIN MENU", returnToMainMenu));
        buttons.setAlignment(Pos.CENTER);
        VBox body = new VBox(16, GameOverPopup.banner("PAUSED", "paused_banner.png", 274), buttons);
        StackPane panel = new StackPane();
        GameOverPopup.setPanel(panel, "pause_panel.png", 600, body);
        showOverlay(panel, returningFromSettings ? settings : resume, controller::resume);
    }

    /**
     * Replaces the pause panel with the shared audio controls. Back and Escape return to the pause
     * panel while the game remains paused.
     */
    private void showPauseSettings() {
        Runnable backToPause = () -> showPauseMenu(true);
        Button back = popupButton("BACK", backToPause);
        VBox body = new VBox(16, GameOverPopup.banner("SETTINGS", "settings_banner.png", 260),
                MainMenu.createSettingsControls(sound), back);
        StackPane panel = new StackPane();
        GameOverPopup.setPanel(panel, "pause_panel.png", 554, body);
        showOverlay(panel, back, backToPause);
    }

    /**
     * Clears the pause overlay, re-enables the controls and restores focus to Pause.
     */
    public void hidePauseMenu() {
        clearOverlay();
        setDisable(false);
        pauseButton.requestFocus();
    }

    /**
     * Hides the overlay and removes its contents and keyboard handler.
     */
    public void clearOverlay() {
        overlay.setVisible(false);
        overlay.getChildren().clear();
        overlay.setOnKeyPressed(null);
    }

    /**
     * Clears selection and ongoing visual effects, then shows a modal result with replay and main
     * menu actions.
     *
     * @param victory whether the session ended in victory
     * @param wave last wave started
     * @param baseHp remaining base health
     * @param gold remaining gold balance
     */
    public void showGameResult(boolean victory, int wave, int baseHp, int gold) {
        clearTowerSelection();
        clearCombatVisuals();
        Button replay = popupButton(victory ? "PLAY AGAIN" : "TRY AGAIN", restartGame);
        Button menu = popupButton("MAIN MENU", returnToMainMenu);
        GameOverPopup result = new GameOverPopup(victory, wave, baseHp, gold, replay, menu);
        showOverlay(result, replay, null);
    }

    /**
     * Creates a button in the standard popup style.
     *
     * @param title button caption
     * @param action callback invoked on activation
     * @return styled popup control
     */
    private Button popupButton(String title, Runnable action) {
        return texturedButton(title, 185, 12, null, action);
    }

    /**
     * Disables the game controls, displays a panel and focuses the supplied button. Installs Escape
     * handling only when an action is supplied.
     *
     * @param panel content covering the game view
     * @param focus button to focus on display
     * @param escapeAction operation to run on Escape, or {@code null} to leave Escape unhandled
     */
    private void showOverlay(Node panel, Button focus, Runnable escapeAction) {
        setDisable(true);
        overlay.getChildren().setAll(panel);
        overlay.setOnKeyPressed(escapeAction == null ? null : event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                event.consume();
                escapeAction.run();
            }
        });
        overlay.setVisible(true);
        focus.requestFocus();
    }

    /**
     * Creates a JavaFX label in the bundled pixel font.
     *
     * @param text label content
     * @param size font size
     * @param color text color
     * @return styled label
     */
    static Label pixelLabel(String text, double size, Color color) {
        Label label = new Label(text);
        label.setFont(Font.font(PIXEL_FONT, size));
        label.setTextFill(color);
        return label;
    }
}
