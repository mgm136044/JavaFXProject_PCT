# EXE 파일 실행 안됨 종합 해결 가이드

## 단계별 진단 및 해결

### 1단계: 오류 메시지 확인

EXE 파일을 더블클릭했을 때 나타나는 오류를 확인하세요:

- **"This application requires a Java Runtime Environment"**
  → Java가 설치되지 않았거나 찾을 수 없음

- **"Error: JavaFX runtime components are missing"**
  → JavaFX 모듈 문제

- **"Could not find or load main class"**
  → Main class 경로 문제

- **아무 반응 없음**
  → 숨겨진 오류 또는 Java 경로 문제

### 2단계: JAR 파일 직접 실행 테스트

EXE가 문제인지 JAR 자체가 문제인지 확인:

**PowerShell에서 실행:**

```powershell
cd C:\Users\mkm05\OneDrive\문서\CursorAI_project\Java_project\JavaFXProject_PCT\target
java -jar demo-1.0-SNAPSHOT.jar
```

**결과:**
- ✅ JAR가 실행되면 → Launch4j 설정 문제
- ❌ JAR도 실행 안 되면 → JAR 빌드 문제

### 3단계: JavaFX 포함하여 JAR 실행 테스트

```powershell
cd C:\Users\mkm05\OneDrive\문서\CursorAI_project\Java_project\JavaFXProject_PCT\target

java --module-path "C:\javafx-sdk-21.0.6\lib" --add-modules javafx.controls,javafx.fxml -jar demo-1.0-SNAPSHOT.jar
```

**결과:**
- ✅ 실행되면 → Launch4j에서 모듈 경로 설정 필요
- ❌ 실행 안 되면 → JavaFX SDK 경로 확인 필요

### 4단계: Launch4j 설정 재확인

#### Basic 탭
- ✅ Output file: `target/PCTProject.exe` (절대 경로 권장)
- ✅ Jar: `target/demo-1.0-SNAPSHOT.jar` (절대 경로 권장)
- ✅ Main class: `app.MainApp`
- ✅ Don't wrap the jar: **체크 해제**

#### JRE 탭
- ✅ Min JRE version: `21.0`
- ✅ Max JRE version: 비워두기
- ✅ Bundled JRE: 비워두기
- ✅ JRE path: 비워두기

#### Classpath 탭
- ✅ "Custom classpath" **체크**
- ✅ 다음 jar 파일들 추가 (각각 별도 라인):
  ```
  C:\javafx-sdk-21.0.6\lib\javafx.base.jar
  C:\javafx-sdk-21.0.6\lib\javafx.controls.jar
  C:\javafx-sdk-21.0.6\lib\javafx.fxml.jar
  C:\javafx-sdk-21.0.6\lib\javafx.graphics.jar
  ```

#### Header 탭 (있는 경우)
- ✅ VM options:
  ```
  --module-path "C:\javafx-sdk-21.0.6\lib" --add-modules javafx.controls,javafx.fxml
  ```

### 5단계: Launch4j XML 파일 직접 편집

Launch4j UI에서 설정이 제대로 안 될 때:

1. **Launch4j에서 설정 저장:**
   - File → Save config
   - `launch4j-config.xml` 저장

2. **XML 파일 열기** (메모장)

3. **다음과 같이 수정:**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<launch4jConfig>
  <dontWrapJar>false</dontWrapJar>
  <headerType>gui</headerType>
  <jar>C:\Users\mkm05\OneDrive\문서\CursorAI_project\Java_project\JavaFXProject_PCT\target\demo-1.0-SNAPSHOT.jar</jar>
  <outfile>C:\Users\mkm05\OneDrive\문서\CursorAI_project\Java_project\JavaFXProject_PCT\target\PCTProject.exe</outfile>
  <errTitle></errTitle>
  <cmdLine></cmdLine>
  <chdir>.</chdir>
  <priority>normal</priority>
  <downloadUrl>http://java.com/download</downloadUrl>
  <supportUrl></supportUrl>
  <stayAlive>false</stayAlive>
  <restartOnCrash>false</restartOnCrash>
  <manifest></manifest>
  <icon></icon>
  <jre>
    <path></path>
    <bundledJre64Bit>false</bundledJre64Bit>
    <bundledJreAsFallback>false</bundledJreAsFallback>
    <minVersion>21.0</minVersion>
    <maxVersion></maxVersion>
    <jdkPreference>preferJre</jdkPreference>
    <runtimeBits>64/32</runtimeBits>
    <opt>--module-path "C:\javafx-sdk-21.0.6\lib" --add-modules javafx.controls,javafx.fxml</opt>
  </jre>
  <classPath>
    <mainClass>app.MainApp</mainClass>
    <cp>C:\javafx-sdk-21.0.6\lib\javafx.base.jar</cp>
    <cp>C:\javafx-sdk-21.0.6\lib\javafx.controls.jar</cp>
    <cp>C:\javafx-sdk-21.0.6\lib\javafx.fxml.jar</cp>
    <cp>C:\javafx-sdk-21.0.6\lib\javafx.graphics.jar</cp>
  </classPath>
</launch4jConfig>
```

4. **XML 파일 저장**

5. **Launch4j에서 불러오기:**
   - File → Load config
   - 편집한 XML 파일 선택

6. **Build wrapper 실행**

### 6단계: 명령줄에서 EXE 실행하여 오류 확인

PowerShell에서:

```powershell
cd C:\Users\mkm05\OneDrive\문서\CursorAI_project\Java_project\JavaFXProject_PCT\target
.\PCTProject.exe
```

오류 메시지가 화면에 표시됩니다.

### 7단계: JAR 파일 재생성

JAR 파일에 문제가 있을 수 있으므로:

1. **이클립스에서:**
   - 프로젝트 우클릭 → Run As → Maven build...
   - Goals: `clean package`
   - Run

2. **target 폴더 확인:**
   - `demo-1.0-SNAPSHOT.jar` 파일 크기 확인
   - 0이 아니어야 함

3. **JAR 직접 실행 테스트:**
   ```powershell
   java -jar demo-1.0-SNAPSHOT.jar
   ```

### 8단계: Java 확인

```powershell
java -version
```

- Java 21 이상이어야 함
- 없으면 설치: https://adoptium.net/

## 빠른 체크리스트

- [ ] Java 21 이상 설치되어 있는가?
- [ ] `java -version` 명령이 작동하는가?
- [ ] JAR 파일이 직접 실행되는가?
- [ ] JavaFX SDK가 `C:\javafx-sdk-21.0.6`에 있는가?
- [ ] Launch4j의 Main class가 `app.MainApp`인가?
- [ ] Launch4j의 Classpath에 JavaFX jar 파일들이 추가되어 있는가?
- [ ] EXE 파일이 생성되었는가?
- [ ] 명령줄에서 EXE 실행 시 어떤 오류가 나타나는가?

## 대안: 배치 파일 사용

EXE가 계속 안 되면 배치 파일로 실행:

**run.bat 파일 생성** (target 폴더에):

```batch
@echo off
cd /d "%~dp0"
java --module-path "C:\javafx-sdk-21.0.6\lib" --add-modules javafx.controls,javafx.fxml -jar demo-1.0-SNAPSHOT.jar
pause
```

배치 파일 더블클릭하여 실행.

## 다음 단계

어떤 오류 메시지가 나타나는지 알려주시면 더 구체적인 해결책을 제시하겠습니다.

