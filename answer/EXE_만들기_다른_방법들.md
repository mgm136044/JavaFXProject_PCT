# EXE 파일 만들기 다른 방법들

Launch4j 외에 JavaFX 프로젝트를 EXE로 만드는 여러 방법을 소개합니다.

---

## 방법 1: jpackage 사용 (Java 공식 도구, 권장)

`jpackage`는 Java 14+에 포함된 공식 도구로, Java 런타임을 포함한 독립 실행 파일을 만듭니다.

### 장점
- ✅ Java 공식 도구
- ✅ Java 런타임 포함 (사용자 PC에 Java 불필요)
- ✅ 완전한 독립 실행 파일
- ✅ 설치 프로그램 생성 가능

### 단점
- ❌ 파일 크기 큼 (약 100MB+)
- ❌ JDK 필요 (JRE 아님)
- ❌ 설정이 복잡할 수 있음

### 사용 방법

**이미 pom.xml에 플러그인이 추가되어 있습니다!**

#### 이클립스에서 실행:

1. **프로젝트 우클릭 → Run As → Maven build...**
2. **Goals에 입력:**
   ```
   clean compile jpackage:jpackage
   ```
3. **Run 클릭**
4. **생성 위치:** `target/dist/PCTProject.exe`

#### 주의사항

- JDK가 설치되어 있어야 함 (JRE 아님)
- JAVA_HOME이 JDK를 가리켜야 함
- jpackage가 PATH에 있어야 함

#### JDK 확인:

```powershell
jpackage --version
```

오류가 나면 JDK를 설치해야 합니다.

#### "Failed to find jpackage" 오류 해결

이 오류는 jpackage를 찾을 수 없을 때 발생합니다.

**1단계: JDK 설치 확인**

```powershell
# Java 버전 확인
java -version

# javac 확인 (JDK에만 있음)
javac -version

# jpackage 확인
jpackage --version
```

**2단계: JDK 설치 (없는 경우)**

위의 "JDK 다운로드 및 설치" 섹션 참고

**3단계: JAVA_HOME 설정**

이클립스에서 Maven 실행 시 JAVA_HOME이 필요합니다:

**방법 A: 이클립스 Run Configuration에서 설정**

1. 프로젝트 우클릭 → Run As → Run Configurations...
2. Maven Build 선택 (또는 새로 생성)
3. Environment 탭 클릭
4. "New..." 클릭
5. Name: `JAVA_HOME`
6. Value: JDK 설치 경로 (예: `C:\Program Files\Eclipse Adoptium\jdk-21.0.9.10-hotspot`)
7. Apply → Run

**방법 B: 시스템 환경 변수 설정**

1. Windows 키 + R → `sysdm.cpl` 입력 → Enter
2. "고급" 탭 → "환경 변수" 클릭
3. "시스템 변수"에서 "새로 만들기" 클릭
4. 변수 이름: `JAVA_HOME`
5. 변수 값: JDK 설치 경로
6. "확인" 클릭
7. 이클립스 재시작

**4단계: IntelliJ JBR에는 jpackage가 없음**

⚠️ **중요:** IntelliJ의 JBR(JetBrains Runtime)에는 `jpackage`가 포함되어 있지 않습니다!

완전한 JDK를 설치해야 합니다:
- Eclipse Temurin JDK: https://adoptium.net/
- Oracle JDK: https://www.oracle.com/java/technologies/downloads/
- Java 21 LTS 버전 다운로드

**JDK 설치 후:**

1. **JAVA_HOME 환경 변수 설정:**
   - Windows 키 + R → `sysdm.cpl` → 환경 변수
   - JAVA_HOME: JDK 설치 경로 (예: `C:\Program Files\Eclipse Adoptium\jdk-21.0.9.10-hotspot`)

2. **이클립스 재시작**

3. **다시 시도:**
   - 프로젝트 우클릭 → Run As → Maven build...
   - Goals: `clean compile jpackage:jpackage`

**5단계: 이클립스 Run Configuration에서 JAVA_HOME 설정 (중요!)**

시스템 환경 변수를 설정해도 이클립스에서 Maven 실행 시 JAVA_HOME이 전달되지 않을 수 있습니다.

**이클립스에서 직접 설정:**

1. **프로젝트 우클릭 → Run As → Run Configurations...**

2. **Maven Build 선택** (또는 새로 생성)
   - Name: `jpackage build` (원하는 이름)

3. **Main 탭:**
   - Base directory: `${workspace_loc:/JavaFXProject_PCT}`
   - Goals: `clean compile jpackage:jpackage`

4. **Environment 탭 클릭** ⭐ 중요!

5. **"New..." 버튼 클릭**

6. **환경 변수 추가:**
   - Name: `JAVA_HOME`
   - Value: JDK 설치 경로
     - 예: `C:\Program Files\Eclipse Adoptium\jdk-21.0.9.10-hotspot`
     - 실제 JDK 설치 경로로 변경

7. **Apply 클릭**

8. **Run 클릭**

**JDK 설치 경로 확인 방법:**

```powershell
# javac 경로 확인
where.exe javac

# 출력 예: C:\Program Files\Eclipse Adoptium\jdk-21.0.9.10-hotspot\bin\javac.exe
# → JDK 경로: C:\Program Files\Eclipse Adoptium\jdk-21.0.9.10-hotspot
```

**6단계: pom.xml에 jpackage 경로 명시 (대안)**

이클립스 Run Configuration 설정이 안 되면, pom.xml에 직접 경로 지정:

```xml
<plugin>
    <groupId>org.panteleyev</groupId>
    <artifactId>jpackage-maven-plugin</artifactId>
    <version>1.6.5</version>
    <configuration>
        <toolHome>C:\Program Files\Eclipse Adoptium\jdk-21.0.9.10-hotspot</toolHome>
        <!-- 실제 JDK 설치 경로로 변경 -->
        <name>PCTProject</name>
        <appVersion>1.0</appVersion>
        <vendor>Your Name</vendor>
        <destination>target/dist</destination>
        <module>app.MainApp</module>
        <runtimeImage>target/runtime-image</runtimeImage>
        <!-- 나머지 설정... -->
    </configuration>
</plugin>
```

**7단계: JDK 설치 확인**

JDK가 실제로 설치되어 있는지 확인:

```powershell
# JDK 경로 확인
where.exe javac

# jpackage 확인 (JDK bin 폴더에서 직접 실행)
& "C:\Program Files\Eclipse Adoptium\jdk-21.0.9.10-hotspot\bin\jpackage.exe" --version
```

**8단계: 대안 - Launch4j 사용 (권장)**

jpackage 설정이 복잡하거나 JDK 설치가 어렵다면 **Launch4j를 사용하는 것이 더 간단하고 실용적**입니다.

- ✅ JDK 불필요 (JRE만 있으면 됨)
- ✅ 설정 간단
- ✅ 파일 크기 작음
- ✅ 빠른 빌드

---

## 방법 2: jlink + jpackage (최적화된 런타임)

필요한 모듈만 포함한 최소 크기 런타임 이미지 생성.

### 사용 방법

**이클립스에서:**

1. **프로젝트 우클릭 → Run As → Maven build...**
2. **Goals에 입력:**
   ```
   clean compile javafx:jlink jpackage:jpackage
   ```
3. **Run 클릭**

### 장점
- ✅ 파일 크기 최소화
- ✅ 필요한 모듈만 포함

---

## 방법 3: WinRun4J (Launch4j 대안)

Launch4j와 유사하지만 더 많은 기능 제공.

### 다운로드
- https://github.com/pviotti/winrun4j
- 또는 https://winrun4j.sourceforge.net/

### 사용 방법

1. WinRun4J 다운로드 및 설치
2. WinRun4J 실행
3. JAR 파일과 설정 파일 생성
4. EXE 생성

### 장점
- ✅ Launch4j보다 기능이 많음
- ✅ 더 나은 오류 처리

---

## 방법 4: JSmooth

Java 애플리케이션을 Windows 실행 파일로 변환.

### 다운로드
- https://jsmooth.sourceforge.net/

### 사용 방법

1. JSmooth 다운로드 및 설치
2. JSmooth 실행
3. JAR 파일 선택
4. Main class 지정
5. EXE 생성

### 장점
- ✅ 사용하기 쉬움
- ✅ 무료

---

## 방법 5: GraalVM Native Image (고급)

네이티브 실행 파일 생성 (Java 런타임 불필요).

### 장점
- ✅ 매우 빠른 실행 속도
- ✅ 작은 파일 크기
- ✅ Java 런타임 불필요

### 단점
- ❌ 설정이 매우 복잡
- ❌ JavaFX 지원이 제한적일 수 있음
- ❌ 빌드 시간이 오래 걸림

### 사용 방법

1. GraalVM 설치
2. Native Image 플러그인 설치
3. 복잡한 설정 필요
4. 네이티브 이미지 빌드

**참고:** JavaFX는 GraalVM Native Image에서 완전히 지원되지 않을 수 있습니다.

---

## 방법 6: Excelsior JET (상용)

상용 도구로 네이티브 실행 파일 생성.

### 장점
- ✅ 네이티브 실행 파일
- ✅ 빠른 실행 속도

### 단점
- ❌ 유료 (상용)
- ❌ 설정 복잡

---

## 방법 7: 배치 파일 + JAR (가장 간단)

EXE 대신 배치 파일 사용.

### 배치 파일 생성

**target 폴더에 `run.bat` 파일 생성:**

```batch
@echo off
cd /d "%~dp0"
java --module-path "C:\javafx-sdk-21.0.9\lib" --add-modules javafx.controls,javafx.fxml -jar demo-1.0-SNAPSHOT.jar
pause
```

### 배치 파일을 EXE로 변환

배치 파일을 EXE로 변환하는 도구 사용:
- Bat To Exe Converter: https://www.battoexeconverter.com/
- 또는 다른 배치→EXE 변환 도구

---

## 방법 비교표

| 방법 | 파일 크기 | Java 필요 | 난이도 | 추천도 |
|------|----------|----------|--------|--------|
| **jpackage** | 큼 (100MB+) | 불필요 | 중 | ⭐⭐⭐⭐⭐ |
| **Launch4j** | 작음 | 필요 | 쉬움 | ⭐⭐⭐⭐ |
| **WinRun4J** | 작음 | 필요 | 쉬움 | ⭐⭐⭐ |
| **JSmooth** | 작음 | 필요 | 쉬움 | ⭐⭐⭐ |
| **GraalVM** | 매우 작음 | 불필요 | 매우 어려움 | ⭐⭐ |
| **배치 파일** | 매우 작음 | 필요 | 매우 쉬움 | ⭐⭐⭐⭐ |

---

## 권장 방법

### 1순위: jpackage (Java 런타임 포함 필요 시)
- Java 공식 도구
- 사용자 PC에 Java 불필요
- pom.xml에 이미 설정됨

### 2순위: Launch4j (파일 크기 작게 필요 시)
- 간단하고 빠름
- 사용자 PC에 Java 필요

### 3순위: 배치 파일 (가장 간단)
- 설정 불필요
- 바로 실행 가능

---

## jpackage 사용 시 주의사항

### JDK 설치 확인

```powershell
# JDK 확인
java -version
javac -version
jpackage --version
```

### JDK 다운로드 및 설치

JDK가 없다면 다음 중 하나를 다운로드하여 설치하세요:

#### 옵션 1: Eclipse Temurin (권장, 무료)

1. **다운로드:**
   - https://adoptium.net/ 접속
   - "Latest LTS Release" 선택 (Java 21)
   - Windows x64 다운로드
   - `.msi` 파일 다운로드

2. **설치:**
   - 다운로드한 `.msi` 파일 실행
   - "Add to PATH" 옵션 체크 (중요!)
   - 설치 완료

3. **확인:**
   ```powershell
   java -version
   javac -version
   jpackage --version
   ```

#### 옵션 2: Oracle JDK

1. **다운로드:**
   - https://www.oracle.com/java/technologies/downloads/ 접속
   - Java 21 LTS 버전 선택
   - Windows x64 Installer 다운로드

2. **설치:**
   - 설치 프로그램 실행
   - 기본 설정으로 설치
   - PATH에 자동 추가됨

3. **확인:**
   ```powershell
   java -version
   javac -version
   jpackage --version
   ```

#### 옵션 3: Microsoft Build of OpenJDK

1. **다운로드:**
   - https://learn.microsoft.com/en-us/java/openjdk/download
   - Java 21 다운로드

2. **설치:**
   - 설치 프로그램 실행
   - PATH에 자동 추가됨

### jpackage가 여전히 안 보이는 경우

JDK를 설치했는데도 `jpackage --version`이 작동하지 않으면:

#### 1. PATH 확인

```powershell
# Java 경로 확인
where.exe java
where.exe javac
where.exe jpackage
```

#### 2. JAVA_HOME 설정

**시스템 환경 변수 설정:**

1. Windows 키 + R → `sysdm.cpl` 입력 → Enter
2. "고급" 탭 → "환경 변수" 클릭
3. "시스템 변수"에서 "새로 만들기" 클릭
4. 변수 이름: `JAVA_HOME`
5. 변수 값: JDK 설치 경로 (예: `C:\Program Files\Eclipse Adoptium\jdk-21.0.1+12-hotspot`)
6. "확인" 클릭

**Path에 추가:**

1. "시스템 변수"에서 "Path" 선택 → "편집"
2. "새로 만들기" 클릭
3. `%JAVA_HOME%\bin` 추가
4. "확인" 클릭

#### 3. PowerShell 재시작

환경 변수 변경 후 PowerShell을 완전히 종료하고 다시 시작합니다.

#### 4. 다시 확인

```powershell
$env:JAVA_HOME
jpackage --version
```

### JAVA_HOME 설정 (임시)

```powershell
# JAVA_HOME 확인
$env:JAVA_HOME

# 설정 (임시)
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
```

---

## 다음 단계

어떤 방법을 사용할지 결정:

1. **Java 런타임 포함 필요** → jpackage
2. **파일 크기 작게** → Launch4j 또는 WinRun4J
3. **가장 간단하게** → 배치 파일

원하는 방법을 알려주시면 더 자세히 안내하겠습니다!

