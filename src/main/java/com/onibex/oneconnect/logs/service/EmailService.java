/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Logs.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.logs.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.onibex.oneconnect.logs.EmailCache;
import com.onibex.oneconnect.logs.domain.dto.EmailAddDto;
import com.onibex.oneconnect.logs.domain.dto.LogsDto;
import com.onibex.oneconnect.logs.domain.dto.LogsProducerDto;
import com.onibex.oneconnect.logs.dto.EmailRequest;
import com.onibex.oneconnect.logs.dto.WorkspaceInfoDto;
import com.onibex.oneconnect.logs.feign.BuilderClient;
import com.onibex.oneconnect.logs.feign.EmailClient;
import com.onibex.oneconnect.logs.model.EmailAdd;
import com.onibex.oneconnect.logs.repositoryLogs.EmailAddRepository;
import com.onibex.oneconnect.logs.repositoryLogs.LogsProducerRepository;
import com.onibex.oneconnect.logs.repositoryLogs.LogsRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StreamUtils;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.HtmlUtils;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service class for managing email operations including sending and receiving emails.
 * Only sends notifications for log levels ERROR and FATAL.
 * Uses EmailCache with composite key (level + workspace + truncated message) to prevent
 * duplicate/bombardment emails.
 */
@Service
public class EmailService {

    /** Log levels that trigger email notifications. */
    private static final Set<String> ALERT_LEVELS = Set.of("ERROR", "FATAL");

    BuilderClient builderClient;
    LogsRepository logsRepository;
    LogsProducerRepository logsProducerRepository;
    EmailAddRepository emailAddRepository;
    EmailClient emailClient;
    EmailCache emailCache;
    private static final String FORMAT_DATE = "dd-MM-yyyy HH:mm:ss";
    private static final String NOT_AVAILABLE = "N/A";
    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    /** Company logo, base64-encoded once at startup for inline embedding in alert emails. */
    private static final String LOGO_BASE64 = loadLogoBase64();

    private static String loadLogoBase64() {
        try (var inputStream = new ClassPathResource("logo-onibex-web.jpg").getInputStream()) {
            byte[] bytes = StreamUtils.copyToByteArray(inputStream);
            return Base64.getEncoder().encodeToString(bytes);
        } catch (IOException e) {
            log.warn("Could not load company logo for email template: {}", e.getMessage());
            return null;
        }
    }

    @Autowired
    public EmailService(
            LogsRepository logsRepository,
            BuilderClient builderClient,
            LogsProducerRepository logsProducerRepository,
            EmailClient emailClient,
            EmailAddRepository emailAddRepository,
            EmailCache emailCache
    ) {
        this.logsRepository = logsRepository;
        this.builderClient = builderClient;
        this.emailClient = emailClient;
        this.logsProducerRepository = logsProducerRepository;
        this.emailAddRepository = emailAddRepository;
        this.emailCache = emailCache;
    }

    /**
     * Determines if a log level should trigger an email alert.
     */
    private static boolean isAlertLevel(String level) {
        return level != null && ALERT_LEVELS.contains(level.toUpperCase());
    }

    /**
     * Processes an email consumer request. Only sends notifications for ERROR or FATAL levels.
     * Uses the composite cache key to prevent duplicate emails within the expiration window.
     */
    public void getEmailConsumer(LogsDto request) {
        if (!isAlertLevel(request.getLevel())) {
            return;
        }

        try {
            String workspaceId = request.getOneConnectWorkspaceId();
            String infoFromRemote = builderClient.getInfoWithWorkspaceId(workspaceId);

            ObjectMapper objectMapper = new ObjectMapper();
            WorkspaceInfoDto workspaceInfoDTO = objectMapper.readValue(infoFromRemote, WorkspaceInfoDto.class);

            String companyEmail = workspaceInfoDTO.getCompanyEmail();
            String topicPrefix = workspaceInfoDTO.getTopicPrefix();

            List<String> emailsFromDatabase = getAllEmailsAddByWorkspaceId(workspaceId);

            List<String> allEmails = new ArrayList<>();
            allEmails.add(companyEmail);
            allEmails.addAll(emailsFromDatabase);

            String subject = "Action Required: " + request.getLevel() + " Logs Detected";
            String message = request.getMessage();

            if (emailCache.shouldSendMessage(request.getLevel(), workspaceId, message)) {
                sendEmails(allEmails, subject, request.getLevel(), message, topicPrefix, getDateFromString(request.getTimeStamp()));
                log.info("Processing Email sent for level={} workspace={}", request.getLevel(), workspaceId);
            } else {
                log.debug("Processing Email message was recently sent and will not be resent yet. level={} workspace={}", request.getLevel(), workspaceId);
            }

        } catch (Exception e) {
            log.error("Error getEmailConsumer: {}", e.getMessage(), e);
        }
    }

    /**
     * Processes an email producer request. Only sends notifications for ERROR or FATAL levels.
     * Uses the composite cache key to prevent duplicate emails within the expiration window.
     */
    public void getEmailProducer(LogsProducerDto requestProducer) {
        if (!isAlertLevel(requestProducer.getLevel())) {
            return;
        }

        try {
            String workspaceId = requestProducer.getOneConnectWorkspaceId();
            String infoFromRemote = builderClient.getInfoWithWorkspaceId(workspaceId);

            ObjectMapper objectMapper = new ObjectMapper();
            WorkspaceInfoDto workspaceInfoDTO = objectMapper.readValue(infoFromRemote, WorkspaceInfoDto.class);

            String companyEmail = workspaceInfoDTO.getCompanyEmail();
            String topicPrefix = workspaceInfoDTO.getTopicPrefix();

            List<String> emailsFromDatabase = getAllEmailsAddByWorkspaceId(workspaceId);

            List<String> allEmails = new ArrayList<>();
            allEmails.add(companyEmail);
            allEmails.addAll(emailsFromDatabase);

            String subject = "Action Required: " + requestProducer.getLevel() + " Logs Detected";
            String message = requestProducer.getMessage();

            if (emailCache.shouldSendMessage(requestProducer.getLevel(), workspaceId, message)) {
                sendEmails(allEmails, subject, requestProducer.getLevel(), message, topicPrefix, getDateFromString(requestProducer.getTimeStamp()));
                log.info("Inbound Email sent for level={} workspace={}", requestProducer.getLevel(), workspaceId);
            } else {
                log.debug("Inbound Email message was recently sent and will not be resent yet. level={} workspace={}", requestProducer.getLevel(), workspaceId);
            }
        } catch (Exception e) {
            log.error("Error getEmailProducer: {}", e.getMessage(), e);
        }
    }

    /**
     * Sends emails to a list of recipients. If any individual send fails, the error is logged
     * but the method continues attempting remaining recipients.
     */
    private Boolean sendEmails(List<String> emails, String subject, String level, String message, String sapLink, Date timestamp) {
        int successCount = 0;
        int failCount = 0;

        String htmlBody = buildAlertEmailHtml(level, message, sapLink, timestamp);

        for (String email : emails) {
            try {
                EmailRequest bodySend = new EmailRequest();
                bodySend.setEmail(email);
                bodySend.setSubject(subject);
                bodySend.setHtmlbody(htmlBody);

                this.emailClient.emailRequest(bodySend);
                successCount++;
            } catch (Exception e) {
                failCount++;
                log.error("Error sending email to {}: {}", email, e.getMessage(), e);
            }
        }

        boolean allSent = failCount == 0;
        if (!allSent) {
            log.warn("Email sending completed: {} sent, {} failed out of {} total", successCount, failCount, emails.size());
        }
        return allSent;
    }

    /**
     * Builds the HTML body for a log-level alert email, with the company logo embedded inline
     * (as a base64 data URI, since the downstream email sender does not support attachments).
     */
    private String buildAlertEmailHtml(String level, String message, String sapLink, Date timestamp) {
        boolean isFatal = "FATAL".equalsIgnoreCase(level);
        String accentColor = isFatal ? "#7f1d1d" : "#d32f2f";
        String levelLabel = level == null ? NOT_AVAILABLE : level.toUpperCase();
        String safeMessage = HtmlUtils.htmlEscape(message == null ? NOT_AVAILABLE : message).replace("\n", "<br>");
        String safeSapLink = sapLink == null || sapLink.isBlank() ? NOT_AVAILABLE : HtmlUtils.htmlEscape(sapLink);
        String formattedTimestamp = timestamp == null ? NOT_AVAILABLE : new SimpleDateFormat(FORMAT_DATE).format(timestamp);
        String logoImg = LOGO_BASE64 == null
                ? "<span style=\"font-size:18px;font-weight:700;color:#1a2b4c;\">Onibex</span>"
                : "<img src=\"data:image/jpeg;base64," + LOGO_BASE64 + "\" alt=\"Onibex\" height=\"36\" style=\"display:block;border:0;\">";

        return """
                <!DOCTYPE html>
                <html lang="en">
                <body style="margin:0;padding:0;background-color:#f4f5f7;font-family:Arial,Helvetica,sans-serif;">
                  <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" style="background-color:#f4f5f7;padding:32px 16px;">
                    <tr>
                      <td align="center">
                        <table role="presentation" width="600" cellpadding="0" cellspacing="0" style="max-width:600px;width:100%%;background-color:#ffffff;border-radius:8px;overflow:hidden;">
                          <tr>
                            <td style="padding:24px 32px;border-bottom:1px solid #eceff1;">%s</td>
                          </tr>
                          <tr>
                            <td style="background-color:%s;padding:16px 32px;">
                              <span style="color:#ffffff;font-size:16px;font-weight:bold;">&#9888; Action Required: %s Logs Detected</span>
                            </td>
                          </tr>
                          <tr>
                            <td style="padding:32px;">
                              <p style="margin:0 0 24px 0;color:#37474f;font-size:14px;line-height:1.5;">
                                A new <strong>%s</strong> level log was detected. Details are provided below:
                              </p>
                              <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" style="border-collapse:collapse;">
                                <tr>
                                  <td style="padding:8px 0;color:#78909c;font-size:12px;text-transform:uppercase;letter-spacing:.04em;width:140px;vertical-align:top;">Level</td>
                                  <td style="padding:8px 0;">
                                    <span style="display:inline-block;background-color:%s;color:#ffffff;font-size:12px;font-weight:bold;padding:4px 10px;border-radius:12px;">%s</span>
                                  </td>
                                </tr>
                                <tr>
                                  <td style="padding:8px 0;color:#78909c;font-size:12px;text-transform:uppercase;letter-spacing:.04em;vertical-align:top;">SAP Link</td>
                                  <td style="padding:8px 0;color:#263238;font-size:14px;">%s</td>
                                </tr>
                                <tr>
                                  <td style="padding:8px 0;color:#78909c;font-size:12px;text-transform:uppercase;letter-spacing:.04em;vertical-align:top;">Timestamp</td>
                                  <td style="padding:8px 0;color:#263238;font-size:14px;">%s</td>
                                </tr>
                                <tr>
                                  <td style="padding:8px 0;color:#78909c;font-size:12px;text-transform:uppercase;letter-spacing:.04em;vertical-align:top;">Message</td>
                                  <td style="padding:12px;color:#37474f;font-size:13px;font-family:'Courier New',monospace;background-color:#f5f5f5;border-left:3px solid %s;border-radius:4px;word-break:break-word;">%s</td>
                                </tr>
                              </table>
                            </td>
                          </tr>
                          <tr>
                            <td style="padding:16px 32px;background-color:#fafafa;border-top:1px solid #eceff1;">
                              <p style="margin:0;color:#90a4ae;font-size:11px;line-height:1.5;">
                                This is an automated notification from OneConnect. Please do not reply to this email.
                              </p>
                            </td>
                          </tr>
                        </table>
                      </td>
                    </tr>
                  </table>
                </body>
                </html>
                """.formatted(logoImg, accentColor, levelLabel, levelLabel, accentColor, levelLabel, safeSapLink, formattedTimestamp, accentColor, safeMessage);
    }

    private Date getDateFromString(String dateString) {
        SimpleDateFormat format = new SimpleDateFormat(FORMAT_DATE);
        try {
            return format.parse(dateString);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }


    /**
     * Saves a new email entry.
     */
    public void saveEmail(EmailAddDto requestEmailAdd) {
        Optional<EmailAdd> existingEmail = emailAddRepository.findByEmail(requestEmailAdd.getEmailAdd());
        List<EmailAdd> existingWorkspaceId = emailAddRepository.findByWorkspaceId(requestEmailAdd.getWorkspaceId());
        if (existingEmail.isPresent() && !existingWorkspaceId.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email with workspaceId exists.");
        }

        EmailAdd entityEmail = new EmailAdd();
        entityEmail.setEmail(requestEmailAdd.getEmailAdd());
        entityEmail.setWorkspaceId(requestEmailAdd.getWorkspaceId());
        emailAddRepository.save(entityEmail);
    }

    public List<EmailAdd> getAllEmails() {
        return emailAddRepository.findAll();
    }

    public List<EmailAdd> getEmailByWorkspaceId(String workspaceId) {
        return emailAddRepository.findByWorkspaceId(workspaceId);
    }

    public void updateEmail(Long id, EmailAddDto updatedEmailAdd) {
        emailAddRepository.findById(id).ifPresent(email -> {
            email.setEmail(updatedEmailAdd.getEmailAdd());
            email.setWorkspaceId(updatedEmailAdd.getWorkspaceId());
            emailAddRepository.save(email);
        });
    }

    @Transactional
    public void deleteEmail(String email, String workspaceId) {
        emailAddRepository.deleteByEmailAndWorkspaceId(email, workspaceId);
    }

    public List<String> getAllEmailsAddByWorkspaceId(String workspaceId) {
        List<EmailAdd> emailsEntity = emailAddRepository.findByWorkspaceId(workspaceId);
        return emailsEntity.stream()
                .map(EmailAdd::getEmail)
                .collect(Collectors.toList());
    }

}