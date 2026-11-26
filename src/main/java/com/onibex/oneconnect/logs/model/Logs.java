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
 * Entity class representing logs events from consumer(data-engineering01).
 */
@Data
@NoArgsConstructor
@Entity
@Table(name="logs_consumer")
public class Logs {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The workspace ID associated with the log entry.
     */
    @Column(nullable = false, length = 100, name="oneconnect_workspace_id")
    private String oneConnectWorkspaceId;

    /**
     * The epoch second when the log entry was created.
     */
    @Column(name="epochSecond")
    private long epochSecond;

    /**
     * The nanosecond within the second when the log entry was created.
     */
    @Column(name="nanoOfSecond")
    private long nanoOfSecond;

    /**
     * The thread name associated with the log entry.
     */
    @Column(name="thread")
    private String thread;

    /**
     * The log level (e.g., INFO, ERROR) of the log entry.
     */
    @Column(name="level")
    private String level;

    /**
     * The name of the logger that created the log entry.
     */
    @Column(name="logger_name")
    private String loggerName;

    /**
     * The message content of the log entry.
     */
    @Column(name="message", length = 10000)
    private String message;

    /**
     * The timestamp when the log entry was created.
     */
    @Column(name="time_stamp")
    private Date timeStamp;

    /**
     * Indicates if this log entry marks the end of a batch process.
     */
    @Column(name="end_of_batch")
    private boolean endOfBatch;

    /**
     * The fully qualified class name of the logger that created the log entry.
     */
    @Column(name="logger_fqcn")
    private String loggerFqcn;

    /**
     * The ID of the thread that created the log entry.
     */
    @Column(name="thread_id")
    private long threadId;

    /**
     * The priority of the thread that created the log entry.
     */
    @Column(name="thread_priority")
    private int threadPriority;
}
