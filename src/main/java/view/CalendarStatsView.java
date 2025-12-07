package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.*;
import javafx.scene.control.Label;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.geometry.Side;
import model.CalendarEvent;
import model.PomodoroSession;
import service.StorageService;

import java.time.LocalDate;
import java.time.Month;
import java.time.temporal.WeekFields;
import java.util.*;

public class CalendarStatsView {

    private final BorderPane root;
    private final StorageService storage;
    private Map<LocalDate, List<CalendarEvent>> fullEventMap;
    private List<PomodoroSession> pomodoroSessions;

    public CalendarStatsView() {
        storage = new StorageService();
        root = new BorderPane();
        root.setPadding(new Insets(20));

        VBox container = new VBox(20);
        container.setAlignment(Pos.TOP_CENTER);

        fullEventMap = storage.loadEvents();
        pomodoroSessions = storage.loadPomodoroSessions();

        ComboBox<String> monthFilter = new ComboBox<>();
        monthFilter.getItems().add("전체");
        for (int i = 1; i <= 12; i++) {
            monthFilter.getItems().add(i + "월");
        }
        monthFilter.setValue("전체");

        ComboBox<String> tagFilter = new ComboBox<>();
        tagFilter.getItems().add("전체");
        fullEventMap.values().stream()
                .flatMap(List::stream)
                .flatMap(ev -> ev.getTags().stream())
                .distinct()
                .forEach(tagFilter.getItems()::add);
        tagFilter.setValue("전체");

        HBox filterBox = new HBox(12, new Label("월"), monthFilter, new Label("태그"), tagFilter);
        filterBox.setAlignment(Pos.CENTER_LEFT);
        filterBox.setPadding(new Insets(0,0,10,0));

        Label title = new Label("📊 일정 통계");
        title.setStyle("-fx-font-size: 26px; -fx-font-weight: bold;");

        VBox chartBox = new VBox(20);
        chartBox.setAlignment(Pos.CENTER);
        Map<LocalDate, List<CalendarEvent>> filtered = filterEvents("전체", "전체");
        chartBox.getChildren().setAll(
                buildTagChart(filtered),
                buildMonthChart(filtered),
                buildWeekChart(filtered),
                buildDayChart(filtered),
                buildPomodoroChart(pomodoroSessions)
        );

        container.getChildren().addAll(title, filterBox, chartBox);
        ScrollPane scroll = new ScrollPane(container);
        scroll.setFitToWidth(true);
        scroll.setPannable(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        root.setCenter(scroll);

        monthFilter.setOnAction(e -> {
            Map<LocalDate, List<CalendarEvent>> f = filterEvents(monthFilter.getValue(), tagFilter.getValue());
            chartBox.getChildren().setAll(
                    buildTagChart(f),
                    buildMonthChart(f),
                    buildWeekChart(f),
                    buildDayChart(f),
                    buildPomodoroChart(pomodoroSessions)
            );
        });

        tagFilter.setOnAction(e -> {
            Map<LocalDate, List<CalendarEvent>> f = filterEvents(monthFilter.getValue(), tagFilter.getValue());
            chartBox.getChildren().setAll(
                    buildTagChart(f),
                    buildMonthChart(f),
                    buildWeekChart(f),
                    buildDayChart(f),
                    buildPomodoroChart(pomodoroSessions)
            );
        });
    }

    private Map<LocalDate, List<CalendarEvent>> filterEvents(String month, String tag) {
        fullEventMap = storage.loadEvents(); // refresh events for real-time updates
        Map<LocalDate, List<CalendarEvent>> result = new HashMap<>();

        for (var entry : fullEventMap.entrySet()) {
            List<CalendarEvent> filteredEvents = new ArrayList<>();
            for (CalendarEvent ev : entry.getValue()) {
                boolean monthOK = month.equals("전체") ||
                        (ev.getStartDate().getMonthValue() + "월").equals(month);

                boolean tagOK = tag.equals("전체") ||
                        ev.getTags().contains(tag);

                if (monthOK && tagOK) filteredEvents.add(ev);
            }
            if (!filteredEvents.isEmpty()) result.put(entry.getKey(), filteredEvents);
        }
        return result;
    }

    // ----- Tag Count -----
    private BarChart<String, Number> buildTagChart(Map<LocalDate, List<CalendarEvent>> eventMap) {
        Map<String, Integer> count = new HashMap<>();

        for (List<CalendarEvent> list : eventMap.values()) {
            for (CalendarEvent ev : list) {
                for (String tag : ev.getTags()) {
                    count.merge(tag, 1, Integer::sum);
                }
            }
        }

        CategoryAxis x = new CategoryAxis();
        NumberAxis y = new NumberAxis();
        BarChart<String, Number> chart = new BarChart<>(x, y);
        chart.setStyle("-fx-font-size: 14px;");
        x.setTickLabelFont(Font.font(13));
        y.setTickLabelFont(Font.font(13));
        chart.setTitleSide(Side.TOP);
        chart.setTitle("태그별 일정 수");
        chart.lookup(".chart-title").setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Tags");

        for (var entry : count.entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }

        chart.getData().add(series);
        return chart;
    }

    // ----- Month Count -----
    private BarChart<String, Number> buildMonthChart(Map<LocalDate, List<CalendarEvent>> eventMap) {
        Map<Month, Integer> count = new HashMap<>();

        for (List<CalendarEvent> list : eventMap.values()) {
            for (CalendarEvent ev : list) {
                Month m = ev.getStartDate().getMonth();
                count.merge(m, 1, Integer::sum);
            }
        }

        CategoryAxis x = new CategoryAxis();
        NumberAxis y = new NumberAxis();
        BarChart<String, Number> chart = new BarChart<>(x, y);
        chart.setStyle("-fx-font-size: 14px;");
        x.setTickLabelFont(Font.font(13));
        y.setTickLabelFont(Font.font(13));
        chart.setTitleSide(Side.TOP);
        chart.setTitle("월별 일정 수");
        chart.lookup(".chart-title").setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Months");

        for (var entry : count.entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey().toString(), entry.getValue()));
        }

        chart.getData().add(series);
        return chart;
    }

    // ----- Week Count -----
    private BarChart<String, Number> buildWeekChart(Map<LocalDate, List<CalendarEvent>> eventMap) {
        Map<Integer, Integer> count = new HashMap<>();
        WeekFields wf = WeekFields.ISO;

        for (List<CalendarEvent> list : eventMap.values()) {
            for (CalendarEvent ev : list) {
                int week = ev.getStartDate().get(wf.weekOfWeekBasedYear());
                count.merge(week, 1, Integer::sum);
            }
        }

        CategoryAxis x = new CategoryAxis();
        NumberAxis y = new NumberAxis();
        BarChart<String, Number> chart = new BarChart<>(x, y);
        chart.setStyle("-fx-font-size: 14px;");
        x.setTickLabelFont(Font.font(13));
        y.setTickLabelFont(Font.font(13));
        chart.setTitleSide(Side.TOP);
        chart.setTitle("주별 일정 수");
        chart.lookup(".chart-title").setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Weeks");

        for (var entry : count.entrySet()) {
            series.getData().add(new XYChart.Data<>("Week " + entry.getKey(), entry.getValue()));
        }

        chart.getData().add(series);
        return chart;
    }

    // ----- Day Count -----
    private BarChart<String, Number> buildDayChart(Map<LocalDate, List<CalendarEvent>> eventMap) {
        Map<LocalDate, Integer> count = new HashMap<>();

        for (var entry : eventMap.entrySet()) {
            LocalDate date = entry.getKey();
            count.put(date, entry.getValue().size());
        }

        CategoryAxis x = new CategoryAxis();
        NumberAxis y = new NumberAxis();
        BarChart<String, Number> chart = new BarChart<>(x, y);
        chart.setStyle("-fx-font-size: 14px;");
        x.setTickLabelFont(Font.font(13));
        y.setTickLabelFont(Font.font(13));
        chart.setTitleSide(Side.TOP);
        chart.setTitle("일별 일정 수");
        chart.lookup(".chart-title").setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Days");

        for (var entry : count.entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey().toString(), entry.getValue()));
        }

        chart.getData().add(series);
        return chart;
    }

    private BarChart<String, Number> buildPomodoroChart(List<PomodoroSession> sessions) {
        Map<String, Integer> count = new HashMap<>();
        for (PomodoroSession s : sessions) {
            String type = (s.getType() == PomodoroSession.Type.FOCUS) ? "집중" : "휴식";
            count.merge(type, (int) s.getDurationMinutes(), Integer::sum);
        }

        CategoryAxis x = new CategoryAxis();
        NumberAxis y = new NumberAxis();
        BarChart<String, Number> chart = new BarChart<>(x, y);
        chart.setStyle("-fx-font-size: 14px;");
        x.setTickLabelFont(Font.font(13));
        y.setTickLabelFont(Font.font(13));
        chart.setTitleSide(Side.TOP);
        chart.setTitle("포모도로 통계");
        chart.lookup(".chart-title").setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Pomodoro");

        for (var entry : count.entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }

        chart.getData().add(series);
        return chart;
    }

    public BorderPane getView() {
        return root;
    }
}
