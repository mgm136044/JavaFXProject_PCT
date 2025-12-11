# jpackage 여전히 오류 발생 시 최종 해결

## 문제

pom.xml에 toolHome을 설정했는데도 "Failed to find jpackage" 오류가 계속 발생합니다.

## 원인

이클립스에서 Maven을 실행할 때 JAVA_HOME 환경 변수가 전달되지 않아서 발생할 수 있습니다.

## 해결 방법

### 방법 1: 이클립스 Run Configuration에서 JAVA_HOME 설정 (가장 확실함)

**단계별 가이드:**

1. **프로젝트 우클릭 → Run As → Run Configurations...**

2. **Maven Build 선택** (또는 새로 생성)
   - 왼쪽 목록에서 "Maven Build" 찾기
   - 없으면 "Maven Build" 우클릭 → "New Configuration"

3. **설정:**
   - **Name**: `jpackage build` (원하는 이름)
   - **Base directory**: `${workspace_loc:/JavaFXProject_PCT}`
     - 또는 "Browse Workspace..." 클릭하여 프로젝트 선택
   - **Goals**: `clean compile jpackage:jpackage`

4. **Environment 탭 클릭** ⭐ 매우 중요!

5. **"New..." 버튼 클릭**

6. **환경 변수 추가:**
   - **Name**: `JAVA_HOME`
   - **Value**: `C:\Program Files\Eclipse Adoptium\jdk-21.0.9.10-hotspot`
     - 실제 JDK 설치 경로 입력

7. **OK 클릭**

8. **Apply 클릭**

9. **Run 클릭**

### 방법 2: 상세 로그로 오류 확인

오류의 정확한 원인을 확인:

1. **프로젝트 우클릭 → Run As → Run Configurations...**
2. **Maven Build 선택**
3. **Goals에 입력:**
   ```
   clean compile jpackage:jpackage -X
   ```
   (`-X` 옵션으로 상세 로그 출력)
4. **Run 클릭**
5. **Console 창에서 상세 오류 메시지 확인**

### 방법 3: pom.xml 설정 재확인

현재 pom.xml 설정 확인:

```xml
<plugin>
    <groupId>org.panteleyev</groupId>
    <artifactId>jpackage-maven-plugin</artifactId>
    <version>1.6.5</version>
    <configuration>
        <toolHome>C:\Program Files\Eclipse Adoptium\jdk-21.0.9.10-hotspot</toolHome>
        <!-- 경로에 공백이 있어서 문제될 수 있음 -->
        ...
    </configuration>
</plugin>
```

**경로에 공백이 있어서 문제될 수 있습니다.** 

경로를 따옴표로 감싸거나 다른 방법 시도:

```xml
<configuration>
    <toolHome>"C:\Program Files\Eclipse Adoptium\jdk-21.0.9.10-hotspot"</toolHome>
    ...
</configuration>
```

또는 짧은 경로 이름 사용 (8.3 형식):

```xml
<configuration>
    <toolHome>C:\PROGRA~1\ECLIPS~1\JDK-21~1.10</toolHome>
    ...
</configuration>
```

### 방법 4: Maven 명령줄에서 직접 실행

이클립스 대신 명령줄에서 실행:

**PowerShell에서:**

```powershell
cd "C:\Users\mkm05\OneDrive\문서\CursorAI_project\Java_project\JavaFXProject_PCT"

$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-21.0.9.10-hotspot"
$env:Path = "C:\Program Files\Eclipse Adoptium\jdk-21.0.9.10-hotspot\bin;" + $env:Path

.\mvnw.cmd clean compile jpackage:jpackage
```

### 방법 5: Launch4j 사용 (가장 실용적)

jpackage 설정이 계속 문제가 있다면 **Launch4j를 사용하는 것이 더 간단하고 확실**합니다.

**장점:**
- ✅ JDK 불필요 (JRE만 있으면 됨)
- ✅ 설정 간단
- ✅ 파일 크기 작음
- ✅ 빠른 빌드
- ✅ 오류 없이 작동

**사용 방법:**
1. 프로젝트 우클릭 → Run As → Maven build...
   - Goals: `clean package`
   - JAR 파일 생성

2. Launch4j에서 EXE 생성
   - 자세한 방법: `Launch4j_Main_Class_설정.md` 참고

## 권장 해결 순서

1. ✅ **방법 1 시도** (이클립스 Run Configuration에서 JAVA_HOME 설정)
2. ✅ **방법 4 시도** (명령줄에서 직접 실행)
3. ✅ **방법 5 사용** (Launch4j - 가장 확실함)

## 확인 사항

- [ ] JDK가 실제로 설치되어 있는가?
- [ ] jpackage가 JDK에 있는가? (`C:\Program Files\Eclipse Adoptium\jdk-21.0.9.10-hotspot\bin\jpackage.exe`)
- [ ] 이클립스 Run Configuration에 JAVA_HOME이 설정되어 있는가?
- [ ] pom.xml의 toolHome 경로가 올바른가?

## 최종 권장사항

jpackage 설정이 계속 문제가 된다면, **Launch4j를 사용하는 것을 강력히 권장**합니다.

- 더 간단하고 빠름
- 오류 없이 작동
- 실용적

