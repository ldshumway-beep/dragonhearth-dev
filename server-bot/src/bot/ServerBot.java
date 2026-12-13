package bot;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Discord bot that starts and stops game servers on this PC.
 *  - One control message per server in the control channel: react to start or stop it.
 *  - Servers stop themselves after a while with nobody online.
 *  - /modvote add|remove posts a Discord poll about changing the mod pack.
 * Settings: bot-config.json next to this jar. Log: bot.log.
 */
public final class ServerBot {
    static final String START = "✅";        // green check mark
    static final String STOP = "🛑";   // stop sign

    private final File dir;
    private final Map<String, Object> config;
    private final List<GameServer> servers = new ArrayList<>();
    private final Discord discord;
    private final ScheduledExecutorService work = Executors.newSingleThreadScheduledExecutor(r -> new Thread(r, "bot-work"));
    private final Map<String, String> lastText = new ConcurrentHashMap<>();

    private volatile String botUserId;
    private volatile String applicationId;
    private volatile String guildId;
    private volatile String channelId;
    private volatile String roleId;
    private volatile boolean polling;

    public static void main(String[] args) throws Exception {
        File dir = new File(ServerBot.class.getProtectionDomain().getCodeSource().getLocation().toURI()).getParentFile();
        if (args.length > 0) dir = new File(args[0]);
        Log.init(dir);
        java.nio.channels.FileChannel lock = java.nio.channels.FileChannel.open(new File(dir, "bot.lock").toPath(),
                java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.WRITE);
        if (lock.tryLock() == null) {
            Log.warn("The bot is already running (only one copy can run at a time).");
            System.exit(0);
        }
        File cfg = new File(dir, "bot-config.json");
        if (!cfg.exists()) {
            Log.warn("Missing " + cfg);
            return;
        }
        Map<String, Object> config = Json.obj(Json.parse(Files.readString(cfg.toPath(), StandardCharsets.UTF_8)));
        String token = Json.str(config, "token");
        if (token == null || token.isBlank() || token.startsWith("PASTE")) {
            Log.warn("Put the bot token in bot-config.json (\"token\") and start the bot again.");
            return;
        }
        new ServerBot(dir, config).run();
    }

    ServerBot(File dir, Map<String, Object> config) {
        this.dir = dir;
        this.config = config;
        for (Object o : Json.arr(config.get("servers"))) servers.add(new GameServer(Json.obj(o)));
        discord = new Discord(Json.str(config, "token"), (type, d) -> work.execute(() -> onEvent(type, d)));
        Map<String, Object> state = loadState();
        for (GameServer s : servers) s.messageId = Json.str(Json.obj(state.get("messages")), s.id);
    }

    void run() {
        Log.info("Starting the bot with " + servers.size() + " server(s)");
        discord.connect();
        work.scheduleWithFixedDelay(this::pollAll, 5, 10, TimeUnit.SECONDS);
    }

    // ------------------------------------------------------------ Discord events

    private void onEvent(String type, Map<String, Object> d) {
        try {
            switch (type) {
                case "READY":
                    botUserId = Json.str(Json.obj(d.get("user")), "id");
                    applicationId = Json.str(Json.obj(d.get("application")), "id");
                    Log.info("Logged in as " + Json.str(Json.obj(d.get("user")), "username"));
                    break;
                case "GUILD_CREATE":
                    onGuild(d);
                    break;
                case "MESSAGE_REACTION_ADD":
                    onReaction(d);
                    break;
                case "INTERACTION_CREATE":
                    onInteraction(d);
                    break;
                default:
                    break;
            }
        } catch (Exception e) {
            Log.warn("Problem handling " + type + ": " + e.getMessage());
        }
    }

    private void onGuild(Map<String, Object> g) throws Exception {
        String wanted = Json.str(config, "guildName");
        if (guildId != null && !guildId.equals(Json.str(g, "id"))) return;
        if (guildId == null && wanted != null && !wanted.isBlank() && !wanted.equalsIgnoreCase(Json.str(g, "name"))) return;
        guildId = Json.str(g, "id");

        String channelName = Json.str(config, "controlChannel");
        channelId = null;
        for (Object o : Json.arr(g.get("channels"))) {
            Map<String, Object> c = Json.obj(o);
            if (Json.num(c, "type", -1) == 0 && channelName != null && channelName.equalsIgnoreCase(Json.str(c, "name"))) {
                channelId = Json.str(c, "id");
            }
        }
        String roleName = Json.str(config, "starterRole");
        roleId = null;
        if (roleName != null && !roleName.isBlank()) {
            for (Object o : Json.arr(g.get("roles"))) {
                Map<String, Object> r = Json.obj(o);
                if (roleName.equalsIgnoreCase(Json.str(r, "name"))) roleId = Json.str(r, "id");
            }
            if (roleId == null) Log.warn("No role named '" + roleName + "' in " + Json.str(g, "name") + "; nobody can start servers until it exists.");
        }
        if (channelId == null) {
            Log.warn("No text channel named '" + channelName + "' in " + Json.str(g, "name") + ".");
            return;
        }
        Log.info("Using server '" + Json.str(g, "name") + "', channel #" + channelName);
        for (GameServer s : servers) setUpControlMessage(s);
        registerCommands();
        polling = true;
        pollAll();
    }

    private void setUpControlMessage(GameServer s) throws Exception {
        if (s.messageId != null) {
            try {
                discord.rest("GET", "/channels/" + channelId + "/messages/" + s.messageId, null);
            } catch (Discord.DiscordException e) {
                if (e.status == 404) s.messageId = null; else throw e;
            }
        }
        if (s.messageId == null) {
            Map<String, Object> m = Json.obj(discord.rest("POST", "/channels/" + channelId + "/messages",
                    Json.map("content", controlText(s), "allowed_mentions", Json.map("parse", Json.list()))));
            s.messageId = Json.str(m, "id");
            lastText.put(s.id, controlText(s));
            saveState();
        }
        // clear reactions left while the bot was off, then add the bot's own two
        for (String emoji : new String[] {START, STOP}) {
            String path = "/channels/" + channelId + "/messages/" + s.messageId + "/reactions/" + Discord.enc(emoji);
            try {
                discord.rest("DELETE", path, null);
            } catch (Discord.DiscordException e) {
                if (e.status != 404) Log.warn("Couldn't clear reactions (does the bot have Manage Messages?): " + e.getMessage());
            }
            discord.rest("PUT", path + "/@me", null);
            Thread.sleep(300);
        }
    }

    private void onReaction(Map<String, Object> d) throws Exception {
        String userId = Json.str(d, "user_id");
        if (userId == null || userId.equals(botUserId)) return;
        String messageId = Json.str(d, "message_id");
        GameServer s = null;
        for (GameServer x : servers) if (messageId.equals(x.messageId)) s = x;
        if (s == null) return;
        String emoji = Json.str(Json.obj(d.get("emoji")), "name");
        try {
            discord.rest("DELETE", "/channels/" + channelId + "/messages/" + messageId + "/reactions/"
                    + Discord.enc(emoji) + "/" + userId, null);
        } catch (Exception e) {
            Log.warn("Couldn't remove a reaction: " + e.getMessage());
        }
        if (!START.equals(emoji) && !STOP.equals(emoji)) return;

        if (!allowed(Json.obj(d.get("member")))) {
            tempMessage("<@" + userId + "> you need the **" + Json.str(config, "starterRole") + "** role to start or stop servers.", 30);
            return;
        }
        if (START.equals(emoji)) {
            switch (s.state) {
                case ONLINE: tempMessage("<@" + userId + "> **" + s.name + "** is already running.", 30); return;
                case STARTING: tempMessage("<@" + userId + "> **" + s.name + "** is already starting, hang on.", 30); return;
                case STOPPING: tempMessage("<@" + userId + "> **" + s.name + "** is shutting down. Try again in a minute.", 30); return;
                default: break;
            }
            if (Rcon.portOpen(s.host, s.gamePort)) {
                tempMessage("<@" + userId + "> **" + s.name + "** is already running.", 30);
                return;
            }
            s.requestedBy = userId;
            s.start(dir);
            Log.info(s.name + " start requested by " + userId);
        } else {
            if (s.state != GameServer.State.ONLINE) {
                tempMessage("<@" + userId + "> **" + s.name + "** isn't running.", 30);
                return;
            }
            if (s.players > 0) {
                tempMessage("<@" + userId + "> people are still playing on **" + s.name + "**, so I won't stop it. "
                        + "It stops by itself once everyone has left.", 45);
                return;
            }
            s.stop();
            Log.info(s.name + " stop requested by " + userId);
        }
        updateMessage(s);
    }

    private boolean allowed(Map<String, Object> member) {
        String roleName = Json.str(config, "starterRole");
        if (roleName == null || roleName.isBlank()) return true;
        if (roleId == null || member == null) return false;
        for (Object r : Json.arr(member.get("roles"))) if (roleId.equals(String.valueOf(r))) return true;
        return false;
    }

    // ------------------------------------------------------------ status polling

    private void pollAll() {
        if (!polling) return;
        for (GameServer s : servers) {
            try {
                GameServer.Event e = s.poll();
                switch (e) {
                    case BECAME_ONLINE:
                        if (s.requestedBy != null) {
                            tempMessage("**" + s.name + "** is up! <@" + s.requestedBy + ">", 30 * 60);
                            s.requestedBy = null;
                        }
                        break;
                    case FAILED_TO_START:
                        tempMessage("**" + s.name + "** didn't come up. "
                                + (s.requestedBy != null ? "<@" + s.requestedBy + "> " : "")
                                + "Check the server PC (console-" + s.id + ".log in the bot folder).", 60 * 60);
                        s.requestedBy = null;
                        break;
                    case IDLE_STOP:
                        Log.info(s.name + ": nobody online for " + s.idleMinutes + " minutes, stopping");
                        s.stop();
                        break;
                    default:
                        break;
                }
                updateMessage(s);
            } catch (Exception ex) {
                Log.warn(s.name + ": " + ex.getMessage());
            }
        }
    }

    private void updateMessage(GameServer s) throws Exception {
        if (channelId == null || s.messageId == null) return;
        String text = controlText(s);
        if (text.equals(lastText.get(s.id))) return;
        try {
            discord.rest("PATCH", "/channels/" + channelId + "/messages/" + s.messageId,
                    Json.map("content", text, "allowed_mentions", Json.map("parse", Json.list())));
            lastText.put(s.id, text);
        } catch (Discord.DiscordException e) {
            if (e.status == 404) { // someone deleted it
                s.messageId = null;
                setUpControlMessage(s);
            } else {
                throw e;
            }
        }
    }

    private String controlText(GameServer s) {
        StringBuilder b = new StringBuilder("**").append(s.name).append("**  ");
        switch (s.state) {
            case STARTING:
                b.append("🟡 Starting…");
                if (s.requestedBy != null) b.append(" (started by <@").append(s.requestedBy).append(">)");
                b.append(" Usually takes a few minutes.");
                break;
            case ONLINE:
                b.append("🟢 Online");
                if (s.players >= 0) {
                    b.append(" (").append(s.players).append("/").append(s.maxPlayers).append(")");
                    if (!s.playerNames.isEmpty()) b.append(": ").append(s.playerNames);
                }
                if (s.players == 0 && s.emptySince != null && s.idleMinutes > 0) {
                    long left = s.idleMinutes - (System.currentTimeMillis() - s.emptySince) / 60_000L;
                    b.append("\nNobody's on. Shuts down in about ").append(Math.max(1, left)).append(" min.");
                }
                break;
            case STOPPING:
                b.append("🟠 Shutting down…");
                break;
            default:
                b.append("⚫ Offline");
        }
        b.append("\n-# React ").append(START).append(" to start it, ").append(STOP).append(" to stop it (only when nobody's on).");
        if (s.idleMinutes > 0) b.append(" It stops by itself after ").append(s.idleMinutes).append(" minutes with nobody online.");
        if (s.note != null && !s.note.isBlank()) b.append("\n-# ").append(s.note);
        return b.toString();
    }

    private void tempMessage(String content, int deleteAfterSeconds) {
        if (channelId == null) return;
        try {
            Map<String, Object> m = Json.obj(discord.rest("POST", "/channels/" + channelId + "/messages",
                    Json.map("content", content, "allowed_mentions", Json.map("parse", Json.list("users")))));
            String id = Json.str(m, "id");
            work.schedule(() -> {
                try {
                    discord.rest("DELETE", "/channels/" + channelId + "/messages/" + id, null);
                } catch (Exception ignored) {
                }
            }, deleteAfterSeconds, TimeUnit.SECONDS);
        } catch (Exception e) {
            Log.warn("Couldn't post a message: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------ /modvote

    private Map<String, Object> modVote() { return Json.obj(config.get("modVote")); }

    private void registerCommands() throws Exception {
        if (applicationId == null || guildId == null) return;
        List<Object> commands = new ArrayList<>();
        if (Json.bool(modVote(), "enabled", true)) {
            Map<String, Object> name = Json.map("type", 3, "name", "mod", "description", "Mod name", "required", true, "max_length", 80);
            Map<String, Object> link = Json.map("type", 3, "name", "link", "description", "Link to the mod page (optional)", "required", false, "max_length", 200);
            Map<String, Object> why = Json.map("type", 3, "name", "why", "description", "Why? (optional)", "required", false, "max_length", 300);
            commands.add(Json.map(
                    "name", "modvote",
                    "description", "Start a vote to add or remove a mod",
                    "options", Json.list(
                            Json.map("type", 1, "name", "add", "description", "Vote on adding a mod",
                                    "options", Json.list(name, link, why)),
                            Json.map("type", 1, "name", "remove", "description", "Vote on removing a mod",
                                    "options", Json.list(name, why)))));
        }
        discord.rest("PUT", "/applications/" + applicationId + "/guilds/" + guildId + "/commands", commands);
    }

    private void onInteraction(Map<String, Object> d) throws Exception {
        if (Json.num(d, "type", 0) != 2) return; // application command
        Map<String, Object> data = Json.obj(d.get("data"));
        if (!"modvote".equals(Json.str(data, "name"))) return;
        String callback = "/interactions/" + Json.str(d, "id") + "/" + Json.str(d, "token") + "/callback";
        Map<String, Object> member = Json.obj(d.get("member"));
        if (Json.bool(modVote(), "needsRole", true) && !allowed(member)) {
            discord.rest("POST", callback, Json.map("type", 4, "data",
                    Json.map("content", "You need the **" + Json.str(config, "starterRole") + "** role to start a mod vote.", "flags", 64)));
            return;
        }
        Map<String, Object> sub = Json.obj(Json.arr(data.get("options")).get(0));
        String action = Json.str(sub, "name");
        Map<String, String> opts = new LinkedHashMap<>();
        for (Object o : Json.arr(sub.get("options"))) {
            Map<String, Object> opt = Json.obj(o);
            opts.put(Json.str(opt, "name"), Json.str(opt, "value"));
        }
        String mod = opts.getOrDefault("mod", "?").trim();
        String userId = Json.str(Json.obj(member.get("user")), "id");
        boolean add = "add".equals(action);

        StringBuilder content = new StringBuilder();
        content.append("<@").append(userId).append("> wants to **").append(add ? "add" : "remove").append("** ")
                .append(add ? "a mod: " : "a mod: ").append("**").append(mod).append("**");
        if (opts.get("link") != null) content.append("\n").append(opts.get("link").trim());
        if (opts.get("why") != null) content.append("\n> ").append(opts.get("why").trim().replace("\n", " "));
        String question = (add ? "Add " : "Remove ") + mod + (add ? " to the pack?" : " from the pack?");
        if (question.length() > 300) question = question.substring(0, 297) + "...";
        long hours = Math.max(1, Math.min(768, Json.num(modVote(), "hours", 24)));

        Map<String, Object> poll = Json.map(
                "question", Json.map("text", question),
                "answers", Json.list(
                        Json.map("poll_media", Json.map("text", add ? "Yes, add it" : "Yes, remove it", "emoji", Json.map("name", START))),
                        Json.map("poll_media", Json.map("text", add ? "No, leave it out" : "No, keep it", "emoji", Json.map("name", "❌")))),
                "duration", hours,
                "allow_multiselect", false);
        discord.rest("POST", callback, Json.map("type", 4, "data", Json.map(
                "content", content.toString(),
                "poll", poll,
                "allowed_mentions", Json.map("parse", Json.list()))));
        Log.info("Mod vote: " + question + " (by " + userId + ")");
    }

    // ------------------------------------------------------------ saved state

    private Map<String, Object> loadState() {
        File f = new File(dir, "bot-state.json");
        try {
            if (f.exists()) return Json.obj(Json.parse(Files.readString(f.toPath(), StandardCharsets.UTF_8)));
        } catch (Exception e) {
            Log.warn("Couldn't read bot-state.json: " + e.getMessage());
        }
        return new LinkedHashMap<>();
    }

    private void saveState() {
        Map<String, Object> messages = new LinkedHashMap<>();
        for (GameServer s : servers) if (s.messageId != null) messages.put(s.id, s.messageId);
        try {
            Files.writeString(new File(dir, "bot-state.json").toPath(), Json.write(Json.map("messages", messages)), StandardCharsets.UTF_8);
        } catch (Exception e) {
            Log.warn("Couldn't save bot-state.json: " + e.getMessage());
        }
    }
}
