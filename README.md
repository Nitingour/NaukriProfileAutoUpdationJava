# Naukri Profile Automation

Java 17 + Spring Boot + Selenium starter project.

## Prerequisites

- Java 17
- Maven
- Google Chrome
- Internet connection

Recent Selenium versions can manage the Chrome driver automatically through Selenium Manager.

## Configure credentials

Windows CMD:

    setx NAUKRI_EMAIL "your-email@example.com"
    setx NAUKRI_PASSWORD "your-password"

Restart your terminal/IDE after setting environment variables.

## Configure Job Title

Edit:

    src/main/resources/application.properties

Example:

    naukri.job-title=Senior Java Developer | Spring Boot | Microservices | AWS

## Run

    mvn spring-boot:run

The scheduler runs every 30 minutes.

## Important

The included Selenium selectors are starter selectors. Naukri's UI/DOM can change, so you may need to inspect the current page and update the selectors.

If Naukri presents CAPTCHA or OTP, complete it manually. This project does not attempt to bypass CAPTCHA/OTP.

Do not commit credentials to Git.
