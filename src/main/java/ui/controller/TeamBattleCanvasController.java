package ui.controller;

import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import arena.Arena;
import droids.Droid;
import ui.util.SceneLoader;

import java.util.*;

public class TeamBattleCanvasController implements BattleVisualiser {

    @FXML
    private ImageView arenaBackground;

    @FXML
    private Label roundLabel;

    @FXML
    private VBox teamABox;

    @FXML
    private VBox teamBBox;

    @FXML
    private Label messageLabel;

    @FXML
    private ImageView attackEffect;

    @FXML
    private ImageView healEffect;

    @FXML
    private ImageView buffEffect;

    @FXML
    private Label damageALabel;

    @FXML
    private Label damageBLabel;


    private final Map<Droid, ProgressBar> hpBars = new HashMap<>();
    private final Map<Droid, VBox> droidBoxes = new HashMap<>();

    @Override
    public void setupArena(Arena arena, List<Droid> teamA, List<Droid> teamB) {
        String imageName = switch (arena.getName()) {
            case "Field" -> "field_arena.jpg";
            case "City" -> "city_arena.png";
            case "Forest" -> "forest_arena.jpg";
            case "Desert" -> "desert_arena.jpg";
            default -> "field_arena.jpg";
        };
        arenaBackground.setImage(loadImage(imageName));

        teamABox.getChildren().clear();
        teamBBox.getChildren().clear();
        hpBars.clear();
        droidBoxes.clear();

        for (Droid d : teamA) {
            VBox box = createDroidBox(d);
            teamABox.getChildren().add(box);
        }

        for (Droid d : teamB) {
            VBox box = createDroidBox(d);
            teamBBox.getChildren().add(box);
        }

        messageLabel.setText("Початок командного бою!");
    }

    private VBox createDroidBox(Droid droid) {
        ImageView image = new ImageView(loadImage(getDroidImage(droid)));
        image.setFitWidth(80);
        image.setFitHeight(80);

        Label label = new Label(droid.getName());
        label.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");

        ProgressBar bar = new ProgressBar(1.0);
        bar.setPrefWidth(80);

        VBox box = new VBox(image, label, bar);
        box.setSpacing(5);
        box.setStyle("-fx-alignment: center;");

        hpBars.put(droid, bar);
        droidBoxes.put(droid, box);
        return box;
    }

    @Override
    public void updateHP(Droid droid, double hp, double maxHp) {
        ProgressBar bar = hpBars.get(droid);
        if (bar != null) {
            bar.setProgress(Math.max(0.0, Math.min(1.0, hp / maxHp)));
        }
    }

    @Override
    public void showAttack(Droid attacker, Droid target) {
        showEffect(attackEffect, target, "attack.png");
        showMessage(attacker.getName() + " атакує " + target.getName());
    }

    @Override
    public void showHeal(Droid healer, Droid target) {
        showEffect(healEffect, target, "heal.png");
        showMessage(healer.getName() + " лікує " + target.getName());
    }

    @Override
    public void showBuff(Droid strategist, Droid target) {
        showEffect(buffEffect, target, "buff.png");
        showMessage(strategist.getName() + " підсилює " + target.getName());
    }

    @Override
    public void showVictory(Droid winner) {
        showMessage("🏆 Переможець: " + winner.getName());
    }

    @Override
    public void showMessage(String message) {
        messageLabel.setText(message);
    }

    @Override
    public void updateDamageStats(int damageA, int damageB) {
        Platform.runLater(() -> {
            damageALabel.setText("Урон A: " + damageA);
            damageBLabel.setText("Урон B: " + damageB);
            damageALabel.setVisible(true);
            damageBLabel.setVisible(true);
        });
    }

    private void showEffect(ImageView effect, Droid target, String imageFile) {
        VBox box = droidBoxes.get(target);
        if (box == null) return;

        double x = box.localToScene(box.getBoundsInLocal()).getMinX() + 40;
        double y = box.localToScene(box.getBoundsInLocal()).getMinY() + 40;

        effect.setImage(loadImage(imageFile));
        effect.setLayoutX(x);
        effect.setLayoutY(y);
        effect.setVisible(true);

        FadeTransition ft = new FadeTransition(Duration.seconds(2.8), effect);
        ft.setFromValue(1.0);
        ft.setToValue(0.0);
        ft.setOnFinished(e -> effect.setVisible(false));
        ft.play();
    }

    @Override
    public void showDeathEffect(Droid deadDroid) {
        VBox box = droidBoxes.get(deadDroid);
        if (box == null) return;

        ImageView image = (ImageView) box.getChildren().get(0);
        image.setImage(loadImage("dead.png"));
    }

    private Image loadImage(String filename) {
        var stream = getClass().getResourceAsStream("/images/" + filename);
        if (stream == null) {
            System.err.println("Зображення не знайдено: " + filename);
            return new Image(getClass().getResourceAsStream("/images/field_arena.jpg"));
        }
        return new Image(stream);
    }

    private String getDroidImage(Droid droid) {
        return switch (droid.getType()) {
            case "1" -> "assault.png";
            case "2" -> "tank.png";
            case "3" -> "sniper.png";
            case "4" -> "medic.png";
            case "5" -> "strategic.png";
            default -> "assault.png";
        };
    }

    public void setDamageStatsVisible(boolean visible) {
        damageALabel.setVisible(visible);
        damageBLabel.setVisible(visible);
    }

    public void showRoundNumber(int round) {
        roundLabel.setText("Раунд " + round);
        roundLabel.setVisible(true);
    }

    @FXML
    private void handleBack(ActionEvent event) {
        SceneLoader.loadScene(event, "/ui/DroidSelection.fxml");
    }
}
