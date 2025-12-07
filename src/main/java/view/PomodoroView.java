package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import model.PomodoroSession;
import service.PomodoroService;
import service.StorageService;

public class PomodoroView {

    private final VBox root;

    private final Label timeLabel;
    private final Label stateLabel;

    private final Button startButton;
    private final Button pauseButton;
    private final Button stopButton;
    private final Button applyButton;

    private final Spinner<Integer> focusPicker;
    private final Spinner<Integer> breakPicker;

    private final WaterCanvas waterCanvas;

    private PomodoroService service;
    private final StorageService storage = new StorageService();

    private int totalSeconds = 25 * 60;   // 기본 포모도로 시간

    public PomodoroView() {

        root = new VBox(12);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(18));
        root.getStyleClass().add("card");

        // Title
        Label title = new Label("Pomodoro Timer");
        title.getStyleClass().add("card-title");

        // Timer Label
        timeLabel = new Label("25:00");
        timeLabel.getStyleClass().add("timer-label");

        // State Label
        stateLabel = new Label("대기 중");
        stateLabel.getStyleClass().add("state-label");
        timeLabel.setStyle("-fx-font-family: 'Monospaced';");
        timeLabel.setMinWidth(140);
        timeLabel.setMaxWidth(Region.USE_PREF_SIZE);
        timeLabel.setAlignment(Pos.CENTER);

        // Buttons
        startButton = new Button("시작");
        pauseButton = new Button("일시정지");
        stopButton = new Button("리셋");

        startButton.getStyleClass().add("primary-button");
        pauseButton.getStyleClass().add("secondary-button");
        stopButton.getStyleClass().add("secondary-button");

        HBox buttonBox = new HBox(10, startButton, pauseButton, stopButton);
        buttonBox.setAlignment(Pos.CENTER);

        // Duration controls
        focusPicker = new Spinner<>(1, 120, 25);
        focusPicker.setPrefWidth(110);
        focusPicker.setMinWidth(110);
        focusPicker.setEditable(true);
        focusPicker.getEditor().setStyle(
                "-fx-background-color: #2a2d31; " +
                "-fx-text-fill: #e5e7eb; " +
                "-fx-padding: 6 10 6 10; " +
                "-fx-font-size: 15px;"
        );
        focusPicker.setStyle(
                "-fx-background-color: #2a2d31; " +
                "-fx-background-radius: 10; " +
                "-fx-border-radius: 10; " +
                "-fx-border-color: #3f4247; " +
                "-fx-border-width: 1.2;"
        );

        breakPicker = new Spinner<>(1, 120, 5);
        breakPicker.setPrefWidth(110);
        breakPicker.setMinWidth(110);
        breakPicker.setEditable(true);
        breakPicker.getEditor().setStyle(
                "-fx-background-color: #2a2d31; " +
                "-fx-text-fill: #e5e7eb; " +
                "-fx-padding: 6 10 6 10; " +
                "-fx-font-size: 15px;"
        );
        breakPicker.setStyle(
                "-fx-background-color: #2a2d31; " +
                "-fx-background-radius: 10; " +
                "-fx-border-radius: 10; " +
                "-fx-border-color: #3f4247; " +
                "-fx-border-width: 1.2;"
        );

        Label focusLabel = new Label("집중(분)");
        focusLabel.setMinWidth(70);
        focusLabel.setMaxWidth(Region.USE_PREF_SIZE);
        Label breakLabel = new Label("휴식(분)");
        breakLabel.setMinWidth(70);
        breakLabel.setMaxWidth(Region.USE_PREF_SIZE);

        HBox focusBox = new HBox(6, focusLabel, focusPicker);
        focusBox.setAlignment(Pos.CENTER_LEFT);

        HBox breakBox = new HBox(6, breakLabel, breakPicker);
        breakBox.setAlignment(Pos.CENTER_LEFT);

        HBox settingsBox = new HBox(25, focusBox, breakBox);
        settingsBox.setAlignment(Pos.CENTER);

        applyButton = new Button("시간 적용");
        applyButton.getStyleClass().add("secondary-button");

        // 🎨 Water Animation Canvas
        waterCanvas = new WaterCanvas(280, 160);
        waterCanvas.setWaterColor(Color.web("#ff7a3c")); // 집중 모드 기본색


        // ===== Service 연결 (MVC) =====

        service = new PomodoroService(
                remainingSeconds -> {
                    updateTimeLabel(remainingSeconds);
                    double progress = (double) remainingSeconds / totalSeconds;
                    waterCanvas.setProgress(progress);
                },
                newState -> {
                    switch (newState) {
                        case FOCUS -> {
                            stateLabel.setText("집중");
                            waterCanvas.setWaterColor(Color.web("#ff7a3c"));
                            timeLabel.setTextFill(Color.web("#ff7a3c"));
                        }
                        case BREAK -> {
                            stateLabel.setText("휴식");
                            waterCanvas.setWaterColor(Color.web("#4cc9f0"));
                            timeLabel.setTextFill(Color.web("#f0f8ff"));
                        }
                        case STOPPED -> {
                            stateLabel.setText("대기중");
                            waterCanvas.setWaterColor(Color.web("#3a3f47"));
                            timeLabel.setTextFill(Color.web("#e5e7eb"));
                        }
                    }
                },
                this::savePomodoroSession
        );


        // 버튼 이벤트
        startButton.setOnAction(e -> {
            totalSeconds = service.getFocusMinutes() * 60;
            service.startFocus();
        });

        pauseButton.setOnAction(e -> service.pause());
        stopButton.setOnAction(e -> {
            service.stop();
            waterCanvas.setProgress(1.0);
        });

        applyButton.setOnAction(e -> {
            service.setDurations(focusPicker.getValue(), breakPicker.getValue());
            totalSeconds = focusPicker.getValue() * 60;
            updateTimeLabel(totalSeconds);
            waterCanvas.setProgress(1.0);
        });


        StackPane timerPane = new StackPane(waterCanvas, timeLabel);
        timerPane.setPrefHeight(170);
        timerPane.setAlignment(Pos.CENTER);

        root.getChildren().addAll(
                title, timerPane, stateLabel,
                buttonBox, settingsBox, applyButton
        );
    }

    private void updateTimeLabel(int remaining) {
        int m = remaining / 60;
        int s = remaining % 60;
        timeLabel.setText(String.format("%02d:%02d", m, s));
    }

    private void savePomodoroSession(PomodoroSession session) {
        java.util.List<PomodoroSession> sessions = storage.loadPomodoroSessions();
        sessions.add(session);
        storage.savePomodoroSessions(sessions);
    }

    public VBox getView() {
        return root;
    }
}