package model;

import java.time.Duration;
import java.time.LocalDateTime;

public class PomodoroSession {

    public enum Type {
        FOCUS, BREAK
    }

    private final LocalDateTime startTime;
    private final LocalDateTime endTime;
    private final Type type;
    private final String note;      // 선택적인 메모(과목명, 프로젝트 등)

    public PomodoroSession(LocalDateTime startTime,
                           LocalDateTime endTime,
                           Type type,
                           String note) {
        this.startTime = startTime;
        this.endTime = endTime;
        this.type = type;
        this.note = note;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public Type getType() {
        return type;
    }

    public String getNote() {
        return note;
    }

    /** 실제로 집중/휴식에 사용된 시간(초) */
    public long getDurationSeconds() {
        return Duration.between(startTime, endTime).getSeconds();
    }

    public long getDurationMinutes() {
        return getDurationSeconds() / 60;
    }

    @Override
    public String toString() {
        return "PomodoroSession{" +
                "startTime=" + startTime +
                ", endTime=" + endTime +
                ", type=" + type +
                ", note='" + note + '\'' +
                ", durationMinutes=" + getDurationMinutes() +
                '}';
    }
}