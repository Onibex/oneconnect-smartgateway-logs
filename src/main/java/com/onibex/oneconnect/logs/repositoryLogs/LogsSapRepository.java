/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Logs.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.logs.repositoryLogs;

import com.onibex.oneconnect.logs.model.LogsSap;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * Repository interface for managing LogsSap entities (SAP OTEL bridge logs).
 */
@Repository
public interface LogsSapRepository extends JpaRepository<LogsSap, Long> {

    Page<LogsSap> findByOneConnectWorkspaceIdAndTimeStampBetween(String workspaceId, Date init, Date end, Pageable pageable);

    @Query("SELECT l FROM LogsSap l WHERE l.oneConnectWorkspaceId=:workspaceId AND CONCAT(l.id, l.threadId, l.oneConnectWorkspaceId, l.epochSecond, l.nanoOfSecond, l.thread, l.level, l.loggerName, l.message, l.timeStamp, l.endOfBatch, l.loggerFqcn, l.threadPriority) LIKE %:search%")
    Page<LogsSap> findBySearchQuery(String workspaceId, String search, Pageable pageable);

    Page<LogsSap> findByLevelInAndOneConnectWorkspaceId(List<String> collect, String workspaceId, Pageable pageable);

    @Query("SELECT l FROM LogsSap l WHERE l.oneConnectWorkspaceId=:workspaceId AND CONCAT(l.id, l.threadId, l.oneConnectWorkspaceId, l.epochSecond, l.nanoOfSecond, l.thread, l.level, l.loggerName, l.message, l.timeStamp, l.endOfBatch, l.loggerFqcn, l.threadPriority) LIKE %:search% AND l.level IN :levelListString")
    Page<LogsSap> findBySearchAndLevelQuery(String workspaceId, String search, List<String> levelListString, Pageable pageable);

    @Query("SELECT l FROM LogsSap l WHERE l.oneConnectWorkspaceId=:workspaceId AND CONCAT(l.id, l.threadId, l.oneConnectWorkspaceId, l.epochSecond, l.nanoOfSecond, l.thread, l.level, l.loggerName, l.message, l.timeStamp, l.endOfBatch, l.loggerFqcn, l.threadPriority) LIKE %:search% AND l.timeStamp BETWEEN :init AND :end")
    Page<LogsSap> findBySearchAndLastTimeQuery(String workspaceId, String search, Date init, Date end, Pageable pageable);

    @Query("SELECT l FROM LogsSap l WHERE l.oneConnectWorkspaceId=:workspaceId  AND l.level IN :levelListString AND l.timeStamp BETWEEN :init AND :end")
    Page<LogsSap> findByLevelAndLastTimeQuery(String workspaceId, List<String> levelListString, Date init, Date end, Pageable pageable);

    @Query("SELECT l FROM LogsSap l WHERE l.oneConnectWorkspaceId=:workspaceId  AND CONCAT(l.id, l.threadId, l.oneConnectWorkspaceId, l.epochSecond, l.nanoOfSecond, l.thread, l.level, l.loggerName, l.message, l.timeStamp, l.endOfBatch, l.loggerFqcn, l.threadPriority) LIKE %:search% AND l.level IN :levelListString AND l.timeStamp BETWEEN :init AND :end")
    Page<LogsSap> findBySearchAndLevelAndLastTimeQuery(String workspaceId, String search, List<String> levelListString, Date init, Date end, Pageable pageable);

    List<LogsSap> findAll();

    Page<LogsSap> findByOneConnectWorkspaceId(String workspaceId, Pageable pageable);

    @Modifying
    @Transactional
    @Query("DELETE FROM LogsSap l WHERE l.timeStamp < ?1")
    int deleteByTimeStampBefore(Date cutoffDate);
}
