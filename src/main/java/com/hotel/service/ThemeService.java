package com.hotel.service;

import java.util.Arrays;
import java.util.prefs.Preferences;
import javafx.scene.Parent;
import javafx.scene.Scene;

public final class ThemeService {

  private static final Preferences PREFS = Preferences.userNodeForPackage(ThemeService.class);
  private static final String THEME_KEY = "themeColor";
  private static final String MODE_KEY = "themeMode";

  private ThemeService() {}

  public enum ThemeColor {
    BLUE("Albastru", "theme-blue"),
    GREEN("Verde", "theme-green"),
    PURPLE("Mov", "theme-purple");

    private final String displayName;
    private final String cssClass;

    ThemeColor(String displayName, String cssClass) {
      this.displayName = displayName;
      this.cssClass = cssClass;
    }

    public String getDisplayName() {
      return displayName;
    }

    public String getCssClass() {
      return cssClass;
    }

    @Override
    public String toString() {
      return displayName;
    }

    public static ThemeColor fromName(String name) {
      return Arrays.stream(values())
          .filter(color -> color.name().equalsIgnoreCase(name))
          .findFirst()
          .orElse(BLUE);
    }
  }

  public enum ThemeMode {
    LIGHT("Light Mode", "light-mode"),
    DARK("Dark Mode", "dark-mode");

    private final String displayName;
    private final String cssClass;

    ThemeMode(String displayName, String cssClass) {
      this.displayName = displayName;
      this.cssClass = cssClass;
    }

    public String getDisplayName() {
      return displayName;
    }

    public String getCssClass() {
      return cssClass;
    }

    @Override
    public String toString() {
      return displayName;
    }

    public static ThemeMode fromName(String name) {
      return Arrays.stream(values())
          .filter(mode -> mode.name().equalsIgnoreCase(name))
          .findFirst()
          .orElse(LIGHT);
    }
  }

  public static final class ThemeSettings {
    private final ThemeColor color;
    private final ThemeMode mode;

    public ThemeSettings(ThemeColor color, ThemeMode mode) {
      this.color = color == null ? ThemeColor.BLUE : color;
      this.mode = mode == null ? ThemeMode.LIGHT : mode;
    }

    public ThemeColor getColor() {
      return color;
    }

    public ThemeMode getMode() {
      return mode;
    }
  }

  public static ThemeSettings getDefaultSettings() {
    return new ThemeSettings(ThemeColor.BLUE, ThemeMode.LIGHT);
  }

  public static ThemeSettings loadSettings() {
    ThemeColor color = ThemeColor.fromName(PREFS.get(THEME_KEY, ThemeColor.BLUE.name()));
    ThemeMode mode = ThemeMode.fromName(PREFS.get(MODE_KEY, ThemeMode.LIGHT.name()));
    return new ThemeSettings(color, mode);
  }

  public static void saveSettings(ThemeSettings settings) {
    ThemeSettings safeSettings = settings == null ? getDefaultSettings() : settings;
    PREFS.put(THEME_KEY, safeSettings.getColor().name());
    PREFS.put(MODE_KEY, safeSettings.getMode().name());
  }

  public static void resetSettings() {
    saveSettings(getDefaultSettings());
  }

  public static void applySavedTheme(Scene scene) {
    applyTheme(scene, loadSettings());
  }

  public static void applyTheme(Scene scene, ThemeSettings settings) {
    if (scene == null || scene.getRoot() == null) {
      return;
    }

    ThemeSettings safeSettings = settings == null ? getDefaultSettings() : settings;
    Parent root = scene.getRoot();

    root.getStyleClass()
        .removeAll(
            ThemeColor.BLUE.getCssClass(),
            ThemeColor.GREEN.getCssClass(),
            ThemeColor.PURPLE.getCssClass(),
            ThemeMode.LIGHT.getCssClass(),
            ThemeMode.DARK.getCssClass());

    root.getStyleClass()
        .addAll(safeSettings.getColor().getCssClass(), safeSettings.getMode().getCssClass());
  }
}
