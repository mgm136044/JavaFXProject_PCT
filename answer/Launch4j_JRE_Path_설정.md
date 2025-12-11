# Launch4j JRE Path 설정 가이드

## 문제

Launch4j의 JRE 탭에서 "JRE path"를 비워두면 "채우라고" 오류가 발생합니다.

일부 Launch4j 버전에서는 JRE path가 필수 항목일 수 있습니다.

## 해결 방법

### 방법 1: 시스템 JRE 경로 지정

**JRE 탭 설정:**

1. **Min JRE version**: `21.0`

2. **JRE path**: 시스템에 설치된 Java 경로 입력
   
   **IntelliJ JBR 사용 시:**
   ```
   C:\Program Files\JetBrains\IntelliJ IDEA 2025.2.2\jbr
   ```
   
   **또는 일반 Java 설치 경로:**
   ```
   C:\Program Files\Java\jdk-21
   ```
   또는
   ```
   C:\Program Files\Java\jre-21
   ```

3. **Bundled JRE**: 비워두기 (체크 해제)

4. **Max JRE version**: 비워두기

### 방법 2: Java 경로 확인

시스템에 설치된 Java 경로 확인:

**PowerShell에서:**
```powershell
# Java 실행 파일 위치 확인
where.exe java

# 또는 JAVA_HOME 확인
$env:JAVA_HOME

# 또는 IntelliJ JBR 확인
Test-Path "C:\Program Files\JetBrains\IntelliJ IDEA 2025.2.2\jbr"
```

**일반적인 Java 설치 경로:**
- `C:\Program Files\Java\jdk-21`
- `C:\Program Files\Java\jre-21`
- `C:\Program Files\Eclipse Adoptium\jdk-21.0.x-hotspot`
- `C:\Program Files\JetBrains\IntelliJ IDEA 2025.2.2\jbr` (IntelliJ JBR)

### 방법 3: JAVA_HOME 환경 변수 사용

JAVA_HOME이 설정되어 있다면:

1. **PowerShell에서 JAVA_HOME 확인:**
   ```powershell
   $env:JAVA_HOME
   ```

2. **Launch4j의 JRE path에 입력:**
   - 출력된 경로를 그대로 입력
   - 예: `C:\Program Files\Java\jdk-21`

### 방법 4: JRE path를 비워두고 다른 설정 사용

일부 Launch4j 버전에서는:

1. **JRE path**: 비워두기
2. **Bundled JRE**: 체크 해제
3. **Min JRE version**: `21.0` 입력
4. **Max JRE version**: 비워두기

그래도 오류가 나면 JRE path를 반드시 입력해야 합니다.

## Launch4j 전체 설정 요약

### Basic 탭
- Output file: `target/PCTProject.exe`
- Jar: `target/demo-1.0-SNAPSHOT.jar`
- Main class: `app.MainApp`
- Don't wrap the jar: 체크 해제

### JRE 탭
- **Min JRE version**: `21.0`
- **JRE path**: `C:\Program Files\JetBrains\IntelliJ IDEA 2025.2.2\jbr` (또는 실제 Java 경로)
- **Bundled JRE**: 체크 해제
- **Max JRE version**: 비워두기

### Classpath 탭
- "Custom classpath" 체크
- JavaFX jar 파일들 추가:
  ```
  C:\javafx-sdk-21.0.9\lib\javafx.base.jar
  C:\javafx-sdk-21.0.9\lib\javafx.controls.jar
  C:\javafx-sdk-21.0.9\lib\javafx.fxml.jar
  C:\javafx-sdk-21.0.9\lib\javafx.graphics.jar
  ```

## 빠른 확인

**Java 경로 찾기:**

```powershell
# 방법 1: where 명령
where.exe java

# 방법 2: JAVA_HOME
$env:JAVA_HOME

# 방법 3: IntelliJ JBR
"C:\Program Files\JetBrains\IntelliJ IDEA 2025.2.2\jbr\bin\java.exe" -version
```

출력된 경로에서 `\bin\java.exe`를 제거한 경로를 JRE path에 입력합니다.

**예:**
- `C:\Program Files\JetBrains\IntelliJ IDEA 2025.2.2\jbr\bin\java.exe` 
- → JRE path: `C:\Program Files\JetBrains\IntelliJ IDEA 2025.2.2\jbr`

## 주의사항

- JRE path는 `bin` 폴더가 아닌 **JRE/JDK 루트 폴더**를 지정해야 합니다
- 예: `C:\Program Files\Java\jdk-21` (O)
- 예: `C:\Program Files\Java\jdk-21\bin` (X)

