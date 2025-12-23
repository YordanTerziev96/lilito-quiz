package com.example.lilito;

import javafx.animation.AnimationTimer;
import javafx.animation.FadeTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

public class HelloApplication extends Application {
    private final List<String> questions = List.of(
            "Къде живее Дядо Коледа?",
            "Какъв подарък искаш да получиш от Дядо Коледа?",
            "Как се казва любимият елен на Дядо Коледа?"
    );

    private final List<String> hints = List.of(
            "Кой полюс? 🙂",
            "Много е вкусно и винаги го изяждаш",
            "Започва с буквата 'Р'"
    );

    private final List<String> answers = List.of(
            "северния полюс",
            "луканка",
            "рудолф"
    );

    private int currentIndex = 0;

    @Override
    public void start(Stage stage) {
        ImageView santaGif = new ImageView(
                new Image(Objects.requireNonNull(getClass().getResource("/santa_wave.gif")).toExternalForm())
        );
        ImageView grinchGif = new ImageView(
                new Image(Objects.requireNonNull(getClass().getResource("/grinch.gif")).toExternalForm())
        );

        Label hintLabel = new Label("");
        hintLabel.setTextFill(Color.LIGHTBLUE);
        hintLabel.setFont(Font.font("Arial", 30));
        hintLabel.setWrapText(true);
        hintLabel.setMaxWidth(450);
        hintLabel.setVisible(false);

        Tooltip grinchTip = new Tooltip("Нуждаеш се от помощ? 😈");
        grinchTip.getStyleClass().add("grinch-tooltip");
        Tooltip santaTip = new Tooltip("Кликни за подсказка 🎅");
        santaTip.getStyleClass().add("santa-tooltip");


        Tooltip.install(santaGif, santaTip);
        Tooltip.install(grinchGif, grinchTip);

        configureGifs(santaGif, hintLabel);
        configureGifs(grinchGif, hintLabel);

        Label questionLabel = new Label(questions.get(currentIndex));
        questionLabel.setTextFill(Color.LIGHTGRAY);
        questionLabel.setFont(Font.font("Arial", 40));
        questionLabel.setWrapText(true);
        questionLabel.setMaxWidth(500);

        TextField answerField = new TextField();
        answerField.setMaxWidth(250);

        Label feedbackLabel = new Label("");
        feedbackLabel.setFont(Font.font("Arial", 30));

        ImageView rewardView = new ImageView(
                new Image(Objects.requireNonNull(getClass().getResourceAsStream("/christmas.png")))
        );
        rewardView.setFitWidth(120);
        rewardView.setPreserveRatio(true);
        rewardView.setVisible(false);

        Button checkButton = new Button("Продължи");
        Button hintButton = new Button("Подсказка");

        hintButton.setOnAction(e -> {
            hintLabel.setText(hints.get(currentIndex));
            hintLabel.setVisible(true);

            FadeTransition fadeIn = new FadeTransition(Duration.millis(300), hintLabel);
            fadeIn.setFromValue(0);
            fadeIn.setToValue(1);
            fadeIn.play();
        });

        checkButton.setOnAction(e -> {
            String userAnswer = answerField.getText().trim().toLowerCase();

            if (userAnswer.equals(answers.get(currentIndex))) {
                feedbackLabel.setTextFill(Color.LIGHTGREEN);
                feedbackLabel.setText("Верен отговор ❤️");
                grinchGif.setVisible(false);
                santaGif.setVisible(true);


                currentIndex++;
                answerField.clear();
                hintLabel.setVisible(false);

                if (currentIndex < questions.size()) {
                    FadeTransition fadeOut = new FadeTransition(Duration.millis(250), questionLabel);
                    fadeOut.setFromValue(1);
                    fadeOut.setToValue(0);
                    fadeOut.setOnFinished(ev -> {
                        questionLabel.setText(questions.get(currentIndex));
                        FadeTransition fadeIn = new FadeTransition(Duration.millis(250), questionLabel);
                        fadeIn.setFromValue(0);
                        fadeIn.setToValue(1);
                        fadeIn.play();
                    });
                    fadeOut.play();
                } else {
                    questionLabel.setText("Браво, Лили! Ти завърши успешно куиза на Дядо Коледа! 🎄 " +
                            "Виж какво има в микровълновата!");
                    answerField.setVisible(false);
                    hintButton.setVisible(false);
                    checkButton.setDisable(true);

                    rewardView.setVisible(true);
                    FadeTransition rewardFade = new FadeTransition(Duration.millis(600), rewardView);
                    rewardFade.setFromValue(0);
                    rewardFade.setToValue(1);
                    rewardFade.play();
                }
            } else {
                feedbackLabel.setTextFill(Color.SALMON);
                feedbackLabel.setText("Почти 😊 Опитай пак");
                grinchGif.setVisible(true);
                santaGif.setVisible(false);
            }
        });

        VBox content = new VBox(
                15,
                questionLabel,
                answerField,
                checkButton,
                hintButton,
                hintLabel,
                feedbackLabel,
                rewardView
        );
        content.setAlignment(Pos.CENTER);
        content.setStyle("-fx-padding: 50;");

        Pane snowLayer = createSnowLayer(2400, 1300);
        Scene scene = getScene(snowLayer, content, santaGif, grinchGif);
        scene.getStylesheets().add(
                Objects.requireNonNull(
                        getClass().getResource("/styles.css")
                ).toExternalForm()
        );

        stage.setTitle("Куиз за Лили!");
        stage.setResizable(false);
        stage.setScene(scene);
        stage.show();
    }

    private void configureGifs(ImageView imgView, Label hintLabel) {
        imgView.setFitWidth(220);
        imgView.setPreserveRatio(true);
        imgView.setVisible(false);
        imgView.setLayoutX(1700); // right side
        imgView.setLayoutY(650);  // bottom-ish
        imgView.setOnMouseClicked(e -> {
            bounce(imgView);
            showHint(hintLabel);
        });
        imgView.setOnMouseEntered(e -> imgView.setCursor(Cursor.HAND));
    }

    private void showHint(Label hintLabel) {
        hintLabel.setText(hints.get(currentIndex));
        hintLabel.setVisible(true);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(300), hintLabel);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();
    }

    private void bounce(Node node) {
        ScaleTransition st = new ScaleTransition(Duration.millis(120), node);
        st.setFromX(1);
        st.setToX(1.1);
        st.setFromY(1);
        st.setToY(1.1);
        st.setAutoReverse(true);
        st.setCycleCount(2);
        st.play();
    }

    private Scene getScene(Pane snowLayer, VBox content, ImageView santaGif, ImageView grinchGif) {
        Pane characterLayer = new Pane();
        characterLayer.setPickOnBounds(false);
        characterLayer.getChildren().addAll(santaGif, grinchGif);

        StackPane root = new StackPane(
                snowLayer,
                content,
                characterLayer
        );

        root.setStyle("-fx-background-color: linear-gradient(to bottom, #1c1c1c, #2a2a2a);");

        Scene scene = new Scene(root, 2400, 1300);
        scene.setOnKeyPressed(event -> {
            if (event.isControlDown() && event.getCode() == KeyCode.L) {
                showHiddenStage();
            }
        });
        return scene;
    }

    private Pane createSnowLayer(double width, double height) {
        Pane snowPane = new Pane();
        snowPane.setPrefSize(width, height);

        Random random = new Random();
        List<Circle> snowflakes = new ArrayList<>();

        int snowCount = 200;

        for (int i = 0; i < snowCount; i++) {
            Circle snow = new Circle(
                    random.nextDouble(2, 10), // size
                    Color.rgb(255, 255, 255, 0.8)
            );

            snow.setCenterX(random.nextDouble(width));
            snow.setCenterY(random.nextDouble(height));

            snowflakes.add(snow);
            snowPane.getChildren().add(snow);
        }

        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                for (Circle snow : snowflakes) {
                    snow.setCenterY(snow.getCenterY() + 0.7);

                    if (snow.getCenterY() > height) {
                        snow.setCenterY(0);
                        snow.setCenterX(random.nextDouble(width));
                    }
                }
            }
        };

        timer.start();
        return snowPane;
    }

    private void showHiddenStage() {
        Stage hiddenStage = new Stage();
        hiddenStage.setTitle("");

        Label hiddenLabel = new Label("Ако някога се усъмниш – Дядо Коледа е винаги тук.");
        hiddenLabel.setWrapText(true);
        hiddenLabel.setTextFill(Color.WHITE);
        hiddenLabel.setFont(Font.font("Segoe UI", 22));
        hiddenLabel.setAlignment(Pos.CENTER);

        VBox root = new VBox(hiddenLabel);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #121212; -fx-padding: 40;");

        Scene scene = new Scene(root, 500, 200);

        // ESC затваря
        scene.setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case ESCAPE -> hiddenStage.close();
            }
        });

        hiddenStage.setScene(scene);
        hiddenStage.setResizable(false);
        hiddenStage.show();
    }

    //Waving animation
    private RotateTransition createWave(ImageView arm) {
        RotateTransition wave = new RotateTransition(Duration.millis(300), arm);
        wave.setFromAngle(0);
        wave.setToAngle(30);
        wave.setAutoReverse(true);
        wave.setCycleCount(6);
        return wave;
    }


    public static void main(String[] args) {
        launch();
    }
}