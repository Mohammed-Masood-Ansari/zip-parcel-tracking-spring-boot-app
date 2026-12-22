package com.ansaritech.zip_parcel_spring_boot_bacckend.service;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

/** Thin application-level wrapper around Google's official Gen AI Java SDK. */
@Service
@RequiredArgsConstructor
public class GoogleGenAiService {

    @Value("${google.genai.model:gemini-2.5-flash}")
    private final String model;

    /** Generates text with the Gemini Developer API using the GOOGLE_API_KEY environment variable. */
    public String generateText(String prompt) {
        if (prompt == null || prompt.isBlank()) {
            throw new IllegalArgumentException("Prompt must not be blank");
        }

        try (Client client = new Client()) {
            GenerateContentResponse response = client.models.generateContent(model, prompt, null);
            return response.text();
        }
    }
}
