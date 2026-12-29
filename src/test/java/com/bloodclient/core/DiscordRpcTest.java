package com.bloodclient.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeFalse;

import java.net.StandardProtocolFamily;
import java.net.UnixDomainSocketAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.junit.Test;
import org.slf4j.LoggerFactory;

public class DiscordRpcTest {
    @Test public void sendsHandshakeThenActivity() throws Exception {
        assumeFalse(System.getProperty("os.name").startsWith("Windows"));
        Path dir = Files.createTempDirectory("rpc");
        Path socket = dir.resolve("discord-ipc-0");
        try (ServerSocketChannel server = ServerSocketChannel.open(StandardProtocolFamily.UNIX)) {
            server.bind(UnixDomainSocketAddress.of(socket));
            CompletableFuture<String> received = CompletableFuture.supplyAsync(() -> {
                try (SocketChannel c = server.accept()) {
                    return answer(c) + "\n" + answer(c);
                } catch (Exception e) {
                    throw new IllegalStateException(e);
                }
            });
            new DiscordRpc(LoggerFactory.getLogger("test")).connect("123456789012345678", List.of(socket));
            String text = received.get();
            assertTrue(text.contains("\"client_id\":\"123456789012345678\""));
            assertTrue(text.contains("SET_ACTIVITY"));
        } finally {
            Files.deleteIfExists(socket);
            Files.deleteIfExists(dir);
        }
    }

    private static String answer(SocketChannel c) throws Exception {
        ByteBuffer header = read(c, 8);
        header.getInt();
        String body = new String(read(c, header.getInt()).array());
        c.write(ByteBuffer.allocate(10).order(ByteOrder.LITTLE_ENDIAN).putInt(1).putInt(2)
                .put("{}".getBytes()).flip());
        return body;
    }

    private static ByteBuffer read(SocketChannel c, int length) throws Exception {
        ByteBuffer b = ByteBuffer.allocate(length).order(ByteOrder.LITTLE_ENDIAN);
        while (b.hasRemaining()) {
            if (c.read(b) < 0) throw new IllegalStateException("closed");
        }
        return b.flip();
    }

    @Test public void blocksFreelookOnHypixelOnly() {
        assertFalse(ServerRules.freelookAllowed("mc.hypixel.net:25565"));
        assertFalse(ServerRules.freelookAllowed("HYPIXEL.NET."));
        assertTrue(ServerRules.freelookAllowed("nothypixel.net"));
        assertTrue(ServerRules.freelookAllowed(null));
        assertEquals(30, DiscordRpc.candidates(null, null).size());
    }
}
