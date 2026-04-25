package edu.hitsz;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.text.InputType;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import edu.hitsz.application.Game;
import edu.hitsz.achievement.Achievement;
import edu.hitsz.difficulty_setting.AbstractDifficulty;
import edu.hitsz.difficulty_setting.HardDifficulty;
import edu.hitsz.difficulty_setting.NormalDifficulty;
import edu.hitsz.difficulty_setting.SimpleDifficulty;
import edu.hitsz.online.OnlineService;
import edu.hitsz.record.DAO;
import edu.hitsz.record.Record;
import edu.hitsz.record.RecordSQLiteImpl;
import edu.hitsz.settings.UserPreferences;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GameActivity extends AppCompatActivity {
    public static final String EXTRA_DIFFICULTY = "edu.hitsz.extra.DIFFICULTY";
    public static final String EXTRA_SOUND_ENABLED = "edu.hitsz.extra.SOUND_ENABLED";
    public static final String EXTRA_MULTIPLAYER = "edu.hitsz.extra.MULTIPLAYER";
    public static final String EXTRA_IS_HOST = "edu.hitsz.extra.IS_HOST";
    public static final String EXTRA_ROOM_CODE = "edu.hitsz.extra.ROOM_CODE";
    public static final String DIFFICULTY_EASY = "easy";
    public static final String DIFFICULTY_NORMAL = "normal";
    public static final String DIFFICULTY_HARD = "hard";

    private Game gameView;
    private DAO recordDao;
    private boolean rankFlowStarted = false;
    private final Handler gameEventHandler = new Handler(Looper.getMainLooper(), this::handleGameEvent);
    private final ExecutorService ioExecutor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        recordDao = new RecordSQLiteImpl(getApplicationContext());
        boolean isMultiplayer = getIntent().getBooleanExtra(EXTRA_MULTIPLAYER, false);
        boolean isHost = getIntent().getBooleanExtra(EXTRA_IS_HOST, true);
        String roomCode = getIntent().getStringExtra(EXTRA_ROOM_CODE);
        gameView = new Game(
                this,
                resolveDifficulty(getIntent().getStringExtra(EXTRA_DIFFICULTY)),
                getIntent().getBooleanExtra(EXTRA_SOUND_ENABLED, true),
                gameEventHandler,
                isMultiplayer,
                isHost,
                roomCode
        );
        setContentView(gameView);
    }

    @Override
    protected void onPause() {
        if (gameView != null) {
            gameView.onHostPause();
        }
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (gameView != null) {
            gameView.onHostResume();
        }
    }

    @Override
    protected void onDestroy() {
        gameEventHandler.removeCallbacksAndMessages(null);
        ioExecutor.shutdownNow();
        if (gameView != null) {
            gameView.releaseResources();
        }
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (gameView != null) {
            gameView.setPaused(!gameView.isPaused());
        }
    }

    private boolean handleGameEvent(Message msg) {
        if (msg.what == Game.MSG_GAME_OVER) {
            if (rankFlowStarted || isFinishing() || isDestroyed()) {
                return true;
            }
            rankFlowStarted = true;
            Bundle data = msg.getData();
            List<Achievement> achievements = gameView.getUnlockedAchievements();
            showSaveRecordDialog(
                    data.getInt(Game.KEY_SCORE),
                    data.getString(Game.KEY_MODE, getString(R.string.difficulty_easy)),
                    data.getString(Game.KEY_TIME, ""),
                    achievements
            );
            return true;
        }
        if (msg.what == Game.MSG_IMMEDIATE_EXIT) {
            Bundle data = msg.getData();
            saveRecordAndExit(
                    data.getInt(Game.KEY_SCORE),
                    data.getString(Game.KEY_MODE, getString(R.string.difficulty_easy)),
                    data.getString(Game.KEY_TIME, "")
            );
            return true;
        }
        return false;
    }

    private void showSaveRecordDialog(int score, String gameMode, String recordTime, List<Achievement> achievements) {
        EditText inputView = new EditText(this);
        inputView.setHint(R.string.player_name_hint);
        inputView.setSingleLine(true);
        inputView.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PERSON_NAME);
        inputView.setText(UserPreferences.getPlayerName(this));
        if (inputView.getText() != null) {
            inputView.setSelection(inputView.getText().length());
        }
        int horizontalPadding = (int) (20 * getResources().getDisplayMetrics().density);
        int verticalPadding = (int) (12 * getResources().getDisplayMetrics().density);
        inputView.setPadding(horizontalPadding, verticalPadding, horizontalPadding, verticalPadding);

        String message = getString(R.string.game_over_dialog_message, score, gameMode, recordTime);
        if (achievements != null && !achievements.isEmpty()) {
            StringBuilder sb = new StringBuilder(message);
            sb.append("\n\n").append(getString(R.string.achievements_unlocked));
            for (Achievement a : achievements) {
                sb.append("\n  ").append(a.getName()).append(": ").append(a.getDescription());
            }
            message = sb.toString();
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.game_over_dialog_title)
                .setMessage(message)
                .setView(inputView)
                .setCancelable(false)
                .setPositiveButton(R.string.save_and_view_rank, (dialog, which) ->
                        saveRecordAndOpenRank(inputView.getText().toString(), score, gameMode, recordTime))
                .setNegativeButton(R.string.save_anonymous_and_view_rank, (dialog, which) ->
                        saveRecordAndOpenRank("", score, gameMode, recordTime))
                .show();
    }

    private void saveRecordAndOpenRank(String rawName, int score, String gameMode, String recordTime) {
        boolean hasCustomName = rawName != null && !rawName.trim().isEmpty();
        String playerName = hasCustomName
                ? rawName.trim()
                : getString(R.string.default_player_name);
        if (hasCustomName) {
            UserPreferences.setPlayerName(this, playerName);
        }
        Record record = new Record(playerName, score, recordTime, gameMode);
        long rowId = recordDao.doAdd(record);
        if (rowId >= 0) {
            showToast(R.string.rank_saved);
        } else {
            showToast(R.string.rank_save_failed);
        }
        if (UserPreferences.isAutoSyncEnabled(this)) {
            scheduleOnlineSync(record);
        }
        startActivity(new Intent(this, RankActivity.class));
        finish();
    }

    private void saveRecordAndExit(int score, String gameMode, String recordTime) {
        String playerName = UserPreferences.getPlayerName(this);
        if (playerName == null || playerName.trim().isEmpty()) {
            playerName = getString(R.string.default_player_name);
        }
        Record record = new Record(playerName, score, recordTime, gameMode);
        recordDao.doAdd(record);
        if (UserPreferences.isAutoSyncEnabled(this)) {
            scheduleOnlineSync(record);
        }
        finish();
    }

    private void scheduleOnlineSync(Record record) {
        ioExecutor.execute(() -> {
            String summary;
            try {
                OnlineService.UploadResult result = OnlineService.uploadRecord(record);
                summary = result.getMessage();
            } catch (Exception exception) {
                summary = getString(R.string.rank_auto_sync_failed, exception.getMessage());
            }
            UserPreferences.setLastSyncSummary(this, summary);
            final String finalSummary = summary;
            gameEventHandler.post(() ->
                    Toast.makeText(getApplicationContext(), finalSummary, Toast.LENGTH_SHORT).show());
        });
    }

    private void showToast(int messageId) {
        Toast.makeText(this, messageId, Toast.LENGTH_SHORT).show();
    }

    private AbstractDifficulty resolveDifficulty(String difficultyKey) {
        if (DIFFICULTY_HARD.equals(difficultyKey)) {
            return new HardDifficulty();
        }
        if (DIFFICULTY_NORMAL.equals(difficultyKey)) {
            return new NormalDifficulty();
        }
        return new SimpleDifficulty();
    }
}
