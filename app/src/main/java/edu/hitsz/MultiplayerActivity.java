package edu.hitsz;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;

import edu.hitsz.application.Game;
import edu.hitsz.application.Main;
import edu.hitsz.difficulty_setting.AbstractDifficulty;
import edu.hitsz.difficulty_setting.NormalDifficulty;
import edu.hitsz.network.GameNetworkSession;
import edu.hitsz.network.NsdService;

public class MultiplayerActivity extends AppCompatActivity {

    private static final String EXTRA_IS_HOST = "edu.hitsz.extra.IS_HOST";
    private static final String EXTRA_ROOM_CODE = "edu.hitsz.extra.ROOM_CODE";
    private static final String EXTRA_HOST_IP = "edu.hitsz.extra.HOST_IP";
    private static final String EXTRA_HOST_PORT = "edu.hitsz.extra.HOST_PORT";

    private NsdService nsdService;

    // UI elements
    private View hostWaitingLayout;
    private View joinLayout;
    private TextView hostRoomCodeText;
    private TextView hostWaitingText;
    private TextView joinStatusText;
    private ListView roomListView;
    private ArrayAdapter<String> roomAdapter;
    private MaterialButton buttonHost, buttonJoin, buttonCancelHost, buttonCancelJoin;

    private final ArrayList<String> roomDisplayNames = new ArrayList<>();
    private final ArrayList<RoomInfo> discoveredRooms = new ArrayList<>();
    private int hostPort = GameNetworkSession.DEFAULT_PORT;
    private String myRoomCode = "";

    private GameNetworkSession.HostSession hostSession;
    private GameNetworkSession.ClientSession clientSession;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.activity_multiplayer);

        nsdService = new NsdService(this);
        initViews();
        showMainMenu();
    }

    private void initViews() {
        hostWaitingLayout = findViewById(R.id.host_waiting_layout);
        joinLayout = findViewById(R.id.join_layout);
        hostRoomCodeText = findViewById(R.id.host_room_code);
        hostWaitingText = findViewById(R.id.host_waiting_text);
        joinStatusText = findViewById(R.id.join_status);
        roomListView = findViewById(R.id.room_list);

        buttonHost = findViewById(R.id.button_host);
        buttonJoin = findViewById(R.id.button_join);
        buttonCancelHost = findViewById(R.id.button_cancel_host);
        buttonCancelJoin = findViewById(R.id.button_cancel_join);

        roomAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, roomDisplayNames);
        roomListView.setAdapter(roomAdapter);

        buttonHost.setOnClickListener(v -> startHosting());
        buttonJoin.setOnClickListener(v -> startJoining());
        buttonCancelHost.setOnClickListener(v -> cancelHosting());
        buttonCancelJoin.setOnClickListener(v -> cancelJoining());

        roomListView.setOnItemClickListener((parent, view, position, id) -> {
            if (position < discoveredRooms.size()) {
                RoomInfo room = discoveredRooms.get(position);
                connectToHost(room.hostIp, room.port, room.roomCode);
            }
        });
    }

    private void showMainMenu() {
        buttonHost.setVisibility(View.VISIBLE);
        buttonJoin.setVisibility(View.VISIBLE);
        hostWaitingLayout.setVisibility(View.GONE);
        joinLayout.setVisibility(View.GONE);
    }

    private void startHosting() {
        buttonHost.setVisibility(View.GONE);
        buttonJoin.setVisibility(View.GONE);
        hostWaitingLayout.setVisibility(View.VISIBLE);

        // Generate 4-digit room code
        myRoomCode = String.format("%04d", new Random().nextInt(10000));
        hostRoomCodeText.setText(myRoomCode);
        hostWaitingText.setText(R.string.host_waiting_text);

        // Start host session on a background thread
        new Thread(() -> {
            try {
                hostSession = new GameNetworkSession.HostSession(hostPort);

                // Register NSD service
                runOnUiThread(() -> nsdService.registerService(myRoomCode, hostPort, new NsdService.RegistrationListener() {
                    @Override
                    public void onServiceRegistered(int port) {
                        mainHandler.post(() ->
                                hostWaitingText.setText("等待其他设备加入..."));
                    }

                    @Override
                    public void onRegistrationFailed(String error) {
                        mainHandler.post(() -> {
                            hostWaitingText.setText("房间注册失败: " + error);
                            cancelHosting();
                        });
                    }
                }));

                // Wait for client
                boolean connected = hostSession.waitForClient(120000); // 2 min timeout
                if (connected) {
                    mainHandler.post(() -> {
                        hostWaitingText.setText("连接成功！正在进入游戏...");
                        Toast.makeText(MultiplayerActivity.this, "玩家2 已加入!", Toast.LENGTH_SHORT).show();
                        launchGame(true, myRoomCode);
                    });
                } else {
                    mainHandler.post(() -> {
                        hostWaitingText.setText("等待超时，请重新开始");
                    });
                }
            } catch (IOException e) {
                mainHandler.post(() -> {
                    hostWaitingText.setText("创建房间失败: " + e.getMessage());
                    cancelHosting();
                });
            }
        }, "mp-host").start();
    }

    private void cancelHosting() {
        if (hostSession != null) {
            hostSession.close();
            hostSession = null;
        }
        nsdService.unregisterService();
        showMainMenu();
    }

    private void startJoining() {
        buttonHost.setVisibility(View.GONE);
        buttonJoin.setVisibility(View.GONE);
        joinLayout.setVisibility(View.VISIBLE);
        joinStatusText.setText(R.string.join_scanning);

        discoveredRooms.clear();
        roomDisplayNames.clear();
        roomAdapter.notifyDataSetChanged();

        nsdService.startDiscovery(new NsdService.DiscoveryListener() {
            @Override
            public void onRoomDiscovered(String roomCode, String hostIp, int port) {
                mainHandler.post(() -> {
                    // Avoid duplicates
                    for (RoomInfo existing : discoveredRooms) {
                        if (existing.roomCode.equals(roomCode)) return;
                    }
                    discoveredRooms.add(new RoomInfo(roomCode, hostIp, port));
                    roomDisplayNames.add("房间 " + roomCode + " (" + hostIp + ")");
                    roomAdapter.notifyDataSetChanged();
                    joinStatusText.setText("发现 " + discoveredRooms.size() + " 个房间");
                });
            }

            @Override
            public void onDiscoveryStopped() {
            }
        });
    }

    private void cancelJoining() {
        nsdService.stopDiscovery();
        showMainMenu();
    }

    private void connectToHost(String hostIp, int port, String roomCode) {
        nsdService.stopDiscovery();
        joinStatusText.setText("正在连接房间 " + roomCode + "...");

        new Thread(() -> {
            clientSession = new GameNetworkSession.ClientSession();
            boolean connected = clientSession.connect(hostIp, port);
            mainHandler.post(() -> {
                if (connected) {
                    joinStatusText.setText("连接成功！正在进入游戏...");
                    Toast.makeText(MultiplayerActivity.this, "已加入房间 " + roomCode, Toast.LENGTH_SHORT).show();
                    launchGame(false, roomCode);
                } else {
                    joinStatusText.setText("连接失败，请重试");
                    clientSession = null;
                }
            });
        }, "mp-join").start();
    }

    private void launchGame(boolean isHost, String roomCode) {
        Intent intent = new Intent(this, GameActivity.class);
        intent.putExtra(GameActivity.EXTRA_MULTIPLAYER, true);
        intent.putExtra(GameActivity.EXTRA_IS_HOST, isHost);
        intent.putExtra(GameActivity.EXTRA_ROOM_CODE, roomCode);
        // Use normal difficulty as default for multiplayer
        intent.putExtra(GameActivity.EXTRA_DIFFICULTY, GameActivity.DIFFICULTY_NORMAL);
        intent.putExtra(GameActivity.EXTRA_SOUND_ENABLED, true);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        if (hostSession != null) {
            hostSession.close();
        }
        if (clientSession != null) {
            clientSession.close();
        }
        nsdService.unregisterService();
        nsdService.stopDiscovery();
        super.onDestroy();
    }

    private static class RoomInfo {
        final String roomCode, hostIp;
        final int port;

        RoomInfo(String roomCode, String hostIp, int port) {
            this.roomCode = roomCode;
            this.hostIp = hostIp;
            this.port = port;
        }
    }
}
