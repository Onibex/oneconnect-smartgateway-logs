/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Logs.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.logs.repositoryLogs;

import com.onibex.oneconnect.logs.model.InfoConnector;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;


/**
 * Repository interface for {@link InfoConnector} entities.
 */
public interface ConnectorsRepository extends JpaRepository<InfoConnector,Long> {


    /**
     * Finds {@link InfoConnector} entities by a search term and a date range, ordered by timestamp in descending order.
     *
     * @param search the search term to filter connector names
     * @param startDate the start date of the timestamp range
     * @param endDate the end date of the timestamp range
     * @param pageable the pagination information
     * @return a page of {@link InfoConnector} entities matching the search term and date range
     */

    @Query("SELECT ic " +
            "FROM InfoConnector ic " +
            "WHERE ic.connectorName LIKE %:search% " +
            "AND ic.timeStamp BETWEEN :startDate AND :endDate " +
            "ORDER BY ic.timeStamp DESC")
    Page<InfoConnector> findBySearchAndTimeStamp(
            @Param("search") String search,
            @Param("startDate") @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @Param("endDate") @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate,
            Pageable pageable);


}

