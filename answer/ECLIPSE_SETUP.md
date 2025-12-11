# 이클립스에서 프로젝트 실행 가이드

## 1. 프로젝트 Import

### 방법 1: Maven 프로젝트로 Import (권장)

**단계별 가이드:**

1. **File → Import** 클릭
   - 또는 단축키: `Ctrl + Shift + O`

2. Import 대화상자에서:
   - **General** 폴더를 펼칩니다
   - **Existing Projects into Workspace** 선택 → **Next**
   
   또는
   
   - **Maven** 폴더를 찾습니다 (없으면 아래 "Maven 플러그인 설치" 참고)
   - **Existing Maven Projects** 선택 → **Next**

3. **Root Directory**에서:
   - **Browse...** 버튼 클릭
   - `JavaFXProject_PCT` 폴더 선택 (pom.xml이 있는 폴더)
   - `pom.xml` 파일이 자동으로 감지됩니다

4. **Projects** 목록에서 프로젝트가 체크되어 있는지 확인

5. **Finish** 클릭

### 방법 2: Maven 옵션이 보이지 않는 경우

**Maven 플러그인 설치:**

1. **Help → Eclipse Marketplace** (또는 **Help → Install New Software**)
2. 검색창에 "Maven" 입력
3. **M2Eclipse** 또는 **Eclipse Maven Integration** 설치
4. 설치 후 이클립스 재시작
5. 다시 **File → Import → Maven → Existing Maven Projects** 시도

### 방법 3: 일반 Java 프로젝트로 Import

1. **File → Import → General → Existing Projects into Workspace**
2. **Select root directory**에서 `JavaFXProject_PCT` 폴더 선택
3. 프로젝트가 목록에 나타나면 체크
4. **Finish** 클릭
5. 프로젝트 우클릭 → **Configure → Convert to Maven Project**
6. `pom.xml` 파일이 자동으로 인식됩니다

### 방법 4: 직접 폴더 열기

1. **File → Open Projects from File System...**
2. **Directory...** 버튼 클릭
3. `JavaFXProject_PCT` 폴더 선택
4. **Finish** 클릭

## 2. Java 버전 설정

1. 프로젝트 우클릭 → **Properties**
2. **Java Build Path → Libraries** 탭
3. JRE가 Java 21로 설정되어 있는지 확인
4. 설정되지 않았다면:
   - **Add Library → JRE System Library**
   - Java 21 선택

## 3. JavaFX 실행 설정

### 방법 1: Run Configuration 생성 (권장)

1. **Run → Run Configurations...**
2. **Java Application** 우클릭 → **New Configuration**
3. 설정:
   - **Name**: `MainApp`
   - **Project**: `JavaFXProject_PCT`
   - **Main class**: `app.MainApp`
4. **Arguments** 탭 → **VM arguments**에 다음 추가:
   ```
   --module-path "${workspace_loc:/JavaFXProject_PCT/target/classes}" --add-modules javafx.controls,javafx.fxml
   ```
   
   또는 JavaFX SDK가 설치되어 있다면:
   ```
   --module-path "C:\path\to\javafx-sdk-21.0.6\lib" --add-modules javafx.controls,javafx.fxml,javafx.web,javafx.swing,javafx.media
   ```

5. **Apply** → **Run**

### 방법 2: Maven으로 실행

1. 프로젝트 우클릭 → **Run As → Maven build...**
2. **Goals**에 입력: `clean javafx:run`
3. **Run**

## 4. JavaFX SDK 설치 (선택사항)

Maven이 자동으로 JavaFX 의존성을 다운로드하지만, 직접 SDK를 사용하려면:

1. https://openjfx.io/ 에서 JavaFX SDK 다운로드
2. 압축 해제
3. 위의 VM arguments에서 경로 지정

## 5. 문제 해결

### JavaFX 모듈 오류 발생 시

**에러**: `Module javafx.controls not found` 또는 `Error: JavaFX runtime components are missing`

**가장 쉬운 해결책 (추천!)**:
1. 프로젝트 우클릭 → **Run As → Maven build...**
2. **Goals**에 입력: `clean javafx:run`
3. **Run** 클릭
   - Maven이 자동으로 JavaFX를 처리합니다!

**Run Configuration으로 해결하는 방법**:
1. **Run → Run Configurations...**
2. **Java Application** → **New Configuration**
3. **Main** 탭:
   - Project: `JavaFXProject_PCT`
   - Main class: `app.MainApp`
4. **Arguments** 탭 → **VM arguments**에 다음 추가:
   ```
   --module-path "${M2_REPO}/org/openjfx/javafx-controls/21.0.6/javafx-controls-21.0.6.jar;${M2_REPO}/org/openjfx/javafx-fxml/21.0.6/javafx-fxml-21.0.6.jar;${M2_REPO}/org/openjfx/javafx-base/21.0.6/javafx-base-21.0.6.jar;${M2_REPO}/org/openjfx/javafx-graphics/21.0.6/javafx-graphics-21.0.6.jar" --add-modules javafx.controls,javafx.fxml
   ```
   
   또는 실제 경로 사용:
   ```
   --module-path "C:\Users\mkm05\.m2\repository\org\openjfx\javafx-controls\21.0.6\javafx-controls-21.0.6.jar;C:\Users\mkm05\.m2\repository\org\openjfx\javafx-fxml\21.0.6\javafx-fxml-21.0.6.jar;C:\Users\mkm05\.m2\repository\org\openjfx\javafx-base\21.0.6\javafx-base-21.0.6.jar;C:\Users\mkm05\.m2\repository\org\openjfx\javafx-graphics\21.0.6\javafx-graphics-21.0.6.jar" --add-modules javafx.controls,javafx.fxml
   ```

**참고**:
- Maven 의존성이 먼저 다운로드되어 있어야 합니다
- 프로젝트 우클릭 → **Maven → Update Project** 먼저 실행

### 컴파일 오류 발생 시

1. 프로젝트 우클릭 → **Maven → Update Project**
2. **Force Update of Snapshots/Releases** 체크
3. **OK**

## 6. 이클립스 플러그인 (선택사항)

- **e(fx)clipse**: JavaFX 전용 이클립스 플러그인
  - Help → Eclipse Marketplace → "e(fx)clipse" 검색

## 참고

- 이 프로젝트는 Java 21과 JavaFX 21.0.6을 사용합니다
- Maven이 자동으로 의존성을 관리하므로 별도 SDK 설치가 필수는 아닙니다
- IntelliJ IDEA와 동일하게 작동합니다

