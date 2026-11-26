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
 * Request object for email details.
 * This class encapsulates the email address, subject, HTML body, and name used in email operations.
 */
public class EmailRequest {
    String email ;
    String subject;
    String htmlbody;
    String name;

    public EmailRequest() {
    }

    /**
     * Retrieves the email address.
     *
     * @return The email address.
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the email address.
     *
     * @param email The email address to set.
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Retrieves the email subject.
     *
     * @return The email subject.
     */
    public String getSubject() {
        return subject;
    }

    /**
     * Sets the email subject.
     *
     * @param subject The email subject to set.
     */
    public void setSubject(String subject) {
        this.subject = subject;
    }

    /**
     * Retrieves the HTML body of the email.
     *
     * @return The HTML body of the email.
     */
    public String getHtmlbody() {
        return htmlbody;
    }

    /**
     * Sets the HTML body of the email.
     *
     * @param htmlbody The HTML body to set.
     */
    public void setHtmlbody(String htmlbody) {
        this.htmlbody = htmlbody;
    }

    /**
     * Retrieves the name associated with the email.
     *
     * @return The name associated with the email.
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name associated with the email.
     *
     * @param name The name to set.
     */
    public void setName(String name){ this.name = name;}
}
