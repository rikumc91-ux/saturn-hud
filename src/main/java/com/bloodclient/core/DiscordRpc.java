package com.bloodclient.core;

import com.google.gson.JsonObject;
import java.io.Closeable;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.net.StandardProtocolFamily;
import java.net.UnixDomainSocketAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;

/** Minimal Discord Rich Presence over the local IPC pipe. Nothing is sent over the network. */
public final class DiscordRpc {
    private static final int HANDSHAKE = 0;
    private static final int FRAME = 1;

    private interface Pipe extends Closeable {
        void write(byte[] data) throws IOException;

        byte[] read(int length) throws IOException;
    }

    private final Logger log;
    private Pipe pipe; // held open: Discord clears the status when it closes

    public DiscordRpc(Logger log) { this.log = log; }

    /** Connects on a background thread. An empty application id means the feature is off. */
    public void start(String applicationId) {
        if (applicationId.isBlank()) return;
        if (!applicationId.matches("\\d{17,20}")) {
            log.warn("discord_app_id must be the numeric Application ID from the Developer Portal");
            return;
        }
        Thread thread = new Thread(() -> {
            try {
                connect(applicationId, candidates(System.getenv("XDG_RUNTIME_DIR"), System.getenv("TMPDIR")));
                log.info("Discord presence set");
            } catch (IOException e) {
                log.warn("Discord presence unavailable: {}", e.getMessage());
            }
        }, "bloodclient-discord");
        thread.setDaemon(true);
        thread.start();
    }

    static List<Path> candidates(String runtimeDir, String tmpDir) {
        List<Path> paths = new ArrayList<>();
        for (String base : new String[] {runtimeDir, tmpDir, "/tmp"}) {
            if (base == null) continue;
            for (String sub : new String[] {"", "app/com.discordapp.Discord", "snap.discord"}) {
                for (int i = 0; i < 10; i++) paths.add(Path.of(base, sub, "discord-ipc-" + i));
            }
        }
        return paths;
    }

    void connect(String applicationId, List<Path> unixPaths) throws IOException {
        pipe = System.getProperty("os.name").startsWith("Windows") ? openWindows() : openUnix(unixPaths);
        try {
            JsonObject hello = new JsonObject();
            hello.addProperty("v", 1);
            hello.addProperty("client_id", applicationId);
            exchange(HANDSHAKE, hello);

            JsonObject timestamps = new JsonObject();
            timestamps.addProperty("start", System.currentTimeMillis() / 1000);
            JsonObject activity = new JsonObject();
            activity.addProperty("details", "Playing Blood Client");
            activity.addProperty("state", "Minecraft 26.3");
            activity.add("timestamps", timestamps);
            JsonObject args = new JsonObject();
            args.addProperty("pid", ProcessHandle.current().pid());
            args.add("activity", activity);
            JsonObject command = new JsonObject();
            command.addProperty("cmd", "SET_ACTIVITY");
            command.add("args", args);
            command.addProperty("nonce", "1");
            exchange(FRAME, command);
        } catch (IOException e) {
            pipe.close();
            throw e;
        }
    }

    private void exchange(int opcode, JsonObject body) throws IOException {
        byte[] json = body.toString().getBytes(StandardCharsets.UTF_8);
        pipe.write(ByteBuffer.allocate(8 + json.length).order(ByteOrder.LITTLE_ENDIAN)
                .putInt(opcode).putInt(json.length).put(json).array());
        ByteBuffer header = ByteBuffer.wrap(pipe.read(8)).order(ByteOrder.LITTLE_ENDIAN);
        int reply = header.getInt();
        int length = header.getInt();
        if (length < 0 || length > 65536) throw new IOException("Unexpected reply from Discord");
        String text = new String(pipe.read(length), StandardCharsets.UTF_8);
        if (reply == 2 || text.contains("\"evt\":\"ERROR\"")) {
            throw new IOException("Discord rejected the request: " + text);
        }
    }

    private static Pipe openWindows() throws IOException {
        for (int i = 0; i < 10; i++) {
            try {
                RandomAccessFile file = new RandomAccessFile("\\\\.\\pipe\\discord-ipc-" + i, "rw");
                return new Pipe() {
                    @Override public void write(byte[] data) throws IOException { file.write(data); }
                    @Override public byte[] read(int length) throws IOException {
                        byte[] data = new byte[length];
                        file.readFully(data);
                        return data;
                    }
                    @Override public void close() throws IOException { file.close(); }
                };
            } catch (IOException notThisOne) {
                // try the next pipe number
            }
        }
        throw new IOException("Discord is not running");
    }

    private static Pipe openUnix(List<Path> paths) throws IOException {
        for (Path path : paths) {
            if (!Files.exists(path)) continue;
            SocketChannel channel = SocketChannel.open(StandardProtocolFamily.UNIX);
            try {
                channel.connect(UnixDomainSocketAddress.of(path));
            } catch (IOException stale) {
                channel.close();
                continue;
            }
            return new Pipe() {
                @Override public void write(byte[] data) throws IOException {
                    ByteBuffer buffer = ByteBuffer.wrap(data);
                    while (buffer.hasRemaining()) channel.write(buffer);
                }
                @Override public byte[] read(int length) throws IOException {
                    ByteBuffer buffer = ByteBuffer.allocate(length);
                    while (buffer.hasRemaining()) {
                        if (channel.read(buffer) < 0) throw new IOException("Discord closed the connection");
                    }
                    return buffer.array();
                }
                @Override public void close() throws IOException { channel.close(); }
            };
        }
        throw new IOException("Discord is not running");
    }
}
