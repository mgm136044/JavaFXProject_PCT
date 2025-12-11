# JavaFX SDK 압축 해제 위치 가이드

## 권장 위치

JavaFX SDK는 **어디에 해제해도 상관없지만**, 경로에 한글이나 공백이 없도록 하는 것이 좋습니다.

### 옵션 1: C 드라이브 루트 (가장 권장)

```
C:\javafx-sdk-21.0.6
```

**장점:**
- 경로가 짧고 간단함
- 한글/공백 없음
- 모든 프로젝트에서 사용 가능

**해제 방법:**
1. 압축 파일을 C 드라이브 루트에 복사
2. 압축 해제
3. `C:\javafx-sdk-21.0.6` 폴더가 생성됨

### 옵션 2: Program Files

```
C:\Program Files\JavaFX\javafx-sdk-21.0.6
```

**장점:**
- 시스템 라이브러리처럼 관리
- 여러 프로젝트에서 공유 가능

**주의:**
- 경로에 공백이 있어서 따옴표 필요할 수 있음

### 옵션 3: 프로젝트 폴더 내부

```
C:\Users\mkm05\OneDrive\문서\CursorAI_project\Java_project\JavaFXProject_PCT\javafx-sdk-21.0.6
```

**장점:**
- 프로젝트와 함께 관리
- 프로젝트별로 다른 버전 사용 가능

**단점:**
- 경로에 한글이 포함됨 (문제될 수 있음)

## 압축 해제 후 확인

압축 해제 후 다음 구조가 있어야 합니다:

```
javafx-sdk-21.0.6/
├── lib/
│   ├── javafx.base.jar
│   ├── javafx.controls.jar
│   ├── javafx.fxml.jar
│   ├── javafx.graphics.jar
│   ├── javafx.swing.jar
│   ├── javafx.web.jar
│   ├── javafx.media.jar
│   └── ... (기타 파일들)
├── legal/
└── ... (기타 폴더들)
```

## Launch4j 설정 시 경로 지정

### Classpath 탭 설정

압축 해제 위치에 따라 경로를 지정합니다:

**옵션 1 사용 시:**
```
C:\javafx-sdk-21.0.6\lib\javafx.base.jar
C:\javafx-sdk-21.0.6\lib\javafx.controls.jar
C:\javafx-sdk-21.0.6\lib\javafx.fxml.jar
C:\javafx-sdk-21.0.6\lib\javafx.graphics.jar
```

**옵션 2 사용 시:**
```
C:\Program Files\JavaFX\javafx-sdk-21.0.6\lib\javafx.base.jar
C:\Program Files\JavaFX\javafx-sdk-21.0.6\lib\javafx.controls.jar
C:\Program Files\JavaFX\javafx-sdk-21.0.6\lib\javafx.fxml.jar
C:\Program Files\JavaFX\javafx-sdk-21.0.6\lib\javafx.graphics.jar
```

## 권장 사항

✅ **가장 추천: C:\javafx-sdk-21.0.6**
- 경로가 간단함
- 한글/공백 없음
- 모든 프로젝트에서 사용 가능

## 다음 단계

1. JavaFX SDK 압축 해제 (권장: `C:\javafx-sdk-21.0.6`)
2. Launch4j 열기
3. Classpath 탭에서 위의 경로들 추가
4. Build wrapper 실행

