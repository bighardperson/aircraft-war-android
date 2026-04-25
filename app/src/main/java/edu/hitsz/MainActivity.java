package edu.hitsz;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.switchmaterial.SwitchMaterial;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import edu.hitsz.online.OnlineService;
import edu.hitsz.settings.UserPreferences;

public class MainActivity extends AppCompatActivity {
    private SwitchMaterial soundSwitch;
    private SwitchMaterial autoSyncSwitch;
    private SwitchMaterial highFpsSwitch;
    private TextView pilotNameView;
    private TextView networkStatusView;
    private final ExecutorService ioExecutor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        soundSwitch = findViewById(R.id.switch_sound);
        autoSyncSwitch = findViewById(R.id.switch_auto_sync);
        highFpsSwitch = findViewById(R.id.switch_high_fps);
        pilotNameView = findViewById(R.id.text_pilot_name_value);
        networkStatusView = findViewById(R.id.text_online_status);

        soundSwitch.setChecked(UserPreferences.isSoundEnabled(this));
        autoSyncSwitch.setChecked(UserPreferences.isAutoSyncEnabled(this));
        highFpsSwitch.setChecked(UserPreferences.isHighFpsEnabled(this));
        bindSwitches();
        refreshProfileViews();

        bindDifficultyButton(R.id.button_easy, GameActivity.DIFFICULTY_EASY);
        bindDifficultyButton(R.id.button_normal, GameActivity.DIFFICULTY_NORMAL);
        bindDifficultyButton(R.id.button_hard, GameActivity.DIFFICULTY_HARD);
        bindRankButton();
        bindOnlineButton();
        bindDiagnosticsButton();
        bindMultiplayerButton();
        bindPilotButton();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshProfileViews();
        refreshNetworkStatus();
    }

    @Override
    protected void onDestroy() {
        ioExecutor.shutdownNow();
        super.onDestroy();
    }

    private void bindSwitches() {
        soundSwitch.setOnCheckedChangeListener((buttonView, isChecked) ->
                UserPreferences.setSoundEnabled(this, isChecked));
        autoSyncSwitch.setOnCheckedChangeListener((buttonView, isChecked) ->
                UserPreferences.setAutoSyncEnabled(this, isChecked));
        highFpsSwitch.setOnCheckedChangeListener((buttonView, isChecked) ->
                UserPreferences.setHighFpsEnabled(this, isChecked));
    }

    private void bindDifficultyButton(int buttonId, String difficultyKey) {
        View button = findViewById(buttonId);
        if (button == null) {
            return;
        }
        button.setOnClickListener(view -> openGame(difficultyKey));
    }

    private void openGame(String difficultyKey) {
        Intent intent = new Intent(this, GameActivity.class);
        intent.putExtra(GameActivity.EXTRA_DIFFICULTY, difficultyKey);
        intent.putExtra(GameActivity.EXTRA_SOUND_ENABLED, soundSwitch == null || soundSwitch.isChecked());
        startActivity(intent);
    }

    private void bindRankButton() {
        View button = findViewById(R.id.button_rank);
        if (button == null) {
            return;
        }
        button.setOnClickListener(view -> startActivity(new Intent(this, RankActivity.class)));
    }

    private void bindOnlineButton() {
        View button = findViewById(R.id.button_online_center);
        if (button == null) {
            return;
        }
        button.setOnClickListener(view -> startActivity(new Intent(this, OnlineActivity.class)));
    }

    private void bindDiagnosticsButton() {
        View button = findViewById(R.id.button_diagnostics);
        if (button == null) {
            return;
        }
        button.setOnClickListener(view -> startActivity(new Intent(this, DiagnosticsActivity.class)));
    }

    private void bindMultiplayerButton() {
        View button = findViewById(R.id.button_multiplayer);
        if (button == null) {
            return;
        }
        button.setOnClickListener(view -> startActivity(new Intent(this, MultiplayerActivity.class)));
    }

    private void bindPilotButton() {
        View button = findViewById(R.id.button_edit_pilot);
        if (button == null) {
            return;
        }
        button.setOnClickListener(view -> showPilotNameDialog());
    }

    private void showPilotNameDialog() {
        EditText inputView = new EditText(this);
        inputView.setSingleLine(true);
        inputView.setHint(R.string.player_name_hint);
        inputView.setText(UserPreferences.getPlayerName(this));
        inputView.setSelection(inputView.getText().length());

        new AlertDialog.Builder(this)
                .setTitle(R.string.edit_pilot_name_title)
                .setView(inputView)
                .setPositiveButton(R.string.save_pilot_name, (dialog, which) -> {
                    UserPreferences.setPlayerName(this, inputView.getText().toString());
                    refreshProfileViews();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void refreshProfileViews() {
        if (pilotNameView != null) {
            String playerName = UserPreferences.getPlayerName(this);
            if (playerName == null || playerName.trim().isEmpty()) {
                pilotNameView.setText(R.string.default_player_name);
            } else {
                pilotNameView.setText(playerName.trim());
            }
        }
        if (networkStatusView != null) {
            networkStatusView.setText(UserPreferences.getLastNetworkSummary(this));
        }
    }

    private void refreshNetworkStatus() {
        if (networkStatusView == null) {
            return;
        }
        networkStatusView.setText(R.string.online_status_checking);
        ioExecutor.execute(() -> {
            String summary;
            try {
                OnlineService.NetworkCheckResult result = OnlineService.checkNetworkHealth();
                summary = getString(
                        R.string.online_status_template,
                        result.getQuality(),
                        result.getLatencyMs(),
                        result.getMessage()
                );
            } catch (Exception exception) {
                summary = getString(R.string.online_status_failed, exception.getMessage());
            }
            UserPreferences.setLastNetworkSummary(this, summary);
            final String finalSummary = summary;
            runOnUiThread(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    networkStatusView.setText(finalSummary);
                }
            });
        });
    }
}
