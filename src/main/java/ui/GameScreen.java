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

public final class GameScreen extends HBox {
    private static final String GAMEPLAY = "ui/gameplay/";
    private static final String ICONS = "ui/icons/";
    private static final String BUTTONS = "ui/main_menu/buttons/";
    private static final boolean SHOW_MAP_DEBUG = false;
    private static final double LAYOUT_GAP = 6;
    private static final double HUD_REFERENCE_WIDTH = 790;
    private static final double MIN_SIDEBAR_WIDTH = 286;
    private static final double CARD_WIDTH = 216;
    private static final double CARD_HEIGHT = 64;

    // Battlefield sprite heights are multiples of a placement platform's height.
    private static final double HERO_HEIGHT_RATIO = 1.30;
    private static final double NORMAL_ENEMY_HEIGHT_RATIO = 1.00;
    private static final double TANK_ENEMY_HEIGHT_RATIO = 1.20;
    private static final double BOSS_ENEMY_HEIGHT_RATIO = 1.55;
    private static final double SHOP_SPRITE_WIDTH = 28;
    private static final double SHOP_SPRITE_HEIGHT = 33;
    private static final double INFO_SPRITE_WIDTH = 36;
    private static final double INFO_SPRITE_HEIGHT = 32;
    private static final double HEALTH_BAR_WIDTH_RATIO = 0.75;
    private static final double HEALTH_BAR_HEIGHT_RATIO = 0.085;
    private static final double HEALTH_BAR_MIN_HEIGHT = 6;
    private static final double HEALTH_BAR_INSET = 1.25;
    private static final double HEALTH_BAR_GAP = 4;
    private static final double ATTACK_FRAME_SECONDS = 0.08;
    private static final double WALK_FRAME_SECONDS = 0.125;
    private static final double DEATH_FRAME_SECONDS = 0.11;
    private static final int ARCHER_RELEASE_FRAME = 3;
    private static final int GUNNER_RELEASE_FRAME = 4;
    private static final int MAGE_RELEASE_FRAME = 4;
    // Weapon locations within the cropped release poses.
    private static final Point2D BOW_RELEASE = new Point2D(350, 245);
    private static final Point2D GUN_BARREL = new Point2D(350, 215);
    private static final Point2D MAGIC_RELEASE = new Point2D(490, 204);
    private static final int NORMAL_IDLE = 0;
    private static final int TANK_IDLE = 1;
    private static final int BOSS_IDLE = 2;

    private static final Image ARCHER_SHEET = AssetLoader.loadOptionalImage("Hero/Bow/archer_attack_sheet_3x2.png");
    private static final Image GUNNER_SHEET = AssetLoader.loadOptionalImage("Hero/Cannon/cannon_attack_sheet_3x2.png");
    private static final Image MAGE_SHEET = AssetLoader.loadOptionalImage("Hero/Mage/Mage_action.png");
    private static final Image NORMAL_SHEET = AssetLoader.loadOptionalImage("enemies/Normal_Unit/robot_movement.png");
    private static final Image TANK_SHEET = AssetLoader.loadOptionalImage("enemies/Tank_Unit/tank_movement.png");
    private static final Image BOSS_SHEET = AssetLoader.loadOptionalImage("enemies/Boss_Unit/boss_movement.png");
    private static final Image NORMAL_DEATH_SHEET = AssetLoader.loadOptionalImage("enemies/Normal_Unit/robot_death.png");
    private static final Image TANK_DEATH_SHEET = AssetLoader.loadOptionalImage("enemies/Tank_Unit/tank_death.png");
    private static final Image BOSS_DEATH_SHEET = AssetLoader.loadOptionalImage("enemies/Boss_Unit/boss_death.png");

    // Trimmed source frames in sheet order: x, y, width, height, and foot anchor within the crop.
    // The vertical anchor defaults to the bottom unless effects extend below the feet.
    private static final Frame[] ARCHER_FRAMES = {
            new Frame(87, 80, 412, 769, 142),
            new Frame(600, 80, 389, 769, 120),
            new Frame(1104, 27, 392, 822, 113),
            new Frame(83, 861, 387, 843, 114),
            new Frame(574, 867, 422, 837, 120),
            new Frame(1086, 935, 345, 769, 112)
    };
    private static final Frame[] GUNNER_FRAMES = {
            new Frame(126, 186, 338, 677, 169),
            new Frame(548, 6, 446, 857, 265),
            new Frame(1090, 120, 436, 743, 221),
            new Frame(47, 998, 429, 723, 208),
            new Frame(526, 989, 507, 739, 250),
            new Frame(1047, 1046, 416, 682, 203)
    };
    private static final Frame[] MAGE_FRAMES = {
            new Frame(176, 331, 511, 781, 260),
            new Frame(930, 177, 562, 935, 263),
            new Frame(1683, 247, 595, 866, 270),
            new Frame(145, 1151, 579, 1092, 267),
            new Frame(833, 1281, 680, 962, 278),
            new Frame(1622, 1461, 507, 782, 260)
    };
    private static final Frame[] NORMAL_FRAMES = {
            new Frame(8, 54, 327, 787, 163.5),
            new Frame(388, 79, 253, 762, 134),
            new Frame(727, 35, 260, 806, 139),
            new Frame(20, 903, 302, 787, 154),
            new Frame(388, 928, 252, 762, 134),
            new Frame(725, 897, 264, 793, 147)
    };
    private static final Frame[] TANK_FRAMES = {
            new Frame(101, 174, 391, 696, 197),
            new Frame(691, 178, 360, 692, 180),
            new Frame(1356, 181, 292, 689, 146),
            new Frame(113, 1174, 360, 696, 178),
            new Frame(695, 1179, 352, 691, 181),
            new Frame(1349, 1180, 289, 690, 142)
    };
    private static final Frame[] BOSS_FRAMES = {
            new Frame(38, 40, 731, 516, 313),
            new Frame(788, 92, 638, 468, 256),
            new Frame(1466, 19, 499, 541, 249.5),
            new Frame(62, 587, 661, 520, 306),
            new Frame(818, 634, 604, 464, 253),
            new Frame(1466, 583, 413, 524, 237)
    };
    private static final Frame[] NORMAL_DEATH_FRAMES = {
            new Frame(87, 66, 406, 1040, 203),
            new Frame(703, 91, 336, 1015, 170),
            new Frame(1273, 43, 358, 1063, 176),
            new Frame(92, 1301, 397, 902, 198),
            new Frame(589, 2041, 565, 179, 234)
    };
    private static final Frame[] TANK_DEATH_FRAMES = {
            new Frame(100, 182, 396, 688, 195),
            new Frame(686, 105, 366, 764, 183),
            new Frame(1259, 103, 466, 767, 214),
            new Frame(69, 1180, 452, 689, 228),
            new Frame(660, 1547, 457, 351, 205)
    };
    private static final Frame[] BOSS_DEATH_FRAMES = {
            new Frame(38, 28, 731, 528, 313),
            new Frame(787, 92, 639, 468, 256),
            new Frame(1465, 12, 550, 549, 250),
            new Frame(63, 587, 661, 520, 306),
            new Frame(776, 643, 625, 468, 295, 452),
            new Frame(1649, 639, 247, 472, 127, 455)
    };
    private static final String PIXEL_FONT = Font.loadFont(
            GameScreen.class.getResource("/assets/fonts/PressStart2P-Regular.ttf").toExternalForm(), 16).getFamily();
    private static final Color CREAM = Color.web("#FFF0CA");
    private static final Color GOLD = Color.web("#FFD57C");
    private static final Color MUTED = Color.web("#D4B892");
    private static final Color INK = Color.web("#352619");
    private static final String BUTTON_STYLE =
            "-fx-background-color: transparent; -fx-border-width: 0; -fx-padding: 0;";
    private static final String FOCUS_STYLE =
            "-fx-border-color: #fff0ca; -fx-border-width: 2; -fx-border-insets: -3;";
    private static final Image BUTTON_NORMAL = AssetLoader.loadImage(BUTTONS + "button_normal.png");
    private static final Image BUTTON_HOVER = AssetLoader.loadImage(BUTTONS + "button_hover.png");
    private static final Image BUTTON_PRESSED = AssetLoader.loadImage(BUTTONS + "button_pressed.png");
    private static final Image BUTTON_DISABLED = AssetLoader.loadImage(BUTTONS + "button_disabled.png");
    private static final Image CARD_NORMAL = AssetLoader.loadImage(GAMEPLAY + "card_normal.png");
    private static final Image CARD_SELECTED = AssetLoader.loadImage(GAMEPLAY + "card_selected.png");
    private static final Image CARD_DISABLED = AssetLoader.loadImage(GAMEPLAY + "card_disabled.png");

    private final GameController controller;
    private final Runnable restartGame;
    private final Runnable returnToMainMenu;
    private final SoundManager sound;
    private final double platformHeight;
    private final StackPane root;
    private final StackPane overlay = new StackPane();
    private final StackPane battlefield = new StackPane();
    private final StackPane map = new StackPane();
    private final Scale mapScale = new Scale();
    private final Pane enemyLayer = new Pane();
    private final Pane towerLayer = new Pane();
    private final ProjectileEffects projectileLayer = new ProjectileEffects();
    private final Pane healthLayer = new Pane();
    private final Pane effectLayer = new Pane();
    private final Map<Hero, SpriteAnimation> heroSprites = new LinkedHashMap<>();
    private final Circle rangeArea = new Circle();
    private final ImageView rangeRing = AssetLoader.imageView(GAMEPLAY + "range_ring.png", 0, 0);
    private final Group rangeIndicator = new Group(rangeArea, rangeRing);
    private final ImageView deploymentPreview;
    private final ImageView heroInfoPortrait = spriteView(INFO_SPRITE_WIDTH, INFO_SPRITE_HEIGHT);
    private final Label baseHpLabel = pixelLabel("", 14, CREAM);
    private final Label goldLabel = pixelLabel("", 14, CREAM);
    private final Label waveLabel = pixelLabel("", 14, CREAM);
    private final Label towerHint = pixelLabel("", 8, INK);
    private final Label towerTitle = pixelLabel("", 8, INK);
    private final Label levelLabel = pixelLabel("", 8, CREAM);
    private final Label damageLabel = pixelLabel("", 8, CREAM);
    private final Label rangeLabel = pixelLabel("", 8, CREAM);
    private final Label intervalLabel = pixelLabel("", 8, CREAM);
    private final Label upgradeCostLabel = pixelLabel("", 8, INK);
    private final VBox towerDetails = new VBox(3);
    private final VBox upgradeDetails = new VBox(2, heroInfoPortrait, towerTitle, upgradeCostLabel);
    private final Button pauseButton;
    private final Button startWaveButton;
    private final Button upgradeButton;
    private final Map<Button, Integer> shopPrices = new LinkedHashMap<>();
    private Hero selectedTower;
    private Hero inspectedTower;
    private Button selectedTowerButton;
    private Rectangle hoveredPlatform;
    private int hoveredPlatformIndex;
    private int currentGold;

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

    public StackPane getRoot() {
        return root;
    }

    private void layoutBattlefield() {
        double width = battlefield.getWidth();
        double height = battlefield.getHeight();
        double scale = Math.min(width / GameMap.WIDTH, height / GameMap.HEIGHT);
        mapScale.setX(scale);
        mapScale.setY(scale);
        map.resizeRelocate((width - GameMap.WIDTH * scale) / 2, (height - GameMap.HEIGHT * scale) / 2,
                GameMap.WIDTH, GameMap.HEIGHT);
    }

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

    private Rectangle platformShape(Rectangle2D bounds) {
        Rectangle rectangle = new Rectangle(bounds.getMinX(), bounds.getMinY(), bounds.getWidth(), bounds.getHeight());
        rectangle.setFill(Color.TRANSPARENT);
        return rectangle;
    }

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

    public void addTower(Hero tower) {
        SpriteAnimation visual = createAnimation(heroSheet(tower), heroFrames(tower), 0,
                HERO_HEIGHT_RATIO, ATTACK_FRAME_SECONDS);
        visual.setTranslateX(tower.getX());
        visual.setTranslateY(tower.getY());
        heroSprites.put(tower, visual);
        towerLayer.getChildren().add(visual);
    }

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

    private void positionHero(ImageView sprite, Hero hero, double x, double y) {
        setHeroSprite(sprite, hero);
        sprite.setTranslateX(x);
        sprite.setTranslateY(y);
    }

    private ImageView createBattlefieldSprite(double heightRatio) {
        return spriteView(0, platformHeight * heightRatio);
    }

    private SpriteAnimation createAnimation(Image sheet, Frame[] frames, int idle, double heightRatio,
                                            double frameSeconds) {
        double scale = platformHeight * heightRatio / frames[idle].viewport().getHeight();
        return new SpriteAnimation(sheet, frames, idle, scale, frameSeconds);
    }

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

    private static ImageView spriteView(double width, double height) {
        ImageView view = new ImageView();
        view.setFitWidth(width);
        view.setFitHeight(height);
        view.setPreserveRatio(true);
        view.setSmooth(false);
        view.setMouseTransparent(true);
        return view;
    }

    private void setHeroSprite(ImageView view, Hero hero) {
        Frame idle = heroFrames(hero)[0];
        view.setImage(heroSheet(hero));
        view.setViewport(idle.viewport());
        view.setX(-view.getLayoutBounds().getWidth() * idle.feetX() / idle.viewport().getWidth());
        view.setY(-view.getLayoutBounds().getHeight());
    }

    private Image heroSheet(Hero hero) {
        if (hero instanceof Gunner) {
            return GUNNER_SHEET;
        }
        return hero instanceof Mage ? MAGE_SHEET : ARCHER_SHEET;
    }

    private Frame[] heroFrames(Hero hero) {
        if (hero instanceof Gunner) {
            return GUNNER_FRAMES;
        }
        return hero instanceof Mage ? MAGE_FRAMES : ARCHER_FRAMES;
    }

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

    private void selectTower(Hero tower, Button button) {
        clearTowerSelection();
        selectedTower = tower;
        selectedTowerButton = button;
        refreshShop();
        towerHint.setText("Deploy hero\non a pad.");
        updatePlacementPreview();
    }

    private void clearTowerSelection() {
        selectedTower = null;
        selectedTowerButton = null;
        inspectedTower = null;
        rangeIndicator.setVisible(false);
        updatePlacementPreview();
        refreshShop();
        updateTowerInfo();
    }

    private void showTowerInfo(Hero tower) {
        selectedTower = null;
        selectedTowerButton = null;
        inspectedTower = tower;
        updatePlacementPreview();
        refreshShop();
        updateTowerInfo();
    }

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

    private String heroName(Hero tower) {
        if (tower instanceof Gunner) {
            return "GUNNER";
        }
        if (tower instanceof Mage) {
            return "MAGE";
        }
        return "ARCHER";
    }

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

    public void removeEnemy(int index, Enemy enemy) {
        SpriteAnimation sprite = (SpriteAnimation) enemyLayer.getChildren().remove(index);
        healthLayer.getChildren().remove(index);
        if (enemy.isDead() && !enemy.hasReachedBase()) {
            playEnemyDeath(enemy, sprite.isFacingRight());
        }
    }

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

    public void addProjectile(Projectile projectile) {
        projectileLayer.addShot(projectile);
    }

    public void finishProjectile(int index, Projectile projectile) {
        projectileLayer.finishShot(index, projectile);
    }

    public void updateProjectiles(List<Projectile> projectiles) {
        projectileLayer.updateShots(projectiles);
    }

    public void updateProjectileImpacts(double deltaTime) {
        projectileLayer.updateImpacts(deltaTime);
    }

    public void clearCombatVisuals() {
        projectileLayer.clear();
        effectLayer.getChildren().clear();
        for (SpriteAnimation sprite : heroSprites.values()) {
            sprite.stop();
        }
    }

    public void setBaseHp(int baseHp) {
        baseHpLabel.setText(Integer.toString(baseHp));
    }

    public void setGold(int gold) {
        currentGold = gold;
        goldLabel.setText(Integer.toString(gold));
        refreshShop();
        updatePlacementPreview();
        if (inspectedTower != null) {
            updateTowerInfo();
        }
    }

    public void setWaveStatus(int waveNumber, boolean active) {
        waveLabel.setText(waveNumber + " / " + WaveManager.getTotalWaves());
        startWaveButton.setDisable(active);
    }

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

    private void placeHudItem(Pane controls, Node item, double x, double width, DoubleBinding scale) {
        StackPane slot = new StackPane(item);
        slot.layoutXProperty().bind(scale.multiply(x));
        slot.layoutYProperty().bind(scale.multiply(24));
        slot.prefWidthProperty().bind(scale.multiply(width));
        slot.prefHeightProperty().bind(scale.multiply(49));
        controls.getChildren().add(slot);
    }

    private HBox hudStatus(String caption, Label value, String icon) {
        VBox text = new VBox(4, pixelLabel(caption, 8, GOLD), value);
        HBox status = new HBox(9, icon(icon, 23), text);
        status.setAlignment(Pos.CENTER_LEFT);
        status.setFillHeight(false);
        return status;
    }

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

    private VBox createHeroShop() {
        VBox shop = new VBox(6, pixelLabel("HERO SHOP", 12, GOLD),
                createHeroCard(() -> new Archer(0, 0)),
                createHeroCard(() -> new Gunner(0, 0)),
                createHeroCard(() -> new Mage(0, 0)));
        shop.setAlignment(Pos.CENTER);
        return shop;
    }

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

    private void refreshShop() {
        for (Map.Entry<Button, Integer> entry : shopPrices.entrySet()) {
            Button card = entry.getKey();
            card.setDisable(currentGold < entry.getValue());
            updateCard(card);
        }
    }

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

    private HBox statRow(String icon, Label label) {
        HBox row = new HBox(5, icon(icon, 13), label);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private ImageView icon(String filename, double size) {
        return AssetLoader.imageView(ICONS + filename, size, size);
    }

    private void placeInPanel(Pane panel, Node node, double x, double y, double width, double height) {
        StackPane slot = new StackPane(node);
        slot.setPrefSize(width, height);
        slot.relocate(x, y);
        panel.getChildren().add(slot);
    }

    private Button createStartWaveButton() {
        return texturedButton("START WAVE", 186, 13, null, controller::startWave);
    }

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

    private void updateButtonTexture(Button button, ImageView texture) {
        if (button.isDisabled()) {
            texture.setImage(BUTTON_DISABLED);
        } else if (button.isArmed()) {
            texture.setImage(BUTTON_PRESSED);
        } else {
            texture.setImage(button.isHover() ? BUTTON_HOVER : BUTTON_NORMAL);
        }
    }

    private void playClick() {
        sound.playEffect(Effect.CLICK);
    }

    public void showPauseMenu() {
        showPauseMenu(false);
    }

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

    private void showPauseSettings() {
        Runnable backToPause = () -> showPauseMenu(true);
        Button back = popupButton("BACK", backToPause);
        VBox body = new VBox(16, GameOverPopup.banner("SETTINGS", "settings_banner.png", 260),
                MainMenu.createSettingsControls(sound), back);
        StackPane panel = new StackPane();
        GameOverPopup.setPanel(panel, "pause_panel.png", 554, body);
        showOverlay(panel, back, backToPause);
    }

    public void hidePauseMenu() {
        clearOverlay();
        setDisable(false);
        pauseButton.requestFocus();
    }

    public void clearOverlay() {
        overlay.setVisible(false);
        overlay.getChildren().clear();
        overlay.setOnKeyPressed(null);
    }

    public void showGameResult(boolean victory, int wave, int baseHp, int gold) {
        clearTowerSelection();
        clearCombatVisuals();
        Button replay = popupButton(victory ? "PLAY AGAIN" : "TRY AGAIN", restartGame);
        Button menu = popupButton("MAIN MENU", returnToMainMenu);
        GameOverPopup result = new GameOverPopup(victory, wave, baseHp, gold, replay, menu);
        showOverlay(result, replay, null);
    }

    private Button popupButton(String title, Runnable action) {
        return texturedButton(title, 185, 12, null, action);
    }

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

    static Label pixelLabel(String text, double size, Color color) {
        Label label = new Label(text);
        label.setFont(Font.font(PIXEL_FONT, size));
        label.setTextFill(color);
        return label;
    }
}
