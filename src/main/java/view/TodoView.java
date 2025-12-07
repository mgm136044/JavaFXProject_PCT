package view;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import model.TodoItem;
import service.StorageService;

import java.time.LocalDate;
import java.util.Comparator;

public class TodoView {

    private final VBox root;
    private final TextField inputField;
    private final Button addButton;
    private final Button deleteButton;
    private final ListView<TodoItem> listView;

    private final ObservableList<TodoItem> items;
    private final StorageService storage = new StorageService();

    public TodoView() {
        root = new VBox(10);
        root.setPadding(new Insets(8));
        root.getStyleClass().add("card");




        Label title = new Label("Todo List");
        title.getStyleClass().add("card-title");

        inputField = new TextField();
        inputField.setPromptText("할 일을 입력하세요");

        addButton = new Button("추가");
        addButton.getStyleClass().add("todo-button");

        deleteButton = new Button("선택 삭제");
        deleteButton.getStyleClass().add("todo-button");

        // 필터 및 정렬 옵션
        ComboBox<String> filterCombo = new ComboBox<>();
        filterCombo.getItems().addAll("전체", "미완료", "완료", "마감일 임박");
        filterCombo.setValue("전체");

        ComboBox<String> sortCombo = new ComboBox<>();
        sortCombo.getItems().addAll("우선순위", "마감일", "생성일");
        sortCombo.setValue("우선순위");

        HBox inputBox = new HBox(10, inputField, addButton, deleteButton);
        inputBox.setAlignment(Pos.CENTER_LEFT);

        HBox filterBox = new HBox(10, new Label("필터:"), filterCombo, new Label("정렬:"), sortCombo);
        filterBox.setAlignment(Pos.CENTER_LEFT);

        items = FXCollections.observableArrayList();
        items.addAll(storage.loadTodoItems());

        // 필터링 및 정렬
        FilteredList<TodoItem> filteredItems = new FilteredList<>(items);
        SortedList<TodoItem> sortedItems = new SortedList<>(filteredItems);

        filterCombo.setOnAction(e -> updateFilter(filteredItems, filterCombo.getValue()));
        sortCombo.setOnAction(e -> updateSort(sortedItems, sortCombo.getValue()));

        updateFilter(filteredItems, "전체");
        updateSort(sortedItems, "우선순위");

        listView = new ListView<>(sortedItems);
        listView.getStyleClass().add("todo-list");

        addButton.setOnAction(e -> addItem());
        inputField.setOnAction(e -> addItem());

        deleteButton.setOnAction(e -> deleteSelected());

        listView.setCellFactory(param -> {
            ListCell<TodoItem> cell = new ListCell<>() {
                @Override
                protected void updateItem(TodoItem item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                        setGraphic(null);
                        setStyle("");
                    } else {
                        String priorityIcon;
                        switch (item.getPriority()) {
                            case HIGH: priorityIcon = "🔴"; break;
                            case MEDIUM: priorityIcon = "🟡"; break;
                            case LOW: priorityIcon = "🟢"; break;
                            default: priorityIcon = "⚪"; break;
                        }
                        String status = item.isDone() ? "[완료] " : "[미완료] ";
                        String dueDateStr = item.getDueDate() != null ? " (마감: " + item.getDueDate() + ")" : "";
                        
                        setText(priorityIcon + " " + status + item.getText() + dueDateStr);
                        
                        // 마감일 임박 또는 지난 경우 색상 변경
                        if (item.isOverdue()) {
                            setTextFill(Color.web("#ef4444"));
                        } else if (item.getDueDate() != null && !item.isDone()) {
                            long daysUntil = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), item.getDueDate());
                            if (daysUntil <= 1) {
                                setTextFill(Color.web("#f59e0b"));
                            } else {
                                setTextFill(Color.web("#e5e7eb"));
                            }
                        } else {
                            setTextFill(Color.web("#e5e7eb"));
                        }
                    }
                }
            };

            // 더블클릭 편집
            cell.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !cell.isEmpty()) {
                    TodoItem item = cell.getItem();
                    openEditDialog(item);
                }
            });

            // 우클릭 메뉴
            MenuItem editItem = new MenuItem("편집");
            MenuItem toggleDoneItem = new MenuItem("완료/미완료 토글");
            MenuItem deleteItem = new MenuItem("삭제");
            
            editItem.setOnAction(e -> {
                TodoItem item = cell.getItem();
                if (item != null) openEditDialog(item);
            });
            
            toggleDoneItem.setOnAction(e -> {
                TodoItem item = cell.getItem();
                if (item != null) {
                    item.setDone(!item.isDone());
                    cell.getListView().refresh();
                    saveItems();
                }
            });
            
            deleteItem.setOnAction(e -> {
                TodoItem item = cell.getItem();
                if (item != null) {
                    items.remove(item);
                    saveItems();
                }
            });
            
            ContextMenu menu = new ContextMenu(editItem, toggleDoneItem, deleteItem);
            cell.setContextMenu(menu);

            return cell;
        });

        root.getChildren().addAll(title, inputBox, filterBox, listView);
    }

    private void addItem() {
        String text = inputField.getText().trim();
        if (!text.isEmpty()) {
            items.add(new TodoItem(text));
            saveItems();
            inputField.clear();
        }
    }

    private void deleteSelected() {
        TodoItem selected = listView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            items.remove(selected);
            saveItems();
        }
    }

    private void updateFilter(FilteredList<TodoItem> filteredItems, String filter) {
        filteredItems.setPredicate(item -> {
            switch (filter) {
                case "미완료": return !item.isDone();
                case "완료": return item.isDone();
                case "마감일 임박": return !item.isDone() && item.getDueDate() != null && 
                        (item.isOverdue() || java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), item.getDueDate()) <= 3);
                default: return true;
            }
        });
    }

    private void updateSort(SortedList<TodoItem> sortedItems, String sortBy) {
        Comparator<TodoItem> comparator;
        switch (sortBy) {
            case "우선순위":
                comparator = Comparator.comparing((TodoItem item) -> item.getPriority().ordinal())
                        .thenComparing(item -> item.getDueDate() != null ? item.getDueDate() : LocalDate.MAX)
                        .thenComparing(TodoItem::getCreatedAt);
                break;
            case "마감일":
                comparator = Comparator.comparing((TodoItem item) -> item.getDueDate() != null ? item.getDueDate() : LocalDate.MAX)
                        .thenComparing(item -> item.getPriority().ordinal());
                break;
            case "생성일":
                comparator = Comparator.comparing(TodoItem::getCreatedAt).reversed();
                break;
            default:
                comparator = Comparator.comparing((TodoItem item) -> item.getPriority().ordinal());
                break;
        }
        sortedItems.setComparator(comparator);
    }

    private void openEditDialog(TodoItem item) {
        Dialog<TodoItem> dialog = new Dialog<>();
        dialog.setTitle("할 일 편집");
        dialog.setHeaderText("할 일 수정");

        ButtonType saveBtn = new ButtonType("저장", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField textField = new TextField(item.getText());
        ComboBox<TodoItem.Priority> priorityCombo = new ComboBox<>();
        priorityCombo.getItems().addAll(TodoItem.Priority.values());
        priorityCombo.setValue(item.getPriority());
        DatePicker dueDatePicker = new DatePicker(item.getDueDate());

        grid.add(new Label("할 일:"), 0, 0);
        grid.add(textField, 1, 0);
        grid.add(new Label("우선순위:"), 0, 1);
        grid.add(priorityCombo, 1, 1);
        grid.add(new Label("마감일:"), 0, 2);
        grid.add(dueDatePicker, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == saveBtn) {
                item.setText(textField.getText().trim());
                item.setPriority(priorityCombo.getValue());
                item.setDueDate(dueDatePicker.getValue());
                saveItems();
                listView.refresh();
                return item;
            }
            return null;
        });

        dialog.showAndWait();
    }

    private void saveItems() {
        storage.saveTodoItems(new java.util.ArrayList<>(items));
    }

    public VBox getView() {
        return root;
    }
}