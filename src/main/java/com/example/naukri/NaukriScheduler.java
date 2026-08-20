package com.example.naukri;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class NaukriScheduler {
    private final NaukriAutomationService automationService;

    public NaukriScheduler(NaukriAutomationService automationService) {
        this.automationService = automationService;
    }

    @Scheduled(fixedRateString = "${naukri.interval}")
    public void updateProfile() {
        System.out.println("Starting Naukri profile update...");
        try {
            automationService.updateResumeHeadline();
            System.out.println("Naukri profile update completed.");
        } catch (Exception e) {
            System.err.println("Naukri automation failed: " + e.getMessage());
        }
    }
}
