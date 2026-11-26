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
 * Data transfer object representing workspace information.
 * This class encapsulates the company email and topic prefix related to a workspace.
 */
public class WorkspaceInfoDto {
    private String companyEmail;
    private String topicPrefix;

    /**
     * Retrieves the company email associated with the workspace.
     *
     * @return The company email.
     */
    public String getCompanyEmail(){
        return this.companyEmail;
    }

    /**
     * Sets the company email associated with the workspace.
     *
     * @param companyEmail The company email to set.
     */
    public void setCompanyEmail(String companyEmail){
        this.companyEmail = companyEmail;
    }

    /**
     * Retrieves the topic prefix related to the workspace.
     *
     * @return The topic prefix.
     */
    public String getTopicPrefix(){
        return this.topicPrefix;
    }

    /**
     * Sets the topic prefix related to the workspace.
     *
     * @param topicPrefix The topic prefix to set.
     */
    public void setTopicPrefix(String topicPrefix){
        this.topicPrefix = topicPrefix;
    }
}