package com.example.soldering_game;

import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.window.OnBackInvokedDispatcher;

import com.example.soldering_game.core.GameContext;
import com.example.soldering_game.core.GameView;
import com.example.soldering_game.screens.MainMenuScreen;

/**
 * Jedyna Activity w aplikacji. Cała gra żyje w {@link GameView} (własny View + Canvas),
 * a ta klasa odpowiada tylko za cykl życia, tryb pełnoekranowy i przycisk "wstecz".
 */
public class MainActivity extends Activity {

    private GameContext gameContext;
    private GameView gameView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // "Wyjście" z gry = zamknięcie zadania aplikacji.
        gameContext = new GameContext(this, this::finishAndRemoveTask);
        gameContext.screens().setRoot(new MainMenuScreen(gameContext));

        gameView = new GameView(this, gameContext);
        setContentView(gameView);

        registerBackHandler();
        enterImmersiveMode();
    }

    @Override
    protected void onResume() {
        super.onResume();
        gameView.resume();
    }

    @Override
    protected void onPause() {
        gameView.pause();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        gameContext.dispose();
        super.onDestroy();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            enterImmersiveMode();
        }
    }

    // ---------------------------------------------------------------- przycisk "wstecz"

    /** Android 13+ (predictive back): rejestrujemy callback; starsze wersje używają onBackPressed(). */
    private void registerBackHandler() {
        if (Build.VERSION.SDK_INT >= 33) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::handleBack);
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        handleBack();
    }

    private void handleBack() {
        // Najpierw dostaje aktualny ekran gry; jeśli nic nie obsłużył (menu główne) - wychodzimy.
        if (!gameView.handleBackPressed()) {
            finishAndRemoveTask();
        }
    }

    // ---------------------------------------------------------------- tryb pełnoekranowy

    @SuppressWarnings("deprecation")
    private void enterImmersiveMode() {
        Window window = getWindow();
        if (Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(false);
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                controller.hide(WindowInsets.Type.systemBars());
                controller.setSystemBarsBehavior(
                        WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            window.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        }
    }
}
