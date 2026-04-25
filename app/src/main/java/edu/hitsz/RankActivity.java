package edu.hitsz;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import edu.hitsz.record.DAO;
import edu.hitsz.record.Record;
import edu.hitsz.record.RecordSQLiteImpl;
import edu.hitsz.settings.UserPreferences;

public class RankActivity extends AppCompatActivity {
    private DAO recordDao;
    private final List<Record> records = new ArrayList<>();
    private RankAdapter adapter;
    private TextView summaryView;
    private TextView syncSummaryView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rank);
        setTitle(R.string.rank_title);

        summaryView = findViewById(R.id.text_rank_summary);
        syncSummaryView = findViewById(R.id.text_rank_sync_summary);
        ListView rankListView = findViewById(R.id.list_rank);
        TextView emptyView = findViewById(R.id.text_rank_empty);
        bindButtons();

        recordDao = new RecordSQLiteImpl(getApplicationContext());
        adapter = new RankAdapter(this, records, this::confirmDeleteRecord);
        rankListView.setAdapter(adapter);
        rankListView.setEmptyView(emptyView);

        loadRankRecords();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRankRecords();
    }

    private void loadRankRecords() {
        records.clear();
        records.addAll(recordDao.getLeaderBoard());
        adapter.notifyDataSetChanged();
        if (records.isEmpty()) {
            summaryView.setText(R.string.rank_summary_empty);
        } else {
            Record topRecord = records.get(0);
            summaryView.setText(getString(
                    R.string.rank_summary_with_best,
                    records.size(),
                    topRecord.getPlayerName(),
                    topRecord.getScore()
            ));
        }
        if (syncSummaryView != null) {
            syncSummaryView.setText(getString(
                    R.string.rank_sync_summary,
                    UserPreferences.getLastSyncSummary(this)
            ));
        }
    }

    private void confirmDeleteRecord(Record record) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.rank_delete_confirm_title)
                .setMessage(getString(R.string.rank_delete_confirm_message, record.getPlayerName(), record.getScore()))
                .setPositiveButton(R.string.rank_delete, (dialog, which) -> deleteRecord(record))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void deleteRecord(Record record) {
        int deleteCount = recordDao.doDelete(record);
        if (deleteCount > 0) {
            showToast(getString(R.string.rank_delete_success, record.getPlayerName()));
            loadRankRecords();
        } else {
            showToast(getString(R.string.rank_delete_failed, record.getPlayerName()));
        }
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void bindButtons() {
        View refreshButton = findViewById(R.id.button_rank_refresh);
        if (refreshButton != null) {
            refreshButton.setOnClickListener(v -> loadRankRecords());
        }

        View onlineButton = findViewById(R.id.button_rank_open_online);
        if (onlineButton != null) {
            onlineButton.setOnClickListener(v -> startActivity(new Intent(this, OnlineActivity.class)));
        }
    }

    private interface DeleteAction {
        void onDelete(Record record);
    }

    private static final class RankAdapter extends BaseAdapter {
        private final LayoutInflater inflater;
        private final List<Record> data;
        private final DeleteAction deleteAction;

        private RankAdapter(Context context, List<Record> data, DeleteAction deleteAction) {
            this.inflater = LayoutInflater.from(context);
            this.data = data;
            this.deleteAction = deleteAction;
        }

        @Override
        public int getCount() {
            return data.size();
        }

        @Override
        public Record getItem(int position) {
            return data.get(position);
        }

        @Override
        public long getItemId(int position) {
            return getItem(position).getId();
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            ViewHolder holder;
            if (convertView == null) {
                convertView = inflater.inflate(R.layout.item_rank_record, parent, false);
                holder = new ViewHolder();
                holder.placeView = convertView.findViewById(R.id.text_rank_place);
                holder.titleView = convertView.findViewById(R.id.text_rank_title);
                holder.detailView = convertView.findViewById(R.id.text_rank_detail);
                holder.deleteButton = convertView.findViewById(R.id.button_delete_record);
                convertView.setTag(holder);
            } else {
                holder = (ViewHolder) convertView.getTag();
            }

            Record record = getItem(position);
            holder.placeView.setText(String.format(Locale.getDefault(), "#%d", record.getPlace()));
            holder.titleView.setText(
                    holder.titleView.getContext().getString(
                            R.string.rank_row_title,
                            record.getPlayerName(),
                            record.getGameMode()
                    )
            );
            holder.detailView.setText(
                    holder.detailView.getContext().getString(
                            R.string.rank_row_detail,
                            record.getScore(),
                            record.getTime()
                    )
            );
            holder.deleteButton.setFocusable(false);
            holder.deleteButton.setOnClickListener(v -> deleteAction.onDelete(record));
            return convertView;
        }

        private static final class ViewHolder {
            private TextView placeView;
            private TextView titleView;
            private TextView detailView;
            private Button deleteButton;
        }
    }
}
