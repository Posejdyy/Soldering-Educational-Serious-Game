package com.example.soldering_game.core;

import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Ładowanie grafik z katalogu {@code app/src/main/assets/}.
 *
 * <p><b>Jak podpiąć grafiki:</b> wystarczy wrzucić plik PNG pod ścieżką z poniższych stałych.
 * Dopóki pliku nie ma, {@link #getBitmap(String)} zwraca {@code null}, a kod rysujący
 * (ImagePlaceholder, ComponentIcon, PcbRenderer) pokazuje zastępczy rysunek narysowany w kodzie.
 * Nie trzeba zmieniać żadnej logiki gry.
 */
public final class Assets {

    // Płytka PCB (tło trybu układania; rozciągana na całą płytkę 640 x 760).
    public static final String PCB_BOARD = "pcb/board.png";

    // Ikony elementów (używane w ekwipunku i na płytce po ułożeniu; orientacja "domyślna":
    // dioda - katoda po prawej, kondensator - minus po lewej).
    public static final String COMPONENT_DIODE = "components/diode.png";
    public static final String COMPONENT_CAPACITOR = "components/capacitor.png";
    public static final String COMPONENT_RESISTOR = "components/resistor.png";
    public static final String COMPONENT_INDUCTOR = "components/inductor.png";
    public static final String COMPONENT_TRANSFORMER = "components/transformer.png";

    // Infografiki edukacyjne (Krok 1).
    // Schematy układów (assets/schematics/half_wave.png i full_wave.png) - ścieżki są w Levels.

    public static final String INFO_DIODE = "infographics/diode.png";
    public static final String INFO_CAPACITOR = "infographics/capacitor.png";
    public static final String INFO_TEMPERATURE = "infographics/temp.png";

    private final AssetManager assetManager;

    /** Cache; wartość null oznacza "pliku nie ma" (żeby nie sprawdzać dysku w każdej klatce). */
    private final Map<String, Bitmap> cache = new HashMap<>();

    public Assets(AssetManager assetManager) {
        this.assetManager = assetManager;
    }

    /** @return bitmapa lub null, jeśli grafiki jeszcze nie dodano */
    public Bitmap getBitmap(String path) {
        if (cache.containsKey(path)) {
            return cache.get(path);
        }
        Bitmap bitmap = null;
        try (InputStream in = assetManager.open(path)) {
            bitmap = BitmapFactory.decodeStream(in);
        } catch (IOException e) {
            // Brak pliku to normalny stan na tym etapie - użyjemy zastępczego rysunku.
        }
        cache.put(path, bitmap);
        return bitmap;
    }

    public void dispose() {
        for (Bitmap bitmap : cache.values()) {
            if (bitmap != null) {
                bitmap.recycle();
            }
        }
        cache.clear();
    }
}
