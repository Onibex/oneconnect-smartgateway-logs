/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Logs.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.logs.repositoryLogs;

import com.onibex.oneconnect.logs.model.KeyWords;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository interface for managing KeyWords entities.
 */
public interface KeyWordsRepository extends JpaRepository<KeyWords, Long> {

}
