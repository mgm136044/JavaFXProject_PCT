package model;

import java.util.List;
import java.util.Objects;

public class CalendarEvent {

    private final String title;     // 일정 제목
    private final List<String> tags; // "#프로젝트, #시험" 같은 태그 목록
    private final java.time.LocalDate startDate;  // 일정 시작일
    private final java.time.LocalDate endDate;    // 일정 종료일
    private final String color;                   // 일정 pill 색상

    public CalendarEvent(String title, List<String> tags,
                         java.time.LocalDate startDate,
                         java.time.LocalDate endDate,
                         String color) {
        this.title = title;
        this.tags = tags;
        this.startDate = startDate;
        this.endDate = endDate;
        this.color = color;
    }

    public String getTitle() {
        return title;
    }

    public List<String> getTags() {
        return tags;
    }

    public java.time.LocalDate getStartDate() {
        return startDate;
    }

    public java.time.LocalDate getEndDate() {
        return endDate;
    }

    public String getColor() {
        return color;
    }

    /** 태그 리스트 → "태그1, 태그2" 형태 문자열 */
    public String getTagsAsString() {
        if (tags == null || tags.isEmpty()) return "";
        return String.join(", ", tags);
    }

    @Override
    public String toString() {
        return "CalendarEvent{" +
                "title='" + title + '\'' +
                ", tags=" + tags +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", color='" + color + '\'' +
                '}';
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CalendarEvent that)) return false;
        return Objects.equals(title, that.title) &&
                Objects.equals(tags, that.tags) &&
                Objects.equals(startDate, that.startDate) &&
                Objects.equals(endDate, that.endDate) &&
                Objects.equals(color, that.color);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, tags, startDate, endDate, color);
    }
}