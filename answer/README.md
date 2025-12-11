# PCT Project

PCT Project는 캘린더(Calendar), 포모도로 타이머(Pomodoro Timer), 할 일 목록(Todo List)을 통합한 생산성 관리 애플리케이션입니다.

## 주요 기능

### 📅 캘린더
- 날짜별 일정 관리
- 태그 및 색상으로 일정 분류
- 시작일/종료일 설정으로 여러 날짜에 걸친 일정 등록
- 월별 네비게이션

### 🍅 포모도로 타이머
- 집중 시간 및 휴식 시간 설정 (1~120분)
- 물결 애니메이션으로 시각적 피드백
- 자동 세션 전환
- 세션 기록 자동 저장

### ✅ 할 일 목록
- 우선순위 설정 (높음/보통/낮음)
- 마감일 설정 및 알림
- 필터링 (전체/미완료/완료/마감일 임박)
- 정렬 (우선순위/마감일/생성일)

### 📊 통계
- 태그별, 월별, 주별, 일별 일정 통계
- 포모도로 집중/휴식 시간 통계
- 차트로 시각화

### 🔍 검색
- 일정 및 할 일 통합 검색
- 제목, 태그, 내용 검색

### 💾 데이터 관리
- JSON 형식으로 데이터 내보내기/가져오기
- 일정, 할 일, 포모도로 세션, 커스텀 색상 백업

### ⚙️ 설정
- 다크/라이트 모드 전환
- 커스텀 색상 추가/삭제
- HEX 색상 코드 지원

## 기술 스택

- **Java 24**
- **JavaFX** - GUI 프레임워크
- **Maven** - 빌드 도구

## 실행 방법

### Maven Wrapper 사용
```bash
./mvnw clean javafx:run
```

또는 실행 스크립트 사용:
```bash
./run.sh
```

### IDE에서 실행
- `app.MainApp` 클래스를 메인 클래스로 실행
- JavaFX 모듈이 클래스패스에 포함되어 있어야 합니다

## 키보드 단축키

- `Ctrl + F`: 검색 화면
- `Ctrl + 1`: 메인 화면 (캘린더)
- `Ctrl + 2`: 통계 화면
- `Ctrl + 3`: 설정 화면
- `Ctrl + 4`: 데이터 관리 화면
- `F1`: 사용법 가이드

## 데이터 저장

모든 데이터는 `data/` 디렉토리에 JSON 형식으로 저장됩니다:
- `calendar_events.json`: 일정 데이터
- `todo_list.json`: 할 일 목록
- `pomodoro_sessions.json`: 포모도로 세션 기록
- `colors.json`: 커스텀 색상

## 프로젝트 구조

```
demo/
├── src/main/java/
│   ├── app/
│   │   └── MainApp.java          # 메인 애플리케이션
│   ├── model/
│   │   ├── CalendarEvent.java    # 일정 모델
│   │   ├── PomodoroSession.java  # 포모도로 세션 모델
│   │   └── TodoItem.java         # 할 일 모델
│   ├── service/
│   │   ├── PomodoroService.java  # 포모도로 타이머 로직
│   │   └── StorageService.java   # 데이터 저장/로드
│   └── view/
│       ├── CalendarView.java     # 캘린더 뷰
│       ├── PomodoroView.java     # 포모도로 타이머 뷰
│       ├── TodoView.java         # 할 일 목록 뷰
│       ├── CalendarStatsView.java # 통계 뷰
│       ├── SearchView.java       # 검색 뷰
│       ├── SettingsView.java     # 설정 뷰
│       ├── DataExportImportView.java # 데이터 관리 뷰
│       ├── HelpView.java         # 사용법 가이드
│       ├── ThemeManager.java     # 테마 관리
│       └── WaterCanvas.java      # 물결 애니메이션
├── src/main/resources/css/
│   ├── app.css                   # 다크 테마
│   └── light-theme.css          # 라이트 테마
├── data/                         # 데이터 저장 디렉토리
├── pom.xml                       # Maven 설정
└── run.sh                        # 실행 스크립트
```

## 라이선스

이 프로젝트는 개인 사용 목적으로 개발되었습니다.

