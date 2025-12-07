package view;

import javafx.scene.Scene;

public class ThemeManager {
    private static boolean isDarkMode = true;

    public static void toggleTheme(Scene scene) {
        isDarkMode = !isDarkMode;
        applyTheme(scene);
    }

    public static void applyTheme(Scene scene) {
        if (isDarkMode) {
            scene.getStylesheets().clear();
            scene.getStylesheets().add(
                    ThemeManager.class.getResource("/css/app.css").toExternalForm()
            );
        } else {
            // 라이트 모드 CSS (기본 다크 모드 CSS를 오버라이드)
            scene.getStylesheets().clear();
            scene.getStylesheets().add(
                    ThemeManager.class.getResource("/css/app.css").toExternalForm()
            );
            scene.getStylesheets().add(
                    ThemeManager.class.getResource("/css/light-theme.css").toExternalForm()
            );
        }
    }

    public static boolean isDarkMode() {
        return isDarkMode;
    }
}

