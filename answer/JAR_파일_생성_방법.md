# JAR 파일 생성 방법

## 문제

target 폴더에 JAR 파일이 없습니다. Maven으로 JAR 파일을 생성해야 합니다.

## 해결 방법

### 방법 1: 이클립스에서 Maven 빌드 (권장)

1. **이클립스에서 프로젝트 우클릭**
2. **Run As → Maven build...** 클릭
3. **Goals에 입력:**
   ```
   clean package
   ```
4. **Run** 클릭
5. **빌드 완료까지 기다림** (몇 분 소요)
6. **Console 창에서 "BUILD SUCCESS" 확인**

### 방법 2: 명령줄에서 Maven 빌드

**PowerShell에서:**

```powershell
cd "C:\Users\mkm05\OneDrive\문서\CursorAI_project\Java_project\JavaFXProject_PCT"
.\mvnw.cmd clean package
```

또는 Maven이 설치되어 있다면:

```powershell
cd "C:\Users\mkm05\OneDrive\문서\CursorAI_project\Java_project\JavaFXProject_PCT"
mvn clean package
```

### 빌드 완료 후 확인

빌드가 성공하면 target 폴더에 다음 파일들이 생성됩니다:

- `demo-1.0-SNAPSHOT.jar` - Fat JAR (모든 의존성 포함)
- `original-demo-1.0-SNAPSHOT.jar` - 원본 JAR

**확인 방법:**
```powershell
cd "C:\Users\mkm05\OneDrive\문서\CursorAI_project\Java_project\JavaFXProject_PCT\target"
Get-ChildItem *.jar
```

### JAR 파일 실행 테스트

JAR 파일이 생성되면:

```powershell
cd "C:\Users\mkm05\OneDrive\문서\CursorAI_project\Java_project\JavaFXProject_PCT\target"
java -jar demo-1.0-SNAPSHOT.jar
```

JavaFX 오류가 나면:

```powershell
java --module-path "C:\javafx-sdk-21.0.6\lib" --add-modules javafx.controls,javafx.fxml -jar demo-1.0-SNAPSHOT.jar
```

## 빌드 오류 발생 시

### 오류 1: 의존성 다운로드 실패

**해결:**
1. 프로젝트 우클릭 → Maven → Update Project
2. "Force Update of Snapshots/Releases" 체크
3. OK
4. 다시 빌드

### 오류 2: 컴파일 오류

**해결:**
1. 프로젝트 우클릭 → Properties
2. Java Build Path → Libraries
3. JRE가 Java 21인지 확인
4. 오류가 있는 소스 파일 확인

### 오류 3: Maven 플러그인 오류

**해결:**
1. 프로젝트 우클릭 → Maven → Update Project
2. pom.xml 파일 확인
3. 이클립스 재시작

## 다음 단계

JAR 파일이 생성되면:
1. ✅ JAR 파일 직접 실행 테스트
2. ✅ JavaFX 포함하여 실행 테스트
3. ✅ Launch4j로 EXE 생성

