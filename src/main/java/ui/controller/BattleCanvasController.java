package ui.controller;

import javafx.animation.FadeTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;
import droids.Droid;
import arena.Arena;
import ui.util.SceneLoader;

public class BattleCanvasController implements BattleVisualiser {

    @FXML
    private ImageView arenaBackground;

    @FXML
    private ImageView droidAImage;

    @FXML
    private ImageView droidBImage;

    @FXML
    private Label droidALabel;

    @FXML
    private Label droidBLabel;

    @FXML
    private ProgressBar hpBarA;

    @FXML
    private ProgressBar hpBarB;

    @FXML
    private ImageView attackEffect;

    @FXML
    private ImageView healEffect;

    @FXML
    private ImageView buffEffect;

    @FXML
    private Label messageLabel;

    private Droid currentA;
    private Droid currentB;

    @Override
    public void setupArena(Arena arena, Droid droidA, Droid droidB) {
        currentA = droidA;
        currentB = droidB;

        String imageName = switch (arena.getName()) {
            case "Field" -> "field_arena.jpg";
            case "City" -> "city_arena.png";
            case "Forest" -> "forest_arena.jpg";
            case "Desert" -> "desert_arena.jpg";
            default -> "field_arena.jpg";
        };

        arenaBackground.setImage(loadImage(imageName));
        droidAImage.setImage(loadImage(getDroidImage(droidA)));
        droidALabel.setText(droidA.getName());
        hpBarA.setProgress(1.0);

        droidBImage.setImage(loadImage(getDroidImage(droidB)));
        droidBLabel.setText(droidB.getName());
        hpBarB.setProgress(1.0);

        messageLabel.setText("Початок бою!");
    }

    public void showAttack(Droid attacker, Droid target) {
        ImageView effect = attackEffect;
        effect.setImage(loadImage("attack.png"));
        effect.setLayoutX(getEffectX(target));
        effect.setLayoutY(getEffectY(target));
        playEffect(effect);
        showMessage(attacker.getName() + " атакує " + target.getName());
    }


    public void showHeal(Droid healer, Droid target) {
        ImageView effect = healEffect;
        effect.setImage(loadImage("heal.png"));
        effect.setLayoutX(getEffectX(target));
        effect.setLayoutY(getEffectY(target));
        playEffect(effect);
        showMessage(healer.getName() + " лікує " + target.getName());
    }


    public void showBuff(Droid strategist, Droid target) {
        ImageView effect = buffEffect;
        effect.setImage(loadImage("buff.png"));
        effect.setLayoutX(getEffectX(target));
        effect.setLayoutY(getEffectY(target));
        playEffect(effect);
        showMessage(strategist.getName() + " підсилює " + target.getName());
    }


    public void updateHP(Droid droidA, double hpA, double maxA, Droid droidB, double hpB, double maxB) {
        hpBarA.setProgress(hpA / maxA);
        hpBarB.setProgress(hpB / maxB);
    }


    public void showVictory(Droid winner) {
        showMessage("🏆 Переможець: " + winner.getName());
    }


    public void showMessage(String message) {
        messageLabel.setText(message);
    }

    private void playEffect(ImageView effect) {
        effect.setVisible(true);
        FadeTransition ft = new FadeTransition(Duration.seconds(2), effect);
        ft.setFromValue(1.0);
        ft.setToValue(0.0);
        ft.setOnFinished(e -> effect.setVisible(false));
        ft.play();
    }

    private double getEffectX(Droid target) {
        return target == currentA ? 100 : 650;
    }

    private double getEffectY(Droid target) {
        return 200;
    }

    private Image loadImage(String filename) {
        var stream = getClass().getResourceAsStream("/images/" + filename);
        if (stream == null) {
            System.err.println("Зображення не знайдено: " + filename);
            return new Image(getClass().getResourceAsStream("/images/field_arena.jpg")); // запасне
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

    @Override
    public void showDeathEffect(Droid deadDroid) {
        if (deadDroid == currentA) {
            droidAImage.setImage(loadImage("dead.png"));
        } else if (deadDroid == currentB) {
            droidBImage.setImage(loadImage("dead.png"));
        }
    }

    @FXML
    private void handleBack(ActionEvent event) {
        SceneLoader.loadScene(event, "/ui/DroidSelection.fxml");
    }
}
