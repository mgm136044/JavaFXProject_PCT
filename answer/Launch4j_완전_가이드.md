# Launch4j 완전 가이드 (jpackage 대안)

jpackage가 계속 문제가 발생한다면 Launch4j를 사용하는 것이 가장 확실하고 간단합니다.

---

## Launch4j 사용의 장점

- ✅ **JDK 불필요** - JRE만 있으면 됨
- ✅ **설정 간단** - GUI로 쉽게 설정
- ✅ **파일 크기 작음** - 수 MB 정도
- ✅ **빠른 빌드** - 몇 초면 완료
- ✅ **안정적** - 오류 없이 작동

---

## 1단계: JAR 파일 생성

### 이클립스에서:

1. **프로젝트 우클릭 → Run As → Maven build...**
2. **Goals에 입력:** `clean package`
3. **Run 클릭**
4. **완료되면** `target/demo-1.0-SNAPSHOT.jar` 파일 생성됨

---

## 2단계: Launch4j 설정

### Basic 탭

1. **Output file:**
   ```
   C:\Users\mkm05\OneDrive\문서\CursorAI_project\Java_project\JavaFXProject_PCT\target\PCTProject.exe
   ```
   또는 상대 경로:
   ```
   target/PCTProject.exe
   ```

2. **Jar:**
   ```
   C:\Users\mkm05\OneDrive\문서\CursorAI_project\Java_project\JavaFXProject_PCT\target\demo-1.0-SNAPSHOT.jar
   ```
   또는 상대 경로:
   ```
   target/demo-1.0-SNAPSHOT.jar
   ```

3. **Main class:** ⭐ 중요!
   ```
   app.MainApp
   ```

4. **Don't wrap the jar, launch only:** 체크 해제 (기본값)

### JRE 탭

1. **Min JRE version:** `21.0`

2. **JRE path:**
   ```
   C:\Program Files\JetBrains\IntelliJ IDEA 2025.2.2\jbr
   ```
   또는 시스템에 설치된 Java 경로

3. **Max JRE version:** 비워두기

4. **Bundled JRE:** 체크 해제

### Classpath 탭 ⭐ 매우 중요!

1. **"Custom classpath" 체크**

2. **"Add" 버튼 클릭**하여 다음 jar 파일들 추가 (각각 별도로):

   ```
   C:\javafx-sdk-21.0.9\lib\javafx.base.jar
   C:\javafx-sdk-21.0.9\lib\javafx.controls.jar
   C:\javafx-sdk-21.0.9\lib\javafx.fxml.jar
   C:\javafx-sdk-21.0.9\lib\javafx.graphics.jar
   ```

   **주의:** JavaFX SDK를 다른 위치에 해제했다면 그 경로 사용

3. **각 jar 파일을 별도 라인에 추가**

### Version info 탭 (선택사항)

- 애플리케이션 버전 정보 설정 가능

---

## 3단계: EXE 생성

1. **"Build wrapper" 버튼 클릭**
   - 상단 메뉴바에 있음
   - 또는 File → Build wrapper
   - 또는 단축키: Ctrl + B

2. **빌드 완료 대기**

3. **성공 메시지 확인**

---

## 4단계: EXE 실행 테스트

1. **target 폴더에서 `PCTProject.exe` 파일 확인**

2. **더블클릭하여 실행**

3. **JavaFX 애플리케이션이 실행되면 성공!**

---

## 문제 해결

### EXE가 실행되지 않을 때

**1. 명령줄에서 실행하여 오류 확인:**

```powershell
cd "C:\Users\mkm05\OneDrive\문서\CursorAI_project\Java_project\JavaFXProject_PCT\target"
.\PCTProject.exe
```

오류 메시지가 화면에 표시됩니다.

**2. JAR 파일 직접 실행 테스트:**

```powershell
java --module-path "C:\javafx-sdk-21.0.9\lib" --add-modules javafx.controls,javafx.fxml -jar demo-1.0-SNAPSHOT.jar
```

JAR가 실행되면 Launch4j 설정 문제입니다.

**3. Launch4j 설정 재확인:**

- [ ] Main class가 `app.MainApp`인가?
- [ ] Classpath에 JavaFX jar 파일들이 추가되어 있는가?
- [ ] JRE path가 올바른가?
- [ ] JAR 파일 경로가 올바른가?

### JavaFX 모듈 오류 발생 시

**오류:** "Error: JavaFX runtime components are missing"

**해결:**
1. Classpath 탭 확인
2. JavaFX jar 파일들이 모두 추가되어 있는지 확인
3. JavaFX SDK 경로가 올바른지 확인

---

## Launch4j 설정 저장

설정을 저장하여 나중에 재사용:

1. **File → Save config**
2. 파일 이름: `PCTProject-launch4j.xml`
3. 저장

**다음에 사용할 때:**
1. **File → Load config**
2. 저장한 XML 파일 선택
3. Build wrapper 실행

---

## 최종 체크리스트

- [ ] JAR 파일이 생성되었는가? (`target/demo-1.0-SNAPSHOT.jar`)
- [ ] Launch4j Basic 탭: Output file, Jar, Main class 설정
- [ ] Launch4j JRE 탭: Min JRE version, JRE path 설정
- [ ] Launch4j Classpath 탭: JavaFX jar 파일들 추가
- [ ] Build wrapper 실행
- [ ] EXE 파일이 생성되었는가?
- [ ] EXE 파일이 실행되는가?

---

## jpackage vs Launch4j 비교

| 항목 | jpackage | Launch4j |
|------|----------|----------|
| **설정 난이도** | 어려움 | 쉬움 |
| **JDK 필요** | 필요 | 불필요 (JRE만) |
| **파일 크기** | 큼 (100MB+) | 작음 (수 MB) |
| **Java 런타임 포함** | 포함 | 불포함 (사용자 PC에 Java 필요) |
| **빌드 시간** | 느림 | 빠름 |
| **안정성** | 설정 복잡 | 안정적 |

**결론:** 대부분의 경우 Launch4j가 더 실용적입니다!

---

## 다음 단계

Launch4j로 EXE를 성공적으로 만들었다면:

1. ✅ EXE 파일 배포 준비 완료
2. ✅ 사용자에게 Java 21 이상 설치 안내
3. ✅ 또는 JavaFX SDK와 함께 배포

---

## 참고

- Launch4j 공식 사이트: https://launch4j.sourceforge.net/
- JavaFX SDK 다운로드: https://openjfx.io/

