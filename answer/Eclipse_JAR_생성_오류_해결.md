# Eclipse Runnable JAR 생성 오류 해결

## 문제 상황
Eclipse에서 Runnable JAR를 export할 때 "JAR creation failed" 오류 발생

## 해결 방법 (순서대로 시도)

### 1단계: 프로젝트 정리 및 재빌드

1. **Eclipse에서 프로젝트 우클릭**
2. **Clean...** 선택
   - "Clean all projects" 선택
   - "Start a build immediately" 체크
   - **Clean** 클릭

3. **프로젝트 다시 빌드**
   - 프로젝트 우클릭 → **Build Project**
   - 또는 **Project → Build Project** (Ctrl+B)

### 2단계: Launch Configuration 확인

1. **Run → Run Configurations...** (또는 **Debug → Debug Configurations...**)

2. **Java Application** 선택
   - 왼쪽에서 `MainApp` 또는 `demo` 찾기
   - 없으면 새로 만들기:
     - **Java Application** 우클릭 → **New Configuration**
     - **Name**: `MainApp - demo`
     - **Project**: `demo` 선택
     - **Main class**: `app.MainApp` 입력 (또는 **Search...** 버튼으로 찾기)
     - **Apply** → **Run** 클릭하여 테스트

3. **Launch Configuration이 정상 작동하는지 확인**
   - Run Configurations에서 **Run** 클릭
   - 애플리케이션이 정상 실행되면 다음 단계로

### 3단계: Runnable JAR Export 재시도

1. **File → Export → Java → Runnable JAR file**

2. **Launch configuration**:
   - 드롭다운에서 `MainApp - demo` 선택
   - **없으면 2단계에서 먼저 만들어야 함**

3. **Export destination**:
   ```
   C:\Users\mkm05\OneDrive\문서\CursorAI_project\Java_project\JavaFXProject_PCT\target\PCTProject.jar
   ```
   또는:
   ```
   target/PCTProject.jar
   ```

4. **Library handling**:
   - ✅ **"Package required libraries into generated JAR"** 선택

5. **Finish** 클릭

### 4단계: 오류가 계속되면 - Maven으로 빌드 (대안)

Eclipse export가 계속 실패하면 Maven을 사용하세요:

1. **프로젝트 우클릭 → Run As → Maven build...**

2. **Goals**에 입력:
   ```
   clean package
   ```

3. **Run** 클릭

4. 빌드 완료 후 `target/demo-1.0-SNAPSHOT.jar` 파일 확인

5. **파일 이름 변경** (선택사항):
   ```powershell
   cd JavaFXProject_PCT
   Copy-Item target\demo-1.0-SNAPSHOT.jar target\PCTProject.jar
   ```

### 5단계: 일반적인 오류 원인 및 해결

#### 오류 1: "Launch configuration not found"
**해결**: 2단계에서 Launch Configuration을 먼저 만들어야 합니다.

#### 오류 2: "Main class not found"
**해결**: 
- Main class가 `app.MainApp`인지 확인
- 프로젝트가 제대로 빌드되었는지 확인 (1단계)

#### 오류 3: "Could not find or load main class"
**해결**:
- 프로젝트 Clean 후 재빌드
- Launch Configuration에서 Main class 경로 확인

#### 오류 4: "JAR creation failed" (일반 오류)
**해결**:
1. Eclipse 재시작
2. 프로젝트 Clean 후 재빌드
3. `target` 폴더 삭제 후 재시도:
   ```powershell
   cd JavaFXProject_PCT
   Remove-Item -Recurse -Force target
   # Eclipse에서 다시 export
   ```

### 6단계: JAR 파일 확인

JAR 파일이 생성되었는지 확인:

```powershell
cd JavaFXProject_PCT
Test-Path target\PCTProject.jar
```

JAR 파일 내용 확인:

```powershell
jar tf target\PCTProject.jar | Select-Object -First 20
```

다음이 포함되어야 합니다:
- `app/MainApp.class`
- `resources/css/app.css` 또는 `css/app.css`

### 7단계: JAR 파일 직접 실행 테스트

EXE를 만들기 전에 JAR가 직접 실행되는지 확인:

```powershell
cd JavaFXProject_PCT
java --module-path "C:\javafx-sdk-21.0.9\lib" --add-modules javafx.controls,javafx.fxml -jar target\PCTProject.jar
```

**참고**: JavaFX SDK 경로는 실제 설치 경로로 변경하세요.

## 빠른 해결 체크리스트

- [ ] 프로젝트 Clean 및 재빌드 완료
- [ ] Launch Configuration 생성 및 테스트 완료
- [ ] Runnable JAR export 시도
- [ ] 오류가 계속되면 Maven으로 빌드 시도
- [ ] JAR 파일이 생성되었는지 확인
- [ ] JAR 파일 직접 실행 테스트 완료

## Maven 빌드가 더 안정적인 경우

Eclipse export가 계속 실패하면 Maven 빌드를 사용하는 것을 권장합니다:

1. **Maven 빌드**:
   ```
   mvn clean package
   ```

2. **생성된 JAR**: `target/demo-1.0-SNAPSHOT.jar`

3. **Launch4j에서 사용**:
   - Jar: `target/demo-1.0-SNAPSHOT.jar`
   - 또는 이름 변경: `target/PCTProject.jar`

## 추가 도움말

오류 메시지의 "Details >>" 버튼을 클릭하여 상세 오류 내용을 확인하세요. 구체적인 오류 메시지를 알려주시면 더 정확한 해결 방법을 제시할 수 있습니다.

