package com.yyt.rehab.integration.his;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "rehab.his.sync-enabled", havingValue = "true", matchIfMissing = true)
public class HisSyncJob {

    private final HisSyncService hisSyncService;

    @Scheduled(cron = "${rehab.his.sync-cron:0 */5 * * * ?}")
    public void scheduledSync() {
        try {
            Map<String, Integer> r = hisSyncService.syncAll();
            log.info("HIS定时同步完成: 新增患者={}, 新增医嘱={}", r.get("patients"), r.get("orders"));
        } catch (Exception e) {
            log.error("HIS定时同步失败", e);
        }
    }
}
