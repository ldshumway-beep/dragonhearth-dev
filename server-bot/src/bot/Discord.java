package bot;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.WebSocket;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;

/** Discord REST calls plus a small gateway (websocket) client with heartbeats and reconnects. */
public final class Discord {
    private static final String API = "https://discord.com/api/v10";
    /** GUILDS (1) + GUILD_MESSAGE_REACTIONS (1 << 10). Neither is a privileged intent. */
    private static final int INTENTS = 1 | (1 << 10);

    private final String token;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();
    private final ScheduledExecutorService timer = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "discord-heartbeat");
        t.setDaemon(true);
        return t;
    });
    private final BiConsumer<String, Map<String, Object>> onEvent;

    private volatile WebSocket socket;
    private volatile Long sequence;
    private volatile ScheduledFuture<?> heartbeat;
    private volatile boolean acked = true;
    private volatile long connectedAt;
    /** Bumped whenever a connection is abandoned, so callbacks from old sockets are ignored. */
    private volatile int generation;

    public Discord(String token, BiConsumer<String, Map<String, Object>> onEvent) {
        this.token = token;
        this.onEvent = onEvent;
    }

    // ---------------------------------------------------------------- REST

    public Object rest(String method, String path, Object body) throws Exception {
        for (int attempt = 0; attempt < 5; attempt++) {
            HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(API + path))
                    .timeout(Duration.ofSeconds(20))
                    .header("Authorization", "Bot " + token)
                    .header("User-Agent", "DiscordBot (https://github.com/ldshumway-beep/dragonhearth-pack, 1.0)");
            if (body != null) {
                b.header("Content-Type", "application/json")
                        .method(method, HttpRequest.BodyPublishers.ofString(Json.write(body), StandardCharsets.UTF_8));
            } else {
                b.method(method, HttpRequest.BodyPublishers.noBody());
            }
            HttpResponse<String> r = http.send(b.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (r.statusCode() == 429) {
                double wait = 1.0;
                try {
                    wait = ((Number) Json.obj(Json.parse(r.body())).get("retry_after")).doubleValue();
                } catch (Exception ignored) {
                }
                Thread.sleep((long) (wait * 1000) + 250);
                continue;
            }
            if (r.statusCode() >= 400) {
                throw new DiscordException(r.statusCode(), method + " " + path + " -> " + r.statusCode() + " " + r.body());
            }
            String text = r.body();
            return text == null || text.isBlank() ? null : Json.parse(text);
        }
        throw new DiscordException(429, method + " " + path + " kept getting rate limited");
    }

    public static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8).replace("+", "%20");
    }

    public static final class DiscordException extends Exception {
        public final int status;

        DiscordException(int status, String message) {
            super(message);
            this.status = status;
        }
    }

    // ---------------------------------------------------------------- gateway

    public void connect() {
        try {
            Map<String, Object> info = Json.obj(rest("GET", "/gateway/bot", null));
            String url = Json.str(info, "url") + "/?v=10&encoding=json";
            acked = true;
            connectedAt = System.currentTimeMillis();
            int gen = ++generation;
            http.newWebSocketBuilder()
                    .connectTimeout(Duration.ofSeconds(20))
                    .buildAsync(URI.create(url), new Listener(gen))
                    .whenComplete((ws, err) -> {
                        if (err != null && gen == generation) {
                            Log.warn("Gateway connect failed: " + err);
                            generation++;
                            reconnectLater(15);
                        }
                    });
        } catch (Exception e) {
            Log.warn("Gateway lookup failed: " + e.getMessage());
            reconnectLater(30);
        }
    }

    private void reconnectLater(int seconds) {
        stopHeartbeat();
        timer.schedule(this::connect, seconds, TimeUnit.SECONDS);
    }

    private void stopHeartbeat() {
        ScheduledFuture<?> h = heartbeat;
        if (h != null) h.cancel(false);
        heartbeat = null;
    }

    private void send(Object payload) {
        WebSocket ws = socket;
        if (ws != null) {
            ws.sendText(Json.write(payload), true);
        }
    }

    private void identify() {
        send(Json.map("op", 2, "d", Json.map(
                "token", token,
                "intents", INTENTS,
                "properties", Json.map("os", "windows", "browser", "dragonhearth-server-bot", "device", "dragonhearth-server-bot"))));
    }

    private void handle(String text) {
        Map<String, Object> msg = Json.obj(Json.parse(text));
        long op = Json.num(msg, "op", -1);
        if (msg.get("s") instanceof Number) sequence = ((Number) msg.get("s")).longValue();
        switch ((int) op) {
            case 10: { // hello
                long interval = Json.num(Json.obj(msg.get("d")), "heartbeat_interval", 41250);
                stopHeartbeat();
                heartbeat = timer.scheduleAtFixedRate(() -> {
                    if (!acked) {
                        Log.warn("Gateway heartbeat not acknowledged, reconnecting");
                        closeAndReconnect();
                        return;
                    }
                    acked = false;
                    send(Json.map("op", 1, "d", sequence));
                }, (long) (interval * Math.random()), interval, TimeUnit.MILLISECONDS);
                identify();
                break;
            }
            case 11: acked = true; break; // heartbeat ack
            case 1: send(Json.map("op", 1, "d", sequence)); break; // heartbeat request
            case 7: // reconnect
            case 9: // invalid session
                Log.info("Gateway asked to reconnect (op " + op + ")");
                closeAndReconnect();
                break;
            case 0:
                String type = Json.str(msg, "t");
                try {
                    onEvent.accept(type, Json.obj(msg.get("d")));
                } catch (Exception e) {
                    Log.warn("Error handling " + type + ": " + e);
                }
                break;
            default:
                break;
        }
    }

    private void closeAndReconnect() {
        generation++;
        WebSocket ws = socket;
        socket = null;
        if (ws != null) {
            try {
                ws.abort();
            } catch (Exception ignored) {
            }
        }
        sequence = null;
        reconnectLater(5);
    }

    private final class Listener implements WebSocket.Listener {
        private final StringBuilder buffer = new StringBuilder();
        private final int gen;

        Listener(int gen) { this.gen = gen; }

        @Override
        public void onOpen(WebSocket ws) {
            if (gen != generation) {
                ws.abort();
                return;
            }
            socket = ws;
            Log.info("Connected to Discord");
            ws.request(1);
        }

        @Override
        public CompletionStage<?> onText(WebSocket ws, CharSequence data, boolean last) {
            buffer.append(data);
            if (last && gen != generation) {
                buffer.setLength(0);
            } else if (last) {
                String text = buffer.toString();
                buffer.setLength(0);
                try {
                    handle(text);
                } catch (Exception e) {
                    Log.warn("Bad gateway message: " + e);
                }
            }
            ws.request(1);
            return null;
        }

        @Override
        public CompletionStage<?> onClose(WebSocket ws, int code, String reason) {
            Log.warn("Discord connection closed (" + code + " " + reason + ")");
            if (code == 4004) {
                Log.warn("Discord says the bot token is wrong. Fix \"token\" in bot-config.json and restart the bot.");
                return CompletableFuture.completedFuture(null);
            }
            if (code == 4014) {
                Log.warn("Discord refused the requested intents.");
            }
            if (gen == generation) {
                generation++;
                socket = null;
                reconnectLater(System.currentTimeMillis() - connectedAt < 60_000 ? 30 : 5);
            }
            return CompletableFuture.completedFuture(null);
        }

        @Override
        public void onError(WebSocket ws, Throwable error) {
            Log.warn("Discord connection error: " + error);
            if (gen == generation) {
                generation++;
                socket = null;
                reconnectLater(15);
            }
        }
    }
}
