# JavaFX 모듈 오류 해결 (Module javafx.controls not found)

## 문제 상황
JAR 파일 실행 시 다음 오류 발생:
```
Error occurred during initialization of boot layer
java.lang.module.FindException: Module javafx.controls not found
```

## 원인
Eclipse의 Runnable JAR export는 JavaFX 모듈을 제대로 포함하지 못합니다. JavaFX는 Java 모듈 시스템을 사용하므로 특별한 처리가 필요합니다.

## 해결 방법

### 방법 1: Maven으로 Fat JAR 빌드 (권장) ✅

Eclipse export 대신 Maven을 사용하여 JAR를 빌드하세요:

#### 1단계: Maven 빌드 실행

1. **Eclipse에서 프로젝트 우클릭**
2. **Run As → Maven build...**
3. **Goals**에 입력:
   ```
   clean package
   ```
4. **Run** 클릭

#### 2단계: 생성된 JAR 확인

빌드 완료 후 다음 파일이 생성됩니다:
- `target/demo-1.0-SNAPSHOT.jar` (Fat JAR - 모든 의존성 포함)

#### 3단계: JAR 파일 실행 (JavaFX 모듈 경로 지정)

JAR 파일을 직접 실행하려면 JavaFX 모듈 경로를 지정해야 합니다:

```powershell
cd JavaFXProject_PCT
java --module-path "C:\javafx-sdk-21.0.9\lib" --add-modules javafx.controls,javafx.fxml -jar target\demo-1.0-SNAPSHOT.jar
```

**참고**: JavaFX SDK 경로는 실제 설치 경로로 변경하세요.

#### 4단계: Launch4j에서 EXE 생성

1. **Launch4j 열기**

2. **[Basic 탭]**
   - **Output file**: `target/PCTProject.exe`
   - **Jar**: `target/demo-1.0-SNAPSHOT.jar`
   - **Main class**: `app.MainApp`

3. **[JRE 탭]**
   - **Min JRE version**: `21.0`

4. **[Classpath 탭]**
   - **"Custom classpath"** 체크
   - JavaFX SDK jar 파일들 추가 (각각 별도 라인):
     ```
     C:\javafx-sdk-21.0.9\lib\javafx.base.jar
     C:\javafx-sdk-21.0.9\lib\javafx.controls.jar
     C:\javafx-sdk-21.0.9\lib\javafx.fxml.jar
     C:\javafx-sdk-21.0.9\lib\javafx.graphics.jar
     C:\javafx-sdk-21.0.9\lib\javafx.swing.jar
     C:\javafx-sdk-21.0.9\lib\javafx.web.jar
     C:\javafx-sdk-21.0.9\lib\javafx.media.jar
     ```
   - **참고**: JavaFX SDK 경로는 실제 설치 경로로 변경하세요.

5. **[Header 탭]**
   - **VM options**에 추가:
     ```
     --module-path "C:\javafx-sdk-21.0.9\lib" --add-modules javafx.controls,javafx.fxml
     ```

6. **Build wrapper** 클릭

### 방법 2: Eclipse Export + JavaFX 모듈 경로 지정

Eclipse export를 계속 사용하려면:

#### 1단계: Eclipse에서 Runnable JAR Export

1. **File → Export → Java → Runnable JAR file**
2. **Launch configuration**: `MainApp - demo` 선택
3. **Export destination**: `target/PCTProject.jar`
4. **Library handling**: "Package required libraries into generated JAR" 선택
5. **Finish** 클릭

#### 2단계: JAR 실행 시 JavaFX 모듈 경로 지정

```powershell
cd JavaFXProject_PCT
java --module-path "C:\javafx-sdk-21.0.9\lib" --add-modules javafx.controls,javafx.fxml -jar target\PCTProject.jar
```

#### 3단계: Launch4j 설정 (위의 방법 1과 동일)

Launch4j에서 JavaFX 모듈 경로를 지정하면 EXE 파일이 정상 작동합니다.

### 방법 3: JavaFX SDK 다운로드 (필요한 경우)

JavaFX SDK가 없다면:

1. **https://openjfx.io/** 접속
2. **"Download"** 클릭
3. **JavaFX 21.0.9 SDK** 다운로드 (Windows용)
4. 압축 해제 (예: `C:\javafx-sdk-21.0.9`)

## JavaFX SDK 경로 확인

JavaFX SDK가 설치되어 있는지 확인:

```powershell
Test-Path "C:\javafx-sdk-21.0.9\lib\javafx.controls.jar"
```

다른 경로에 설치되어 있다면 위의 모든 명령에서 경로를 변경하세요.

## 빠른 해결 체크리스트

- [ ] Maven으로 `clean package` 실행
- [ ] `target/demo-1.0-SNAPSHOT.jar` 파일 확인
- [ ] JavaFX SDK 설치 확인
- [ ] Launch4j에서 Classpath에 JavaFX jar 파일들 추가
- [ ] Launch4j에서 VM options에 모듈 경로 지정
- [ ] EXE 파일 생성 및 테스트

## 왜 Eclipse Export가 실패하는가?

Eclipse의 Runnable JAR export는:
- JavaFX 모듈을 단순 JAR로 포함하려고 시도
- 하지만 JavaFX는 모듈 시스템을 사용하므로 모듈 경로가 필요
- 따라서 실행 시 `--module-path`와 `--add-modules` 옵션이 필요

Maven Shade Plugin도 같은 문제가 있지만, Launch4j에서 JavaFX 모듈 경로를 별도로 지정하면 해결됩니다.

## 참고

- JavaFX는 Java 9+ 모듈 시스템을 사용합니다
- 단순히 JAR에 포함하는 것만으로는 작동하지 않습니다
- 실행 시 모듈 경로를 지정하거나, Launch4j에서 VM options로 지정해야 합니다

