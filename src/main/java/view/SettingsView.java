package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import service.StorageService;

public class SettingsView {

    private final BorderPane root;

    private final StorageService storage = new StorageService();

    public static final javafx.collections.ObservableList<String> customColors =
            javafx.collections.FXCollections.observableArrayList();

    public SettingsView() {
        root = new BorderPane();
        root.setPadding(new Insets(20));

        customColors.setAll(storage.loadColors());

        Label title = new Label("⚙ 설정");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold;");
        title.getStyleClass().add("section-title");

        Button themeToggleBtn = new Button("🌓 테마 전환");
        themeToggleBtn.getStyleClass().add("primary-button");
        themeToggleBtn.setOnAction(e -> {
            ThemeManager.toggleTheme(root.getScene());
        });

        Label colorSection = new Label("🎨 커스텀 색상 관리");
        colorSection.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        colorSection.getStyleClass().add("subsection-title");

        TextField colorField = new TextField();
        colorField.setPromptText("예) #ff9933");

        Rectangle previewBox = new Rectangle(30, 30);
        previewBox.setArcWidth(8);
        previewBox.setArcHeight(8);
        previewBox.setStroke(Color.WHITE);
        previewBox.setFill(Color.TRANSPARENT);

        colorField.textProperty().addListener((obs, oldV, newV) -> {
            try {
                previewBox.setFill(Color.web(newV));
            } catch (Exception ex) {
                previewBox.setFill(Color.TRANSPARENT);
            }
        });

        Button addColorBtn = new Button("색상 추가");

        ListView<String> colorListView = new ListView<>(customColors);
        colorListView.setStyle("-fx-font-size: 14px;");
        colorListView.setMaxHeight(150);

        // 색상 삭제 버튼
        Button deleteColorBtn = new Button("선택 색상 삭제");
        deleteColorBtn.setStyle("-fx-font-size: 16px; -fx-padding: 8 16;");
        deleteColorBtn.setOnAction(e -> {
            String selected = colorListView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                customColors.remove(selected);
                storage.saveColors(customColors);
            }
        });

        addColorBtn.setOnAction(e -> {
            String value = colorField.getText().trim();
            if (!value.isEmpty() && !customColors.contains(value)) {
                // HEX 색상 형식 검증
                if (value.matches("^#[0-9A-Fa-f]{6}$")) {
                    customColors.add(value);
                    storage.saveColors(customColors);
                    colorField.clear();
                } else {
                    // 에러 메시지 표시 (간단한 Alert)
                    Alert alert = new Alert(Alert.AlertType.WARNING);
                    alert.setTitle("색상 형식 오류");
                    alert.setHeaderText(null);
                    alert.setContentText("올바른 HEX 색상 형식이 아닙니다.\n예: #ff9933");
                    alert.showAndWait();
                }
            } else if (customColors.contains(value)) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("중복 색상");
                alert.setHeaderText(null);
                alert.setContentText("이미 추가된 색상입니다.");
                alert.showAndWait();
            }
        });

        HBox inputRow = new HBox(12, colorField, previewBox, addColorBtn);
        HBox buttonRow = new HBox(12, deleteColorBtn);

        VBox box = new VBox(20,
                title,
                themeToggleBtn,
                new Separator(),
                colorSection,
                inputRow,
                buttonRow,
                colorListView
        );
        box.setAlignment(Pos.TOP_LEFT);
        box.setPadding(new Insets(20));
        colorField.setStyle("-fx-font-size: 16px; -fx-prompt-text-fill: #6c757d;");
        addColorBtn.setStyle("-fx-font-size: 16px; -fx-padding: 8 16;");

        root.setCenter(box);
    }

    public BorderPane getView() {
        return root;
    }
}