package view;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class HelpView {

    public static void showHelpDialog() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("사용법 가이드");
        dialog.setHeaderText("📖 PCT Project 사용법");

        ButtonType closeButton = new ButtonType("닫기", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().add(closeButton);

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        VBox content = new VBox(20);
        content.setPadding(new Insets(20));
        content.setStyle("-fx-background-color: #1e1e1e;");
        
        // 다이얼로그를 항상 다크 모드로 고정
        dialog.getDialogPane().setStyle("-fx-background-color: #1e1e1e;");

        // 제목 스타일
        Font titleFont = Font.font("System", FontWeight.BOLD, 20);
        Font sectionFont = Font.font("System", FontWeight.BOLD, 16);
        Font normalFont = Font.font("System", 14);

        // 전체 소개
        Label introTitle = new Label("🎯 PCT Project 소개");
        introTitle.setFont(titleFont);
        introTitle.setStyle("-fx-text-fill: #ffffff; -fx-font-weight: bold;");
        
        Label introText = new Label(
                "PCT Project는 캘린더, 포모도로 타이머, 할 일 목록을 통합한 생산성 관리 애플리케이션입니다.\n" +
                "효과적인 시간 관리와 일정 관리를 도와드립니다."
        );
        introText.setFont(normalFont);
        introText.setWrapText(true);
        introText.setStyle("-fx-text-fill: #e5e7eb;");

        // 캘린더 기능
        Label calendarTitle = new Label("📅 캘린더 기능");
        calendarTitle.setFont(sectionFont);
        calendarTitle.setStyle("-fx-text-fill: #ffffff; -fx-font-weight: bold;");

        VBox calendarContent = new VBox(8);
        calendarContent.setPadding(new Insets(0, 0, 0, 20));
        addBulletPoint(calendarContent, "날짜 더블클릭: 해당 날짜에 일정 추가", normalFont);
        addBulletPoint(calendarContent, "일정 pill 클릭: 일정 편집 또는 삭제", normalFont);
        addBulletPoint(calendarContent, "태그 추가: 일정에 태그를 추가하여 분류 (쉼표로 구분)", normalFont);
        addBulletPoint(calendarContent, "색상 선택: 일정을 색상으로 구분 (기본 색상: blue, purple, green, orange)", normalFont);
        addBulletPoint(calendarContent, "월 이동: ◀ ▶ 버튼 클릭 또는 마우스 스크롤로 월 이동", normalFont);
        addBulletPoint(calendarContent, "시작일/종료일 설정: 여러 날짜에 걸친 일정 등록 가능", normalFont);

        // 포모도로 타이머
        Label pomodoroTitle = new Label("🍅 포모도로 타이머");
        pomodoroTitle.setFont(sectionFont);
        pomodoroTitle.setStyle("-fx-text-fill: #ffffff; -fx-font-weight: bold;");

        VBox pomodoroContent = new VBox(8);
        pomodoroContent.setPadding(new Insets(0, 0, 0, 20));
        addBulletPoint(pomodoroContent, "시작 버튼: 집중 시간 타이머 시작", normalFont);
        addBulletPoint(pomodoroContent, "일시정지 버튼: 타이머 일시정지", normalFont);
        addBulletPoint(pomodoroContent, "리셋 버튼: 타이머 초기화", normalFont);
        addBulletPoint(pomodoroContent, "시간 설정: 집중 시간과 휴식 시간을 분 단위로 설정 (1~120분)", normalFont);
        addBulletPoint(pomodoroContent, "시간 적용 버튼: 설정한 시간을 적용", normalFont);
        addBulletPoint(pomodoroContent, "자동 전환: 집중 시간 종료 후 자동으로 휴식 시간 시작", normalFont);
        addBulletPoint(pomodoroContent, "시각적 피드백: 물 애니메이션으로 남은 시간 표시", normalFont);
        addBulletPoint(pomodoroContent, "자동 저장: 포모도로 세션이 완료되면 자동으로 저장되어 통계에 반영됩니다", normalFont);

        // 할 일 목록
        Label todoTitle = new Label("✅ 할 일 목록");
        todoTitle.setFont(sectionFont);
        todoTitle.setStyle("-fx-text-fill: #ffffff; -fx-font-weight: bold;");

        VBox todoContent = new VBox(8);
        todoContent.setPadding(new Insets(0, 0, 0, 20));
        addBulletPoint(todoContent, "할 일 추가: 입력 필드에 할 일을 입력하고 '추가' 버튼 클릭 또는 Enter 키", normalFont);
        addBulletPoint(todoContent, "편집: 할 일 항목을 더블클릭하여 편집 다이얼로그 열기", normalFont);
        addBulletPoint(todoContent, "우선순위 설정: 편집 다이얼로그에서 우선순위 설정 (높음🔴/보통🟡/낮음🟢)", normalFont);
        addBulletPoint(todoContent, "마감일 설정: 편집 다이얼로그에서 마감일을 설정하여 일정 관리", normalFont);
        addBulletPoint(todoContent, "마감일 알림: 마감일이 지난 항목은 빨간색, 임박한 항목은 주황색으로 표시", normalFont);
        addBulletPoint(todoContent, "필터링: 전체/미완료/완료/마감일 임박 필터로 할 일 필터링", normalFont);
        addBulletPoint(todoContent, "정렬: 우선순위/마감일/생성일 기준으로 정렬 가능", normalFont);
        addBulletPoint(todoContent, "완료 표시: 우클릭 메뉴에서 '완료/미완료 토글' 선택", normalFont);
        addBulletPoint(todoContent, "삭제: 우클릭 메뉴에서 '삭제' 선택 또는 항목 선택 후 '선택 삭제' 버튼 클릭", normalFont);
        addBulletPoint(todoContent, "자동 저장: 모든 변경사항은 자동으로 저장됩니다", normalFont);

        // 통계 기능
        Label statsTitle = new Label("📊 통계 기능");
        statsTitle.setFont(sectionFont);
        statsTitle.setStyle("-fx-text-fill: #ffffff; -fx-font-weight: bold;");

        VBox statsContent = new VBox(8);
        statsContent.setPadding(new Insets(0, 0, 0, 20));
        addBulletPoint(statsContent, "통계 버튼: 상단 네비게이션 바의 '통계' 버튼 클릭", normalFont);
        addBulletPoint(statsContent, "태그별 통계: 각 태그별로 등록된 일정 수를 막대 그래프로 확인", normalFont);
        addBulletPoint(statsContent, "월별 통계: 월별 일정 수 통계", normalFont);
        addBulletPoint(statsContent, "주별 통계: 주별 일정 수 통계", normalFont);
        addBulletPoint(statsContent, "일별 통계: 일별 일정 수 통계", normalFont);
        addBulletPoint(statsContent, "포모도로 통계: 집중/휴식 시간 통계", normalFont);
        addBulletPoint(statsContent, "필터링: 월과 태그로 통계 필터링 가능", normalFont);

        // 설정 기능
        Label settingsTitle = new Label("⚙ 설정 기능");
        settingsTitle.setFont(sectionFont);
        settingsTitle.setStyle("-fx-text-fill: #ffffff; -fx-font-weight: bold;");

        VBox settingsContent = new VBox(8);
        settingsContent.setPadding(new Insets(0, 0, 0, 20));
        addBulletPoint(settingsContent, "설정 버튼: 상단 네비게이션 바의 '설정' 버튼 클릭", normalFont);
        addBulletPoint(settingsContent, "테마 전환: '🌓 테마 전환' 버튼으로 다크 모드와 라이트 모드 전환", normalFont);
        addBulletPoint(settingsContent, "커스텀 색상 추가: HEX 색상 코드(예: #ff9933)를 입력하여 일정에 사용할 색상 추가", normalFont);
        addBulletPoint(settingsContent, "색상 삭제: 색상 목록에서 색상을 선택하고 '선택 색상 삭제' 버튼 클릭", normalFont);
        addBulletPoint(settingsContent, "색상 미리보기: 색상 코드 입력 시 실시간으로 미리보기 확인 가능", normalFont);
        addBulletPoint(settingsContent, "색상 목록: 추가한 커스텀 색상은 일정 등록 시 선택 가능", normalFont);

        // 네비게이션
        Label navTitle = new Label("🧭 네비게이션");
        navTitle.setFont(sectionFont);
        navTitle.setStyle("-fx-text-fill: #ffffff; -fx-font-weight: bold;");

        VBox navContent = new VBox(8);
        navContent.setPadding(new Insets(0, 0, 0, 20));
        addBulletPoint(navContent, "메인 버튼: 캘린더 메인 화면으로 이동", normalFont);
        addBulletPoint(navContent, "통계 버튼: 통계 화면으로 이동", normalFont);
        addBulletPoint(navContent, "설정 버튼: 설정 화면으로 이동", normalFont);
        addBulletPoint(navContent, "검색 버튼: 일정과 할 일을 통합 검색하는 화면으로 이동", normalFont);
        addBulletPoint(navContent, "데이터 버튼: 데이터 내보내기/가져오기 화면으로 이동", normalFont);
        addBulletPoint(navContent, "반응형 레이아웃: 창 크기에 따라 사이드바가 자동으로 조정됩니다", normalFont);

        // 검색 기능
        Label searchTitle = new Label("🔍 검색 기능");
        searchTitle.setFont(sectionFont);
        searchTitle.setStyle("-fx-text-fill: #ffffff; -fx-font-weight: bold;");

        VBox searchContent = new VBox(8);
        searchContent.setPadding(new Insets(0, 0, 0, 20));
        addBulletPoint(searchContent, "검색 화면: 상단 네비게이션 바의 '🔍 검색' 버튼 클릭", normalFont);
        addBulletPoint(searchContent, "일정 검색: 일정 제목과 태그로 검색 가능", normalFont);
        addBulletPoint(searchContent, "할 일 검색: 할 일 내용으로 검색 가능", normalFont);
        addBulletPoint(searchContent, "검색 결과: 검색된 일정과 할 일이 목록으로 표시됩니다", normalFont);

        // 키보드 단축키
        Label shortcutsTitle = new Label("⌨️ 키보드 단축키");
        shortcutsTitle.setFont(sectionFont);
        shortcutsTitle.setStyle("-fx-text-fill: #ffffff; -fx-font-weight: bold;");

        VBox shortcutsContent = new VBox(8);
        shortcutsContent.setPadding(new Insets(0, 0, 0, 20));
        addBulletPoint(shortcutsContent, "Ctrl + F: 검색 화면 열기", normalFont);
        addBulletPoint(shortcutsContent, "Ctrl + 1: 메인 화면 (캘린더)", normalFont);
        addBulletPoint(shortcutsContent, "Ctrl + 2: 통계 화면", normalFont);
        addBulletPoint(shortcutsContent, "Ctrl + 3: 설정 화면", normalFont);
        addBulletPoint(shortcutsContent, "Ctrl + 4: 데이터 관리 화면", normalFont);
        addBulletPoint(shortcutsContent, "F1: 사용법 가이드 열기", normalFont);

        // 데이터 관리
        Label dataTitle = new Label("💾 데이터 관리");
        dataTitle.setFont(sectionFont);
        dataTitle.setStyle("-fx-text-fill: #ffffff; -fx-font-weight: bold;");

        VBox dataContent = new VBox(8);
        dataContent.setPadding(new Insets(0, 0, 0, 20));
        addBulletPoint(dataContent, "데이터 관리 화면: 상단 네비게이션 바의 '💾 데이터' 버튼 클릭", normalFont);
        addBulletPoint(dataContent, "데이터 내보내기: 모든 데이터를 JSON 파일로 백업", normalFont);
        addBulletPoint(dataContent, "데이터 가져오기: 백업한 JSON 파일을 불러와 데이터 복원", normalFont);
        addBulletPoint(dataContent, "백업 파일: 일정, 할 일, 포모도로 세션, 커스텀 색상이 모두 포함됩니다", normalFont);

        // 팁
        Label tipsTitle = new Label("💡 유용한 팁");
        tipsTitle.setFont(sectionFont);
        tipsTitle.setStyle("-fx-text-fill: #ffffff; -fx-font-weight: bold;");

        VBox tipsContent = new VBox(8);
        tipsContent.setPadding(new Insets(0, 0, 0, 20));
        addBulletPoint(tipsContent, "일정에 태그를 활용하면 통계에서 더 자세한 분석이 가능합니다", normalFont);
        addBulletPoint(tipsContent, "포모도로 타이머와 할 일 목록을 함께 사용하면 더 효과적인 시간 관리가 가능합니다", normalFont);
        addBulletPoint(tipsContent, "색상으로 일정을 분류하면 한눈에 일정을 파악할 수 있습니다", normalFont);
        addBulletPoint(tipsContent, "할 일에 우선순위와 마감일을 설정하면 더 체계적인 업무 관리가 가능합니다", normalFont);
        addBulletPoint(tipsContent, "키보드 단축키를 활용하면 더 빠르게 작업할 수 있습니다", normalFont);
        addBulletPoint(tipsContent, "정기적으로 데이터를 백업하여 중요한 정보를 보호하세요", normalFont);
        addBulletPoint(tipsContent, "모든 데이터는 자동으로 저장되므로 안심하고 사용하세요", normalFont);

        content.getChildren().addAll(
                introTitle, introText,
                new Separator(),
                calendarTitle, calendarContent,
                new Separator(),
                pomodoroTitle, pomodoroContent,
                new Separator(),
                todoTitle, todoContent,
                new Separator(),
                statsTitle, statsContent,
                new Separator(),
                settingsTitle, settingsContent,
                new Separator(),
                searchTitle, searchContent,
                new Separator(),
                shortcutsTitle, shortcutsContent,
                new Separator(),
                dataTitle, dataContent,
                new Separator(),
                navTitle, navContent,
                new Separator(),
                tipsTitle, tipsContent
        );

        scrollPane.setContent(content);
        dialog.getDialogPane().setContent(scrollPane);
        dialog.getDialogPane().setPrefSize(700, 600);
        
        // 헤더와 버튼 바도 다크 모드로 설정
        dialog.getDialogPane().lookup(".header-panel").setStyle("-fx-background-color: #1e1e1e;");
        dialog.getDialogPane().lookup(".button-bar").setStyle("-fx-background-color: #1e1e1e;");

        dialog.showAndWait();
    }

    private static void addBulletPoint(VBox container, String text, Font font) {
        Label label = new Label("• " + text);
        label.setFont(font);
        label.setWrapText(true);
        label.setStyle("-fx-text-fill: #d1d5db;");
        container.getChildren().add(label);
    }
}

