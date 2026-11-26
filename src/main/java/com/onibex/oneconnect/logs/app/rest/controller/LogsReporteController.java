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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = {"reporter/controller-logs"}, produces = {"application/json"})
public class LogsReporteController {
    private static final Logger log = LoggerFactory.getLogger(LogsReporteController.class);
    private LogsService logsService;
    private EmailService emailService;


    @Autowired
    LogsReporteController(LogsService logsService, EmailService emailService) {
        this.logsService = logsService;
        this.emailService = emailService;
    }

    @ResponseStatus(HttpStatus.OK)
    @RequestMapping(
            method = {RequestMethod.POST},
            value = {"/logs-consumer"},
            produces = {"application/json", "text/plain"}
    )
    public void logsConsumer(@RequestBody  List<LogsDto> listRequestConsumer) {
        log.info("LogsController::logsConsumer -- Checked the connection with Consumer -- logsSize{}", listRequestConsumer);
        this.logsService.manageLogsConsumer(listRequestConsumer);

    }

    @ResponseStatus(HttpStatus.OK)
    @RequestMapping(
            method = {RequestMethod.POST},
            value = {"/logs-producer"},
            produces = {"application/json", "text/plain"}
    )
    public void logsProducer(@RequestBody List<LogsProducerDto> listRequestProducer) {
        log.info("LogsController::logsProducer -- Checked the connection with Producer -- logsSize{}", listRequestProducer.size());
        this.logsService.manageLogsProducer(listRequestProducer);
    }

    @ResponseStatus(HttpStatus.OK)
    @RequestMapping(
            method = {RequestMethod.POST},
            value = {"/logs-sap"},
            produces = {"application/json", "text/plain"}
    )
    public void logsSap(@RequestBody List<LogsSapDto> listRequestSap) {
        log.info("LogsReporteController::logsSap -- Checked the connection with SAP -- logsSize={}", listRequestSap.size());
        this.logsService.manageLogsSap(listRequestSap);
    }

}
