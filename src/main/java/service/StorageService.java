package service;

import model.CalendarEvent;
import model.TodoItem;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

/**
 * StorageService (Pure Java JSON)
 * - Saves & loads Calendar Events and TodoList using manual JSON handling.
 * - No external libraries (no Gson).
 */
public class StorageService {

    private static final String DATA_DIR = "data";
    private static final String EVENTS_FILE = DATA_DIR + "/calendar_events.json";
    private static final String TODO_FILE = DATA_DIR + "/todo_list.json";
    private static final String COLORS_FILE = DATA_DIR + "/colors.json";
    private static final String POMODORO_FILE = DATA_DIR + "/pomodoro_sessions.json";

    public StorageService() {
        ensureDataDirectory();
    }

    private void ensureDataDirectory() {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ============================
    //      COLOR SAVE / LOAD
    // ============================

    public void saveColors(List<String> colors) {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        for (int i = 0; i < colors.size(); i++) {
            sb.append("  \"").append(escape(colors.get(i))).append("\"");
            if (i < colors.size() - 1) sb.append(",");
            sb.append("\n");
        }
        sb.append("]");

        try (Writer writer = new FileWriter(COLORS_FILE)) {
            writer.write(sb.toString());
        } catch (IOException e) {
            System.err.println("Failed to save colors: " + e.getMessage());
        }
    }

    public List<String> loadColors() {
        if (!Files.exists(Paths.get(COLORS_FILE)))
            return new ArrayList<>();

        try {
            String json = Files.readString(Paths.get(COLORS_FILE));
            return parseStringArray(json);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    // ============================
    //    POMODORO SAVE / LOAD
    // ============================

    public void savePomodoroSessions(List<model.PomodoroSession> sessions) {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        for (int i = 0; i < sessions.size(); i++) {
            model.PomodoroSession s = sessions.get(i);
            sb.append("  {\n");
            sb.append("    \"startTime\": \"").append(escape(s.getStartTime().toString())).append("\",\n");
            sb.append("    \"endTime\": \"").append(escape(s.getEndTime().toString())).append("\",\n");
            sb.append("    \"type\": \"").append(s.getType().toString()).append("\",\n");
            sb.append("    \"note\": \"").append(escape(s.getNote())).append("\"\n");
            sb.append("  }");
            if (i < sessions.size() - 1) sb.append(",");
            sb.append("\n");
        }
        sb.append("]");

        try (Writer writer = new FileWriter(POMODORO_FILE)) {
            writer.write(sb.toString());
        } catch (IOException e) {
            System.err.println("Failed to save pomodoro sessions: " + e.getMessage());
        }
    }

    public List<model.PomodoroSession> loadPomodoroSessions() {
        List<model.PomodoroSession> list = new ArrayList<>();
        if (!Files.exists(Paths.get(POMODORO_FILE)))
            return list;

        try {
            String json = Files.readString(Paths.get(POMODORO_FILE));
            String trimmed = json.trim();
            if (trimmed.equals("[]") || trimmed.isEmpty())
                return list;

            trimmed = trimmed.substring(1, trimmed.length() - 1).trim(); // remove [ ]
            if (trimmed.isEmpty())
                return list;

            String[] blocks = splitTopLevel(trimmed);
            for (String block : blocks) {
                Map<String, Object> map = parseJsonObject(block);

                String startStr = (String) map.get("startTime");
                String endStr = (String) map.get("endTime");
                String typeStr = (String) map.get("type");
                String noteStr = (String) map.get("note");

                java.time.LocalDateTime start = java.time.LocalDateTime.parse(startStr);
                java.time.LocalDateTime end = java.time.LocalDateTime.parse(endStr);
                model.PomodoroSession.Type type =
                        typeStr.equals("FOCUS")
                                ? model.PomodoroSession.Type.FOCUS
                                : model.PomodoroSession.Type.BREAK;

                list.add(new model.PomodoroSession(start, end, type, noteStr));
            }
        } catch (Exception e) {
            System.err.println("Failed to load pomodoro sessions: " + e.getMessage());
        }

        return list;
    }

    // ============================
    //      EVENT SAVE / LOAD
    // ============================

    public void saveEvents(Map<LocalDate, List<CalendarEvent>> eventMap) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");

        int i = 0;
        for (var entry : eventMap.entrySet()) {
            LocalDate date = entry.getKey();
            List<CalendarEvent> events = entry.getValue();

            sb.append("  \"").append(date.toString()).append("\": [\n");

            for (int j = 0; j < events.size(); j++) {
                CalendarEvent ev = events.get(j);
                sb.append("    {\n");
                sb.append("      \"title\": \"").append(escape(ev.getTitle())).append("\",\n");

                // Tags
                sb.append("      \"tags\": [");
                for (int k = 0; k < ev.getTags().size(); k++) {
                    sb.append("\"").append(escape(ev.getTags().get(k))).append("\"");
                    if (k < ev.getTags().size() - 1) sb.append(", ");
                }
                sb.append("],\n");

                // startDate, endDate, color
                sb.append("      \"startDate\": \"").append(ev.getStartDate() != null ? ev.getStartDate().toString() : "").append("\",\n");
                sb.append("      \"endDate\": \"").append(ev.getEndDate() != null ? ev.getEndDate().toString() : "").append("\",\n");
                String color = ev.getColor() != null ? ev.getColor() : "blue";
                sb.append("      \"color\": \"").append(escape(color)).append("\"\n");

                sb.append("    }");
                if (j < events.size() - 1) sb.append(",");
                sb.append("\n");
            }

            sb.append("  ]");
            if (i < eventMap.size() - 1) sb.append(",");
            sb.append("\n");

            i++;
        }

        sb.append("}");

        try (Writer writer = new FileWriter(EVENTS_FILE)) {
            writer.write(sb.toString());
        } catch (IOException e) {
            System.err.println("Failed to save events: " + e.getMessage());
        }
    }

    public Map<LocalDate, List<CalendarEvent>> loadEvents() {
        Map<LocalDate, List<CalendarEvent>> map = new HashMap<>();

        if (!Files.exists(Paths.get(EVENTS_FILE)))
            return map;

        try {
            String json = Files.readString(Paths.get(EVENTS_FILE));
            return parseEventJson(json);
        } catch (Exception e) {
            return map;
        }
    }

    private Map<LocalDate, List<CalendarEvent>> parseEventJson(String json) {
        Map<LocalDate, List<CalendarEvent>> map = new HashMap<>();

        json = json.trim();
        if (json.equals("{}") || json.isEmpty())
            return map;

        json = json.substring(1, json.length() - 1).trim(); // remove { }

        if (json.isEmpty())
            return map;

        String[] dateBlocks = splitTopLevel(json);

        for (String block : dateBlocks) {
            String[] parts = block.split(":", 2);
            String dateStr = parts[0].trim().replace("\"", "");
            LocalDate date = LocalDate.parse(dateStr);

            String arrayJson = parts[1].trim();
            if (arrayJson.startsWith("[")) {
                List<CalendarEvent> list = parseEventArray(arrayJson, date);
                map.put(date, list);
            }
        }

        return map;
    }

    private List<CalendarEvent> parseEventArray(String json, LocalDate defaultDate) {
        List<CalendarEvent> list = new ArrayList<>();

        json = json.trim();
        json = json.substring(1, json.length() - 1).trim(); // remove [ ]

        if (json.isEmpty())
            return list;

        String[] eventBlocks = splitTopLevel(json);

        for (String block : eventBlocks) {
            block = block.trim();
            if (!block.startsWith("{")) continue;

            Map<String, Object> map = parseJsonObject(block);

            String title = (String) map.get("title");
            @SuppressWarnings("unchecked")
            List<String> tags = (List<String>) map.get("tags");

            String startStr = (String) map.get("startDate");
            String endStr = (String) map.get("endDate");
            String color = (String) map.get("color");

            LocalDate start = (startStr != null && !startStr.isEmpty())
                    ? LocalDate.parse(startStr)
                    : defaultDate;

            LocalDate end = (endStr != null && !endStr.isEmpty())
                    ? LocalDate.parse(endStr)
                    : defaultDate;

            if (color == null || color.isEmpty()) color = "blue";

            list.add(new CalendarEvent(
                    title,
                    tags != null ? tags : List.of(),
                    start,
                    end,
                    color
            ));
        }

        return list;
    }

    private Map<String, Object> parseJsonObject(String json) {
        Map<String, Object> result = new HashMap<>();

        json = json.substring(1, json.length() - 1).trim(); // remove { }

        String[] lines = splitTopLevel(json);
        for (String line : lines) {
            String[] parts = line.split(":", 2);

            String key = parts[0].trim().replace("\"", "");
            String value = parts[1].trim();

            if (value.startsWith("\"")) {
                result.put(key, unescape(value.replace("\"", "")));
            } else if (value.startsWith("[")) {
                result.put(key, parseStringArray(value));
            }
        }

        return result;
    }

    private List<String> parseStringArray(String json) {
        List<String> list = new ArrayList<>();

        json = json.substring(1, json.length() - 1).trim(); // remove [ ]

        if (json.isEmpty())
            return list;

        String[] parts = splitTopLevel(json);
        for (String p : parts) {
            p = p.trim();
            if (p.startsWith("\""))
                list.add(unescape(p.replace("\"", "")));
        }

        return list;
    }

    // Split top-level JSON by commas (ignores commas inside arrays/objects)
    private String[] splitTopLevel(String json) {
        List<String> parts = new ArrayList<>();
        int level = 0;
        StringBuilder current = new StringBuilder();

        for (char c : json.toCharArray()) {
            if (c == '{' || c == '[') level++;
            if (c == '}' || c == ']') level--;

            if (c == ',' && level == 0) {
                parts.add(current.toString().trim());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }

        if (current.length() > 0)
            parts.add(current.toString().trim());

        return parts.toArray(new String[0]);
    }

    private String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private String unescape(String s) {
        return s.replace("\\\"", "\"").replace("\\\\", "\\");
    }

    // ============================
    //      TODO SAVE / LOAD
    // ============================

    public void saveTodoList(List<String> todoList) {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");

        for (int i = 0; i < todoList.size(); i++) {
            sb.append("  \"").append(escape(todoList.get(i))).append("\"");
            if (i < todoList.size() - 1) sb.append(",");
            sb.append("\n");
        }

        sb.append("]");

        try (Writer writer = new FileWriter(TODO_FILE)) {
            writer.write(sb.toString());
        } catch (IOException e) {
            System.err.println("Failed to save todo list: " + e.getMessage());
        }
    }

    public List<String> loadTodoList() {
        if (!Files.exists(Paths.get(TODO_FILE)))
            return new ArrayList<>();

        try {
            String json = Files.readString(Paths.get(TODO_FILE));
            return parseStringArray(json);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    // ============================
    //   TODO ITEM SAVE / LOAD
    // ============================

    public void saveTodoItems(List<TodoItem> items) {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");

        for (int i = 0; i < items.size(); i++) {
            TodoItem item = items.get(i);
            sb.append("  {\n");
            sb.append("    \"text\": \"").append(escape(item.getText())).append("\",\n");
            sb.append("    \"done\": ").append(item.isDone()).append(",\n");
            sb.append("    \"createdAt\": \"").append(escape(item.getCreatedAt().toString())).append("\",\n");
            sb.append("    \"priority\": \"").append(item.getPriority().toString()).append("\",\n");
            sb.append("    \"dueDate\": \"").append(item.getDueDate() != null ? escape(item.getDueDate().toString()) : "").append("\"\n");
            sb.append("  }");
            if (i < items.size() - 1) sb.append(",");
            sb.append("\n");
        }

        sb.append("]");

        try (Writer writer = new FileWriter(TODO_FILE)) {
            writer.write(sb.toString());
        } catch (IOException e) {
            System.err.println("Failed to save todo items: " + e.getMessage());
        }
    }

    public List<TodoItem> loadTodoItems() {
        List<TodoItem> list = new ArrayList<>();
        if (!Files.exists(Paths.get(TODO_FILE)))
            return list;

        String json = null;
        try {
            json = Files.readString(Paths.get(TODO_FILE));
            String trimmed = json.trim();
            if (trimmed.equals("[]") || trimmed.isEmpty())
                return list;

            trimmed = trimmed.substring(1, trimmed.length() - 1).trim(); // remove [ ]
            if (trimmed.isEmpty())
                return list;

            String[] blocks = splitTopLevel(trimmed);
            for (String block : blocks) {
                block = block.trim();
                if (!block.startsWith("{")) continue;

                Map<String, Object> map = parseJsonObject(block);

                String text = (String) map.get("text");
                Boolean done = (Boolean) map.get("done");
                String priorityStr = (String) map.get("priority");
                String dueDateStr = (String) map.get("dueDate");

                if (text == null) continue;

                TodoItem item = new TodoItem(text);
                if (done != null) {
                    item.setDone(done);
                }
                if (priorityStr != null) {
                    try {
                        item.setPriority(TodoItem.Priority.valueOf(priorityStr));
                    } catch (Exception e) {
                        item.setPriority(TodoItem.Priority.MEDIUM);
                    }
                }
                if (dueDateStr != null && !dueDateStr.isEmpty()) {
                    try {
                        item.setDueDate(LocalDate.parse(dueDateStr));
                    } catch (Exception e) {
                        // 날짜 파싱 실패 시 무시
                    }
                }
                // createdAt은 TodoItem 생성자에서 자동으로 설정되므로 별도 처리 불필요

                list.add(item);
            }
        } catch (Exception e) {
            System.err.println("Failed to load todo items: " + e.getMessage());
            // 기존 형식(문자열 배열)과의 호환성을 위해 시도
            if (json != null) {
                try {
                    List<String> stringList = parseStringArray(json);
                    for (String text : stringList) {
                        list.add(new TodoItem(text));
                    }
                } catch (Exception e2) {
                    // 변환 실패 시 빈 리스트 반환
                }
            }
        }

        return list;
    }
}
