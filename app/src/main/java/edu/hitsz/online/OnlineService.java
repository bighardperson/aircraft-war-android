package edu.hitsz.online;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import edu.hitsz.record.Record;

public final class OnlineService {
    private static final String USER_AGENT = "AircraftWarAndroid/2.0";
    private static final int CONNECT_TIMEOUT_MS = 8000;
    private static final int READ_TIMEOUT_MS = 8000;
    private static final int MAX_RETRIES = 2;

    private static final String NETWORK_CHECK_URL = "https://jsonplaceholder.typicode.com/todos/1";
    private static final String INTEL_URL = "https://v1.hitokoto.cn/?c=i&encode=json";
    private static final String ONLINE_BOARD_URL = "https://jsonplaceholder.typicode.com/users";
    private static final String UPLOAD_URL = "https://jsonplaceholder.typicode.com/posts";

    private OnlineService() {
    }

    public static NetworkCheckResult checkNetworkHealth() throws IOException, JSONException {
        IOException lastException = null;
        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                return doCheckNetworkHealth();
            } catch (IOException e) {
                lastException = e;
                if (attempt < MAX_RETRIES) {
                    try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
                }
            }
        }
        throw lastException;
    }

    private static NetworkCheckResult doCheckNetworkHealth() throws IOException, JSONException {
        long start = System.currentTimeMillis();
        HttpURLConnection connection = openConnection(NETWORK_CHECK_URL, "GET");
        try {
            int responseCode = connection.getResponseCode();
            String body = readResponse(connection);
            long latency = Math.max(1L, System.currentTimeMillis() - start);
            JSONObject object = new JSONObject(body);
            String title = object.optString("title", "联机服务响应正常");
            return new NetworkCheckResult(
                    responseCode >= 200 && responseCode < 300,
                    latency,
                    OnlineDemoMapper.latencyLabel(latency),
                    "网络检测通过：" + title
            );
        } finally {
            connection.disconnect();
        }
    }

    public static String fetchBattleIntel() throws IOException, JSONException {
        IOException lastException = null;
        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                return doFetchBattleIntel();
            } catch (IOException e) {
                lastException = e;
                if (attempt < MAX_RETRIES) {
                    try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
                }
            }
        }
        throw lastException;
    }

    private static String doFetchBattleIntel() throws IOException, JSONException {
        HttpURLConnection connection = openConnection(INTEL_URL, "GET");
        try {
            int responseCode = connection.getResponseCode();
            if (responseCode < 200 || responseCode >= 300) {
                throw new IOException("战区情报接口返回异常：" + responseCode);
            }
            JSONObject object = new JSONObject(readResponse(connection));
            String intel = object.optString("hitokoto", "暂无新的战区情报");
            String source = object.optString("from", "匿名频道");
            return intel + "\n来源：" + source;
        } finally {
            connection.disconnect();
        }
    }

    public static List<OnlinePilotRecord> fetchDemoLeaderboard() throws IOException, JSONException {
        IOException lastException = null;
        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                return doFetchDemoLeaderboard();
            } catch (IOException e) {
                lastException = e;
                if (attempt < MAX_RETRIES) {
                    try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
                }
            }
        }
        throw lastException;
    }

    private static List<OnlinePilotRecord> doFetchDemoLeaderboard() throws IOException, JSONException {
        HttpURLConnection connection = openConnection(ONLINE_BOARD_URL, "GET");
        try {
            int responseCode = connection.getResponseCode();
            if (responseCode < 200 || responseCode >= 300) {
                throw new IOException("在线榜单接口返回异常：" + responseCode);
            }
            JSONArray array = new JSONArray(readResponse(connection));
            List<OnlinePilotRecord> records = new ArrayList<>();
            for (int i = 0; i < array.length(); i++) {
                JSONObject object = array.getJSONObject(i);
                String pilotName = object.optString("name", "未命名飞行员");
                JSONObject addressObject = object.optJSONObject("address");
                JSONObject companyObject = object.optJSONObject("company");
                String region = addressObject == null ? "未知战区" : addressObject.optString("city", "未知战区");
                String squad = companyObject == null ? "" : companyObject.optString("name", "");
                int id = object.optInt("id", i + 1);
                int score = OnlineDemoMapper.scoreForRemotePilot(id, pilotName, region, squad);
                records.add(new OnlinePilotRecord(
                        0,
                        pilotName,
                        score,
                        OnlineDemoMapper.modeForRemotePilot(id),
                        region,
                        "DEMO"
                ));
            }
            records.sort(Comparator.comparingInt(OnlinePilotRecord::getScore).reversed());
            List<OnlinePilotRecord> rankedRecords = new ArrayList<>();
            for (int i = 0; i < records.size(); i++) {
                OnlinePilotRecord original = records.get(i);
                rankedRecords.add(new OnlinePilotRecord(
                        i + 1,
                        original.getPilotName(),
                        original.getScore(),
                        original.getGameMode(),
                        original.getRegion(),
                        original.getSource()
                ));
            }
            return rankedRecords;
        } finally {
            connection.disconnect();
        }
    }

    public static UploadResult uploadRecord(Record record) throws IOException, JSONException {
        if (record == null) {
            throw new IllegalArgumentException("record == null");
        }
        IOException lastException = null;
        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                return doUploadRecord(record);
            } catch (IOException e) {
                lastException = e;
                if (attempt < MAX_RETRIES) {
                    try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
                }
            }
        }
        throw lastException;
    }

    private static UploadResult doUploadRecord(Record record) throws IOException, JSONException {
        HttpURLConnection connection = openConnection(UPLOAD_URL, "POST");
        connection.setDoOutput(true);
        connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        JSONObject payload = new JSONObject();
        payload.put("title", record.getPlayerName() + " · " + record.getGameMode());
        payload.put("body", "score=" + record.getScore() + "; time=" + record.getTime());
        payload.put("userId", Math.max(1, (record.getScore() % 10) + 1));
        byte[] bytes = payload.toString().getBytes(StandardCharsets.UTF_8);

        try (OutputStream outputStream = new BufferedOutputStream(connection.getOutputStream())) {
            outputStream.write(bytes);
            outputStream.flush();
        }

        try {
            int responseCode = connection.getResponseCode();
            if (responseCode < 200 || responseCode >= 300) {
                throw new IOException("在线上传接口返回异常：" + responseCode);
            }
            JSONObject responseObject = new JSONObject(readResponse(connection));
            int remoteId = responseObject.optInt("id", 0);
            return new UploadResult(true, remoteId, "演示云端已接收战绩，请求编号 #" + remoteId);
        } finally {
            connection.disconnect();
        }
    }

    private static HttpURLConnection openConnection(String urlValue, String method) throws IOException {
        URL url = new URL(urlValue);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod(method);
        connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
        connection.setReadTimeout(READ_TIMEOUT_MS);
        connection.setUseCaches(false);
        connection.setRequestProperty("Accept", "application/json");
        connection.setRequestProperty("User-Agent", USER_AGENT);
        return connection;
    }

    private static String readResponse(HttpURLConnection connection) throws IOException {
        InputStream inputStream = connection.getResponseCode() >= 400
                ? connection.getErrorStream()
                : connection.getInputStream();
        if (inputStream == null) {
            return "";
        }
        try (InputStream stream = new BufferedInputStream(inputStream);
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[1024];
            int read;
            while ((read = stream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, read);
            }
            return outputStream.toString(StandardCharsets.UTF_8.name());
        }
    }

    public static final class UploadResult {
        private final boolean success;
        private final int remoteId;
        private final String message;

        public UploadResult(boolean success, int remoteId, String message) {
            this.success = success;
            this.remoteId = remoteId;
            this.message = message;
        }

        public boolean isSuccess() {
            return success;
        }

        public int getRemoteId() {
            return remoteId;
        }

        public String getMessage() {
            return message;
        }
    }

    public static final class NetworkCheckResult {
        private final boolean success;
        private final long latencyMs;
        private final String quality;
        private final String message;

        public NetworkCheckResult(boolean success, long latencyMs, String quality, String message) {
            this.success = success;
            this.latencyMs = latencyMs;
            this.quality = quality;
            this.message = message;
        }

        public boolean isSuccess() {
            return success;
        }

        public long getLatencyMs() {
            return latencyMs;
        }

        public String getQuality() {
            return quality;
        }

        public String getMessage() {
            return message;
        }
    }
}
