/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Logs.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.logs.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Unified DTO representing a single log entry, regardless of whether it originated
 * from the consumer (data-engineering01) or producer (data-engineering00).
 * The {@code source} field indicates the origin table.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UnifiedLogDto {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("source")
    private String source;  // "consumer", "producer" or "sap"

    @JsonProperty("oneconnect_workspace_id")
    private String oneConnectWorkspaceId;

    @JsonProperty("epochSecond")
    private long epochSecond;

    @JsonProperty("nanoOfSecond")
    private long nanoOfSecond;

    @JsonProperty("thread")
    private String thread;

    @JsonProperty("level")
    private String level;

    @JsonProperty("loggerName")
    private String loggerName;

    @JsonProperty("message")
    private String message;

    @JsonProperty("timeStamp")
    private Date timeStamp;

    @JsonProperty("endOfBatch")
    private boolean endOfBatch;

    @JsonProperty("loggerFqcn")
    private String loggerFqcn;

    @JsonProperty("threadId")
    private long threadId;

    @JsonProperty("threadPriority")
    private int threadPriority;

    /**
     * Factory method to create a UnifiedLogDto from a Logs (consumer) entity.
     */
    public static UnifiedLogDto fromConsumer(com.onibex.oneconnect.logs.model.Logs entity) {
        return UnifiedLogDto.builder()
                .id(entity.getId())
                .source("consumer")
                .oneConnectWorkspaceId(entity.getOneConnectWorkspaceId())
                .epochSecond(entity.getEpochSecond())
                .nanoOfSecond(entity.getNanoOfSecond())
                .thread(entity.getThread())
                .level(entity.getLevel())
                .loggerName(entity.getLoggerName())
                .message(entity.getMessage())
                .timeStamp(entity.getTimeStamp())
                .endOfBatch(entity.isEndOfBatch())
                .loggerFqcn(entity.getLoggerFqcn())
                .threadId(entity.getThreadId())
                .threadPriority(entity.getThreadPriority())
                .build();
    }

    /**
     * Factory method to create a UnifiedLogDto from a LogsProducer entity.
     */
    public static UnifiedLogDto fromProducer(com.onibex.oneconnect.logs.model.LogsProducer entity) {
        return UnifiedLogDto.builder()
                .id(entity.getId())
                .source("producer")
                .oneConnectWorkspaceId(entity.getOneConnectWorkspaceId())
                .epochSecond(entity.getEpochSecond())
                .nanoOfSecond(entity.getNanoOfSecond())
                .thread(entity.getThread())
                .level(entity.getLevel())
                .loggerName(entity.getLoggerName())
                .message(entity.getMessage())
                .timeStamp(entity.getTimeStamp())
                .endOfBatch(entity.isEndOfBatch())
                .loggerFqcn(entity.getLoggerFqcn())
                .threadId(entity.getThreadId())
                .threadPriority(entity.getThreadPriority())
                .build();
    }

    /**
     * Factory method to create a UnifiedLogDto from a LogsSap entity (SAP OTEL bridge).
     */
    public static UnifiedLogDto fromSap(com.onibex.oneconnect.logs.model.LogsSap entity) {
        return UnifiedLogDto.builder()
                .id(entity.getId())
                .source("sap")
                .oneConnectWorkspaceId(entity.getOneConnectWorkspaceId())
                .epochSecond(entity.getEpochSecond())
                .nanoOfSecond(entity.getNanoOfSecond())
                .thread(entity.getThread())
                .level(entity.getLevel())
                .loggerName(entity.getLoggerName())
                .message(entity.getMessage())
                .timeStamp(entity.getTimeStamp())
                .endOfBatch(entity.isEndOfBatch())
                .loggerFqcn(entity.getLoggerFqcn())
                .threadId(entity.getThreadId())
                .threadPriority(entity.getThreadPriority())
                .build();
    }
}
