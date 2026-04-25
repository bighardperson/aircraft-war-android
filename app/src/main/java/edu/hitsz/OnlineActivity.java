package edu.hitsz;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import edu.hitsz.online.OnlinePilotRecord;
import edu.hitsz.online.OnlineService;
import edu.hitsz.record.DAO;
import edu.hitsz.record.Record;
import edu.hitsz.record.RecordSQLiteImpl;
import edu.hitsz.settings.UserPreferences;

public class OnlineActivity extends AppCompatActivity {
    private final List<OnlinePilotRecord> onlineRecords = new ArrayList<>();
    private final ExecutorService ioExecutor = Executors.newSingleThreadExecutor();

    private DAO recordDao;
    private OnlineAdapter adapter;
    private TextView statusView;
    private TextView intelView;
    private TextView localBestView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_online);
        setTitle(R.string.online_center_title);

        recordDao = new RecordSQLiteImpl(getApplicationContext());
        statusView = findViewById(R.id.text_online_center_status);
        intelView = findViewById(R.id.text_online_intel_content);
        localBestView = findViewById(R.id.text_online_local_best);

        ListView listView = findViewById(R.id.list_online_rank);
        TextView emptyView = findViewById(R.id.text_online_empty);
        adapter = new OnlineAdapter(this, onlineRecords);
        listView.setAdapter(adapter);
        listView.setEmptyView(emptyView);

        bindButtons();
        renderLocalBest();
        intelView.setText(UserPreferences.getCachedIntel(this));
        statusView.setText(UserPreferences.getLastNetworkSummary(this));
        loadOnlineRecords();
    }

    private void loadOnlineRecords() {
        List<Record> localRecords = recordDao.getLeaderBoard();
        if (localRecords.isEmpty()) {
            return;
        }
        onlineRecords.clear();
        for (int i = 0; i < localRecords.size(); i++) {
            Record r = localRecords.get(i);
            onlineRecords.add(new OnlinePilotRecord(
                    i + 1,
                    r.getPlayerName(),
                    r.getScore(),
                    r.getGameMode(),
                    "本地",
                    "本地"
            ));
        }
        adapter.notifyDataSetChanged();
    }

    @Override
    protected void onDestroy() {
        ioExecutor.shutdownNow();
        super.onDestroy();
    }

    private void bindButtons() {
        View refreshButton = findViewById(R.id.button_online_refresh_all);
        if (refreshButton != null) {
            refreshButton.setOnClickListener(v -> refreshNetworkAndIntel());
        }

        View uploadButton = findViewById(R.id.button_online_upload_best);
        if (uploadButton != null) {
            uploadButton.setOnClickListener(v -> uploadBestLocalRecord());
        }

        View diagnosticsButton = findViewById(R.id.button_online_open_diagnostics);
        if (diagnosticsButton != null) {
            diagnosticsButton.setOnClickListener(v ->
                    startActivity(new android.content.Intent(this, DiagnosticsActivity.class)));
        }
    }

    private void refreshNetworkAndIntel() {
        statusView.setText(R.string.online_status_checking);
        ioExecutor.execute(() -> {
            String statusText;
            String intelText;
            try {
                OnlineService.NetworkCheckResult result = OnlineService.checkNetworkHealth();
                intelText = OnlineService.fetchBattleIntel();
                statusText = getString(
                        R.string.online_center_status_ready,
                        result.getQuality(),
                        result.getLatencyMs(),
                        recordDao.getLeaderBoard().size()
                );
                UserPreferences.setCachedIntel(this, intelText);
                UserPreferences.setLastNetworkSummary(this, statusText);
            } catch (Exception exception) {
                intelText = UserPreferences.getCachedIntel(this);
                statusText = getString(R.string.online_status_failed, exception.getMessage());
                UserPreferences.setLastNetworkSummary(this, statusText);
            }

            String finalIntelText = intelText;
            String finalStatusText = statusText;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                statusView.setText(finalStatusText);
                intelView.setText(finalIntelText);
            });
        });
    }

    private void renderLocalBest() {
        List<Record> localRecords = recordDao.getLeaderBoard();
        if (localRecords.isEmpty()) {
            localBestView.setText(R.string.online_local_best_empty);
            return;
        }
        Record topRecord = localRecords.get(0);
        localBestView.setText(getString(
                R.string.online_local_best_template,
                topRecord.getPlayerName(),
                topRecord.getScore(),
                topRecord.getGameMode()
        ));
    }

    private void uploadBestLocalRecord() {
        List<Record> localRecords = recordDao.getLeaderBoard();
        if (localRecords.isEmpty()) {
            showToast(getString(R.string.online_upload_no_local_record));
            return;
        }
        Record topRecord = localRecords.get(0);
        statusView.setText(R.string.online_upload_in_progress);
        ioExecutor.execute(() -> {
            String statusText;
            try {
                OnlineService.UploadResult result = OnlineService.uploadRecord(topRecord);
                statusText = result.getMessage();
                UserPreferences.setLastSyncSummary(this, statusText);
            } catch (Exception exception) {
                statusText = getString(R.string.rank_auto_sync_failed, exception.getMessage());
                UserPreferences.setLastSyncSummary(this, statusText);
            }

            String finalStatusText = statusText;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                statusView.setText(finalStatusText);
                showToast(finalStatusText);
            });
        });
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private static final class OnlineAdapter extends BaseAdapter {
        private final LayoutInflater inflater;
        private final List<OnlinePilotRecord> data;

        private OnlineAdapter(Context context, List<OnlinePilotRecord> data) {
            this.inflater = LayoutInflater.from(context);
            this.data = data;
        }

        @Override
        public int getCount() {
            return data.size();
        }

        @Override
        public OnlinePilotRecord getItem(int position) {
            return data.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            ViewHolder holder;
            if (convertView == null) {
                convertView = inflater.inflate(R.layout.item_online_record, parent, false);
                holder = new ViewHolder();
                holder.rankView = convertView.findViewById(R.id.text_online_rank_place);
                holder.nameView = convertView.findViewById(R.id.text_online_rank_title);
                holder.detailView = convertView.findViewById(R.id.text_online_rank_detail);
                holder.sourceView = convertView.findViewById(R.id.text_online_rank_source);
                convertView.setTag(holder);
            } else {
                holder = (ViewHolder) convertView.getTag();
            }

            OnlinePilotRecord record = getItem(position);
            holder.rankView.setText(String.format(Locale.getDefault(), "#%d", record.getRank()));
            holder.nameView.setText(record.getPilotName());
            holder.detailView.setText(holder.detailView.getContext().getString(
                    R.string.online_rank_detail_template,
                    record.getScore(),
                    record.getGameMode(),
                    record.getRegion()
            ));
            holder.sourceView.setText(record.getSource());
            return convertView;
        }

        private static final class ViewHolder {
            private TextView rankView;
            private TextView nameView;
            private TextView detailView;
            private TextView sourceView;
        }
    }
}
