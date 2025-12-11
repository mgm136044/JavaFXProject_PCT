# Launch4j "Could not find or load main class" 오류 해결

## 문제 상황
EXE 파일 실행 시 다음 오류 발생:
```
Error: Could not find or load main class app.MainApp
Caused by: java.lang.ClassNotFoundException: app.MainApp
```

## 원인
Launch4j의 Classpath 설정이 잘못되었을 때 발생합니다. Fat JAR를 사용할 때는 특별한 설정이 필요합니다.

## 해결 방법

### 방법 1: Custom classpath 체크 해제 (권장)

1. Launch4j를 엽니다
2. **Classpath** 탭으로 이동
3. **"Custom classpath"** 체크박스를 **해제**합니다
4. **Main class** 필드에 `app.MainApp` 입력 (이미 되어 있을 수 있음)
5. 저장하고 다시 빌드

### 방법 2: Classpath에 JAR 파일 추가

만약 Custom classpath를 사용해야 한다면:

1. **Classpath** 탭에서
2. **"Custom classpath"** 체크박스가 체크되어 있는지 확인
3. **Classpath** 필드에 JAR 파일의 전체 경로를 추가:
   ```
   C:\Users\mkm05\OneDrive\문서\CursorAI_project\Java_project\JavaFXProject_PCT\target\PCTProject.jar
   ```
   또는 상대 경로:
   ```
   target\PCTProject.jar
   ```
4. **Main class** 필드에 `app.MainApp` 입력
5. 저장하고 다시 빌드

### 방법 3: JAR 파일 확인

JAR 파일이 제대로 빌드되었는지 확인:

```powershell
cd JavaFXProject_PCT
jar tf target\PCTProject.jar | findstr "app/MainApp"
```

`app/MainApp.class`가 출력되어야 합니다.

### 방법 4: JAR 파일 직접 실행 테스트

EXE를 만들기 전에 JAR 파일이 직접 실행되는지 확인:

```powershell
cd JavaFXProject_PCT
java --module-path "C:\javafx-sdk-21.0.9\lib" --add-modules javafx.controls,javafx.fxml -jar target\PCTProject.jar
```

이 명령이 성공하면 JAR 파일은 정상입니다. Launch4j 설정만 수정하면 됩니다.

## 권장 설정 (Fat JAR 사용 시)

### Basic 탭
- **Output file**: `C:\Users\mkm05\OneDrive\문서\CursorAI_project\Java_project\JavaFXProject_PCT\target\PCT.exe`
- **Jar**: `C:\Users\mkm05\OneDrive\문서\CursorAI_project\Java_project\JavaFXProject_PCT\target\PCTProject.jar`

### Classpath 탭
- **Custom classpath**: **체크 해제** (가장 중요!)
- **Main class**: `app.MainApp`

### JRE 탭
- **JRE paths**: `C:\Program Files\Java\jdk-22`
- **Min JRE version**: `21.0`
- **JVM options**:
  ```
  --module-path "C:\javafx-sdk-21.0.9\lib"
  --add-modules javafx.controls,javafx.fxml,javafx.base,javafx.graphics
  ```

## 추가 확인 사항

1. **JAR 파일 경로 확인**: Basic 탭의 JAR 경로가 정확한지 확인
2. **Main class 이름 확인**: `app.MainApp`이 정확한지 확인 (대소문자 구분)
3. **JAR 파일 재빌드**: Maven으로 JAR 파일을 다시 빌드:
   ```powershell
   cd JavaFXProject_PCT
   mvn clean package
   ```

## 참고

- Fat JAR (모든 의존성이 포함된 JAR)를 사용할 때는 Custom classpath를 사용할 필요가 없습니다
- Custom classpath는 여러 JAR 파일을 분리해서 사용할 때만 필요합니다
- Launch4j는 JAR 파일의 MANIFEST.MF에서 Main-Class를 읽을 수 있어야 합니다

