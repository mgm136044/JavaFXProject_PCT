package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.input.SwipeEvent;
import javafx.scene.layout.*;
import model.CalendarEvent;
import service.StorageService;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

public class CalendarView {

    private final BorderPane root;
    private final Label monthLabel;
    private final GridPane calendarGrid;
    private final Button prevButton;
    private final Button nextButton;

    private YearMonth currentMonth;
    private LocalDate selectedDate = LocalDate.now();
    private final Map<LocalDate, List<CalendarEvent>> eventMap = new HashMap<>();
    private final StorageService storage = new StorageService();

    public CalendarView() {
        root = new BorderPane();
        root.getStyleClass().addAll("card", "calendar-card");
        root.setPadding(new Insets(0, 0, 0, 0));

        currentMonth = YearMonth.now();
        eventMap.putAll(storage.loadEvents());

        // ===== 상단 헤더 =====
        monthLabel = new Label();
        monthLabel.getStyleClass().add("month-title");

        prevButton = new Button("◀");
        nextButton = new Button("▶");
        prevButton.getStyleClass().add("nav-button");
        nextButton.getStyleClass().add("nav-button");

        prevButton.setOnAction(e -> showPreviousMonth());
        nextButton.setOnAction(e -> showNextMonth());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(12, monthLabel, spacer, prevButton, nextButton);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(0, 0, 5, 0));

        calendarGrid = new GridPane();
        calendarGrid.setHgap(0);
        calendarGrid.setVgap(0);
        calendarGrid.setPadding(new Insets(0, 0, 0, 0));

        root.setTop(header);
        root.setCenter(calendarGrid);
        BorderPane.setAlignment(calendarGrid, Pos.CENTER);

        // 스와이프 / 스크롤 제스처로 월 이동
        root.addEventHandler(SwipeEvent.SWIPE_LEFT, e -> showNextMonth());
        root.addEventHandler(SwipeEvent.SWIPE_RIGHT, e -> showPreviousMonth());
        root.setOnScroll(e -> {
            if (e.getDeltaY() < 0) showNextMonth();
            else if (e.getDeltaY() > 0) showPreviousMonth();
        });

        drawCalendar();
    }

    private void showPreviousMonth() {
        currentMonth = currentMonth.minusMonths(1);
        drawCalendar();
    }

    private void showNextMonth() {
        currentMonth = currentMonth.plusMonths(1);
        drawCalendar();
    }

    private void drawCalendar() {
        calendarGrid.getChildren().clear();

        // 상단 제목: "2025년 11월" 형태
        monthLabel.setText(currentMonth.getYear() + "년 " + currentMonth.getMonthValue() + "월");

        // ===== 요일 헤더 (일~토) =====
        DayOfWeek[] days = {
                DayOfWeek.SUNDAY, DayOfWeek.MONDAY, DayOfWeek.TUESDAY,
                DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY,
                DayOfWeek.SATURDAY
        };

        for (int col = 0; col < 7; col++) {
            Label dayLabel = new Label(getKoreanDayShort(days[col]));
            dayLabel.setMinSize(40, 24);
            GridPane.setHgrow(dayLabel, Priority.SOMETIMES);
            dayLabel.setAlignment(Pos.CENTER);
            dayLabel.getStyleClass().add("weekday-header");
            calendarGrid.add(dayLabel, col, 0);
        }

        // ===== 날짜 채우기 (6주, 42칸) =====
        LocalDate firstOfMonth = currentMonth.atDay(1);
        // 그 달의 1일이 포함된 주에서 "일요일" 칸이 되도록 offset 계산
        int offset = (firstOfMonth.getDayOfWeek().getValue()) % 7; // 일(7)->0, 월(1)->1 ...
        LocalDate startDate = firstOfMonth.minusDays(offset);

        LocalDate today = LocalDate.now();

        for (int row = 0; row < 6; row++) {
            for (int col = 0; col < 7; col++) {
                LocalDate date = startDate.plusDays(row * 7L + col);

                VBox cell = new VBox(4);
                cell.setPadding(new Insets(4, 4, 4, 4));
                cell.setAlignment(Pos.TOP_LEFT);
                GridPane.setHgrow(cell, Priority.SOMETIMES);
                GridPane.setVgrow(cell, Priority.SOMETIMES);

                // 날짜 숫자
                Label dayNumber = new Label(String.valueOf(date.getDayOfMonth()));
                dayNumber.getStyleClass().add("day-number");

                boolean isCurrentMonth = date.getMonth().equals(currentMonth.getMonth());
                boolean isSunday = date.getDayOfWeek() == DayOfWeek.SUNDAY;
                boolean isSaturday = date.getDayOfWeek() == DayOfWeek.SATURDAY;

                if (!isCurrentMonth) {
                    dayNumber.getStyleClass().add("day-outside-month");
                } else if (isSunday) {
                    dayNumber.getStyleClass().add("day-sunday");
                } else if (isSaturday) {
                    dayNumber.getStyleClass().add("day-saturday");
                } else {
                    dayNumber.getStyleClass().add("day-weekday");
                }

                if (date.equals(today)) {
                    cell.getStyleClass().add("day-today");
                }
                if (date.equals(selectedDate)) {
                    cell.getStyleClass().add("day-selected");
                }

                cell.getChildren().add(dayNumber);

                // 일정 pill들
                List<CalendarEvent> events = new ArrayList<>();
                for (var entry : eventMap.entrySet()) {
                    for (CalendarEvent ev : entry.getValue()) {
                        if ((date.isEqual(ev.getStartDate()) || date.isAfter(ev.getStartDate())) &&
                             (date.isEqual(ev.getEndDate())   || date.isBefore(ev.getEndDate()))) {
                            events.add(ev);
                        }
                    }
                }
                if (!events.isEmpty()) {
                    VBox pillBox = new VBox(4);
                    for (int i = 0; i < events.size(); i++) {
                        CalendarEvent ev = events.get(i);
                        Label pill = new Label(ev.getTitle());
                        pill.setMaxWidth(Double.MAX_VALUE);
                        pill.setPadding(new Insets(2, 8, 2, 8));
                        pill.getStyleClass().add("event-pill");

                        // 색상
                        String colorClass = "event-pill-" + ev.getColor();
                        pill.getStyleClass().add(colorClass);

                        // pill 좌클릭 → 일정 편집 Dialog
                        pill.setOnMouseClicked(event -> {
                            if (event.getButton() == MouseButton.PRIMARY) {
                                openEventEditDialog(date, ev);
                            }
                        });

                        pillBox.getChildren().add(pill);
                    }
                    cell.getChildren().add(pillBox);

                    // 툴팁: 일정 전체 리스트
                    String tooltipText = events.stream()
                            .map(ev -> "- " + ev.getTitle() + (ev.getTags().isEmpty()
                                    ? ""
                                    : " (" + ev.getTagsAsString() + ")"))
                            .collect(Collectors.joining("\n"));
                    Tooltip.install(cell, new Tooltip(tooltipText));
                }

                cell.setOnMouseClicked(e -> {
                    if (e.getButton() == MouseButton.PRIMARY) {
                        selectedDate = date;
                        drawCalendar();
                        if (e.getClickCount() == 2) {
                            openEventDialog(date);
                        }
                    }
                });

                calendarGrid.add(cell, col, row + 1);
            }
        }
    }

    private void openEventDialog(LocalDate date) {
        Dialog<CalendarEvent> dialog = new Dialog<>();
        dialog.setTitle("일정 등록");
        dialog.setHeaderText(date.toString() + " 일정 추가");

        ButtonType okButtonType = new ButtonType("저장", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        grid.setPadding(new Insets(10, 10, 10, 10));

        TextField titleField = new TextField();
        titleField.setPromptText("일정 제목");

        TextField tagField = new TextField();
        tagField.setPromptText("태그 (쉼표로 구분: 예) 공부, 프로젝트)");

        DatePicker startPicker = new DatePicker(date);
        DatePicker endPicker = new DatePicker(date);

        Label startLabel = new Label("시작일");
        Label endLabel = new Label("종료일");

        ComboBox<String> colorBox = new ComboBox<>();
        colorBox.getItems().addAll("blue", "purple", "green", "orange");
        colorBox.getItems().addAll(view.SettingsView.customColors);
        colorBox.setValue("blue");

        grid.add(new Label("제목"), 0, 0);
        grid.add(titleField, 1, 0);
        grid.add(new Label("태그"), 0, 1);
        grid.add(tagField, 1, 1);
        grid.add(startLabel, 0, 2);
        grid.add(startPicker, 1, 2);
        grid.add(endLabel, 0, 3);
        grid.add(endPicker, 1, 3);
        grid.add(new Label("색상"), 0, 4);
        grid.add(colorBox, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == okButtonType) {
                String title = titleField.getText().trim();
                if (title.isEmpty()) return null;

                String tagsText = tagField.getText().trim();
                List<String> tags = tagsText.isEmpty()
                        ? List.of()
                        : Arrays.stream(tagsText.split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .toList();

                LocalDate start = startPicker.getValue();
                LocalDate end = endPicker.getValue();
                if (end.isBefore(start)) {
                    return null;
                }

                String color = colorBox.getValue();

                return new CalendarEvent(title, tags, start, end, color);
            }
            return null;
        });

        Optional<CalendarEvent> result = dialog.showAndWait();
        result.ifPresent(event -> {
            eventMap.computeIfAbsent(date, d -> new ArrayList<>()).add(event);
            storage.saveEvents(eventMap);
            drawCalendar();
        });
    }

    private void openEventEditDialog(LocalDate date, CalendarEvent event) {
        Dialog<CalendarEvent> dialog = new Dialog<>();
        dialog.setTitle("일정 편집");
        dialog.setHeaderText(date + " 일정 수정/삭제");

        ButtonType saveBtn = new ButtonType("저장", ButtonBar.ButtonData.OK_DONE);
        ButtonType deleteBtn = new ButtonType("삭제", ButtonBar.ButtonData.LEFT);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, deleteBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        grid.setPadding(new Insets(10, 10, 10, 10));

        TextField titleField = new TextField(event.getTitle());
        TextField tagField = new TextField(event.getTagsAsString());
        DatePicker startPicker = new DatePicker(event.getStartDate());
        DatePicker endPicker = new DatePicker(event.getEndDate());
        ComboBox<String> colorBox = new ComboBox<>();
        colorBox.getItems().addAll("blue", "purple", "green", "orange");
        colorBox.getItems().addAll(view.SettingsView.customColors);
        colorBox.setValue(event.getColor() != null ? event.getColor() : "blue");

        grid.add(new Label("제목"), 0, 0);
        grid.add(titleField, 1, 0);
        grid.add(new Label("태그"), 0, 1);
        grid.add(tagField, 1, 1);
        grid.add(new Label("시작일"), 0, 2);
        grid.add(startPicker, 1, 2);
        grid.add(new Label("종료일"), 0, 3);
        grid.add(endPicker, 1, 3);
        grid.add(new Label("색상"), 0, 4);
        grid.add(colorBox, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == saveBtn) {
                String newTitle = titleField.getText().trim();
                String newTags = tagField.getText().trim();
                if (newTitle.isEmpty()) return null;

                LocalDate newStart = startPicker.getValue();
                LocalDate newEnd = endPicker.getValue();
                if (newEnd.isBefore(newStart)) return null;

                // 새 CalendarEvent 로 교체
                List<String> tags = newTags.isEmpty() ?
                        List.of() :
                        Arrays.stream(newTags.split(","))
                                .map(String::trim)
                                .filter(s -> !s.isEmpty())
                                .toList();

                String newColor = colorBox.getValue();

                return new CalendarEvent(
                        newTitle,
                        tags,
                        newStart,
                        newEnd,
                        newColor
                );

            } else if (btn == deleteBtn) {
                return new CalendarEvent(
                        "__DELETE__",
                        List.of(),
                        event.getStartDate(),
                        event.getEndDate(),
                        event.getColor()
                );
            }
            return null;
        });

        Optional<CalendarEvent> result = dialog.showAndWait();
        result.ifPresent(newEvent -> {
            if (newEvent.getTitle().equals("__DELETE__")) {
                // 여러 날짜에 걸친 일정을 모든 관련 날짜에서 삭제
                deleteEventFromAllDates(event);
            } else {
                // 기존 일정을 모든 날짜에서 제거하고 새 일정을 새 날짜 범위에 추가
                deleteEventFromAllDates(event);
                addEventToDateRange(newEvent);
            }
            storage.saveEvents(eventMap);
            drawCalendar();
        });
    }

    private void deleteEventFromAllDates(CalendarEvent event) {
        // 일정이 포함된 모든 날짜를 찾아서 삭제
        LocalDate start = event.getStartDate();
        LocalDate end = event.getEndDate();
        
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            List<CalendarEvent> eventsOnDate = eventMap.get(d);
            if (eventsOnDate != null) {
                eventsOnDate.removeIf(e -> e.equals(event));
                if (eventsOnDate.isEmpty()) {
                    eventMap.remove(d);
                }
            }
        }
    }

    private void addEventToDateRange(CalendarEvent event) {
        // 일정의 시작일부터 종료일까지 모든 날짜에 추가
        LocalDate start = event.getStartDate();
        LocalDate end = event.getEndDate();
        
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            eventMap.computeIfAbsent(d, k -> new ArrayList<>()).add(event);
        }
    }

    private String getKoreanDayShort(DayOfWeek day) {
        return switch (day) {
            case SUNDAY -> "일";
            case MONDAY -> "월";
            case TUESDAY -> "화";
            case WEDNESDAY -> "수";
            case THURSDAY -> "목";
            case FRIDAY -> "금";
            case SATURDAY -> "토";
        };
    }

    public BorderPane getView() {
        return root;
    }
}