/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Logs.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.logs.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Feign client for interacting with the Builder service.
 */
@FeignClient(name = "builder-service", url = "${target.url.builder}")
public interface BuilderClient {

    /**
     * Retrieves information related to a workspace from the Builder service.
     *
     * @param workspaceId The identifier of the workspace.
     * @return Information related to the workspace as a JSON string.
     */
    @GetMapping("/workspace/getInfoWithWorkspaceId")
    String getInfoWithWorkspaceId(@RequestParam("workspace_id") String workspaceId);
}
