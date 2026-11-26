/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Logs.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.logs.loghttpsender.service;

import com.google.gson.JsonObject;
import com.onibex.oneconnect.logs.app.rest.controller.LogsController;
import com.onibex.oneconnect.logs.loghttpsender.config.LogHttpSenderConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestTemplate;

@Component
public class LogHttpServiceImpl implements LogHttpService {

    private final LogHttpSenderConfig logHttpSenderConfig;
    private final RestTemplate restTemplate;
    private final Logger logger = LoggerFactory.getLogger(LogHttpServiceImpl.class);

    @Autowired
    public LogHttpServiceImpl(LogHttpSenderConfig logHttpSenderConfig) {
        this.logHttpSenderConfig = logHttpSenderConfig;
        this.restTemplate = new RestTemplate();
    }

    @Override
    public boolean sendLogHttpRequest(JsonObject log) {
        try {
            String destinationUrl = logHttpSenderConfig.getDestiny();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", logHttpSenderConfig.getAuthorizationheader());
            HttpEntity<String> requestEntity = new HttpEntity<>(log.toString(), headers);
            restTemplate.exchange(destinationUrl, HttpMethod.POST, requestEntity, String.class);
            return true;
        } catch (Exception e) {
            logger.warn("Failed to send log to Dynatrace: {}", e.getMessage());
            return false;
        }
    }
}

