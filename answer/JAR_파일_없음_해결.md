# JAR 파일 없음 오류 해결

## 오류 원인

"Error: Unable to access jarfile demo-1.0-SNAPSHOT.jar" 오류는:
- JAR 파일이 target 폴더에 없음
- JAR 파일 이름이 다름
- Maven 빌드가 완료되지 않음

## 해결 방법

### 1단계: JAR 파일 확인

target 폴더에 JAR 파일이 있는지 확인:

**PowerShell에서:**
```powershell
cd "C:\Users\mkm05\OneDrive\문서\CursorAI_project\Java_project\JavaFXProject_PCT\target"
Get-ChildItem *.jar
```

또는 파일 탐색기에서:
- `JavaFXProject_PCT\target` 폴더 열기
- `.jar` 파일이 있는지 확인

### 2단계: Maven으로 JAR 파일 생성

JAR 파일이 없으면 다시 빌드:

**이클립스에서:**
1. 프로젝트 우클릭
2. Run As → Maven build...
3. Goals에 입력: `clean package`
4. Run 클릭
5. 빌드 완료까지 기다림

**또는 PowerShell에서:**
```powershell
cd "C:\Users\mkm05\OneDrive\문서\CursorAI_project\Java_project\JavaFXProject_PCT"
.\mvnw.cmd clean package
```

### 3단계: 생성된 JAR 파일 확인

빌드 완료 후:

**PowerShell에서:**
```powershell
cd "C:\Users\mkm05\OneDrive\문서\CursorAI_project\Java_project\JavaFXProject_PCT\target"
Get-ChildItem *.jar
```

다음 파일들이 생성되어야 함:
- `demo-1.0-SNAPSHOT.jar` (Fat JAR - Maven Shade Plugin으로 생성)
- `original-demo-1.0-SNAPSHOT.jar` (원본 JAR)

### 4단계: JAR 파일 실행 테스트

**절대 경로 사용:**
```powershell
cd "C:\Users\mkm05\OneDrive\문서\CursorAI_project\Java_project\JavaFXProject_PCT\target"
java -jar "C:\Users\mkm05\OneDrive\문서\CursorAI_project\Java_project\JavaFXProject_PCT\target\demo-1.0-SNAPSHOT.jar"
```

**또는 상대 경로:**
```powershell
cd "C:\Users\mkm05\OneDrive\문서\CursorAI_project\Java_project\JavaFXProject_PCT\target"
java -jar .\demo-1.0-SNAPSHOT.jar
```

### 5단계: JavaFX 포함하여 실행

```powershell
cd "C:\Users\mkm05\OneDrive\문서\CursorAI_project\Java_project\JavaFXProject_PCT\target"
java --module-path "C:\javafx-sdk-21.0.6\lib" --add-modules javafx.controls,javafx.fxml -jar .\demo-1.0-SNAPSHOT.jar
```

## 문제 해결 체크리스트

- [ ] Maven 빌드가 완료되었는가? (`clean package`)
- [ ] target 폴더에 JAR 파일이 있는가?
- [ ] JAR 파일 이름이 `demo-1.0-SNAPSHOT.jar`인가?
- [ ] JAR 파일 크기가 0이 아닌가?
- [ ] 절대 경로로 실행해봤는가?

## Maven 빌드 오류 발생 시

빌드 중 오류가 발생하면:

1. **프로젝트 우클릭 → Maven → Update Project**
   - "Force Update of Snapshots/Releases" 체크
   - OK

2. **다시 빌드:**
   - Run As → Maven build...
   - Goals: `clean package`
   - Run

3. **오류 메시지 확인:**
   - Console 창에서 오류 메시지 확인
   - 오류 내용에 따라 해결

## 다음 단계

JAR 파일이 생성되면:
1. JAR 파일 직접 실행 테스트
2. JavaFX 포함하여 실행 테스트
3. Launch4j로 EXE 생성

