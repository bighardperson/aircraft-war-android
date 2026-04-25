package edu.hitsz;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import edu.hitsz.audio.GameAudioManager;
import edu.hitsz.online.OnlineService;
import edu.hitsz.record.DAO;
import edu.hitsz.record.Record;
import edu.hitsz.record.RecordSQLiteImpl;
import edu.hitsz.settings.UserPreferences;

public class DiagnosticsActivity extends AppCompatActivity {
    private final ExecutorService ioExecutor = Executors.newSingleThreadExecutor();

    private GameAudioManager audioManager;
    private DAO recordDao;
    private TextView audioSummaryView;
    private TextView networkSummaryView;
    private TextView dataSummaryView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_diagnostics);
        setTitle(R.string.diagnostics_title);

        audioManager = new GameAudioManager(this, true);
        recordDao = new RecordSQLiteImpl(getApplicationContext());

        audioSummaryView = findViewById(R.id.text_diag_audio_summary);
        networkSummaryView = findViewById(R.id.text_diag_network_summary);
        dataSummaryView = findViewById(R.id.text_diag_data_summary);

        bindAudioButtons();
        bindNetworkButtons();
        renderLocalSnapshot();
        networkSummaryView.setText(UserPreferences.getLastNetworkSummary(this));
    }

    @Override
    protected void onResume() {
        super.onResume();
        renderLocalSnapshot();
    }

    @Override
    protected void onDestroy() {
        ioExecutor.shutdownNow();
        if (audioManager != null) {
            audioManager.release();
        }
        super.onDestroy();
    }

    private void bindAudioButtons() {
        bindAudioButton(R.id.button_diag_audio_hit, getString(R.string.diagnostics_audio_hit), audioManager::playBulletHitEffect);
        bindAudioButton(R.id.button_diag_audio_bomb, getString(R.string.diagnostics_audio_bomb), audioManager::playBombEffect);
        bindAudioButton(R.id.button_diag_audio_supply, getString(R.string.diagnostics_audio_supply), audioManager::playSupplyEffect);
        bindAudioButton(R.id.button_diag_audio_game_over, getString(R.string.diagnostics_audio_game_over), audioManager::playGameOverEffect);
        bindAudioButton(R.id.button_diag_audio_bgm, getString(R.string.diagnostics_audio_bgm), audioManager::playNormalBgm);
        bindAudioButton(R.id.button_diag_audio_boss_bgm, getString(R.string.diagnostics_audio_boss_bgm), audioManager::playBossBgm);

        View stopButton = findViewById(R.id.button_diag_audio_stop);
        if (stopButton != null) {
            stopButton.setOnClickListener(v -> {
                audioManager.pauseBackgroundMusic();
                audioSummaryView.setText(getString(R.string.diagnostics_audio_summary_template, getString(R.string.diagnostics_audio_stopped)));
            });
        }
    }

    private void bindAudioButton(int buttonId, String label, Runnable action) {
        View button = findViewById(buttonId);
        if (button == null) {
            return;
        }
        button.setOnClickListener(v -> {
            action.run();
            audioSummaryView.setText(getString(R.string.diagnostics_audio_summary_template, label));
        });
    }

    private void bindNetworkButtons() {
        View networkButton = findViewById(R.id.button_diag_network_check);
        if (networkButton != null) {
            networkButton.setOnClickListener(v -> runNetworkDiagnostics());
        }

        View dataButton = findViewById(R.id.button_diag_refresh_data);
        if (dataButton != null) {
            dataButton.setOnClickListener(v -> renderLocalSnapshot());
        }

        View openOnlineButton = findViewById(R.id.button_diag_open_online);
        if (openOnlineButton != null) {
            openOnlineButton.setOnClickListener(v ->
                    startActivity(new android.content.Intent(this, OnlineActivity.class)));
        }
    }

    private void runNetworkDiagnostics() {
        networkSummaryView.setText(R.string.online_status_checking);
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
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                networkSummaryView.setText(finalSummary);
                showToast(finalSummary);
            });
        });
    }

    private void renderLocalSnapshot() {
        List<Record> localRecords = recordDao.getLeaderBoard();
        String pilotName = UserPreferences.getPlayerName(this);
        if (pilotName == null || pilotName.trim().isEmpty()) {
            pilotName = getString(R.string.default_player_name);
        }

        String bestRecordText;
        if (localRecords.isEmpty()) {
            bestRecordText = getString(R.string.online_local_best_empty);
        } else {
            Record bestRecord = localRecords.get(0);
            bestRecordText = getString(
                    R.string.online_local_best_template,
                    bestRecord.getPlayerName(),
                    bestRecord.getScore(),
                    bestRecord.getGameMode()
            );
        }

        dataSummaryView.setText(getString(
                R.string.diagnostics_data_summary_template,
                localRecords.size(),
                pilotName,
                UserPreferences.isSoundEnabled(this) ? getString(R.string.diagnostics_state_enabled) : getString(R.string.diagnostics_state_disabled),
                UserPreferences.isAutoSyncEnabled(this) ? getString(R.string.diagnostics_state_enabled) : getString(R.string.diagnostics_state_disabled),
                bestRecordText,
                UserPreferences.getLastSyncSummary(this)
        ));
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
