package com.example.naukri;

import java.time.Duration;
import java.util.List;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class NaukriAutomationService {

    @Value("${naukri.email}")
    private String email;

    @Value("${naukri.password}")
    private String password;

    @Value("${naukri.job-title}")
    private String jobTitle;

    @Value("${naukri.headless:false}")
    private boolean headless;

    public void updateResumeHeadline() {
        ChromeOptions options = new ChromeOptions();

        if (headless) {
            options.addArguments("--headless=new");
        }

        options.addArguments("--start-maximized");

        WebDriver driver = new ChromeDriver(options);

        try {
            WebDriverWait wait = new WebDriverWait(
                    driver, Duration.ofSeconds(20));

            driver.get("https://www.naukri.com/");

            // Login
            WebElement loginButton = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.xpath("//a[contains(text(),'Login')]")
                    )
            );
            loginButton.click();

            WebElement emailField = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.xpath(
                                    "//input[@placeholder='Enter your active Email ID / Username']"
                            )
                    )
            );
            emailField.sendKeys(email);

            WebElement passwordField = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.xpath("//input[@type='password']")
                    )
            );
            passwordField.sendKeys(password);

            WebElement loginSubmit = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.xpath("//button[contains(text(),'Login')]")
                    )
            );
            loginSubmit.click();

            // Allow time for OTP/CAPTCHA/manual login if required.
            Thread.sleep(5000);

            // Open profile directly after login.
            driver.get("https://www.naukri.com/mnjuser/profile");
            Thread.sleep(3000);

            JavascriptExecutor js = (JavascriptExecutor) driver;

            /*
             * First check whether the Resume Headline editor is already open.
             * The DOM confirmed by the user contains:
             * textarea#resumeHeadlineTxt
             */
            WebElement headlineField = null;

            List<WebElement> existingFields =
                    driver.findElements(By.id("resumeHeadlineTxt"));

            for (WebElement field : existingFields) {
                if (field.isDisplayed()) {
                    headlineField = field;
                    break;
                }
            }

            /*
             * If the editor is not open, open it from the Resume Headline
             * section. Use the known Naukri DOM selector rather than searching
             * for visible text "Edit", which has been timing out.
             */
            if (headlineField == null) {

                WebElement resumeHeadlineSection = wait.until(
                        ExpectedConditions.presenceOfElementLocated(
                                By.id("lazyResumeHead")
                        )
                );

                js.executeScript(
                        "arguments[0].scrollIntoView({block:'center'});",
                        resumeHeadlineSection
                );

                WebElement resumeHeadlineEdit = wait.until(
                        ExpectedConditions.presenceOfElementLocated(
                                By.xpath(
                                        "//*[@id='lazyResumeHead']" +
                                                "/div/div/div[1]/span[2]"
                                )
                        )
                );

                js.executeScript(
                        "arguments[0].scrollIntoView({block:'center'});",
                        resumeHeadlineEdit
                );

                js.executeScript(
                        "arguments[0].click();",
                        resumeHeadlineEdit
                );

                headlineField = wait.until(
                        ExpectedConditions.visibilityOfElementLocated(
                                By.id("resumeHeadlineTxt")
                        )
                );
            }

            /*
             * Read current headline and toggle exactly one trailing dot.
             */
            String currentHeadline =
                    headlineField.getDomProperty("value");

            if (currentHeadline == null ||
                    currentHeadline.trim().isEmpty()) {
                throw new IllegalStateException(
                        "Resume Headline could not be read."
                );
            }

            String updatedHeadline;

            if (currentHeadline.endsWith(".")) {
                updatedHeadline = currentHeadline.substring(
                        0, currentHeadline.length() - 1
                );
            } else {
                updatedHeadline = currentHeadline + ".";
            }

            headlineField.clear();
            headlineField.sendKeys(updatedHeadline);

            /*
             * Save the Resume Headline form.
             */
            WebElement saveButton = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.xpath(
                                    "//form[@name='resumeHeadlineForm']" +
                                            "//button[@type='submit' and " +
                                            "contains(normalize-space(),'Save')]"
                            )
                    )
            );

            js.executeScript(
                    "arguments[0].click();",
                    saveButton
            );

            System.out.println(
                    "Resume Headline updated successfully: " +
                            updatedHeadline
            );

        } catch (Exception e) {
            System.err.println(
                    "Naukri profile update FAILED: " + e.getMessage()
            );
            e.printStackTrace();
            throw new RuntimeException(
                    "Naukri profile update failed", e
            );
        } finally {
            driver.quit();
        }
    }
}