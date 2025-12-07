package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class TodoItem {

    public enum Priority {
        HIGH, MEDIUM, LOW
    }

    private String text;
    private boolean done;
    private LocalDateTime createdAt;
    private Priority priority;
    private LocalDate dueDate;

    public TodoItem(String text) {
        this.text = text;
        this.done = false;
        this.createdAt = LocalDateTime.now();
        this.priority = Priority.MEDIUM;
        this.dueDate = null;
    }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public boolean isDone() { return done; }
    public void setDone(boolean done) { this.done = done; }

    public LocalDateTime getCreatedAt() { return createdAt; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public boolean isOverdue() {
        return dueDate != null && !done && LocalDate.now().isAfter(dueDate);
    }
}