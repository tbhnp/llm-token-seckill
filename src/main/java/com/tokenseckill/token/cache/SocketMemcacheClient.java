package com.tokenseckill.token.cache;

import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class SocketMemcacheClient implements MemcacheClient {

    @Resource
    private MemcacheProperties properties;

    @Override
    public <T> T get(String key, Class<T> type) {
        try (Socket socket = openSocket()) {
            OutputStream out = socket.getOutputStream();
            BufferedInputStream in = new BufferedInputStream(socket.getInputStream());
            out.write(("get " + key + "\r\n").getBytes(StandardCharsets.UTF_8));
            out.flush();

            String header = readLine(in);
            if (header == null || "END".equals(header)) {
                return null;
            }
            String[] parts = header.split(" ");
            if (parts.length < 4 || !"VALUE".equals(parts[0])) {
                throw new IllegalStateException("Unexpected memcache response: " + header);
            }

            int bytes = Integer.parseInt(parts[3]);
            byte[] payload = readBytes(in, bytes);
            readBytes(in, 2); // CRLF after value
            readLine(in);     // END
            return JSONUtil.toBean(new String(payload, StandardCharsets.UTF_8), type);
        } catch (Exception e) {
            log.warn("Memcache get failed, key={}", key, e);
            return null;
        }
    }

    @Override
    public void set(String key, Object value, long timeout, TimeUnit unit) {
        byte[] payload = JSONUtil.toJsonStr(value).getBytes(StandardCharsets.UTF_8);
        long expireSeconds = Math.max(1, unit.toSeconds(timeout));
        String command = "set " + key + " 0 " + expireSeconds + " " + payload.length + "\r\n";
        try (Socket socket = openSocket()) {
            OutputStream out = socket.getOutputStream();
            BufferedInputStream in = new BufferedInputStream(socket.getInputStream());
            out.write(command.getBytes(StandardCharsets.UTF_8));
            out.write(payload);
            out.write("\r\n".getBytes(StandardCharsets.UTF_8));
            out.flush();

            String response = readLine(in);
            if (!"STORED".equals(response)) {
                throw new IllegalStateException("Unexpected memcache response: " + response);
            }
        } catch (Exception e) {
            log.warn("Memcache set failed, key={}", key, e);
        }
    }

    @Override
    public void delete(String key) {
        try (Socket socket = openSocket()) {
            OutputStream out = socket.getOutputStream();
            BufferedInputStream in = new BufferedInputStream(socket.getInputStream());
            out.write(("delete " + key + "\r\n").getBytes(StandardCharsets.UTF_8));
            out.flush();
            readLine(in);
        } catch (Exception e) {
            log.warn("Memcache delete failed, key={}", key, e);
        }
    }

    private Socket openSocket() throws IOException {
        Socket socket = new Socket();
        socket.connect(new InetSocketAddress(properties.getHost(), properties.getPort()),
                properties.getConnectTimeoutMillis());
        socket.setSoTimeout(properties.getReadTimeoutMillis());
        return socket;
    }

    private String readLine(BufferedInputStream in) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int prev = -1;
        int cur;
        while ((cur = in.read()) != -1) {
            if (prev == '\r' && cur == '\n') {
                byte[] data = buffer.toByteArray();
                return new String(data, 0, data.length - 1, StandardCharsets.UTF_8);
            }
            buffer.write(cur);
            prev = cur;
        }
        return null;
    }

    private byte[] readBytes(BufferedInputStream in, int size) throws IOException {
        byte[] data = new byte[size];
        int offset = 0;
        while (offset < size) {
            int count = in.read(data, offset, size - offset);
            if (count == -1) {
                throw new IOException("Unexpected EOF");
            }
            offset += count;
        }
        return data;
    }
}

