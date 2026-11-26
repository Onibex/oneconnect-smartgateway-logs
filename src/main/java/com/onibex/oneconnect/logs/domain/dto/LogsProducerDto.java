/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Logs.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.logs.domain.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.ToString;

/**
 * Data Transfer Object (DTO) representing producer logs information.
 * This DTO encapsulates various attributes of a log entry produced by a system.
 */
@Data
@ToString
public class LogsProducerDto {

    /**
     * The workspace ID associated with the log entry.
     */
    @JsonProperty("oneconnect_workspace_id")
    @JsonAlias("oneconnect_workspace_id")
    private String oneConnectWorkspaceId;

    /**
     * Timestamp details of when the log entry was produced.
     */
    @JsonProperty("instant")
    @JsonAlias("instant")
    private LogsInstantDto instant;

    /**
     * The thread associated with the log entry.
     */
    @JsonProperty("thread")
    @JsonAlias("thread")
    private String thread;

    /**
     * The level of the log entry.
     */
    @JsonProperty("level")
    @JsonAlias("level")
    private String level;

    /**
     * The name of the logger associated with the log entry.
     */
    @JsonProperty("loggerName")
    @JsonAlias("loggerName")
    private String loggerName;

    /**
     * The message content of the log entry.
     */
    @JsonProperty("message")
    @JsonAlias("message")
    private String message;

    /**
     * The timestamp when the log was produced by the producer.
     */
    @JsonProperty("timeStampProducer")
    @JsonAlias("timeStampProducer")
    private String timeStamp;

    /**
     * Flag indicating if this log entry was produced at the end of a batch process.
     */
    @JsonProperty("endOfBatch")
    @JsonAlias("endOfBatch")
    private boolean endOfBatch;

    /**
     * The fully qualified class name of the logger associated with the log entry.
     */
    @JsonProperty("loggerFqcn")
    @JsonAlias("loggerFqcn")
    private String loggerFqcn;

    /**
     * The ID of the thread associated with the log entry.
     */
    @JsonProperty("threadId")
    @JsonAlias("threadId")
    private long threadId;

    /**
     * The priority of the thread associated with the log entry.
     */
    @JsonProperty("threadPriority")
    @JsonAlias("threadPriority")
    private int threadPriority;
}
