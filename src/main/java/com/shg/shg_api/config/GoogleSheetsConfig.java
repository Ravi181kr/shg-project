
package com.shg.shg_api.config;

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.SheetsScopes;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.GoogleCredentials;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.ByteArrayInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Collections;

@Configuration
public class GoogleSheetsConfig {

    @Value("${google.sheets.credentials-path:}")
    private String credentialsPath;

    @Value("${google.sheets.credentials-json:}")
    private String credentialsJson;

    @Bean
    public Sheets googleSheetsService()
            throws IOException, GeneralSecurityException {

        GoogleCredentials credentials;

        // Railway: Read credentials from environment variable
        if (credentialsJson != null && !credentialsJson.isBlank()) {

            try (InputStream inputStream =
                    new ByteArrayInputStream(
                            credentialsJson.getBytes(StandardCharsets.UTF_8))) {

                credentials = GoogleCredentials.fromStream(inputStream);
            }

        }
        // Local development: Read credentials from file
        else if (credentialsPath != null && !credentialsPath.isBlank()) {

            try (FileInputStream inputStream =
                    new FileInputStream(credentialsPath)) {

                credentials = GoogleCredentials.fromStream(inputStream);
            }

        } else {
            throw new IllegalStateException(
                    "Google Sheets credentials are not configured."
            );
        }

        credentials = credentials.createScoped(
                Collections.singleton(
                        SheetsScopes.SPREADSHEETS_READONLY
                )
        );

        return new Sheets.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                GsonFactory.getDefaultInstance(),
                new HttpCredentialsAdapter(credentials))
                .setApplicationName("SHG Information System")
                .build();
    }
}
