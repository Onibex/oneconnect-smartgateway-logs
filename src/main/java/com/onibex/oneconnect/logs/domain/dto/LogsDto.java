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

/**
 * Data Transfer Object (DTO) representing detailed log information.
 * This DTO encapsulates various attributes related to a log entry,
 * facilitating structured data transfer and manipulation.
 */
@Data
public class LogsDto {

    /**
     * The unique workspace ID associated with the log entry from OneConnect.
     */
    @JsonProperty("oneconnect_workspace_id")
    @JsonAlias("oneconnect_workspace_id")
    private String oneConnectWorkspaceId;

    /**
     * Detailed timestamp and date information of when the log entry was created.
     */
    @JsonProperty("instant")
    @JsonAlias("instant")
    private LogsInstantDto instant;

    /**
     * The name of the thread that generated the log entry.
     */
    @JsonProperty("thread")
    @JsonAlias("thread")
    private String thread;

    /**
     * The level of the log entry (e.g., INFO, WARN, ERROR).
     */
    @JsonProperty("level")
    @JsonAlias("level")
    private String level;

    /**
     * The name of the logger that created the log entry.
     */
    @JsonProperty("loggerName")
    @JsonAlias("loggerName")
    private String loggerName;

    /**
     * The detailed message content of the log entry.
     */
    @JsonProperty("message")
    @JsonAlias("message")
    private String message;

    /**
     * The formatted timestamp string indicating when the log entry occurred.
     */
    @JsonProperty("timeStamp")
    @JsonAlias("timeStamp")
    private String timeStamp;

    /**
     * Indicates whether this log entry marks the end of a batch process.
     */
    @JsonProperty("endOfBatch")
    @JsonAlias("endOfBatch")
    private boolean endOfBatch;

    /**
     * The fully qualified class name of the logger that generated the log entry.
     */
    @JsonProperty("loggerFqcn")
    @JsonAlias("loggerFqcn")
    private String loggerFqcn;

    /**
     * The unique identifier of the thread that generated the log entry.
     */
    @JsonProperty("threadId")
    @JsonAlias("threadId")
    private long threadId;

    /**
     * The priority level of the thread that generated the log entry.
     */
    @JsonProperty("threadPriority")
    @JsonAlias("threadPriority")
    private int threadPriority;
}
