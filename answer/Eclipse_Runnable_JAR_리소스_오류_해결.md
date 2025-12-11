# Eclipse Runnable JAR 리소스 파일 오류 해결

## 문제 상황
Eclipse에서 "Runnable JAR file"로 export할 때 "Package required libraries into generated JAR" 옵션을 선택했는데도 다음 오류 발생:
```
Caused by: java.lang.NullPointerException: Cannot invoke "java.net.URL.toExternalForm()" because the return value of "java.lang.Class.getResource(String)" is null
	at app.MainApp.start(MainApp.java:70)
```

## 원인
Eclipse의 Runnable JAR export는 리소스 파일을 JAR의 루트가 아닌 `resources/` 폴더 안에 그대로 유지할 수 있습니다.

- **코드에서 찾는 경로**: `/css/app.css`
- **JAR 내부 실제 경로**: `resources/css/app.css`

## 해결 방법

### 방법 1: 코드 수정 (권장) ✅

코드를 수정하여 두 경로를 모두 시도하도록 합니다. 이미 `MainApp.java`와 `ThemeManager.java`가 수정되었습니다.

**수정된 코드의 동작:**
1. 먼저 `/css/app.css` 경로를 시도
2. 찾지 못하면 `/resources/css/app.css` 경로를 시도
3. 둘 다 없으면 경고 메시지 출력 (앱은 계속 실행)

### 방법 2: Eclipse Export 설정 확인

Eclipse에서 Runnable JAR를 export할 때:

1. **File → Export → Java → Runnable JAR file**
2. **Launch configuration**: `MainApp - demo` 선택
3. **Export destination**: `target/PCTProject.jar` (또는 원하는 경로)
4. **Library handling**: 
   - ✅ **"Package required libraries into generated JAR"** 선택 (이미 선택하셨음)
5. **Finish** 클릭

**참고**: Eclipse의 Runnable JAR export는 때때로 리소스 파일의 경로를 다르게 처리할 수 있습니다. 코드를 수정하는 것이 더 안전합니다.

### 방법 3: Maven으로 JAR 빌드 (대안)

Eclipse export 대신 Maven을 사용하여 JAR를 빌드할 수도 있습니다:

1. Eclipse에서 프로젝트 우클릭
2. **Run As → Maven build...**
3. **Goals**에 `clean package` 입력
4. **Run** 클릭
5. `target/demo-1.0-SNAPSHOT.jar` 파일이 생성됨

Maven으로 빌드한 JAR는 리소스 파일이 `/css/app.css` 경로에 올바르게 포함됩니다.

## 수정된 파일 확인

다음 파일들이 수정되었습니다:

1. **`src/main/java/app/MainApp.java`**
   - 리소스 경로를 유연하게 처리하도록 수정

2. **`src/main/java/view/ThemeManager.java`**
   - 리소스 경로를 유연하게 처리하도록 수정

## 테스트 방법

1. **코드 수정 후 프로젝트 재빌드**:
   - Eclipse에서 프로젝트 저장 (Ctrl+S)
   - 자동으로 컴파일됨

2. **JAR 파일 재생성**:
   - Eclipse에서 Runnable JAR로 다시 export
   - 또는 Maven으로 `clean package` 실행

3. **EXE 파일 재생성**:
   - Launch4j에서 JAR 경로를 새로 생성한 JAR로 업데이트
   - Build wrapper 실행

4. **실행 테스트**:
   ```powershell
   # JAR 직접 실행 테스트
   java --module-path "C:\javafx-sdk-21.0.9\lib" --add-modules javafx.controls,javafx.fxml -jar target\PCTProject.jar
   
   # EXE 실행 테스트
   .\target\PCT.exe
   ```

## 추가 확인 사항

### JAR 파일 내부 구조 확인

JAR 파일에 리소스가 포함되었는지 확인:

```powershell
jar tf target\PCTProject.jar | findstr "\.css"
```

다음 중 하나가 출력되어야 합니다:
- `css/app.css` (Maven 빌드)
- `resources/css/app.css` (Eclipse export)

### 리소스 파일 위치 확인

소스 코드에서 리소스 파일 위치:
```
JavaFXProject_PCT/
└── src/
    └── main/
        └── resources/
            └── css/
                ├── app.css
                └── light-theme.css
```

## 문제가 계속되는 경우

1. **프로젝트 완전히 정리**:
   ```powershell
   cd JavaFXProject_PCT
   # Eclipse에서 프로젝트 우클릭 → Clean...
   ```

2. **JAR 파일 완전히 삭제 후 재생성**:
   ```powershell
   Remove-Item -Force target\*.jar
   # Eclipse에서 다시 export
   ```

3. **코드에서 리소스 경로 직접 확인**:
   ```java
   // 디버깅용 코드 추가
   URL url = MainApp.class.getResource("/css/app.css");
   System.out.println("CSS URL: " + url);
   ```

## 참고

- Maven 표준 구조에서는 `src/main/resources/`의 내용이 JAR의 루트에 복사됩니다
- Eclipse의 Runnable JAR export는 때때로 리소스를 `resources/` 폴더 안에 유지할 수 있습니다
- 수정된 코드는 두 경우를 모두 처리하므로 더 안전합니다

