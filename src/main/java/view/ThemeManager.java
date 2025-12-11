package view;

import javafx.scene.Scene;

public class ThemeManager {
    private static boolean isDarkMode = true;

    public static void toggleTheme(Scene scene) {
        isDarkMode = !isDarkMode;
        applyTheme(scene);
    }

    public static void applyTheme(Scene scene) {
        // 리소스 경로를 유연하게 처리 (Eclipse export와 Maven 빌드 모두 지원)
        String appCssPath = "/css/app.css";
        String lightCssPath = "/css/light-theme.css";
        java.net.URL appCssUrl = ThemeManager.class.getResource(appCssPath);
        if (appCssUrl == null) {
            // Eclipse export의 경우 resources/ 폴더 안에 있을 수 있음
            appCssPath = "/resources/css/app.css";
            appCssUrl = ThemeManager.class.getResource(appCssPath);
        }
        java.net.URL lightCssUrl = ThemeManager.class.getResource(lightCssPath);
        if (lightCssUrl == null) {
            lightCssPath = "/resources/css/light-theme.css";
            lightCssUrl = ThemeManager.class.getResource(lightCssPath);
        }
        
        if (isDarkMode) {
            scene.getStylesheets().clear();
            if (appCssUrl != null) {
                scene.getStylesheets().add(appCssUrl.toExternalForm());
            }
        } else {
            // 라이트 모드 CSS (기본 다크 모드 CSS를 오버라이드)
            scene.getStylesheets().clear();
            if (appCssUrl != null) {
                scene.getStylesheets().add(appCssUrl.toExternalForm());
            }
            if (lightCssUrl != null) {
                scene.getStylesheets().add(lightCssUrl.toExternalForm());
            }
        }
    }

    public static boolean isDarkMode() {
        return isDarkMode;
    }
}

