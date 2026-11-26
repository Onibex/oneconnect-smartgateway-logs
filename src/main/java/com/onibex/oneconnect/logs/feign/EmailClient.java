/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Logs.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.logs.feign;

import com.onibex.oneconnect.logs.dto.EmailRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * Feign client for interacting with the Email service.
 */
@FeignClient(name="email-service", url="${target.url.email}")
public interface EmailClient {

    /**
     * Sends an email request to the Email service.
     *
     * @param emailRequest The email request object containing email details.
     * @return true if the email request was successfully sent; false otherwise.
     */
    @PostMapping("/emailrequest")
    Boolean emailRequest(@RequestBody EmailRequest emailRequest);
}
