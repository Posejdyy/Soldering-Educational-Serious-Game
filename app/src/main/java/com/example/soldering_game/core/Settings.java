package com.example.soldering_game.core;

import android.content.SharedPreferences;

import com.example.soldering_game.model.Levels;
import com.example.soldering_game.model.SolderType;
import com.example.soldering_game.model.SolderingConditions;

/**
 * Ustawienia gry zapamiętywane między uruchomieniami (SharedPreferences):
 * dźwięk włączony/wyłączony oraz poziom startowy trybu pełnego (do testowania).
 * Gdy {@code prefs} to null, ustawienia żyją tylko w pamięci.
 */
public final class Settings {

    private static final String KEY_SOUND = "sound_enabled";
    private static final String KEY_START_LEVEL = "start_level";

    private static final String KEY_CHOOSE_TYPE = "choose_solder_type";
    private static final String KEY_CHOOSE_TEMPERATURE = "choose_temperature";
    private static final String KEY_SOLDER_TYPE = "solder_type";
    private static final String KEY_TEMPERATURE_INDEX = "temperature_index";
    private static final int DEFAULT_TEMPERATURE_INDEX = 2;     // 330°C

    private final SharedPreferences prefs;
    private boolean soundEnabled = true;
    private int startLevel;
    private boolean chooseSolderType = true;
    private boolean chooseTemperature = true;
    private SolderType solderType = SolderType.LEADED;
    private int temperatureIndex = DEFAULT_TEMPERATURE_INDEX;

    public Settings(SharedPreferences prefs) {
        this.prefs = prefs;
        if (prefs != null) {
            soundEnabled = prefs.getBoolean(KEY_SOUND, true);
            startLevel = clampLevel(prefs.getInt(KEY_START_LEVEL, 0));
            chooseSolderType = prefs.getBoolean(KEY_CHOOSE_TYPE, true);
            chooseTemperature = prefs.getBoolean(KEY_CHOOSE_TEMPERATURE, true);
            SolderType[] types = SolderType.values();
            solderType = types[Math.max(0, Math.min(prefs.getInt(KEY_SOLDER_TYPE, 0), types.length - 1))];
            temperatureIndex = clampTemperature(prefs.getInt(KEY_TEMPERATURE_INDEX, DEFAULT_TEMPERATURE_INDEX));
        }
    }

    // ---------------------------------------------------------------- wybór cyny i grota

    /** Czy przed lutowaniem gracz wybiera rodzaj cyny (wyłączone = zawsze ołowiowa). */
    public boolean isChooseSolderType() {
        return chooseSolderType;
    }

    public void setChooseSolderType(boolean choose) {
        chooseSolderType = choose;
        putBoolean(KEY_CHOOSE_TYPE, choose);
    }

    /** Czy przed lutowaniem gracz wybiera temperaturę grota (wyłączone = idealna dla cyny). */
    public boolean isChooseTemperature() {
        return chooseTemperature;
    }

    public void setChooseTemperature(boolean choose) {
        chooseTemperature = choose;
        putBoolean(KEY_CHOOSE_TEMPERATURE, choose);
    }

    /** Czy w ogóle pokazujemy ekran "Przygotuj lutownicę". */
    public boolean isSolderSetupEnabled() {
        return chooseSolderType || chooseTemperature;
    }

    /** Ostatnio wybrany rodzaj cyny (podpowiedź na ekranie wyboru). */
    public SolderType getSolderType() {
        return solderType;
    }

    public void setSolderType(SolderType type) {
        solderType = type;
        if (prefs != null) {
            prefs.edit().putInt(KEY_SOLDER_TYPE, type.ordinal()).apply();
        }
    }

    /** Indeks w {@link SolderingConditions#TIP_TEMPERATURES}. */
    public int getTemperatureIndex() {
        return temperatureIndex;
    }

    public void setTemperatureIndex(int index) {
        temperatureIndex = clampTemperature(index);
        if (prefs != null) {
            prefs.edit().putInt(KEY_TEMPERATURE_INDEX, temperatureIndex).apply();
        }
    }

    /**
     * Warunki lutowania wynikające z ustawień: wyłączony wybór cyny = ołowiowa, wyłączony wybór
     * temperatury = idealna dla tej cyny.
     */
    public SolderingConditions resolveSolderingConditions() {
        SolderType type = chooseSolderType ? solderType : SolderType.LEADED;
        int temperature = chooseTemperature
                ? SolderingConditions.TIP_TEMPERATURES[temperatureIndex]
                : SolderingConditions.idealTemperature(type);
        return SolderingConditions.of(type, temperature);
    }

    private void putBoolean(String key, boolean value) {
        if (prefs != null) {
            prefs.edit().putBoolean(key, value).apply();
        }
    }

    private static int clampTemperature(int index) {
        return Math.max(0, Math.min(index, SolderingConditions.TIP_TEMPERATURES.length - 1));
    }

    public boolean isSoundEnabled() {
        return soundEnabled;
    }

    public void setSoundEnabled(boolean enabled) {
        soundEnabled = enabled;
        if (prefs != null) {
            prefs.edit().putBoolean(KEY_SOUND, enabled).apply();
        }
    }

    /** Poziom, od którego startuje tryb pełny (liczony od 0). Wyższy niż 0 pomija wstęp. */
    public int getStartLevel() {
        return startLevel;
    }

    public void setStartLevel(int levelIndex) {
        startLevel = clampLevel(levelIndex);
        if (prefs != null) {
            prefs.edit().putInt(KEY_START_LEVEL, startLevel).apply();
        }
    }

    private static int clampLevel(int levelIndex) {
        return Math.max(0, Math.min(levelIndex, Levels.count() - 1));
    }
}
