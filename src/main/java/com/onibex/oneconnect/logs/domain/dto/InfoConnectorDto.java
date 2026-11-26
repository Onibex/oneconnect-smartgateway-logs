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
import com.onibex.oneconnect.logs.dto.LogsConnectorsDto;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;


/**
 * Data Transfer Object for connector information.
 */

@Data
public class InfoConnectorDto {

    @JsonProperty("id")
    @JsonAlias("id")
    private Long id;

    @JsonProperty("idTask")
    @JsonAlias("idTask")
    private String idTask;
    @JsonProperty("connectorName")
    @JsonAlias("connectorName")
    private String connectorName;
    @JsonProperty("taskState")
    @JsonAlias("taskState")
    private String taskState;
    @JsonProperty("connectorType")
    @JsonAlias("connectorType")
    private String connectorType;
    @JsonProperty("traceConnector")
    @JsonAlias("traceConnector")
    private String traceConnector;
    @JsonProperty("nameTopic")
    @JsonAlias("nameTopic")
    private String nameTopic;
    @JsonProperty("timeStamp")
    @JsonAlias("timeStamp")
    private Date timeStamp;

    private List<LogsConnectorsDto> logsConnectors = new ArrayList<>();

}

