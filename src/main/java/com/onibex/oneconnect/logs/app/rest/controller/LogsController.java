/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Logs.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.logs.app.rest.controller;

import com.onibex.oneconnect.logs.domain.dto.*;
import com.onibex.oneconnect.logs.dto.KeyWordsRequest;
import com.onibex.oneconnect.logs.model.EmailAdd;
import com.onibex.oneconnect.logs.model.KeyWords;
import com.onibex.oneconnect.logs.service.EmailService;
import com.onibex.oneconnect.logs.service.LogsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for handling log reports.
 * Provides endpoints for consumers and producers of logs, and for managing keywords and emails.
 */
@RestController
@RequestMapping(value = {"controller-logs"}, produces = {"application/json"})
public class LogsController {
    Logger log = LoggerFactory.getLogger(LogsController.class);
    private LogsService logsService;
    private EmailService emailService;

    @Autowired
    LogsController(LogsService logsService, EmailService emailService) {
        this.logsService = logsService;
        this.emailService = emailService;
    }

    // ── Campos permitidos para ordenar (whitelist de seguridad) ──────────
    private static final List<String> ALLOWED_SORT_FIELDS = List.of(
            "timeStamp", "level", "message", "thread"
    );

    /**
     * Construye un PageRequest con Sort validado.
     * Si el campo no está en la whitelist, usa timeStamp por defecto.
     */
    private PageRequest buildPageRequest(
            int page,
            int size,
            String sortBy,
            String sortDirection
    ) {
        // Validar campo de ordenamiento contra whitelist
        String validatedSortField = ALLOWED_SORT_FIELDS.contains(sortBy)
                ? sortBy
                : "timeStamp";

        Sort.Direction direction = "asc".equalsIgnoreCase(sortDirection)
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;

        return PageRequest.of(page, size, Sort.by(direction, validatedSortField));
    }

    /**
     * Endpoint para logs consumer (PROCESSING / data-engineering01).
     */
    @ResponseStatus(HttpStatus.OK)
    @RequestMapping(
            method = {RequestMethod.GET},
            value = {"/search-logs"},
            produces = {"application/json", "text/plain"}
    )
    public ResponseEntity searchLogsUnified(
            @RequestParam(value = "page") Integer page,
            @RequestParam(value = "size") Integer size,
            @RequestParam(value = "workspaceId") String workspaceId,
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "level", required = false) List<LevelLog> levelList,
            @RequestParam(value = "lastTime", required = false) LastTimeLog lastTime,
            @RequestParam(value = "source", required = false, defaultValue = "ALL") String source,
            @RequestParam(value = "startDate", required = false) String startDate,
            @RequestParam(value = "endDate", required = false) String endDate,
            @RequestParam(value = "sortBy", required = false, defaultValue = "timeStamp") String sortBy,
            @RequestParam(value = "sortDirection", required = false, defaultValue = "desc") String sortDirection
    ) {
        log.info("--> Search unified logs | workspace={} source={} startDate={} endDate={} sortBy={} sortDirection={}",
                workspaceId, source, startDate, endDate, sortBy, sortDirection);

        PageRequest pageable = buildPageRequest(page, size, sortBy, sortDirection);

        return ResponseEntity.ok(
                logsService.searchLogsUnified(workspaceId, search, levelList, lastTime, source, startDate, endDate, pageable)
        );
    }

    /**
     * @deprecated Use /search-logs instead, which returns both consumer and producer logs in a single response.
     *             This endpoint will be removed in a future version.
     */
    @Deprecated
    @ResponseStatus(HttpStatus.OK)
    @RequestMapping(
            method = {RequestMethod.GET},
            value = {"/search-logs-consumer"},
            produces = {"application/json", "text/plain"}
    )
    public ResponseEntity searchLogsConsumer(
            @RequestParam(value = "page") Integer page,
            @RequestParam(value = "size") Integer size,
            @RequestParam(value = "workspaceId") String workspaceId,
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "level", required = false) List<LevelLog> levelList,
            @RequestParam(value = "lastTime", required = false) LastTimeLog lastTime,
            // ── Nuevos parámetros de ordenamiento ──────────────────────────
            @RequestParam(value = "sortBy", required = false, defaultValue = "timeStamp") String sortBy,
            @RequestParam(value = "sortDirection", required = false, defaultValue = "desc") String sortDirection
    ) {
        log.info("--> Checked the search consumer | sortBy={} sortDirection={}", sortBy, sortDirection);

        PageRequest pageable = buildPageRequest(page, size, sortBy, sortDirection);

        return ResponseEntity.ok(
                logsService.searchLogsConsumer(workspaceId, search, levelList, lastTime, pageable)
        );
    }

    /**
     * Endpoint para logs producer (INBOUND / data-engineering00).
     */
    @ResponseStatus(HttpStatus.OK)
    @RequestMapping(
            method = {RequestMethod.GET},
            value = {"/search-logs-producer"},
            produces = {"application/json", "text/plain"}
    )
    public ResponseEntity searchLogsProducer(
            @RequestParam(value = "page") Integer page,
            @RequestParam(value = "size") Integer size,
            @RequestParam(value = "workspaceId") String workspaceId,
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "level", required = false) List<LevelLog> levelList,
            @RequestParam(value = "lastTime", required = false) LastTimeLog lastTime,
            // ── Nuevos parámetros de ordenamiento ──────────────────────────
            @RequestParam(value = "sortBy", required = false, defaultValue = "timeStamp") String sortBy,
            @RequestParam(value = "sortDirection", required = false, defaultValue = "desc") String sortDirection
    ) {
        log.info("--> Checked the search producer | sortBy={} sortDirection={}", sortBy, sortDirection);

        PageRequest pageable = buildPageRequest(page, size, sortBy, sortDirection);

        return ResponseEntity.ok(
                logsService.searchLogsProducer(workspaceId, search, levelList, lastTime, pageable)
        );
    }

    /**
     * Handles GET requests for searching SAP OTEL bridge logs.
     * Mirrors the consumer/producer search: filter by workspace ID, search term, log levels and time range.
     *
     * @param page        the page number for pagination
     * @param size        the page size for pagination
     * @param workspaceId the workspace ID to filter logs
     * @param search      an optional search term to filter logs
     * @param levelList   an optional list of log levels to filter logs
     * @param lastTime    an optional time range to filter logs
     * @return a ResponseEntity containing the search results in a paginated format
     */
    @ResponseStatus(HttpStatus.OK)
    @RequestMapping(
            method = {RequestMethod.GET},
            value = {"/search-logs-sap"},
            produces = {"application/json", "text/plain"}
    )
    public ResponseEntity searchLogsSap(
            @RequestParam(value = "page") Integer page,
            @RequestParam(value = "size") Integer size,
            @RequestParam(value = "workspaceId") String workspaceId,
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "level", required = false) List<LevelLog> levelList,
            @RequestParam(value = "lastTime", required = false) LastTimeLog lastTime) {
        log.info("--> Checked the search SAP");
        PageRequest pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(logsService.searchLogsSap(workspaceId, search, levelList, lastTime, pageable));
    }

    /**
     * Handles POST requests to save or update keywords related to logs.
     * This method processes the provided keywords data and stores it in the system.
     *
     * @param listRequestKeyWord the keywords data to be saved or updated
     * @return a ResponseEntity indicating the result of the operation
     */
    @ResponseStatus(HttpStatus.OK)
    @RequestMapping(
            method = {RequestMethod.POST},
            value = {"/logs-keywords"},
            produces = {"application/json", "text/plain"}
    )
    public ResponseEntity logsKeyWord(@RequestBody KeyWordsDto listRequestKeyWord) {
        log.info("Logs Keyword::logsConsumer -- Checked the connection with Keywords -- logsSize{}", listRequestKeyWord);
        return ResponseEntity.ok(logsService.saveKeyWords(listRequestKeyWord));
    }

    /**
     * Handles GET requests to retrieve all keywords related to logs.
     * This method fetches all the keywords stored in the system.
     *
     * @return a ResponseEntity containing a list of all keywords and an HTTP status of OK
     */
    @ResponseStatus(HttpStatus.OK)
    @RequestMapping(
            method = {RequestMethod.GET},
            value = {"/all-keywords"},
            produces = {"application/json", "text/plain"}
    )
    public ResponseEntity<List<KeyWords>> getAllKeyWords() {
        List<KeyWords> keyWords = logsService.getAllKeyWords();
        return new ResponseEntity<>(keyWords, HttpStatus.OK);
    }

    /**
     * Updates the fields of a specific keyword.
     * This method handles PUT requests to update the keyword identified by the provided ID with the details in the request body.
     *
     * @param id the ID of the keyword to update
     * @param updateRequest the request body containing the updated keyword details
     */
    @PutMapping("/updateKeyword/{id}")
    public void updateFields(@PathVariable Long id, @RequestBody KeyWordsRequest updateRequest) {
        logsService.updateFields(id, updateRequest);
    }

    // -----------CRUD----------
    /**
     * Saves a new email address.
     * This method handles POST requests to save a new email address with the details provided in the request body.
     *
     * @param requestEmailAdd the request body containing the email address details to be saved
     */
    @ResponseStatus(HttpStatus.CREATED)
    @RequestMapping(
            method = {RequestMethod.POST},
            value = {"/saveEmail"},
            produces = {"application/json", "text/plain"}
    )
    public void saveEmail(@RequestBody EmailAddDto requestEmailAdd) {
        emailService.saveEmail(requestEmailAdd);
    }

    /**
     * Retrieves all email addresses.
     * This method handles GET requests to retrieve a list of all email addresses.
     *
     * @return a list of all email addresses
     */
    @ResponseStatus(HttpStatus.OK)
    @RequestMapping(
            method = {RequestMethod.GET},
            value = {"/getAllEmails"},
            produces = {"application/json", "text/plain"}
    )
    public List<EmailAdd> getAllEmails() {
        return emailService.getAllEmails();
    }

    /**
     * Retrieves specific email addresses.
     * This method handles GET requests to retrieve a list specific of all email addresses associate to workspaceId.
     *
     * @return a list of all email addresses
     */
    @ResponseStatus(HttpStatus.OK)
    @RequestMapping(
            method = {RequestMethod.GET},
            value = {"/getEmailWithWorkspaceId/{workspaceId}"},
            produces = {"application/json", "text/plain"}
    )
    public List<EmailAdd> getEmailByWorkspaceId(@PathVariable String workspaceId) {
        return emailService.getEmailByWorkspaceId(workspaceId);
    }

    /**
     * Updates an existing email address entry by its ID.
     * This method handles PUT requests to update an existing email address based on the provided ID.
     *
     * @param id the ID of the email address entry to update
     * @param updatedEmailAdd the new data for the email address entry
     */
    @ResponseStatus(HttpStatus.OK)
    @RequestMapping(
            method = {RequestMethod.PUT},
            value = {"/updateEmailAdd/{id}"},
            produces = {"application/json", "text/plain"}
    )
    public void updateEmail(@PathVariable Long id, @RequestBody EmailAddDto updatedEmailAdd) {
        emailService.updateEmail(id, updatedEmailAdd);
    }

    /**
     * Deletes an email address entry based on the provided email and workspace ID.
     * This method handles DELETE requests to remove an email address entry.
     *
     * @param email the email address to delete
     * @param workspaceId the workspace ID associated with the email address
     */
    @ResponseStatus(HttpStatus.OK)
    @RequestMapping(
            method = {RequestMethod.DELETE},
            value = {"/deleteEmailAdd"},
            produces = {"application/json", "text/plain"}
    )
    public void deleteEmail(@RequestParam String email, @RequestParam String workspaceId) {
        emailService.deleteEmail(email, workspaceId);
    }
}
