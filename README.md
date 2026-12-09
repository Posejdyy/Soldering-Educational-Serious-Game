
```text
 _______  _______  ___      ______   _______  ______    ___   __    _  _______    _______  _______  __   __  _______ 
|       ||       ||   |    |      | |       ||    _ |  |   | |  |  | ||       |  |       ||   _   ||  |_|  ||       |
|  _____||   _   ||   |    |  _    ||    ___||   | ||  |   | |   |_| ||    ___|  |    ___||  |_|  ||       ||    ___|
| |_____ |  | |  ||   |    | | |   ||   |___ |   |_||_ |   | |       ||   | __   |   | __ |       ||       ||   |___ 
|_____  ||  |_|  ||   |___ | |_|   ||    ___||    __  ||   | |  _    ||   ||  |  |   ||  ||       ||       ||    ___|
 _____| ||       ||       ||       ||   |___ |   |  | ||   | | | |   ||   |_| |  |   |_| ||   _   || ||_|| ||   |___ 
|_______||_______||_______||______| |_______||___|  |_||___| |_|  |__||_______|  |_______||__| |__||_|   |_||_______|
```                                                                      
                                                                                          
                                                                                                                                                           
                                                                                          
                                                            

This game will be programmed in Java, it will be for mobile players and it will educate about soldering and correct components placing.
=======
# SOLDERING_GAME

Mobilna gra edukacyjna (serious game) o elektronice i lutowaniu. Java, natywne Android SDK
(własny `View` + Canvas), bez zewnętrznych bibliotek. `minSdk 24`, orientacja pionowa.

## Architektura

```
com.example.soldering_game
├── MainActivity            Activity: cykl życia, pełny ekran, przycisk "wstecz"
├── core/                   "silnik"
│   ├── GameView            pętla gry (Choreographer), rysowanie, dotyk
│   ├── Viewport            świat 720x1440 skalowany do ekranu (jak FitViewport w LibGDX)
│   ├── Screen              bazowy ekran (update/render/dotyk/back)
│   ├── ScreenManager       stos ekranów: push / pop / setRoot
│   ├── GameContext         nawigacja + assets + wyjście z gry, przekazywany ekranom
│   ├── Assets              ładowanie grafik z assets/ (brak pliku = rysunek zastępczy)
│   ├── Settings            ustawienia zapisywane w SharedPreferences (dźwięk, poziom startowy)
│   └── SoundSynth/SoundPlayer  efekty dźwiękowe syntezowane w kodzie (AudioTrack), bez plików audio
├── screens/                ekrany nawigacji: MainMenu, SolderOnly, Settings, FullMode
├── phase/                  State Pattern dla trybu "Układanie i Lutowanie"
│   ├── PhaseMachine        przechowuje aktualną fazę i przełącza je
│   └── GamePhase → KnowledgePillPhase → InfographicPhase → PlacementPhase → SolderingPhase
│       (+ LevelSelectPhase w trybie "Tylko Lutowanie")
├── model/                  czysta logika (bez Androida, testowana JUnit)
│   └── PcbBoard, BoardSlot, Component, ComponentType, PlacementResult,
│       SolderingJob, SolderJoint, JointQuality (lutowanie), Levels (poziomy)
└── ui/                     rysowanie: UiButton, PcbRenderer, ComponentIcon, Texts, Palette...
```

## Podpinanie grafik

Wrzuć pliki PNG do `app/src/main/assets/` pod poniższymi ścieżkami - kod sam je wykryje
(do tego czasu widać ramki zastępcze). Ścieżki są stałymi w `core/Assets.java`.

| Plik                              | Gdzie użyty                          |
|-----------------------------------|--------------------------------------|
| `pcb/board.png`                   | tło płytki PCB (640 x 760)           |
| `components/diode.png`            | dioda: ekwipunek i płytka (170 x 56) |
| `components/capacitor.png`        | kondensator (110 x 110)              |
| `components/resistor.png`         | rezystor (170 x 40)                  |
| `components/inductor.png`         | cewka (170 x 56)                     |
| `components/transformer.png`      | transformator (170 x 70)             |
| `schematics/half_wave.png`        | schemat nad płytką, poziom 2 (jest w repo - podmień na własny) |
| `schematics/full_wave.png`        | schemat nad płytką, poziom 3 (jest w repo - podmień na własny) |
| `infographics/diode.png`          | panel "Polaryzacja diod"             |
| `infographics/capacitor.png`      | panel "Montaż kondensatorów"         |
| `infographics/temp.png`           | panel "Temperatura lutowania"        |

Orientacja domyślna elementów (obrót 0°): katoda diody (pasek) po prawej, minus kondensatora
po lewej; rezystor i cewka nie mają biegunowości. Grafiki rysuj w tej orientacji - gra sama je obraca.

## Treść edukacyjna

Wszystkie teksty (w tym "Pigułka wiedzy: jak lutować?") są w `ui/Texts.java`. Pigułka to pierwszy
ekran trybu "Układanie i Lutowanie": temperatury grota, kolejność i czasy lutowania oraz
animowana oś czasu (`phase/KnowledgePillPhase.java`).

Na płytce pola na elementy oznaczone są symbolami schematowymi (dioda, rezystor wg IEC,
kondensator elektrolityczny z "+"/"-", cewka) - rysuje je `ui/PcbRenderer.java`.

## Obracanie i orientacja elementów

* **Dotknięcie** elementu w ekwipunku obraca go o 90° w prawo (animowane), **przeciągnięcie** przenosi go
  na płytkę (ruch palca poniżej ok. 18 jednostek świata liczy się jako dotknięcie).
* Każde pole ma wymagany obrót (`BoardSlot.getRequiredRotationDeg()`), a symbol na sitodruku jest
  obrócony tak samo - gracz widzi, jak ustawić element.
* Reguły (`PcbBoard.isOrientationCorrect`):
  * dioda i kondensator (spolaryzowane) - obrót musi być równy wymaganemu (kreska/pasek katody,
    "+" kondensatora po właściwej stronie),
  * rezystor i cewka - mogą też być odwrócone o 180° (działają tak samo), ale nie o 90°
    (wyprowadzenia nie trafiają w pady).
* Kolejność weryfikacji przy upuszczeniu: poza polem → zły typ → pole zajęte → zła orientacja.
* Elementy w ekwipunku startują w złej orientacji, więc każdy trzeba obrócić co najmniej raz.
* Na płytce: D1 poziomo (0°), R1 poziomo, C1 z plusem po lewej (180°), L1 pionowo (90°/270°).

## Poziomy

Trzy poziomy (`model/Levels.java`), każdy to osobna płytka z własnymi ścieżkami i orientacjami.
Poziomy 2-3 to prawdziwe układy, **ze schematem nad płytką i bez żadnych oznaczeń na płytce**
(brak symboli, stref upuszczania i nazw elementów - gracz czyta układ ze schematu).

| Poziom | Nazwa                     | Elementy                                              | Pady |
|--------|---------------------------|-------------------------------------------------------|------|
| 1      | Pierwsza płytka           | dioda, rezystor, kondensator, cewka (z symbolami)     | 8    |
| 2      | Prostownik jednopołówkowy | transformator (stały) + dioda + rezystor              | 6    |
| 3      | Prostownik dwupołówkowy   | transformator (stały) + 4 diody (mostek) + rezystor   | 12   |

* Transformator to element **stały** (`PcbBoard.addFixedSlot`): jest już na płytce, nie ma go w
  ekwipunku i nie można na nim niczego upuścić, ale jego dwa pady też trzeba przylutować.
* `LevelsTest` sprawdza także elektryczną poprawność płytek: sieci utworzone ze ścieżek muszą
  odpowiadać schematowi (anoda/katoda każdej diody, szyny "+" i "-", węzły AC mostka).
* `ui/BoardLayout` ustawia płytkę na ekranie (skala + przesunięcie, mapowanie dotyku). Przy schemacie
  płytka dostaje mniej miejsca, więc poziom 3 jest w układaniu lekko pomniejszony; lutowanie jest zawsze 1:1.
* Tryb pełny: pigułka wiedzy → infografika → poziom 1 (układanie → lutowanie) → "Następny poziom"
  → poziom 2 → poziom 3 → "Ukończyłeś wszystkie poziomy!".
* "Tylko Lutowanie": wybór poziomu i od razu lutowanie na gotowej płytce (też z "Następny poziom").
* Ekwipunek: do 4 elementów w jednym rzędzie, więcej w dwóch rzędach.
* Początkowy obrót elementów dobierany jest tak, by był zły na KAŻDYM polu danego typu
  (każdy element trzeba obrócić co najmniej raz).
* Nowy poziom to jedna metoda w `Levels` (pola, ścieżki) - `LevelsTest` sprawdza nakładanie pól,
  pady w obrębie płytki i to, że każda ścieżka zaczyna i kończy się na padzie.

## Ustawienia i dźwięk

* **Dźwięk wł./wył.** - zapamiętywany; wyłączony dźwięk to pełna cisza (także klik przycisków).
* **Wybór rodzaju cyny / temperatury grota** - dwa osobne przełączniki (domyślnie włączone), patrz niżej.
* **Poziom startowy** (tryb "Układanie i Lutowanie", do testowania): poziom 1 = pełna ścieżka od
  pigułki wiedzy; wyższy poziom od razu otwiera układanie tego poziomu (bez wstępu).
* Efekty (`core/SoundSynth.Effect`): klik, obrót, ułożenie, błąd, dobry lut, zły lut, spalony pad,
  koniec poziomu. Są liczone w kodzie jako krótkie sekwencje tonów; prawdziwe nagrania można
  podpiąć w `SoundPlayer` (TODO).

## Przygotowanie lutownicy (rodzaj cyny i temperatura grota)

Przed lutowaniem każdej płytki (oba tryby) pojawia się panel "Przygotuj lutownicę"
(`ui/SolderSetupPanel`): rodzaj cyny (ołowiowa Sn60Pb40 / bezołowiowa SAC305) i temperatura grota
(250 / 300 / 330 / 360 / 420°C). U góry ekranu lutowania jest przycisk z aktualnymi warunkami,
którym można wrócić do wyboru (tylko gdy grot nie jest przyłożony).

Wybór wpływa na mechanikę (`model/SolderingConditions`):

| Grot  | Ołowiowa (idealnie 315-340°C) | Bezołowiowa (idealnie 350-380°C) |
|-------|-------------------------------|----------------------------------|
| 250°C | wolno (x0,5)                  | **cyna się nie topi**            |
| 300°C | prawie dobrze (x0,85)         | wolno (x0,6)                     |
| 330°C | **idealnie (x1,0)**           | trochę wolno (x0,85)             |
| 360°C | trochę szybko (x1,25)         | **idealnie (x1,0)**              |
| 420°C | za gorąco (x1,9): pad pali się po ok. 1,6 s | za gorąco (x1,6) |

Mnożnik to tempo nagrzewania pada (wskaźnik temperatury i czas do przegrzania). Gdy gracz wyłączy
wybór w Ustawieniach: brak wyboru cyny = zawsze ołowiowa, brak wyboru temperatury = idealna dla
cyny; oba wyłączone = brak panelu, jak w poprzedniej wersji gry.

## Lutowanie (Etap 3)

Płytka jest pokazana "od spodu" (elementy prześwitują), a gracz lutuje jednym palcem:

1. **Dotknij pada** - grot zostaje przyłożony, pad się nagrzewa (wskaźnik "Temperatura pada").
2. Gdy wskaźnik wejdzie na zielone (po ok. 1 s), **przytrzymaj "Cyna"** - cyna topi się na padzie
   (wskaźnik "Ilość cyny"). Puść, gdy jest na zielono.
3. **"Zdejmij grot"** - najpierw kończymy podawać cynę, dopiero potem zdejmujemy grot.

Oceny lutów (`JointQuality`): dobry (gładki, błyszczący, ptaszek), za mało cyny, za dużo cyny
(kulka), spalony pad (wejście w strefę przegrzania, czyli 3 s grzania, psuje lut - grot zdejmuje się sam). Cyna podana na zimny pad się
nie topi. Zły lut można poprawić, dotykając pada ponownie; dobry zostaje. Po zlutowaniu wszystkich
8 padów pojawia się podsumowanie (liczba dobrych lutów i podejść) i powrót do menu.

Progi czasowe (stałe w `model/SolderJoint.java`): gotowość 1,0 s, ostrzeżenie 2,5 s, spalenie 3,0 s,
dobra ilość cyny 0,8-1,6 s podawania. Cała logika jest w modelu bez Androida (`SolderingJobTest`),
a rysowanie padów, luta, grota i drutu cyny w `ui/SolderRenderer.java`.

## Przygotowane pod następne etapy

* `SolderingPhase` dostaje złożoną płytkę z poprzedniej fazy; tryb "Tylko Lutowanie" może ją
  utworzyć z płytką wypełnioną elementami od razu (TODO w `SolderOnlyScreen`),
* `BoardSlot.getPadX(i)` / `getPadY(i)` - punkty lutownicze (uwzględniają obrót pola),
* `PcbBoard.getTraces()` - ścieżki miedzi (np. pod test ciągłości po lutowaniu).


