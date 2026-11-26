/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Logs.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.logs.service;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.onibex.oneconnect.logs.domain.dto.*;
import com.onibex.oneconnect.logs.dto.KeyWordsRequest;
import com.onibex.oneconnect.logs.loghttpsender.config.LogEmailConfig;
import com.onibex.oneconnect.logs.loghttpsender.config.LogHttpSenderConfig;
import com.onibex.oneconnect.logs.loghttpsender.service.LogHttpService;
import com.onibex.oneconnect.logs.model.KeyWords;
import com.onibex.oneconnect.logs.model.Logs;
import com.onibex.oneconnect.logs.model.LogsProducer;
import com.onibex.oneconnect.logs.model.LogsSap;
import com.onibex.oneconnect.logs.repositoryLogs.KeyWordsRepository;
import com.onibex.oneconnect.logs.repositoryLogs.LogsProducerRepository;
import com.onibex.oneconnect.logs.repositoryLogs.LogsRepository;
import com.onibex.oneconnect.logs.repositoryLogs.LogsSapRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for handling logging operations.
 * Provides methods to save, retrieve, and delete log entries for consumer,
 * producer, and SAP sources, as well as send email notifications for log events.
 */
@Service
public class LogsService {

    private final LogsRepository logsRepository;
    private final LogsProducerRepository logsProducerRepository;
    private final LogsSapRepository logsSapRepository;
    private final KeyWordsRepository keyWordRepository;
    private final LogHttpService logHttpService;
    private final LogHttpSenderConfig logHttpSenderConfig;
    private final LogEmailConfig logEmailConfig;
    private final EmailService emailService;

    private static final Logger log = LoggerFactory.getLogger(LogsService.class);
    private static final String FORMAT_DATE = "dd-MM-yyyy HH:mm:ss";

    @Value("${cleanup.cron}")
    private String cleanupCron;

    @Value("${days.clean}")
    private String daysClean;

    @Autowired
    public LogsService(LogsRepository logsRepository,
                       LogsProducerRepository logsProducerRepository,
                       LogsSapRepository logsSapRepository,
                       EmailService emailService,
                       KeyWordsRepository keyWordRepository,
                       LogHttpService logHttpService,
                       LogEmailConfig logEmailConfig,
                       LogHttpSenderConfig logHttpSenderConfig) {
        this.logsRepository = logsRepository;
        this.logsProducerRepository = logsProducerRepository;
        this.logsSapRepository = logsSapRepository;
        this.emailService = emailService;
        this.keyWordRepository = keyWordRepository;
        this.logHttpService = logHttpService;
        this.logHttpSenderConfig = logHttpSenderConfig;
        this.logEmailConfig = logEmailConfig;
    }

    // ======================== INGESTION ========================

    public void manageLogsProducer(List<LogsProducerDto> listRequestProducer) {
        Gson gson = new Gson();
        saveLogsProducer(listRequestProducer);
        listRequestProducer.forEach(dto -> {
            if (logEmailConfig.getEnable()) {
                emailService.getEmailProducer(dto);
            }
            if (logHttpSenderConfig.getEnable()) {
                JsonObject json = gson.toJsonTree(dto).getAsJsonObject();
                logHttpService.sendLogHttpRequest(json);
            }
        });
    }

    public void manageLogsConsumer(List<LogsDto> listRequestConsumer) {
        Gson gson = new Gson();
        saveLogsConsumer(listRequestConsumer);
        listRequestConsumer.forEach(dto -> {
            if (logEmailConfig.getEnable()) {
                emailService.getEmailConsumer(dto);
            }
            if (logHttpSenderConfig.getEnable()) {
                JsonObject json = gson.toJsonTree(dto).getAsJsonObject();
                logHttpService.sendLogHttpRequest(json);
            }
        });
    }

    /**
     * Handles the ingestion of SAP OTEL bridge logs.
     */
    public void manageLogsSap(List<LogsSapDto> listRequestSap) {
        Gson gson = new Gson();
        saveLogsSap(listRequestSap);
        listRequestSap.forEach(dto -> {
            if (logHttpSenderConfig.getEnable()) {
                JsonObject json = gson.toJsonTree(dto).getAsJsonObject();
                logHttpService.sendLogHttpRequest(json);
            }
        });
    }

    // ======================== PERSISTENCE ========================

    public void saveLogsConsumer(List<LogsDto> listRequestConsumer) {
        List<Logs> listSave = listRequestConsumer.stream().map(dto -> {
            Logs entity = new Logs();
            entity.setOneConnectWorkspaceId(dto.getOneConnectWorkspaceId());
            entity.setEpochSecond(dto.getInstant().getEpochSecond());
            entity.setNanoOfSecond(dto.getInstant().getNanoOfSecond());
            entity.setThread(dto.getThread());
            entity.setLevel(dto.getLevel());
            entity.setLoggerName(dto.getLoggerName());
            entity.setLoggerFqcn(dto.getLoggerFqcn());
            entity.setMessage(dto.getMessage());
            entity.setTimeStamp(getDateFromString(dto.getTimeStamp()));
            entity.setThreadId(dto.getThreadId());
            entity.setThreadPriority(dto.getThreadPriority());
            return entity;
        }).collect(Collectors.toList());
        logsRepository.saveAll(listSave);
    }

    public void saveLogsProducer(List<LogsProducerDto> listRequestProducer) {
        List<LogsProducer> listSave = listRequestProducer.stream().map(dto -> {
            LogsProducer entity = new LogsProducer();
            entity.setOneConnectWorkspaceId(dto.getOneConnectWorkspaceId());
            entity.setEpochSecond(dto.getInstant().getEpochSecond());
            entity.setNanoOfSecond(dto.getInstant().getNanoOfSecond());
            entity.setThread(dto.getThread());
            entity.setLevel(dto.getLevel());
            entity.setLoggerName(dto.getLoggerName());
            entity.setLoggerFqcn(dto.getLoggerFqcn());
            entity.setMessage(dto.getMessage());
            entity.setTimeStamp(getDateFromString(dto.getTimeStamp()));
            entity.setThreadId(dto.getThreadId());
            entity.setThreadPriority(dto.getThreadPriority());
            return entity;
        }).collect(Collectors.toList());
        logsProducerRepository.saveAll(listSave);
    }

    public void saveLogsSap(List<LogsSapDto> listRequestSap) {
        List<LogsSap> listSave = listRequestSap.stream().map(dto -> {
            LogsSap entity = new LogsSap();
            entity.setOneConnectWorkspaceId(dto.getOneConnectWorkspaceId());
            entity.setEpochSecond(dto.getInstant().getEpochSecond());
            entity.setNanoOfSecond(dto.getInstant().getNanoOfSecond());
            entity.setThread(dto.getThread());
            entity.setLevel(dto.getLevel());
            entity.setLoggerName(dto.getLoggerName());
            entity.setLoggerFqcn(dto.getLoggerFqcn());
            entity.setMessage(dto.getMessage());
            entity.setTimeStamp(getDateFromString(dto.getTimeStamp()));
            entity.setThreadId(dto.getThreadId());
            entity.setThreadPriority(dto.getThreadPriority());
            return entity;
        }).collect(Collectors.toList());
        logsSapRepository.saveAll(listSave);
    }

    // ======================== LEGACY SEARCH ========================

    public Page<Logs> searchLogsConsumer(String workspaceId, String search, List<LevelLog> levelList, LastTimeLog lastTime, Pageable pageable) {
        List<String> levels = toLevelStrings(levelList);
        search = normalizeSearch(search);
        Date[] range = calculateDateRange(lastTime);
        return findLogsConsumer(workspaceId, search, levels, lastTime, range[0], range[1], pageable);
    }

    public Page<LogsProducer> searchLogsProducer(String workspaceId, String search, List<LevelLog> levelList, LastTimeLog lastTime, Pageable pageable) {
        List<String> levels = toLevelStrings(levelList);
        search = normalizeSearch(search);
        Date[] range = calculateDateRange(lastTime);
        return findLogsProducer(workspaceId, search, levels, lastTime, range[0], range[1], pageable);
    }

    public Page<LogsSap> searchLogsSap(String workspaceId, String search, List<LevelLog> levelList, LastTimeLog lastTime, Pageable pageable) {
        List<String> levels = toLevelStrings(levelList);
        search = normalizeSearch(search);
        Date[] range = calculateDateRange(lastTime);
        return findLogsSap(workspaceId, search, levels, lastTime, range[0], range[1], pageable);
    }

    // ======================== UNIFIED SEARCH ========================

    private static final DateTimeFormatter DATE_TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Unified search across consumer, producer, and SAP logs.
     * Merges results from all matching tables, sorted by timeStamp desc by default.
     *
     * @param source    filter by origin: "ALL" (default), "PRODUCER", "CONSUMER", "SAP"
     * @param startDate optional exact start date-time (format: yyyy-MM-dd HH:mm:ss)
     * @param endDate   optional exact end date-time (format: yyyy-MM-dd HH:mm:ss)
     */
    public Page<UnifiedLogDto> searchLogsUnified(
            String workspaceId, String search, List<LevelLog> levelList,
            LastTimeLog lastTime, String source, String startDate, String endDate,
            Pageable pageable) {

        List<String> levels = toLevelStrings(levelList);
        search = normalizeSearch(search);

        // Determine date range: explicit dates override relative lastTime
        Date[] range = resolveDateRange(lastTime, startDate, endDate);
        Date init = range[0];
        Date end = range[1];

        String src = (source != null ? source.toUpperCase() : "ALL");

        List<UnifiedLogDto> all = new ArrayList<>();

        if ("ALL".equals(src) || "CONSUMER".equals(src)) {
            for (Logs l : queryConsumerList(workspaceId, search, levels, init, end)) {
                all.add(UnifiedLogDto.fromConsumer(l));
            }
        }
        if ("ALL".equals(src) || "PRODUCER".equals(src)) {
            for (LogsProducer p : queryProducerList(workspaceId, search, levels, init, end)) {
                all.add(UnifiedLogDto.fromProducer(p));
            }
        }
        if ("ALL".equals(src) || "SAP".equals(src)) {
            for (LogsSap s : querySapList(workspaceId, search, levels, init, end)) {
                all.add(UnifiedLogDto.fromSap(s));
            }
        }

        // sorting
        boolean desc = pageable.getSort().stream().findFirst()
                .map(o -> o.getDirection().isDescending()).orElse(true);
        String field = pageable.getSort().stream().findFirst()
                .map(org.springframework.data.domain.Sort.Order::getProperty).orElse("timeStamp");

        Comparator<UnifiedLogDto> cmp = switch (field) {
            case "level" -> Comparator.comparing(UnifiedLogDto::getLevel);
            case "message" -> Comparator.comparing(UnifiedLogDto::getMessage);
            case "thread" -> Comparator.comparing(UnifiedLogDto::getThread);
            default -> Comparator.comparing(UnifiedLogDto::getTimeStamp);
        };
        if (desc) cmp = cmp.reversed();
        cmp = cmp.thenComparing(UnifiedLogDto::getId);
        all.sort(cmp);

        // manual pagination
        int total = all.size();
        int start = (int) pageable.getOffset();
        int endIdx = Math.min(start + pageable.getPageSize(), total);
        List<UnifiedLogDto> page = (start >= total) ? List.of() : all.subList(start, endIdx);

        return new PageImpl<>(page, pageable, total);
    }

    /**
     * Resolves the date range from explicit dates or relative lastTime.
     * Explicit startDate/endDate take precedence over lastTime.
     */
    private Date[] resolveDateRange(LastTimeLog lastTime, String startDate, String endDate) {
        if (startDate != null && !startDate.isBlank() && endDate != null && !endDate.isBlank()) {
            try {
                Date s = Date.from(LocalDateTime.parse(startDate, DATE_TIME_FMT).atZone(ZoneOffset.UTC).toInstant());
                Date e = Date.from(LocalDateTime.parse(endDate, DATE_TIME_FMT).atZone(ZoneOffset.UTC).toInstant());
                return new Date[]{s, e};
            } catch (Exception ex) {
                log.warn("Invalid date format for startDate/endDate, falling back to lastTime. startDate={} endDate={}", startDate, endDate);
            }
        }
        return calculateDateRange(lastTime);
    }

    // ======================== PRIVATE HELPERS ========================

    private List<String> toLevelStrings(List<LevelLog> levelList) {
        if (levelList == null || levelList.isEmpty()) return null;
        // ALL means no level filter → return null so the query returns everything
        if (levelList.size() == 1 && levelList.get(0) == LevelLog.ALL) return null;
        return levelList.stream().map(Enum::toString).toList();
    }

    private String normalizeSearch(String search) {
        return (search != null && !search.isBlank()) ? search : null;
    }

    private Date[] calculateDateRange(LastTimeLog lastTime) {
        Calendar cal = Calendar.getInstance();
        Date end = cal.getTime();
        Date init = null;
        if (lastTime != null) {
            cal = applyLastTime(cal, lastTime);
            init = cal.getTime();
        }
        return new Date[]{init, end};
    }

    private Calendar applyLastTime(Calendar cal, LastTimeLog lt) {
        switch (lt) {
            case LAST_FIVE_MINUTES -> cal.add(Calendar.MINUTE, -5);
            case LAST_MINUTE -> cal.add(Calendar.MINUTE, -1);
            case LAST_HOUR -> cal.add(Calendar.HOUR_OF_DAY, -1);
            case LAST_SIX_HOURS -> cal.add(Calendar.HOUR_OF_DAY, -6);
            case LAST_TWELVE_HOURS -> cal.add(Calendar.HOUR_OF_DAY, -12);
            case LAST_TWENTYFOUR_HOURS -> cal.add(Calendar.HOUR_OF_DAY, -24);
            case LAST_SEVEN_DAYS -> cal.add(Calendar.DAY_OF_YEAR, -7);
        }
        return cal;
    }

    private Date getDateFromString(String dateString) {
        if (dateString == null || dateString.isBlank()) {
            // Missing/blank timestamp: fall back to now instead of failing the whole request.
            return new Date();
        }
        try {
            return new SimpleDateFormat(FORMAT_DATE).parse(dateString);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }

    // ---- consumer query helpers ----

    private Page<Logs> findLogsConsumer(String ws, String s, List<String> lv, LastTimeLog lt, Date in, Date en, Pageable pg) {
        if (s != null && lv != null && lt != null) return logsRepository.findBySearchAndLevelAndLastTimeQuery(ws, s, lv, in, en, pg);
        if (s != null && lv != null) return logsRepository.findBySearchAndLevelQuery(ws, s, lv, pg);
        if (s != null && lt != null) return logsRepository.findBySearchAndLastTimeQuery(ws, s, in, en, pg);
        if (lv != null && lt != null) return logsRepository.findByLevelAndLastTimeQuery(ws, lv, in, en, pg);
        if (s != null) return logsRepository.findBySearchQuery(ws, s, pg);
        if (lv != null) return logsRepository.findByLevelInAndOneConnectWorkspaceId(lv, ws, pg);
        if (lt != null) return logsRepository.findByOneConnectWorkspaceIdAndTimeStampBetween(ws, in, en, pg);
        return logsRepository.findByOneConnectWorkspaceId(ws, pg);
    }

    private List<Logs> queryConsumerList(String ws, String s, List<String> lv, Date in, Date en) {
        Pageable up = Pageable.unpaged();
        if (s != null && lv != null && in != null) return logsRepository.findBySearchAndLevelAndLastTimeQuery(ws, s, lv, in, en, up).getContent();
        if (s != null && lv != null) return logsRepository.findBySearchAndLevelQuery(ws, s, lv, up).getContent();
        if (s != null && in != null) return logsRepository.findBySearchAndLastTimeQuery(ws, s, in, en, up).getContent();
        if (lv != null && in != null) return logsRepository.findByLevelAndLastTimeQuery(ws, lv, in, en, up).getContent();
        if (s != null) return logsRepository.findBySearchQuery(ws, s, up).getContent();
        if (lv != null) return logsRepository.findByLevelInAndOneConnectWorkspaceId(lv, ws, up).getContent();
        if (in != null) return logsRepository.findByOneConnectWorkspaceIdAndTimeStampBetween(ws, in, en, up).getContent();
        return logsRepository.findByOneConnectWorkspaceId(ws, up).getContent();
    }

    // ---- producer query helpers ----

    private Page<LogsProducer> findLogsProducer(String ws, String s, List<String> lv, LastTimeLog lt, Date in, Date en, Pageable pg) {
        if (s != null && lv != null && lt != null) return logsProducerRepository.findBySearchAndLevelAndLastTimeProducerQuery(ws, s, lv, in, en, pg);
        if (s != null && lv != null) return logsProducerRepository.findBySearchAndLevelProducerQuery(ws, s, lv, pg);
        if (s != null && lt != null) return logsProducerRepository.findBySearchAndLastTimeProducerQuery(ws, s, in, en, pg);
        if (lv != null && lt != null) return logsProducerRepository.findByLevelAndLastTimeProducerQuery(ws, lv, in, en, pg);
        if (s != null) return logsProducerRepository.findBySearchProducerQuery(ws, s, pg);
        if (lv != null) return logsProducerRepository.findByLevelInAndOneConnectWorkspaceId(lv, ws, pg);
        if (lt != null) return logsProducerRepository.findByOneConnectWorkspaceIdAndTimeStampBetween(ws, in, en, pg);
        return logsProducerRepository.findByOneConnectWorkspaceId(ws, pg);
    }

    private List<LogsProducer> queryProducerList(String ws, String s, List<String> lv, Date in, Date en) {
        Pageable up = Pageable.unpaged();
        if (s != null && lv != null && in != null) return logsProducerRepository.findBySearchAndLevelAndLastTimeProducerQuery(ws, s, lv, in, en, up).getContent();
        if (s != null && lv != null) return logsProducerRepository.findBySearchAndLevelProducerQuery(ws, s, lv, up).getContent();
        if (s != null && in != null) return logsProducerRepository.findBySearchAndLastTimeProducerQuery(ws, s, in, en, up).getContent();
        if (lv != null && in != null) return logsProducerRepository.findByLevelAndLastTimeProducerQuery(ws, lv, in, en, up).getContent();
        if (s != null) return logsProducerRepository.findBySearchProducerQuery(ws, s, up).getContent();
        if (lv != null) return logsProducerRepository.findByLevelInAndOneConnectWorkspaceId(lv, ws, up).getContent();
        if (in != null) return logsProducerRepository.findByOneConnectWorkspaceIdAndTimeStampBetween(ws, in, en, up).getContent();
        return logsProducerRepository.findByOneConnectWorkspaceId(ws, up).getContent();
    }

    // ---- sap query helpers ----

    private Page<LogsSap> findLogsSap(String ws, String s, List<String> lv, LastTimeLog lt, Date in, Date en, Pageable pg) {
        if (s != null && lv != null && lt != null) return logsSapRepository.findBySearchAndLevelAndLastTimeQuery(ws, s, lv, in, en, pg);
        if (s != null && lv != null) return logsSapRepository.findBySearchAndLevelQuery(ws, s, lv, pg);
        if (s != null && lt != null) return logsSapRepository.findBySearchAndLastTimeQuery(ws, s, in, en, pg);
        if (lv != null && lt != null) return logsSapRepository.findByLevelAndLastTimeQuery(ws, lv, in, en, pg);
        if (s != null) return logsSapRepository.findBySearchQuery(ws, s, pg);
        if (lv != null) return logsSapRepository.findByLevelInAndOneConnectWorkspaceId(lv, ws, pg);
        if (lt != null) return logsSapRepository.findByOneConnectWorkspaceIdAndTimeStampBetween(ws, in, en, pg);
        return logsSapRepository.findByOneConnectWorkspaceId(ws, pg);
    }

    private List<LogsSap> querySapList(String ws, String s, List<String> lv, Date in, Date en) {
        Pageable up = Pageable.unpaged();
        if (s != null && lv != null && in != null) return logsSapRepository.findBySearchAndLevelAndLastTimeQuery(ws, s, lv, in, en, up).getContent();
        if (s != null && lv != null) return logsSapRepository.findBySearchAndLevelQuery(ws, s, lv, up).getContent();
        if (s != null && in != null) return logsSapRepository.findBySearchAndLastTimeQuery(ws, s, in, en, up).getContent();
        if (lv != null && in != null) return logsSapRepository.findByLevelAndLastTimeQuery(ws, lv, in, en, up).getContent();
        if (s != null) return logsSapRepository.findBySearchQuery(ws, s, up).getContent();
        if (lv != null) return logsSapRepository.findByLevelInAndOneConnectWorkspaceId(lv, ws, up).getContent();
        if (in != null) return logsSapRepository.findByOneConnectWorkspaceIdAndTimeStampBetween(ws, in, en, up).getContent();
        return logsSapRepository.findByOneConnectWorkspaceId(ws, up).getContent();
    }

    // ======================== KEYWORDS ========================

    public KeyWords saveKeyWords(KeyWordsDto dto) {
        KeyWords kw = new KeyWords();
        kw.setNameKeyWord(dto.getNameKeyWord());
        kw.setValueKeyWord(dto.getValueKeyWord());
        keyWordRepository.save(kw);
        return kw;
    }

    public List<KeyWords> getAllKeyWords() {
        return keyWordRepository.findAll();
    }

    public void updateFields(Long id, KeyWordsRequest req) {
        keyWordRepository.findById(id).ifPresent(kw -> {
            if (req.getNameKeyWord() != null) kw.setNameKeyWord(req.getNameKeyWord());
            if (req.getValueKeyWord() != null) kw.setValueKeyWord(req.getValueKeyWord());
            keyWordRepository.save(kw);
        });
    }

    // ======================== CLEANUP ========================

    @Scheduled(cron = "${cleanup.cron}")
    @Transactional
    public void deleteLogs() {
        Date cutoff = cutoffDate();
        log.info("Consumer logs deleted before {}", cutoff);
        logsRepository.deleteByTimeStampBefore(cutoff);
    }

    @Scheduled(cron = "${cleanup.cron}")
    @Transactional
    public void deleteLogsProducer() {
        Date cutoff = cutoffDate();
        log.info("Producer logs deleted before {}", cutoff);
        logsProducerRepository.deleteByTimeStampBefore(cutoff);
    }

    @Scheduled(cron = "${cleanup.cron}")
    @Transactional
    public void deleteLogsSap() {
        Date cutoff = cutoffDate();
        log.info("SAP logs deleted before {}", cutoff);
        logsSapRepository.deleteByTimeStampBefore(cutoff);
    }

    private Date cutoffDate() {
        int days = Integer.parseInt(daysClean);
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -days);
        return cal.getTime();
    }
}