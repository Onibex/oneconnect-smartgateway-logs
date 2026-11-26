/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Logs.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.logs.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;


/**
 * Entity representing an information connector.
 */

@Entity
@Data
@NoArgsConstructor
@Table(name = "logs_connector", schema = "logs")
public class InfoConnector {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name="id_task")
    private String idTask;
    @Column(name="connector_name")
    private String connectorName;
    @Column(name="task_state")
    private String taskState;
    @Column(name="connector_type")
    private String connectorType;
    @Column(name="trace_connector", length = 10000)
    private String traceConnector;
    @Column(name="name_topic")
    private String nameTopic;
    @Column(name="time_stamp")
    private Date timeStamp;
}
