/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Logs.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.logs.dto;

/**
 * Request object for email address and workspace ID.
 * This class encapsulates the email address and workspace ID used in email operations.
 */
public class EmailAddRequest {
    String email;
    String workspaceId;

    /**
     * Retrieves the email address.
     *
     * @return The email address.
     */
    public String getEmail(){
        return this.email;
    }

    /**
     * Sets the email address.
     *
     * @param email The email address to set.
     */
    public void setEmail(String email){
        this.email = email;
    }

    /**
     * Retrieves the workspace ID.
     *
     * @return The workspace ID.
     */
    public String getWorkspaceId(){
        return this.workspaceId;
    }

    /**
     * Sets the workspace ID.
     *
     * @param workspaceId The workspace ID to set.
     */
    public void setWorkspaceId(String workspaceId){
        this.workspaceId = workspaceId;
    }
}
