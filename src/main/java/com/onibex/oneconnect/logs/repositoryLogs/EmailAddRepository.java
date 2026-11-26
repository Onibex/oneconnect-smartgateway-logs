/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Logs.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.logs.repositoryLogs;

import com.onibex.oneconnect.logs.model.EmailAdd;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing EmailAdd entities.
 */
public interface EmailAddRepository extends JpaRepository<EmailAdd, Long> {

    /**
     * Retrieves a list of EmailAdd entities by workspace ID.
     *
     * @param workspaceId The workspace ID to search by.
     * @return A list of EmailAdd entities matching the workspace ID.
     */
    List<EmailAdd> findByWorkspaceId(String workspaceId);


    /**
     * Retrieves an EmailAdd entity by email address.
     *
     * @param emailAdd The email address to search by.
     * @return An Optional containing the EmailAdd entity, or empty if not found.
     */
    Optional<EmailAdd> findByEmail(String emailAdd);

    /**
     * Deletes an EmailAdd entity by email address and workspace ID.
     *
     * @param emailAdd The email address to delete.
     * @param workspaceId The workspace ID associated with the email.
     */

    void deleteByEmailAndWorkspaceId(String emailAdd, String workspaceId);
}
