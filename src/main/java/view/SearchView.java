package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.CalendarEvent;
import model.TodoItem;
import service.StorageService;

import java.util.ArrayList;
import java.util.List;

public class SearchView {

    private final BorderPane root;
    private final TextField searchField;
    private final ListView<String> resultsList;
    private final StorageService storage = new StorageService();

    public SearchView() {
        root = new BorderPane();
        root.setPadding(new Insets(20));

        Label title = new Label("🔍 검색");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold;");
        title.getStyleClass().add("section-title");

        searchField = new TextField();
        searchField.setPromptText("일정 제목, 태그, 할 일을 검색하세요...");
        searchField.setStyle("-fx-font-size: 16px; -fx-prompt-text-fill: #6c757d;");

        Button searchButton = new Button("검색");
        searchButton.getStyleClass().add("primary-button");

        HBox searchBox = new HBox(10, searchField, searchButton);
        searchBox.setAlignment(Pos.CENTER_LEFT);

        resultsList = new ListView<>();
        resultsList.setStyle("-fx-font-size: 14px;");
        resultsList.setPrefHeight(500);

        Label resultsLabel = new Label("검색 결과");
        resultsLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        resultsLabel.getStyleClass().add("subsection-title");

        VBox container = new VBox(15, title, searchBox, resultsLabel, resultsList);
        container.setAlignment(Pos.TOP_LEFT);
        container.setPadding(new Insets(20));

        root.setCenter(container);

        searchButton.setOnAction(e -> performSearch());
        searchField.setOnAction(e -> performSearch());
    }

    private void performSearch() {
        String query = searchField.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            resultsList.getItems().clear();
            return;
        }

        List<String> results = new ArrayList<>();

        // 일정 검색
        var events = storage.loadEvents();
        for (var entry : events.entrySet()) {
            for (CalendarEvent event : entry.getValue()) {
                boolean matches = event.getTitle().toLowerCase().contains(query) ||
                        event.getTags().stream().anyMatch(tag -> tag.toLowerCase().contains(query));
                if (matches) {
                    String tagsStr = event.getTags().isEmpty() ? "" : " [" + String.join(", ", event.getTags()) + "]";
                    results.add("📅 " + entry.getKey() + " - " + event.getTitle() + tagsStr);
                }
            }
        }

        // 할 일 검색
        var todos = storage.loadTodoItems();
        for (TodoItem todo : todos) {
            if (todo.getText().toLowerCase().contains(query)) {
                String status = todo.isDone() ? "[완료] " : "[미완료] ";
                results.add("✅ " + status + todo.getText());
            }
        }

        resultsList.getItems().setAll(results);

        if (results.isEmpty()) {
            resultsList.getItems().add("검색 결과가 없습니다.");
        }
    }

    public BorderPane getView() {
        return root;
    }

    public void focusSearchField() {
        searchField.requestFocus();
    }
}

