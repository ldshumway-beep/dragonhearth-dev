package bot;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

/** Minimal Source/Minecraft RCON client: one connection per command. */
public final class Rcon {
    private Rcon() {}

    public static String command(String host, int port, String password, String command) throws IOException {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), 2000);
            socket.setSoTimeout(5000);
            OutputStream out = socket.getOutputStream();
            DataInputStream in = new DataInputStream(socket.getInputStream());
            send(out, 1, 3, password);
            int[] head = new int[2];
            read(in, head);
            if (head[0] == -1) throw new IOException("RCON password rejected");
            send(out, 2, 2, command);
            return read(in, head);
        }
    }

    private static void send(OutputStream out, int id, int type, String body) throws IOException {
        byte[] payload = body.getBytes(StandardCharsets.UTF_8);
        ByteBuffer buf = ByteBuffer.allocate(14 + payload.length).order(ByteOrder.LITTLE_ENDIAN);
        buf.putInt(10 + payload.length).putInt(id).putInt(type).put(payload).put((byte) 0).put((byte) 0);
        out.write(buf.array());
        out.flush();
    }

    /** Reads one packet; head[0] = request id, head[1] = type. Returns the body text. */
    private static String read(DataInputStream in, int[] head) throws IOException {
        byte[] lenBytes = new byte[4];
        in.readFully(lenBytes);
        int len = ByteBuffer.wrap(lenBytes).order(ByteOrder.LITTLE_ENDIAN).getInt();
        if (len < 10 || len > 1 << 20) throw new IOException("Bad RCON packet length " + len);
        byte[] rest = new byte[len];
        in.readFully(rest);
        ByteBuffer b = ByteBuffer.wrap(rest).order(ByteOrder.LITTLE_ENDIAN);
        head[0] = b.getInt();
        head[1] = b.getInt();
        return new String(rest, 8, len - 10, StandardCharsets.UTF_8);
    }

    /** True if something accepts TCP connections on host:port (the game port is open). */
    public static boolean portOpen(String host, int port) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), 1500);
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
