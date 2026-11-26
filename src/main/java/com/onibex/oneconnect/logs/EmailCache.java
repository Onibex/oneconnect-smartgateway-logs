/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Logs.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.logs;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * Service class for managing email caching and expiration.
 * Uses a hash of (level + workspaceId + truncated message) as cache key
 * to prevent duplicate emails for similar log entries within the expiration window.
 */
@Service
public class EmailCache {

    private static final int MAX_CACHE_SIZE = 10_000;
    private static final int MESSAGE_TRUNCATE_LENGTH = 200;

    private final ConcurrentHashMap<String, Long> messageCache = new ConcurrentHashMap<>();
    private long expirationTimeMillis;

    public EmailCache(@Value("${email.cache.expiration.minutes}") long expirationTimeMinutes) {
        this.expirationTimeMillis = TimeUnit.MINUTES.toMillis(expirationTimeMinutes);
    }

    /**
     * Determines whether a notification should be sent for a log entry.
     * Uses a hash of (level + workspaceId + truncated message) as the deduplication key.
     * Messages with different content but same level/workspace will be grouped together.
     *
     * @param level       the log level (ERROR, FATAL, etc.)
     * @param workspaceId the workspace identifier
     * @param message     the log message content
     * @return true if the notification should be sent, false if it was recently sent
     */
    public boolean shouldSendMessage(String level, String workspaceId, String message) {
        long currentTime = System.currentTimeMillis();

        // Evict expired entries
        messageCache.entrySet().removeIf(entry -> currentTime - entry.getValue() > expirationTimeMillis);

        // Prevent unbounded cache growth by enforcing a max size
        if (messageCache.size() >= MAX_CACHE_SIZE) {
            messageCache.clear();
        }

        String cacheKey = buildCacheKey(level, workspaceId, message);
        return messageCache.putIfAbsent(cacheKey, currentTime) == null;
    }

    /**
     * Builds a deterministic cache key from level, workspace, and a truncated portion
     * of the message. Truncation and hashing ensure messages that share a common
     * prefix (e.g. same error type) are deduplicated.
     */
    private String buildCacheKey(String level, String workspaceId, String message) {
        String truncated = message != null && message.length() > MESSAGE_TRUNCATE_LENGTH
                ? message.substring(0, MESSAGE_TRUNCATE_LENGTH)
                : (message != null ? message : "");

        String raw = level + "|" + workspaceId + "|" + truncated;
        return sha256(raw);
    }

    private static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes());
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            // Fallback: use input directly (SHA-256 is guaranteed on all JVMs)
            return input;
        }
    }

    /**
     * Retained for backward compatibility. Uses a generic key; prefer
     * {@link #shouldSendMessage(String, String, String)} for proper deduplication.
     *
     * @deprecated use {@link #shouldSendMessage(String, String, String)} instead
     */
    @Deprecated
    public boolean shouldSendMessage(String message) {
        long currentTime = System.currentTimeMillis();
        messageCache.entrySet().removeIf(entry -> currentTime - entry.getValue() > expirationTimeMillis);
        return messageCache.putIfAbsent(message, currentTime) == null;
    }
}
