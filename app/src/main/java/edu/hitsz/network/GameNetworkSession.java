package edu.hitsz.network;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * TCP network session for LAN multiplayer game synchronization.
 * Host authoritative: Host runs the full game loop, sends state to Client.
 * Client sends position/inputs, receives state from Host.
 */
public class GameNetworkSession {

    public static final int DEFAULT_PORT = 18273;

    /** Host-side session */
    public static class HostSession {
        private final ServerSocket serverSocket;
        private Socket clientSocket;
        private PrintWriter out;
        private BufferedReader in;
        private final ExecutorService executor = Executors.newSingleThreadExecutor();
        private volatile boolean running = true;

        public HostSession(int port) throws IOException {
            serverSocket = new ServerSocket(port);
        }

        /** Wait for a client to connect. Blocks until connected. */
        public boolean waitForClient(int timeoutMs) {
            try {
                serverSocket.setSoTimeout(timeoutMs);
                clientSocket = serverSocket.accept();
                clientSocket.setSoTimeout(0);
                out = new PrintWriter(clientSocket.getOutputStream(), true);
                in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));

                // Wait for join message
                String line = in.readLine();
                if (line != null && line.contains("\"type\":\"join\"")) {
                    out.println("{\"type\":\"joined\"}");
                    return true;
                }
            } catch (IOException e) {
                return false;
            }
            return false;
        }

        /** Start listening for client messages on a background thread */
        public void startClientListener(ClientMessageListener listener) {
            executor.submit(() -> {
                try {
                    String line;
                    while (running && (line = in.readLine()) != null) {
                        listener.onMessage(line);
                    }
                } catch (IOException e) {
                    running = false;
                    listener.onDisconnected();
                }
            });
        }

        /** Send game state snapshot to client */
        public void sendState(String json) {
            if (out != null && running) {
                out.println(json);
            }
        }

        public boolean isRunning() {
            return running && clientSocket != null && !clientSocket.isClosed();
        }

        public void close() {
            running = false;
            executor.shutdownNow();
            try {
                if (clientSocket != null) clientSocket.close();
                if (serverSocket != null) serverSocket.close();
            } catch (IOException ignored) {
            }
        }
    }

    /** Client-side session */
    public static class ClientSession {
        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;
        private final ExecutorService executor = Executors.newSingleThreadExecutor();
        private volatile boolean running = true;

        public boolean connect(String hostIp, int port) {
            try {
                socket = new Socket(hostIp, port);
                socket.setSoTimeout(0);
                out = new PrintWriter(socket.getOutputStream(), true);
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                // Send join message
                out.println("{\"type\":\"join\"}");

                // Wait for joined confirmation
                socket.setSoTimeout(5000);
                String line = in.readLine();
                socket.setSoTimeout(0);
                if (line != null && line.contains("\"type\":\"joined\"")) {
                    return true;
                }
            } catch (IOException e) {
                return false;
            }
            return false;
        }

        public void startServerListener(ServerMessageListener listener) {
            executor.submit(() -> {
                try {
                    String line;
                    while (running && (line = in.readLine()) != null) {
                        listener.onStateReceived(line);
                    }
                } catch (IOException e) {
                    running = false;
                    listener.onDisconnected();
                }
            });
        }

        /** Send position update to host */
        public void sendPosition(int x, int y) {
            if (out != null && running) {
                out.println("{\"type\":\"pos\",\"x\":" + x + ",\"y\":" + y + "}");
            }
        }

        /** Send bomb action to host */
        public void sendBomb() {
            if (out != null && running) {
                out.println("{\"type\":\"bomb\"}");
            }
        }

        public boolean isRunning() {
            return running && socket != null && !socket.isClosed();
        }

        public void close() {
            running = false;
            if (out != null) {
                try {
                    out.println("{\"type\":\"leave\"}");
                } catch (Exception ignored) {
                }
            }
            executor.shutdownNow();
            try {
                if (socket != null) socket.close();
            } catch (IOException ignored) {
            }
        }
    }

    /** JSON helpers for game state serialization */
    public static class StateBuilder {
        /** Build full game state JSON */
        public static String buildState(int time, int stage, int score,
                                         List<HeroState> heroes,
                                         List<EnemyState> enemies,
                                         List<BulletState> heroBullets,
                                         List<BulletState> enemyBullets,
                                         List<PropState> props) {
            try {
                JSONObject obj = new JSONObject();
                obj.put("type", "state");
                obj.put("time", time);
                obj.put("stage", stage);
                obj.put("score", score);

                JSONArray heroesArr = new JSONArray();
                for (HeroState h : heroes) {
                    heroesArr.put(h.toJson());
                }
                obj.put("heroes", heroesArr);

                JSONArray enemiesArr = new JSONArray();
                for (EnemyState e : enemies) {
                    enemiesArr.put(e.toJson());
                }
                obj.put("enemies", enemiesArr);

                JSONArray hBullets = new JSONArray();
                for (BulletState b : heroBullets) {
                    hBullets.put(b.toJson());
                }
                obj.put("heroBullets", hBullets);

                JSONArray eBullets = new JSONArray();
                for (BulletState b : enemyBullets) {
                    eBullets.put(b.toJson());
                }
                obj.put("enemyBullets", eBullets);

                JSONArray propsArr = new JSONArray();
                for (PropState p : props) {
                    propsArr.put(p.toJson());
                }
                obj.put("props", propsArr);

                return obj.toString();
            } catch (JSONException e) {
                return "{}";
            }
        }
    }

    /** Lightweight state objects */
    public static class HeroState {
        public int playerId, hp, maxHp, shield, maxShield, x, y, bomb;
        public String weapon;

        public static HeroState fromHero(edu.hitsz.aircraft.HeroAircraft hero, int playerId) {
            HeroState s = new HeroState();
            s.playerId = playerId;
            s.hp = hero.getHp();
            s.maxHp = hero.getMaxHp();
            s.shield = hero.getShield();
            s.maxShield = hero.getMaxShield();
            s.x = hero.getLocationX();
            s.y = hero.getLocationY();
            s.bomb = hero.getBombCount();
            s.weapon = hero.getCurrentWeaponName();
            return s;
        }

        JSONObject toJson() throws JSONException {
            JSONObject o = new JSONObject();
            o.put("pid", playerId);
            o.put("hp", hp);
            o.put("maxHp", maxHp);
            o.put("shield", shield);
            o.put("maxShield", maxShield);
            o.put("x", x);
            o.put("y", y);
            o.put("bomb", bomb);
            o.put("weapon", weapon);
            return o;
        }

        static HeroState fromJson(JSONObject o) throws JSONException {
            HeroState s = new HeroState();
            s.playerId = o.getInt("pid");
            s.hp = o.getInt("hp");
            s.maxHp = o.getInt("maxHp");
            s.shield = o.getInt("shield");
            s.maxShield = o.getInt("maxShield");
            s.x = o.getInt("x");
            s.y = o.getInt("y");
            s.bomb = o.getInt("bomb");
            s.weapon = o.optString("weapon", "直射");
            return s;
        }
    }

    public static class EnemyState {
        public String type;
        public int hp, maxHp, x, y;

        JSONObject toJson() throws JSONException {
            JSONObject o = new JSONObject();
            o.put("t", type);
            o.put("hp", hp);
            o.put("maxHp", maxHp);
            o.put("x", x);
            o.put("y", y);
            return o;
        }

        static EnemyState fromJson(JSONObject o) throws JSONException {
            EnemyState s = new EnemyState();
            s.type = o.getString("t");
            s.hp = o.getInt("hp");
            s.maxHp = o.getInt("maxHp");
            s.x = o.getInt("x");
            s.y = o.getInt("y");
            return s;
        }
    }

    public static class BulletState {
        public int x, y, power, speedX, speedY;
        public boolean isHero;

        JSONObject toJson() throws JSONException {
            JSONObject o = new JSONObject();
            o.put("x", x);
            o.put("y", y);
            o.put("p", power);
            o.put("sx", speedX);
            o.put("sy", speedY);
            return o;
        }

        static BulletState fromJson(JSONObject o) throws JSONException {
            BulletState s = new BulletState();
            s.x = o.getInt("x");
            s.y = o.getInt("y");
            s.power = o.getInt("p");
            s.speedX = o.getInt("sx");
            s.speedY = o.getInt("sy");
            return s;
        }
    }

    public static class PropState {
        public String type;
        public int x, y;

        JSONObject toJson() throws JSONException {
            JSONObject o = new JSONObject();
            o.put("t", type);
            o.put("x", x);
            o.put("y", y);
            return o;
        }

        static PropState fromJson(JSONObject o) throws JSONException {
            PropState s = new PropState();
            s.type = o.getString("t");
            s.x = o.getInt("x");
            s.y = o.getInt("y");
            return s;
        }
    }

    /** Callbacks */
    public interface ClientMessageListener {
        void onMessage(String json);
        void onDisconnected();
    }

    public interface ServerMessageListener {
        void onStateReceived(String json);
        void onDisconnected();
    }
}
