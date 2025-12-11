package app;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import view.CalendarView;
import view.HelpView;
import view.PomodoroView;
import view.SearchView;
import view.TodoView;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        CalendarView calendarView = new CalendarView();
        PomodoroView pomodoroView = new PomodoroView();
        TodoView todoView = new TodoView();
        view.CalendarStatsView statsView = new view.CalendarStatsView();
        view.SettingsView settingsView = new view.SettingsView();
        SearchView searchView = new SearchView();
        view.DataExportImportView dataView = new view.DataExportImportView();

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));
        HBox navBar = new HBox(20);
        navBar.setPadding(new Insets(10));
        navBar.getStyleClass().add("nav-bar");

        Button mainBtn = new Button("메인");
        Button statsBtn = new Button("통계");
        Button settingsBtn = new Button("설정");
        Button searchBtn = new Button("🔍 검색");
        Button dataBtn = new Button("💾 데이터");
        Button helpBtn = new Button("❓ 사용법");

        navBar.getChildren().addAll(mainBtn, statsBtn, settingsBtn, searchBtn, dataBtn, helpBtn);
        root.setTop(navBar);

        VBox sideBox = new VBox(20, pomodoroView.getView(), todoView.getView());
        sideBox.setPadding(new Insets(20));
        sideBox.setPrefWidth(320);
        sideBox.getStyleClass().add("side-pane");

        BorderPane calendarPane = calendarView.getView();
        calendarPane.setPadding(new Insets(20));
        root.setCenter(calendarPane);
        root.setRight(sideBox);
        root.getStyleClass().add("root-pane");

        statsBtn.setOnAction(e -> root.setCenter(statsView.getView()));
        settingsBtn.setOnAction(e -> root.setCenter(settingsView.getView()));
        searchBtn.setOnAction(e -> {
            root.setCenter(searchView.getView());
            searchView.focusSearchField();
        });
        dataBtn.setOnAction(e -> root.setCenter(dataView.getView()));
        helpBtn.setOnAction(e -> HelpView.showHelpDialog());

        Scene scene = new Scene(root, 1400, 900);
        // 리소스 경로를 유연하게 처리 (Eclipse export와 Maven 빌드 모두 지원)
        String cssPath = "/css/app.css";
        java.net.URL cssUrl = MainApp.class.getResource(cssPath);
        if (cssUrl == null) {
            // Eclipse export의 경우 resources/ 폴더 안에 있을 수 있음
            cssPath = "/resources/css/app.css";
            cssUrl = MainApp.class.getResource(cssPath);
        }
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        } else {
            System.err.println("Warning: CSS file not found at /css/app.css or /resources/css/app.css");
        }

        // 🔹 반응형: 창 너비에 따라 배치 변경
        scene.widthProperty().addListener((obs, oldW, newW) -> {
            double w = newW.doubleValue();
            if (w < 850) {
                root.setRight(null);
                root.setBottom(sideBox);
            } else {
                root.setBottom(null);
                root.setRight(sideBox);
            }
        });

        mainBtn.setOnAction(e -> {
            root.setCenter(calendarView.getView());
            if (scene.getWidth() < 850) {
                root.setBottom(sideBox);
                root.setRight(null);
            } else {
                root.setRight(sideBox);
                root.setBottom(null);
            }
        });

        primaryStage.setTitle("PCT Project");
        // ⬇⬇ 기본 창 크기 지정
        primaryStage.setWidth(1400);
        primaryStage.setHeight(900);

        // ⬇⬇ 창의 최소 크기 지정 (선택)
        primaryStage.setMinWidth(1000);
        primaryStage.setMinHeight(700);
        primaryStage.setScene(scene);

        // 키보드 단축키 설정
        setupKeyboardShortcuts(scene, root, calendarView, statsView, settingsView, searchView, dataView, helpBtn);

        primaryStage.show();
    }

    private void setupKeyboardShortcuts(Scene scene, BorderPane root, CalendarView calendarView,
                                       view.CalendarStatsView statsView, view.SettingsView settingsView,
                                       SearchView searchView, view.DataExportImportView dataView, Button helpBtn) {
        // Ctrl+F: 검색
        KeyCombination searchShortcut = new KeyCodeCombination(KeyCode.F, KeyCombination.CONTROL_DOWN);
        scene.getAccelerators().put(searchShortcut, () -> {
            root.setCenter(searchView.getView());
            searchView.focusSearchField();
        });

        // Ctrl+N: 새 일정 (캘린더에서)
        KeyCombination newEventShortcut = new KeyCodeCombination(KeyCode.N, KeyCombination.CONTROL_DOWN);
        scene.getAccelerators().put(newEventShortcut, () -> {
            root.setCenter(calendarView.getView());
            // 캘린더의 오늘 날짜에 일정 추가 다이얼로그 열기
            // CalendarView에 메서드 추가 필요
        });

        // Ctrl+1: 메인
        KeyCombination mainShortcut = new KeyCodeCombination(KeyCode.DIGIT1, KeyCombination.CONTROL_DOWN);
        scene.getAccelerators().put(mainShortcut, () -> {
            root.setCenter(calendarView.getView());
        });

        // Ctrl+2: 통계
        KeyCombination statsShortcut = new KeyCodeCombination(KeyCode.DIGIT2, KeyCombination.CONTROL_DOWN);
        scene.getAccelerators().put(statsShortcut, () -> {
            root.setCenter(statsView.getView());
        });

        // Ctrl+3: 설정
        KeyCombination settingsShortcut = new KeyCodeCombination(KeyCode.DIGIT3, KeyCombination.CONTROL_DOWN);
        scene.getAccelerators().put(settingsShortcut, () -> {
            root.setCenter(settingsView.getView());
        });

        // Ctrl+4: 데이터 관리
        KeyCombination dataShortcut = new KeyCodeCombination(KeyCode.DIGIT4, KeyCombination.CONTROL_DOWN);
        scene.getAccelerators().put(dataShortcut, () -> {
            root.setCenter(dataView.getView());
        });

        // F1: 도움말
        KeyCombination helpShortcut = new KeyCodeCombination(KeyCode.F1);
        scene.getAccelerators().put(helpShortcut, () -> {
            HelpView.showHelpDialog();
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}