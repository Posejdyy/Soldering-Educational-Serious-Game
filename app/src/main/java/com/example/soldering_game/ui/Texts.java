package com.example.soldering_game.ui;

import com.example.soldering_game.model.ComponentType;

/**
 * Wszystkie teksty widoczne dla gracza w jednym miejscu.
 *
 * <p>Gra rysuje na Canvasie, więc teksty trzymamy jako stałe. Gdy pojawi się tłumaczenie,
 * wystarczy przenieść je do {@code res/values/strings.xml} i czytać przez {@code Context.getString()}.
 */
public final class Texts {

    private Texts() {
    }

    // Menu główne
    public static final String MENU_TITLE = "SOLDERING GAME";
    public static final String MENU_SUBTITLE = "Poznaj elektronikę i naucz się lutować";
    public static final String BTN_FULL_MODE = "Układanie i Lutowanie";
    public static final String BTN_SOLDER_ONLY = "Tylko Lutowanie";
    public static final String BTN_SETTINGS = "Ustawienia";
    public static final String BTN_EXIT = "Wyjście";
    public static final String BTN_BACK = "Powrót";
    public static final String MENU_FOOTER = "Wersja prototypowa - Etap 4";

    // Puste ekrany
    public static final String SETTINGS_TITLE = "Ustawienia";
    public static final String SETTINGS_SOUND_HEADER = "Dźwięk";
    public static final String SETTINGS_SOUND_ON = "Dźwięk: włączony";
    public static final String SETTINGS_SOUND_OFF = "Dźwięk: wyłączony";
    public static final String SETTINGS_SETUP_HEADER = "Przed lutowaniem";
    public static final String SETTINGS_CHOOSE_TYPE_ON = "Wybór rodzaju cyny: włączony";
    public static final String SETTINGS_CHOOSE_TYPE_OFF = "Wybór rodzaju cyny: wyłączony";
    public static final String SETTINGS_CHOOSE_TEMP_ON = "Wybór temperatury grota: włączony";
    public static final String SETTINGS_CHOOSE_TEMP_OFF = "Wybór temperatury grota: wyłączony";
    public static final String SETTINGS_LEVEL_HEADER = "Poziom startowy (Układanie i Lutowanie)";
    public static final String SETTINGS_LEVEL_NOTE =
            "Poziom 1 zaczyna od pigułki wiedzy i infografiki. Wyższy poziom pomija wstęp - "
                    + "wygodne do testowania.";

    // Krok 0: pigułka wiedzy "Jak lutować?"
    public static final String PILL_TITLE = "Pigułka wiedzy: jak lutować?";
    public static final String PILL_TEMP_HEADER = "1. Jaka temperatura grota?";
    public static final String PILL_LEADED_NAME = "Cyna ołowiowa (Sn60Pb40)";
    public static final String PILL_LEADED_TEMP = "315-340°C";
    public static final String PILL_LEADFREE_NAME = "Cyna bezołowiowa (np. SAC305)";
    public static final String PILL_LEADFREE_TEMP = "350-380°C";
    public static final String PILL_TEMP_NOTE =
            "Za zimny grot daje matowe, słabe luty. Za gorący (powyżej ok. 400°C) niszczy pady, elementy i sam grot.";
    public static final String PILL_STEPS_HEADER = "2. Jak długo i kiedy dodać cynę?";
    public static final String[] PILL_STEPS = {
            "Przyłóż grot jednocześnie do padu i nóżki elementu.",
            "Dotknij cyną nagrzanego styku, nie samego grota.",
            "Najpierw zabierz cynę, potem lutownicę.",
            "Nie ruszaj elementu, aż cyna zastygnie."
    };
    public static final String[] PILL_STEP_CHIPS = {"1-2 s", "1-2 s", "kolejność", "bez ruchu"};
    public static final String[] PILL_TIMELINE_LABELS = {"Grzanie 1-2 s", "Cyna 1-2 s", "Zdejmij", "Stygnięcie"};
    public static final String PILL_TIMELINE_NOTE =
            "Cały lut trwa kilka sekund. Dłuższe grzanie niszczy pady i elementy.";
    public static final String PILL_GOOD_HEADER = "3. Jak wygląda dobry lut?";
    public static final String PILL_GOOD_BODY =
            "Dobry lut jest gładki, błyszczący i ma kształt małego wulkanu. "
                    + "Matowy, chropowaty lub kulisty to zimny lut - podgrzej go ponownie.";
    public static final String BTN_PILL_NEXT = "Dalej";

    // Krok 1: infografika
    public static final String INFO_TITLE = "Zanim zaczniesz";
    public static final String INFO_DIODE_HEADER = "1. Polaryzacja diod";
    public static final String INFO_DIODE_BODY =
            "Dioda przewodzi prąd tylko w jedną stronę: od anody (A) do katody (K). "
                    + "Katodę oznacza pasek na obudowie. W diodzie LED dłuższa nóżka to anoda, "
                    + "a płaski bok obudowy wskazuje katodę.";
    public static final String INFO_CAPACITOR_HEADER = "2. Montaż kondensatorów";
    public static final String INFO_CAPACITOR_BODY =
            "Kondensatory elektrolityczne mają biegunowość! Jasny pasek z minusem (-) na obudowie "
                    + "oznacza nóżkę ujemną, a dłuższa nóżka to plus (+). Dopasuj ją do oznaczenia "
                    + "na płytce - odwrotne wlutowanie może zniszczyć element.";
    public static final String INFO_TEMPERATURE_HEADER = "3. Temperatura lutowania";
    public static final String INFO_TEMPERATURE_BODY =
            "Standardowa temperatura lutowania dla spoiwa ołowiowego (Sn60Pb40) to ok. 315-340°C, "
                    + "a dla bezołowiowego 350-380°C";
    public static final String BTN_UNDERSTOOD = "Zrozumiałem / Dalej";
    public static final String IMAGE_PLACEHOLDER = "miejsce na grafikę";

    // Krok 2: układanie elementów
    public static final String PLACEMENT_HINT =
            "Przeciągnij element na właściwe miejsce. Dotknij go, aby obrócić o 90° - "
                    + "ustaw tak, jak pokazuje symbol na płytce.";
    public static final String PLACEMENT_HINT_SCHEMATIC =
            "Odczytaj schemat i ułóż elementy na płytce. Dotknij elementu, aby go obrócić o 90°.";
    public static final String DROP_MISSED_SCHEMATIC = "Upuść element na pola lutownicze (pady).";
    public static final String INVENTORY_TITLE = "Ekwipunek";
    public static final String BOARD_READY = "Układ gotowy!";
    public static final String BOARD_READY_HINT = "Wszystkie elementy są na swoich miejscach.";
    public static final String BTN_GO_TO_SOLDERING = "Przejdź do lutowania";
    public static final String DROP_MISSED = "Upuść element na jedno z zaznaczonych miejsc.";
    public static final String SLOT_OCCUPIED = "To miejsce jest już zajęte.";

    /** Podpowiedź po próbie ułożenia elementu w złej orientacji (inna dla spolaryzowanych). */
    public static String wrongOrientation(ComponentType type) {
        switch (type) {
            case DIODE:
                return "Zła polaryzacja! Pasek diody = kreska w symbolu.";
            case CAPACITOR:
                return "Zła polaryzacja! Ustaw \"+\" jak na płytce.";
            default:
                return "Obróć element tak, aby pasował do pól lutowniczych.";
        }
    }

    /** Podpowiedź orientacji na poziomach ze schematem (na płytce nie ma symboli). */
    public static String wrongOrientationSchematic(ComponentType type) {
        switch (type) {
            case DIODE:
                return "Zła polaryzacja! Sprawdź na schemacie, gdzie jest katoda (kreska).";
            case CAPACITOR:
                return "Zła polaryzacja! Sprawdź na schemacie, gdzie jest \"+\".";
            default:
                return "Obróć element tak, aby pasował do pól lutowniczych.";
        }
    }

    public static String placedOk(ComponentType type) {
        return "Dobrze! " + type.getDisplayName() + " na miejscu.";
    }

    public static String wrongSlot(ComponentType slotType) {
        return "To miejsce jest przeznaczone dla " + slotType.getGenitiveName() + ".";
    }

    // Krok 3: lutowanie
    public static final String SOLDERING_HINT =
            "Dotknij pada, aby przyłożyć grot. Gdy się nagrzeje, przytrzymaj \"Cyna\", "
                    + "potem zdejmij grot.";
    public static final String SOLDERING_BOTTOM_VIEW = "widok od spodu płytki";
    public static final String GAUGE_HEAT = "Temperatura pada";
    public static final String GAUGE_SOLDER = "Ilość cyny";
    public static final String GAUGE_COLD = "za zimno";
    public static final String GAUGE_OK = "dobrze";
    public static final String GAUGE_TOO_HOT = "uwaga";
    public static final String GAUGE_BURNED = "spalony";
    public static final String GAUGE_LITTLE = "za mało";
    public static final String GAUGE_TOO_MUCH = "za dużo";
    public static final String BTN_SOLDER = "Cyna (przytrzymaj)";
    public static final String BTN_LIFT_IRON = "Zdejmij grot";

    // Komunikaty podczas lutowania
    public static final String SOLDER_IDLE = "Dotknij pada, aby przyłożyć grot.";
    public static final String SOLDER_HEATING = "Grzeję pad... poczekaj, aż wskaźnik wejdzie na zielone.";
    public static final String SOLDER_HOT = "Pad gorący! Przytrzymaj \"Cyna\" i dotknij cyną styku.";
    public static final String SOLDER_COLD_FEED = "Za zimno - cyna się nie topi. Poczekaj, aż pad się nagrzeje.";
    public static final String SOLDER_FEEDING = "Podajesz cynę - puść, gdy wskaźnik jest na zielono.";
    public static final String SOLDER_REMOVE_IRON = "Cyna zabrana. Teraz zdejmij grot.";
    public static final String SOLDER_OVERHEAT = "Przegrzewasz pad! Szybko zdejmij grot.";
    public static final String SOLDER_NEED_IRON = "Najpierw dotknij pada, aby przyłożyć grot.";
    public static final String RESULT_GOOD = "Świetny lut: gładki i błyszczący!";
    public static final String RESULT_TOO_LITTLE = "Za mało cyny - lut jest słaby. Spróbuj jeszcze raz.";
    public static final String RESULT_TOO_MUCH = "Za dużo cyny - powstała kulka. Spróbuj jeszcze raz.";
    public static final String RESULT_BURNED = "Pad spalony! Grzałeś za długo. Spróbuj jeszcze raz.";
    public static final String RESULT_NO_SOLDER = "Nie dodano cyny. Dotknij pada, aby zacząć od nowa.";

    // Przygotowanie lutownicy (rodzaj cyny i temperatura grota)
    public static final String SETUP_TITLE = "Przygotuj lutownicę";
    public static final String SETUP_TYPE_HEADER = "Rodzaj cyny";
    public static final String SETUP_TEMP_HEADER = "Temperatura grota";
    public static final String SETUP_HINT =
            "Podpowiedź: cyna ołowiowa lutuje się w 315-340°C, bezołowiowa w 350-380°C. "
                    + "Zbyt zimny grot topi cynę wolno albo wcale, zbyt gorący szybko pali pady.";
    public static final String BTN_SETUP_DONE = "Zaczynamy lutować";
    public static final String SETUP_BUSY = "Najpierw zdejmij grot, potem zmieniaj ustawienia.";
    public static final String SOLDER_WONT_MELT =
            "Ta cyna nie topi się przy tej temperaturze! Zdejmij grot i podnieś temperaturę (przycisk u góry).";
    public static final String RESULT_BURNED_HOT =
            "Pad spalony! Grot jest za gorący - pad grzeje się dużo szybciej. Spróbuj niższej temperatury.";

    public static String temperature(int celsius) {
        return celsius + "°C";
    }

    /** Opis aktualnych warunków na przycisku w ekranie lutowania. */
    public static String solderSetupChip(String solderShortName, int celsius) {
        return "Grot " + celsius + "°C · cyna " + solderShortName + " (zmień)";
    }

    // Poziomy
    public static final String LEVEL_SELECT_TITLE = "Wybierz poziom";
    public static final String BTN_NEXT_LEVEL = "Następny poziom";
    public static final String ALL_LEVELS_DONE = "Ukończyłeś wszystkie poziomy!";

    public static String levelTitle(int number, String name) {
        return "Poziom " + number + ": " + name;
    }

    // Podsumowanie
    public static final String SOLDERING_DONE = "Płytka zlutowana!";
    public static final String BTN_BACK_TO_MENU = "Wróć do Menu";

    public static String solderProgress(int good, int total) {
        return "Zlutowano: " + good + " / " + total;
    }

    public static String solderSummary(int good, int total, int attempts) {
        return "Dobre luty: " + good + " / " + total + "   Podejścia: " + attempts;
    }

    /** Ocena końcowa zależna od liczby podejść (idealnie: jedno na pad). */
    public static String solderRating(int total, int attempts) {
        if (attempts <= total) {
            return "Mistrz lutowania - każdy lut za pierwszym razem!";
        }
        if (attempts <= total + 3) {
            return "Dobra robota! Jeszcze trochę wprawy.";
        }
        return "Ćwiczenie czyni mistrza - spróbuj ponownie w menu.";
    }
}
