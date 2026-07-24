package com.tokenseckill.token.binlog;

import com.alibaba.otter.canal.client.CanalConnector;
import com.alibaba.otter.canal.client.CanalConnectors;
import com.alibaba.otter.canal.protocol.CanalEntry;
import com.alibaba.otter.canal.protocol.Message;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.annotation.Resource;
import java.net.InetSocketAddress;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
@Component
public class CanalTokenBinlogListener {

    @Resource
    private CanalProperties properties;

    @Resource
    private TokenBinlogCacheSyncService tokenBinlogCacheSyncService;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private volatile boolean running = true;

    @PostConstruct
    public void start() {
        if (!properties.isEnabled()) {
            log.info("Token Canal listener disabled");
            return;
        }
        executor.submit(this::listen);
    }

    @PreDestroy
    public void stop() {
        running = false;
        executor.shutdownNow();
    }

    private void listen() {
        CanalConnector connector = CanalConnectors.newSingleConnector(
                new InetSocketAddress(properties.getHost(), properties.getPort()),
                properties.getDestination(),
                properties.getUsername(),
                properties.getPassword()
        );
        while (running) {
            try {
                connector.connect();
                connector.subscribe(properties.getFilter());
                connector.rollback();
                consume(connector);
            } catch (Exception e) {
                log.error("Token Canal listener error", e);
                sleepQuietly();
            } finally {
                connector.disconnect();
            }
        }
    }

    private void consume(CanalConnector connector) throws Exception {
        while (running) {
            Message message = connector.getWithoutAck(properties.getBatchSize());
            long batchId = message.getId();
            List<CanalEntry.Entry> entries = message.getEntries();
            if (batchId == -1 || entries.isEmpty()) {
                sleepQuietly();
                continue;
            }
            try {
                for (CanalEntry.Entry entry : entries) {
                    handleEntry(entry);
                }
                connector.ack(batchId);
            } catch (Exception e) {
                connector.rollback(batchId);
                throw e;
            }
        }
    }

    private void handleEntry(CanalEntry.Entry entry) throws Exception {
        if (entry.getEntryType() != CanalEntry.EntryType.ROWDATA) {
            return;
        }
        CanalEntry.RowChange rowChange = CanalEntry.RowChange.parseFrom(entry.getStoreValue());
        String tableName = entry.getHeader().getTableName();
        String eventType = rowChange.getEventType().name();

        for (CanalEntry.RowData rowData : rowChange.getRowDatasList()) {
            Long primaryId = resolvePrimaryId(rowData);
            if (primaryId == null) {
                continue;
            }
            BinlogChangeEvent event = new BinlogChangeEvent();
            event.setTableName(tableName);
            event.setEventType(eventType);
            event.setPrimaryId(primaryId);
            tokenBinlogCacheSyncService.onBinlogChanged(event);
        }
    }

    private Long resolvePrimaryId(CanalEntry.RowData rowData) {
        Long id = findPrimaryId(rowData.getAfterColumnsList());
        if (id != null) {
            return id;
        }
        return findPrimaryId(rowData.getBeforeColumnsList());
    }

    private Long findPrimaryId(List<CanalEntry.Column> columns) {
        for (CanalEntry.Column column : columns) {
            if (column.getIsKey()) {
                return Long.valueOf(column.getValue());
            }
        }
        return null;
    }

    private void sleepQuietly() {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

