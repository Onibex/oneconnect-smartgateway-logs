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
 * Data Transfer Object (DTO) representing SAP OTEL bridge log information.
 * Fields mirror those of LogsDto/LogsProducerDto so the same pipeline can ingest them.
 */
@Data
@ToString
public class LogsSapDto {

    @JsonProperty("oneconnect_workspace_id")
    @JsonAlias("oneconnect_workspace_id")
    private String oneConnectWorkspaceId;

    @JsonProperty("instant")
    @JsonAlias("instant")
    private LogsInstantDto instant;

    @JsonProperty("thread")
    @JsonAlias("thread")
    private String thread;

    @JsonProperty("level")
    @JsonAlias("level")
    private String level;

    @JsonProperty("loggerName")
    @JsonAlias("loggerName")
    private String loggerName;

    @JsonProperty("message")
    @JsonAlias("message")
    private String message;

    @JsonProperty("timeStamp")
    @JsonAlias({"timeStamp", "timeStampSap"})
    private String timeStamp;

    @JsonProperty("endOfBatch")
    @JsonAlias("endOfBatch")
    private boolean endOfBatch;

    @JsonProperty("loggerFqcn")
    @JsonAlias("loggerFqcn")
    private String loggerFqcn;

    @JsonProperty("threadId")
    @JsonAlias("threadId")
    private long threadId;

    @JsonProperty("threadPriority")
    @JsonAlias("threadPriority")
    private int threadPriority;
}
