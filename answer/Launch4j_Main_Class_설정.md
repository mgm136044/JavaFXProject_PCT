# Launch4j Main Class 설정 가이드

## 오류 원인

Launch4j에서 "Enter: Main class" 오류는 **Main class를 지정하지 않아서** 발생합니다.

JAR 파일만 지정하고 어떤 클래스를 실행할지 지정하지 않았기 때문입니다.

## 해결 방법

### Launch4j Basic 탭 설정

1. **Launch4j 열기**

2. **[Basic 탭] 클릭**

3. **다음 항목들을 설정:**

   - **Output file**: 
     ```
     C:\Users\mkm05\OneDrive\문서\CursorAI_project\Java_project\JavaFXProject_PCT\target\PCTProject.exe
     ```
     또는 상대 경로:
     ```
     target/PCTProject.exe
     ```

   - **Jar**: 
     ```
     C:\Users\mkm05\OneDrive\문서\CursorAI_project\Java_project\JavaFXProject_PCT\target\demo-1.0-SNAPSHOT.jar
     ```
     또는 상대 경로:
     ```
     target/demo-1.0-SNAPSHOT.jar
     ```

   - **Main class**: ⭐ **이 부분이 중요!**
     ```
     app.MainApp
     ```
     - 패키지명.클래스명 형식
     - `app` 패키지의 `MainApp` 클래스

   - **Don't wrap the jar, launch only**: 
     - **체크 해제** (기본값으로 체크 해제되어 있음)
     - 체크하면 JAR를 래핑하지 않고 실행만 함

4. **다른 탭 설정:**

   - **[JRE 탭]**
     - Min JRE version: `21.0`
     - 나머지는 비워두기

   - **[Classpath 탭]**
     - "Custom classpath" 체크
     - JavaFX jar 파일들 추가:
       ```
       C:\javafx-sdk-21.0.6\lib\javafx.base.jar
       C:\javafx-sdk-21.0.6\lib\javafx.controls.jar
       C:\javafx-sdk-21.0.6\lib\javafx.fxml.jar
       C:\javafx-sdk-21.0.6\lib\javafx.graphics.jar
       ```

5. **Build wrapper 클릭**

## Main Class 확인 방법

Main class가 정확한지 확인하려면:

1. JAR 파일의 MANIFEST.MF 확인
2. 또는 소스 코드에서 확인:
   - `src/main/java/app/MainApp.java` 파일
   - `public static void main(String[] args)` 메서드가 있는 클래스

## 전체 설정 순서 요약

1. ✅ Basic 탭: Output file, Jar, **Main class** 설정
2. ✅ JRE 탭: Min JRE version 설정
3. ✅ Classpath 탭: JavaFX jar 파일들 추가
4. ✅ Build wrapper 실행

## 주의사항

- Main class는 **패키지명.클래스명** 형식으로 입력
- 예: `app.MainApp` (패키지: app, 클래스: MainApp)
- 대소문자 구분함
- 오타 주의!

