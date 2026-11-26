/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Logs.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.logs.repositoryLogs;

import com.onibex.oneconnect.logs.model.LogsProducer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.Modifying;


import java.util.Date;
import java.util.List;

/**
 * Repository interface for managing LogsProducer entities.
 */
@Repository
public interface LogsProducerRepository extends JpaRepository<LogsProducer, Long> {

    Page<LogsProducer> findByOneConnectWorkspaceIdAndTimeStampBetween(
            String workspaceId, Date init, Date end, Pageable pageable);

    @Query(
        value = """
            SELECT lp FROM LogsProducer lp 
            WHERE lp.oneConnectWorkspaceId = :workspaceId 
            AND CONCAT(lp.id, lp.threadId, lp.oneConnectWorkspaceId, lp.epochSecond,
                       lp.nanoOfSecond, lp.thread, lp.level, lp.loggerName,
                       lp.message, lp.timeStamp, lp.endOfBatch, lp.loggerFqcn,
                       lp.threadPriority) LIKE %:search%
            """,
        countQuery = """
            SELECT COUNT(lp) FROM LogsProducer lp 
            WHERE lp.oneConnectWorkspaceId = :workspaceId 
            AND CONCAT(lp.id, lp.threadId, lp.oneConnectWorkspaceId, lp.epochSecond,
                       lp.nanoOfSecond, lp.thread, lp.level, lp.loggerName,
                       lp.message, lp.timeStamp, lp.endOfBatch, lp.loggerFqcn,
                       lp.threadPriority) LIKE %:search%
            """
    )
    Page<LogsProducer> findBySearchProducerQuery(
            String workspaceId, String search, Pageable pageable);

    Page<LogsProducer> findByLevelInAndOneConnectWorkspaceId(
            List<String> collect, String workspaceId, Pageable pageable);

    @Query(
        value = """
            SELECT lp FROM LogsProducer lp 
            WHERE lp.oneConnectWorkspaceId = :workspaceId 
            AND CONCAT(lp.id, lp.threadId, lp.oneConnectWorkspaceId, lp.epochSecond,
                       lp.nanoOfSecond, lp.thread, lp.level, lp.loggerName,
                       lp.message, lp.timeStamp, lp.endOfBatch, lp.loggerFqcn,
                       lp.threadPriority) LIKE %:search% 
            AND lp.level IN :levelListString
            """,
        countQuery = """
            SELECT COUNT(lp) FROM LogsProducer lp 
            WHERE lp.oneConnectWorkspaceId = :workspaceId 
            AND CONCAT(lp.id, lp.threadId, lp.oneConnectWorkspaceId, lp.epochSecond,
                       lp.nanoOfSecond, lp.thread, lp.level, lp.loggerName,
                       lp.message, lp.timeStamp, lp.endOfBatch, lp.loggerFqcn,
                       lp.threadPriority) LIKE %:search% 
            AND lp.level IN :levelListString
            """
    )
    Page<LogsProducer> findBySearchAndLevelProducerQuery(
            String workspaceId, String search, List<String> levelListString, Pageable pageable);

    @Query(
        value = """
            SELECT lp FROM LogsProducer lp 
            WHERE lp.oneConnectWorkspaceId = :workspaceId 
            AND CONCAT(lp.id, lp.threadId, lp.oneConnectWorkspaceId, lp.epochSecond,
                       lp.nanoOfSecond, lp.thread, lp.level, lp.loggerName,
                       lp.message, lp.timeStamp, lp.endOfBatch, lp.loggerFqcn,
                       lp.threadPriority) LIKE %:search% 
            AND lp.timeStamp BETWEEN :init AND :end
            """,
        countQuery = """
            SELECT COUNT(lp) FROM LogsProducer lp 
            WHERE lp.oneConnectWorkspaceId = :workspaceId 
            AND CONCAT(lp.id, lp.threadId, lp.oneConnectWorkspaceId, lp.epochSecond,
                       lp.nanoOfSecond, lp.thread, lp.level, lp.loggerName,
                       lp.message, lp.timeStamp, lp.endOfBatch, lp.loggerFqcn,
                       lp.threadPriority) LIKE %:search% 
            AND lp.timeStamp BETWEEN :init AND :end
            """
    )
    Page<LogsProducer> findBySearchAndLastTimeProducerQuery(
            String workspaceId, String search, Date init, Date end, Pageable pageable);

    @Query(
        value = """
            SELECT lp FROM LogsProducer lp 
            WHERE lp.oneConnectWorkspaceId = :workspaceId 
            AND lp.level IN :levelListString 
            AND lp.timeStamp BETWEEN :init AND :end
            """,
        countQuery = """
            SELECT COUNT(lp) FROM LogsProducer lp 
            WHERE lp.oneConnectWorkspaceId = :workspaceId 
            AND lp.level IN :levelListString 
            AND lp.timeStamp BETWEEN :init AND :end
            """
    )
    Page<LogsProducer> findByLevelAndLastTimeProducerQuery(
            String workspaceId, List<String> levelListString, Date init, Date end, Pageable pageable);

    @Query(
        value = """
            SELECT lp FROM LogsProducer lp 
            WHERE lp.oneConnectWorkspaceId = :workspaceId 
            AND CONCAT(lp.id, lp.threadId, lp.oneConnectWorkspaceId, lp.epochSecond,
                       lp.nanoOfSecond, lp.thread, lp.level, lp.loggerName,
                       lp.message, lp.timeStamp, lp.endOfBatch, lp.loggerFqcn,
                       lp.threadPriority) LIKE %:search% 
            AND lp.level IN :levelListString 
            AND lp.timeStamp BETWEEN :init AND :end
            """,
        countQuery = """
            SELECT COUNT(lp) FROM LogsProducer lp 
            WHERE lp.oneConnectWorkspaceId = :workspaceId 
            AND CONCAT(lp.id, lp.threadId, lp.oneConnectWorkspaceId, lp.epochSecond,
                       lp.nanoOfSecond, lp.thread, lp.level, lp.loggerName,
                       lp.message, lp.timeStamp, lp.endOfBatch, lp.loggerFqcn,
                       lp.threadPriority) LIKE %:search% 
            AND lp.level IN :levelListString 
            AND lp.timeStamp BETWEEN :init AND :end
            """
    )
    Page<LogsProducer> findBySearchAndLevelAndLastTimeProducerQuery(
            String workspaceId, String search, List<String> levelListString,
            Date init, Date end, Pageable pageable);

    Page<LogsProducer> findByOneConnectWorkspaceId(String workspaceId, Pageable pageable);

    List<LogsProducer> findAll();

    /**
     * Deletes logs producers with timestamp before the specified cutoff date.
     *
     * @param cutoffDate The cutoff date to delete logs before.
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM LogsProducer l WHERE l.timeStamp < ?1")
    int deleteByTimeStampBefore(Date cutoffDate);
}