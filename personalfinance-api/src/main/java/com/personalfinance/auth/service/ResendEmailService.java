package com.personalfinance.auth.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ResendEmailService {

    private final String resendApiKey;
    private final String fromEmail;
    private final HttpClient httpClient;

    public ResendEmailService(
            @Value("${app.resend.api-key:}") String resendApiKey,
            @Value("${app.resend.from-email:no-reply@example.com}") String fromEmail) {
        this.resendApiKey = resendApiKey;
        this.fromEmail = fromEmail;
        this.httpClient = HttpClient.newHttpClient();
    }

    public void sendEmail(String toEmail, String subject, String html) {
        if (resendApiKey == null || resendApiKey.isBlank()) {
            return;
        }

        String payload = """
                {
                  "from":"%s",
                  "to":["%s"],
                  "subject":"%s",
                  "html":"%s"
                }
                """.formatted(
                escapeJson(fromEmail),
                escapeJson(toEmail),
                escapeJson(subject),
                escapeJson(html));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.resend.com/emails"))
                .header("Authorization", "Bearer " + resendApiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload))
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 300) {
                throw new IllegalStateException("Failed to send email via Resend");
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Failed to send email via Resend", exception);
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to send email via Resend", exception);
        }
    }

    private String escapeJson(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }
}
