/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Logs.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.logs.repositoryLogs;

import com.onibex.oneconnect.logs.model.Logs;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * Repository interface for managing Logs entities.
 */
@Repository
public interface LogsRepository extends JpaRepository<Logs, Long> {

    // ── Derived queries: Spring Data aplica Sort automáticamente ─────────
    
    Page<Logs> findByOneConnectWorkspaceIdAndTimeStampBetween(
            String workspaceId, Date init, Date end, Pageable pageable);

    Page<Logs> findByLevelInAndOneConnectWorkspaceId(
            List<String> collect, String workspaceId, Pageable pageable);

    // ── Custom @Query: necesitan countQuery para que Sort funcione ────────

    @Query(
        value = """
            SELECT l FROM Logs l 
            WHERE l.oneConnectWorkspaceId = :workspaceId 
            AND CONCAT(l.id, l.threadId, l.oneConnectWorkspaceId, l.epochSecond,
                       l.nanoOfSecond, l.thread, l.level, l.loggerName,
                       l.message, l.timeStamp, l.endOfBatch, l.loggerFqcn,
                       l.threadPriority) LIKE %:search%
            """,
        countQuery = """
            SELECT COUNT(l) FROM Logs l 
            WHERE l.oneConnectWorkspaceId = :workspaceId 
            AND CONCAT(l.id, l.threadId, l.oneConnectWorkspaceId, l.epochSecond,
                       l.nanoOfSecond, l.thread, l.level, l.loggerName,
                       l.message, l.timeStamp, l.endOfBatch, l.loggerFqcn,
                       l.threadPriority) LIKE %:search%
            """
    )
    Page<Logs> findBySearchQuery(
            String workspaceId, String search, Pageable pageable);

    @Query(
        value = """
            SELECT l FROM Logs l 
            WHERE l.oneConnectWorkspaceId = :workspaceId 
            AND CONCAT(l.id, l.threadId, l.oneConnectWorkspaceId, l.epochSecond,
                       l.nanoOfSecond, l.thread, l.level, l.loggerName,
                       l.message, l.timeStamp, l.endOfBatch, l.loggerFqcn,
                       l.threadPriority) LIKE %:search% 
            AND l.level IN :levelListString
            """,
        countQuery = """
            SELECT COUNT(l) FROM Logs l 
            WHERE l.oneConnectWorkspaceId = :workspaceId 
            AND CONCAT(l.id, l.threadId, l.oneConnectWorkspaceId, l.epochSecond,
                       l.nanoOfSecond, l.thread, l.level, l.loggerName,
                       l.message, l.timeStamp, l.endOfBatch, l.loggerFqcn,
                       l.threadPriority) LIKE %:search% 
            AND l.level IN :levelListString
            """
    )
    Page<Logs> findBySearchAndLevelQuery(
            String workspaceId, String search, List<String> levelListString, Pageable pageable);

    @Query(
        value = """
            SELECT l FROM Logs l 
            WHERE l.oneConnectWorkspaceId = :workspaceId 
            AND CONCAT(l.id, l.threadId, l.oneConnectWorkspaceId, l.epochSecond,
                       l.nanoOfSecond, l.thread, l.level, l.loggerName,
                       l.message, l.timeStamp, l.endOfBatch, l.loggerFqcn,
                       l.threadPriority) LIKE %:search% 
            AND l.timeStamp BETWEEN :init AND :end
            """,
        countQuery = """
            SELECT COUNT(l) FROM Logs l 
            WHERE l.oneConnectWorkspaceId = :workspaceId 
            AND CONCAT(l.id, l.threadId, l.oneConnectWorkspaceId, l.epochSecond,
                       l.nanoOfSecond, l.thread, l.level, l.loggerName,
                       l.message, l.timeStamp, l.endOfBatch, l.loggerFqcn,
                       l.threadPriority) LIKE %:search% 
            AND l.timeStamp BETWEEN :init AND :end
            """
    )
    Page<Logs> findBySearchAndLastTimeQuery(
            String workspaceId, String search, Date init, Date end, Pageable pageable);

    @Query(
        value = """
            SELECT l FROM Logs l 
            WHERE l.oneConnectWorkspaceId = :workspaceId 
            AND l.level IN :levelListString 
            AND l.timeStamp BETWEEN :init AND :end
            """,
        countQuery = """
            SELECT COUNT(l) FROM Logs l 
            WHERE l.oneConnectWorkspaceId = :workspaceId 
            AND l.level IN :levelListString 
            AND l.timeStamp BETWEEN :init AND :end
            """
    )
    Page<Logs> findByLevelAndLastTimeQuery(
            String workspaceId, List<String> levelListString, Date init, Date end, Pageable pageable);

    @Query(
        value = """
            SELECT l FROM Logs l 
            WHERE l.oneConnectWorkspaceId = :workspaceId 
            AND CONCAT(l.id, l.threadId, l.oneConnectWorkspaceId, l.epochSecond,
                       l.nanoOfSecond, l.thread, l.level, l.loggerName,
                       l.message, l.timeStamp, l.endOfBatch, l.loggerFqcn,
                       l.threadPriority) LIKE %:search% 
            AND l.level IN :levelListString 
            AND l.timeStamp BETWEEN :init AND :end
            """,
        countQuery = """
            SELECT COUNT(l) FROM Logs l 
            WHERE l.oneConnectWorkspaceId = :workspaceId 
            AND CONCAT(l.id, l.threadId, l.oneConnectWorkspaceId, l.epochSecond,
                       l.nanoOfSecond, l.thread, l.level, l.loggerName,
                       l.message, l.timeStamp, l.endOfBatch, l.loggerFqcn,
                       l.threadPriority) LIKE %:search% 
            AND l.level IN :levelListString 
            AND l.timeStamp BETWEEN :init AND :end
            """
    )
    Page<Logs> findBySearchAndLevelAndLastTimeQuery(
            String workspaceId, String search, List<String> levelListString,
            Date init, Date end, Pageable pageable);

    Page<Logs> findByOneConnectWorkspaceId(String workspaceId, Pageable pageable);

    List<Logs> findAll();

    /**
     * Retrieves logs by workspaceId.
     *
     * @param workspaceId The workspaceId to filter by.
     * @param pageable    The pagination information.
     * @return A page of Logs entities matching the workspaceId.
     */


    /**
     * Deletes logs with timestamp before the specified cutoff date.
     *
     * @param cutoffDate The cutoff date to delete logs before.
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM Logs l WHERE l.timeStamp < ?1")
    int deleteByTimeStampBefore(Date cutoffDate);
}