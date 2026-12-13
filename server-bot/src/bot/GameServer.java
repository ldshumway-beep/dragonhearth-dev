package bot;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** One game server the bot can start, watch and stop. Everything comes from bot-config.json. */
public final class GameServer {
    enum State { OFFLINE, STARTING, ONLINE, STOPPING }

    private static final Pattern MC_LIST = Pattern.compile("There are (\\d+) of a max of (\\d+) players online:?\\s*(.*)", Pattern.DOTALL);

    final String id;
    final String name;
    final File directory;
    final List<String> startCommand = new ArrayList<>();
    final String host;
    final int gamePort;
    final int rconPort;
    final String rconPassword;
    final String playersCommand;
    final List<String> stopCommands = new ArrayList<>();
    final int idleMinutes;
    final int startTimeoutMinutes;
    final String note;

    volatile State state = State.OFFLINE;
    volatile int players = -1;
    volatile int maxPlayers = -1;
    volatile String playerNames = "";
    volatile Long emptySince;
    volatile long stateSince = System.currentTimeMillis();
    volatile String requestedBy;
    volatile Process process;
    String messageId;

    GameServer(Map<String, Object> c) {
        id = Json.str(c, "id");
        name = Json.str(c, "name") != null ? Json.str(c, "name") : id;
        directory = new File(Json.str(c, "directory"));
        for (Object o : Json.arr(c.get("startCommand"))) startCommand.add(String.valueOf(o));
        host = Json.str(c, "host") != null ? Json.str(c, "host") : "127.0.0.1";
        gamePort = (int) Json.num(c, "gamePort", 25565);
        rconPort = (int) Json.num(c, "rconPort", 0);
        rconPassword = Json.str(c, "rconPassword");
        playersCommand = Json.str(c, "playersCommand") != null ? Json.str(c, "playersCommand") : "list";
        for (Object o : Json.arr(c.get("stopCommands"))) stopCommands.add(String.valueOf(o));
        idleMinutes = (int) Json.num(c, "idleMinutes", 15);
        startTimeoutMinutes = (int) Json.num(c, "startTimeoutMinutes", 15);
        note = Json.str(c, "note");
    }

    boolean hasRcon() { return rconPort > 0 && rconPassword != null && !rconPassword.isBlank(); }

    void setState(State s) {
        if (state != s) {
            state = s;
            stateSince = System.currentTimeMillis();
            Log.info(name + ": " + s);
        }
    }

    /** Starts the server. Its console output goes to bot-<id>-console.log in the bot folder. */
    void start(File botDir) throws Exception {
        ProcessBuilder pb = new ProcessBuilder(startCommand).directory(directory).redirectErrorStream(true);
        boolean windows = System.getProperty("os.name", "").toLowerCase().contains("win");
        pb.redirectInput(new File(windows ? "NUL" : "/dev/null"));
        pb.redirectOutput(ProcessBuilder.Redirect.appendTo(new File(botDir, "console-" + id + ".log")));
        process = pb.start();
        players = -1;
        emptySince = null;
        setState(State.STARTING);
    }

    void stop() throws Exception {
        if (!hasRcon()) throw new IllegalStateException("no RCON configured for " + name);
        for (String cmd : stopCommands) {
            Rcon.command(host, rconPort, rconPassword, cmd);
            Thread.sleep(500);
        }
        setState(State.STOPPING);
    }

    /** Result of one status check, for the bot to react to. */
    enum Event { NONE, BECAME_ONLINE, FAILED_TO_START, STOPPED, IDLE_STOP }

    Event poll() {
        long now = System.currentTimeMillis();
        boolean up = Rcon.portOpen(host, gamePort);
        boolean rconOk = false;
        if (up && hasRcon()) {
            try {
                String out = Rcon.command(host, rconPort, rconPassword, playersCommand);
                Matcher m = MC_LIST.matcher(out.trim());
                if (m.find()) {
                    players = Integer.parseInt(m.group(1));
                    maxPlayers = Integer.parseInt(m.group(2));
                    playerNames = m.group(3).trim();
                }
                rconOk = true;
            } catch (Exception e) {
                // still starting up, or RCON is off
            }
        }
        boolean ready = up && (rconOk || !hasRcon());

        switch (state) {
            case STARTING:
                if (ready) {
                    setState(State.ONLINE);
                    emptySince = players == 0 ? now : null;
                    return Event.BECAME_ONLINE;
                }
                Process p = process;
                boolean died = p != null && !p.isAlive() && !up;
                if (died || now - stateSince > startTimeoutMinutes * 60_000L) {
                    setState(State.OFFLINE);
                    return Event.FAILED_TO_START;
                }
                return Event.NONE;
            case STOPPING:
                if (!up) {
                    setState(State.OFFLINE);
                    players = -1;
                    return Event.STOPPED;
                }
                if (now - stateSince > 5 * 60_000L) setState(State.ONLINE); // stop didn't take
                return Event.NONE;
            case OFFLINE:
                if (ready) { // started by hand
                    setState(State.ONLINE);
                    emptySince = players == 0 ? now : null;
                }
                return Event.NONE;
            case ONLINE:
            default:
                if (!up) {
                    setState(State.OFFLINE);
                    players = -1;
                    return Event.STOPPED;
                }
                if (rconOk && idleMinutes > 0) {
                    if (players > 0) {
                        emptySince = null;
                    } else if (players == 0) {
                        if (emptySince == null) emptySince = now;
                        if (now - emptySince >= idleMinutes * 60_000L) return Event.IDLE_STOP;
                    }
                }
                return Event.NONE;
        }
    }
}
