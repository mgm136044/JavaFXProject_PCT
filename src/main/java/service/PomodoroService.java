package service;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import model.PomodoroSession;

import java.time.LocalDateTime;
import java.util.function.Consumer;

public class PomodoroService {

    public enum State { FOCUS, BREAK, STOPPED }

    private int focusSeconds = 25 * 60;
    private int breakSeconds = 5 * 60;

    private int remainingSeconds;
    private State state = State.STOPPED;

    private final Timeline timeline;
    private final Consumer<Integer> onTick;
    private final Consumer<State> onStateChange;
    private final Consumer<PomodoroSession> onSessionComplete;

    private LocalDateTime sessionStartTime;
    private int sessionStartSeconds;

    public PomodoroService(Consumer<Integer> onTick, Consumer<State> onStateChange) {
        this(onTick, onStateChange, null);
    }

    public PomodoroService(Consumer<Integer> onTick, Consumer<State> onStateChange, Consumer<PomodoroSession> onSessionComplete) {
        this.onTick = onTick;
        this.onStateChange = onStateChange;
        this.onSessionComplete = onSessionComplete;

        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> tick()));
        timeline.setCycleCount(Timeline.INDEFINITE);
        resetFocus();
    }

    private void tick() {
        if (remainingSeconds > 0) {
            remainingSeconds--;
            onTick.accept(remainingSeconds);
        } else {
            if (state == State.FOCUS) {
                // 집중 세션 완료 - 세션 저장
                if (sessionStartTime != null && onSessionComplete != null) {
                    LocalDateTime endTime = LocalDateTime.now();
                    PomodoroSession session = new PomodoroSession(
                            sessionStartTime,
                            endTime,
                            PomodoroSession.Type.FOCUS,
                            ""
                    );
                    onSessionComplete.accept(session);
                }
                startBreak();
            } else if (state == State.BREAK) {
                // 휴식 세션 완료 - 세션 저장
                if (sessionStartTime != null && onSessionComplete != null) {
                    LocalDateTime endTime = LocalDateTime.now();
                    PomodoroSession session = new PomodoroSession(
                            sessionStartTime,
                            endTime,
                            PomodoroSession.Type.BREAK,
                            ""
                    );
                    onSessionComplete.accept(session);
                }
                stop();
            }
        }
    }

    public void startFocus() {
        resetFocus();
        state = State.FOCUS;
        sessionStartTime = LocalDateTime.now();
        sessionStartSeconds = focusSeconds;
        onStateChange.accept(state);
        timeline.play();
    }

    public void startBreak() {
        remainingSeconds = breakSeconds;
        state = State.BREAK;
        sessionStartTime = LocalDateTime.now();
        sessionStartSeconds = breakSeconds;
        onStateChange.accept(state);
        onTick.accept(remainingSeconds);
        timeline.play();
    }

    public void pause() {
        timeline.pause();
    }

    public void stop() {
        timeline.stop();
        // 중단된 세션도 저장 (실제 사용된 시간만큼)
        if (sessionStartTime != null && state != State.STOPPED && onSessionComplete != null) {
            LocalDateTime endTime = LocalDateTime.now();
            int actualDuration = sessionStartSeconds - remainingSeconds;
            // 최소 1분 이상 사용된 경우만 저장
            if (actualDuration >= 60) {
                PomodoroSession session = new PomodoroSession(
                        sessionStartTime,
                        endTime,
                        state == State.FOCUS ? PomodoroSession.Type.FOCUS : PomodoroSession.Type.BREAK,
                        ""
                );
                onSessionComplete.accept(session);
            }
        }
        state = State.STOPPED;
        sessionStartTime = null;
        resetFocus();
        onStateChange.accept(state);
        onTick.accept(remainingSeconds);
    }

    private void resetFocus() {
        remainingSeconds = focusSeconds;
    }

    public State getState() {
        return state;
    }

    // 🔹 포모도로 시간 설정 (분 단위)
    public void setDurations(int focusMinutes, int breakMinutes) {
        this.focusSeconds = focusMinutes * 60;
        this.breakSeconds = breakMinutes * 60;
        if (state == State.STOPPED) {
            resetFocus();
            onTick.accept(remainingSeconds);
        }
    }

    public int getFocusMinutes() {
        return focusSeconds / 60;
    }

    public int getBreakMinutes() {
        return breakSeconds / 60;
    }
}