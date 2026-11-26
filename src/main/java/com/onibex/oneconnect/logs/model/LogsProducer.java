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
 * Entity class representing logs event from producer(data-engineering00).
 */
@Data
@NoArgsConstructor
@Entity
@Table(name="logs_producer")
public class LogsProducer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100, name="oneconnect_workspace_id")
    private String oneConnectWorkspaceId;
    @Column(name="epochSecond")
    private long epochSecond;
    @Column(name="nanoOfSecond")
    private long nanoOfSecond;
    @Column(name="thread")
    private String thread;
    @Column(name="level")
    private String level;
    @Column(name="logger_name")
    private String loggerName;
    @Column(name="message", length = 10000)
    private String message;
    @Column(name="time_stamp")
    private Date timeStamp;

    @Column(name="end_of_batch")
    private boolean endOfBatch;
    @Column(name="logger_fqcn")
    private String loggerFqcn;
    @Column(name="thread_id")
    private long threadId;
    @Column(name="thread_priority")
    private int threadPriority;
}
