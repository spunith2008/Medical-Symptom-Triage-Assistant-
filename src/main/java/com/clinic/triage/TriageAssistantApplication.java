package com.clinic.triage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.core.env.Environment;

@SpringBootApplication
public class TriageAssistantApplication {

    private static final Logger log = LoggerFactory.getLogger(TriageAssistantApplication.class);

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(TriageAssistantApplication.class);
        Environment env = app.run(args).getEnvironment();

        String port = env.getProperty("server.port", "8080");
        String activeProfile = String.join(", ", env.getActiveProfiles());
        if (activeProfile.isEmpty()) activeProfile = "default";

        log.info("============================================================================");
        log.info("  THE INTERACTIVE MEDICAL SYMPTOM TRIAGE ASSISTANT");
        log.info("============================================================================");
        log.info("  Application is active and running!");
        log.info("  Active Profile: {}", activeProfile);
        log.info("  Patient Chat UI:    http://localhost:{}/index.html", port);
        log.info("  Nurse Dashboard UI: http://localhost:{}/nurse.html", port);
        log.info("  REST API Base:      http://localhost:{}/api/chat", port);
        log.info("  Nurse API Base:     http://localhost:{}/api/nurse", port);
        log.info("============================================================================");
    }
}
