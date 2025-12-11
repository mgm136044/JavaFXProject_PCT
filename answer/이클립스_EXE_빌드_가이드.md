# 이클립스에서 EXE 파일 만들기 가이드

JavaFX 프로젝트를 Windows 실행 파일(.exe)로 만드는 여러 방법을 안내합니다.

---

## 🎯 방법 1: jpackage 사용 (Java 14+, 가장 권장)

`jpackage`는 Java의 공식 도구로, Java 런타임을 포함한 독립 실행 파일을 만들 수 있습니다.

### 전제 조건
- Java 21 JDK (Java 14 이상)
- JavaFX SDK (선택사항, 또는 Maven 의존성 사용)

### pom.xml에 플러그인 추가

`pom.xml` 파일의 `<build><plugins>` 섹션에 다음을 추가:

```xml
<plugin>
    <groupId>org.panteleyev</groupId>
    <artifactId>jpackage-maven-plugin</artifactId>
    <version>1.6.5</version>
    <configuration>
        <name>PCTProject</name>
        <appVersion>1.0</appVersion>
        <vendor>Your Name</vendor>
        <destination>target/dist</destination>
        <module>app.MainApp</module>
        <runtimeImage>target/runtime-image</runtimeImage>
        <javaOptions>
            <option>--enable-preview</option>
        </javaOptions>
        <winDirChooser>true</winDirChooser>
        <winMenu>true</winMenu>
        <winMenuGroup>PCT Project</winMenuGroup>
        <winShortcut>true</winShortcut>
    </configuration>
</plugin>
```

### 이클립스에서 실행

1. **프로젝트 우클릭 → Run As → Maven build...**
2. **Goals**에 입력:
   ```
   clean compile jpackage:jpackage
   ```
3. **Run** 클릭

### 생성 위치
- `target/dist/PCTProject.exe` 생성됨
- 또는 `target/dist/PCTProject/PCTProject.exe`

---

## 🎯 방법 2: Fat JAR + Launch4j (간단함)

### 1단계: Fat JAR 만들기

#### pom.xml에 Maven Shade Plugin 추가

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-shade-plugin</artifactId>
    <version>3.4.1</version>
    <executions>
        <execution>
            <phase>package</phase>
            <goals>
                <goal>shade</goal>
            </goals>
            <configuration>
                <transformers>
                    <transformer implementation="org.apache.maven.plugins.shade.resource.ManifestResourceTransformer">
                        <mainClass>app.MainApp</mainClass>
                    </transformer>
                </transformers>
            </configuration>
        </execution>
    </executions>
</plugin>
```

#### 이클립스에서 JAR 생성

1. **프로젝트 우클릭 → Run As → Maven build...**
2. **Goals**에 입력: `clean package`
3. **Run** 클릭
4. 생성된 JAR: `target/demo-1.0-SNAPSHOT.jar`

### 2단계: Launch4j로 EXE 만들기

1. **Launch4j 다운로드**
   - https://launch4j.sourceforge.net/ 에서 다운로드
   - 설치

2. **Launch4j 실행**

3. **Basic 탭 설정:**
   - **Output file**: `C:\Users\mkm05\OneDrive\문서\CursorAI_project\Java_project\JavaFXProject_PCT\target\PCTProject.exe`
   - **Jar**: `C:\Users\mkm05\OneDrive\문서\CursorAI_project\Java_project\JavaFXProject_PCT\target\demo-1.0-SNAPSHOT.jar`
   - **Don't wrap the jar, launch only**: 체크 해제 (기본값)

4. **JRE 탭 설정:**
   - **Min JRE version**: `21.0`
   - **Max JRE version**: 비워두기
   - **JRE path**: 비워두기 (시스템 JRE 사용)

5. **Build wrapper** 클릭
   - EXE 파일이 생성됩니다!

**⚠️ 주의**: 이 방법은 사용자 PC에 Java가 설치되어 있어야 합니다.

---

## 🎯 방법 3: Eclipse Export 기능 사용

### 1단계: Runnable JAR Export

1. **프로젝트 우클릭 → Export**
2. **Java → Runnable JAR file** 선택 → **Next**
3. 설정:
   - **Launch configuration**: `MainApp - JavaFXProject_PCT` 선택
   - **Export destination**: 원하는 경로 (예: `C:\temp\PCTProject.jar`)
   - **Library handling**: `Extract required libraries into generated JAR` 선택
4. **Finish** 클릭

### 2단계: Launch4j로 EXE 변환

위의 **방법 2**의 2단계를 따릅니다.

---

## 🎯 방법 4: jlink + jpackage (최종 실행 파일, Java 포함)

이 방법은 Java 런타임을 포함한 완전한 실행 파일을 만듭니다. 파일 크기는 크지만, 사용자 PC에 Java가 없어도 실행됩니다.

### Maven 명령 (이클립스에서)

1. **프로젝트 우클릭 → Run As → Maven build...**
2. **Goals**에 다음 입력:

```bash
clean compile javafx:jlink jpackage:jpackage
```

하지만 먼저 `pom.xml`에 다음 플러그인들이 필요합니다.

---

## 📝 pom.xml 전체 예시 (jpackage 사용)

```xml
<build>
    <plugins>
        <!-- 기존 플러그인들... -->
        
        <!-- jpackage 플러그인 추가 -->
        <plugin>
            <groupId>org.panteleyev</groupId>
            <artifactId>jpackage-maven-plugin</artifactId>
            <version>1.6.5</version>
            <configuration>
                <name>PCTProject</name>
                <appVersion>1.0</appVersion>
                <vendor>PCT Team</vendor>
                <destination>target/dist</destination>
                <module>app.MainApp</module>
                <module>javafx.controls</module>
                <module>javafx.fxml</module>
                <runtimeImage>target/runtime-image</runtimeImage>
                <winDirChooser>true</winDirChooser>
                <winMenu>true</winMenu>
                <winMenuGroup>PCT Project</winMenuGroup>
                <winShortcut>true</winShortcut>
            </configuration>
        </plugin>
        
        <!-- JavaFX jlink 플러그인 -->
        <plugin>
            <groupId>org.openjfx</groupId>
            <artifactId>javafx-maven-plugin</artifactId>
            <version>0.0.8</version>
            <configuration>
                <mainClass>app.MainApp</mainClass>
            </configuration>
        </plugin>
    </plugins>
</build>
```

---

## ⚡ 빠른 실행 (이클립스에서)

### 가장 간단한 방법 (Launch4j 사용)

1. **프로젝트 우클릭 → Run As → Maven build...**
   - Goals: `clean package`
   - 실행하여 JAR 생성

2. **Launch4j 실행**
   - JAR 파일을 EXE로 래핑

### 고급 방법 (jpackage)

1. `pom.xml`에 jpackage 플러그인 추가
2. **프로젝트 우클릭 → Run As → Maven build...**
   - Goals: `clean compile jpackage:jpackage`
   - 실행

---

## 🔍 문제 해결

### jpackage가 작동하지 않을 때

- **Java 21 JDK 확인**: `java -version`으로 확인
- **경로 문제**: 절대 경로 사용
- **모듈 문제**: `--module-path` 확인

### Launch4j 오류

- **JAR 파일 확인**: JAR가 실행 가능한지 테스트
- **Java 버전**: 최소 JRE 버전 확인
- **경로**: 경로에 한글이나 특수문자 없도록

---

## 📦 최종 결과물

- **방법 1 (jpackage)**: 독립 실행 파일 (큰 용량, Java 포함)
- **방법 2 (Launch4j)**: 작은 파일 (Java 필요)
- **방법 3 (Export + Launch4j)**: 작은 파일 (Java 필요)

선택 가이드:
- ✅ Java 없이 실행 가능한 파일이 필요 → **방법 1 (jpackage)**
- ✅ 파일 크기가 작아야 함 → **방법 2 (Launch4j)**
- ✅ 가장 간단함 → **방법 2 (Launch4j)**

