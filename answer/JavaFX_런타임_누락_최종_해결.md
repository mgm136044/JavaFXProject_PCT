# JavaFX 런타임 누락 오류 최종 해결

## 문제

JAR 파일을 실행했을 때 "JavaFX 런타임 구성요소가 누락되었습니다" 오류가 발생합니다.

이는 JavaFX 모듈 경로를 지정하지 않아서 발생하는 문제입니다.

## 해결 방법

### 방법 1: JavaFX SDK 경로 지정하여 실행 (가장 확실함)

**PowerShell에서:**

```powershell
cd "C:\Users\mkm05\OneDrive\문서\CursorAI_project\Java_project\JavaFXProject_PCT\target"

java --module-path "C:\javafx-sdk-21.0.9\lib" --add-modules javafx.controls,javafx.fxml -jar demo-1.0-SNAPSHOT.jar
```

**중요:**
- `C:\javafx-sdk-21.0.6`은 실제 JavaFX SDK 압축 해제 위치로 변경
- JavaFX SDK를 다른 위치에 해제했다면 그 경로 사용

### 방법 2: JavaFX SDK 경로 확인

JavaFX SDK가 어디에 있는지 확인:

```powershell
Test-Path "C:\javafx-sdk-21.0.9\lib\javafx.controls.jar"
```

또는 파일 탐색기에서:
- `C:\javafx-sdk-21.0.9\lib` 폴더 확인
- `javafx.controls.jar` 파일이 있는지 확인

### 방법 3: 배치 파일로 실행 (편리함)

target 폴더에 `run.bat` 파일 생성:

```batch
@echo off
cd /d "%~dp0"
java --module-path "C:\javafx-sdk-21.0.9\lib" --add-modules javafx.controls,javafx.fxml -jar demo-1.0-SNAPSHOT.jar
pause
```

이 파일을 더블클릭하면 실행됩니다.

### 방법 4: Launch4j 설정 (EXE 만들기)

JAR가 실행되면 Launch4j로 EXE 만들기:

1. **Launch4j 열기**

2. **[Basic 탭]**
   - Output file: `target/PCTProject.exe`
   - Jar: `target/demo-1.0-SNAPSHOT.jar`
   - Main class: `app.MainApp`

3. **[JRE 탭]**
   - Min JRE version: `21.0`

4. **[Classpath 탭]** ⭐ 중요!
   - "Custom classpath" 체크
   - 다음 jar 파일들 추가:
     ```
     C:\javafx-sdk-21.0.9\lib\javafx.base.jar
     C:\javafx-sdk-21.0.9\lib\javafx.controls.jar
     C:\javafx-sdk-21.0.9\lib\javafx.fxml.jar
     C:\javafx-sdk-21.0.9\lib\javafx.graphics.jar
     ```

5. **Build wrapper 실행**

## JavaFX SDK 경로가 다른 경우

JavaFX SDK를 다른 위치에 해제했다면:

**예: `D:\javafx-sdk-21.0.6`에 있는 경우:**

```powershell
java --module-path "D:\javafx-sdk-21.0.6\lib" --add-modules javafx.controls,javafx.fxml -jar demo-1.0-SNAPSHOT.jar
```

## 빠른 테스트

다음 명령으로 JavaFX SDK 경로가 올바른지 확인:

```powershell
# JavaFX SDK lib 폴더 확인
Get-ChildItem "C:\javafx-sdk-21.0.6\lib" -Filter "*.jar" | Select-Object Name
```

다음 파일들이 보여야 함:
- javafx.base.jar
- javafx.controls.jar
- javafx.fxml.jar
- javafx.graphics.jar
- javafx.swing.jar
- javafx.web.jar
- javafx.media.jar

## 전체 실행 명령 (복사해서 사용)

**JavaFX SDK가 `C:\javafx-sdk-21.0.6`에 있는 경우:**

```powershell
cd "C:\Users\mkm05\OneDrive\문서\CursorAI_project\Java_project\JavaFXProject_PCT\target"
java --module-path "C:\javafx-sdk-21.0.6\lib" --add-modules javafx.controls,javafx.fxml,javafx.web,javafx.swing,javafx.media -jar demo-1.0-SNAPSHOT.jar
```

## 문제 해결 체크리스트

- [ ] JavaFX SDK가 압축 해제되어 있는가?
- [ ] JavaFX SDK lib 폴더에 jar 파일들이 있는가?
- [ ] `--module-path`에 올바른 경로를 지정했는가?
- [ ] `--add-modules`에 필요한 모듈을 추가했는가?
- [ ] JAR 파일이 target 폴더에 있는가?

## 다음 단계

JAR가 실행되면:
1. ✅ Launch4j로 EXE 생성
2. ✅ Classpath에 JavaFX jar 파일들 추가
3. ✅ EXE 실행 테스트

