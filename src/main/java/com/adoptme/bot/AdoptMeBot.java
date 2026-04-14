package com.adoptme.bot;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

public class AdoptMeBot {
    private static final Logger logger = LoggerFactory.getLogger(AdoptMeBot.class);
    private WebDriver driver;
    private WebDriverWait wait;
    private long totalMoneyFarmed = 0;
    private long startTime;

    public AdoptMeBot() {
        initializeDriver();
    }

    private void initializeDriver() {
        try {
            WebDriverManager.chromedriver().setup();
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--start-maximized");
            options.addArguments("--disable-blink-features=AutomationControlled");
            options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
            
            driver = new ChromeDriver(options);
            wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            logger.info("WebDriver initialized successfully");
        } catch (Exception e) {
            logger.error("Failed to initialize WebDriver", e);
            throw new RuntimeException("Could not initialize WebDriver", e);
        }
    }

    public void launchGame() {
        try {
            logger.info("Launching Roblox Adopt Me game...");
            driver.get("https://www.roblox.com/games/920587237/Adopt-Me");
            Thread.sleep(5000); // Wait for game to load
            logger.info("Game launched successfully");
            startTime = System.currentTimeMillis();
        } catch (Exception e) {
            logger.error("Failed to launch game", e);
        }
    }

    public void farmMoney(int duration) {
        long endTime = System.currentTimeMillis() + (duration * 60 * 1000);
        int farmCycles = 0;

        while (System.currentTimeMillis() < endTime) {
            try {
                farmCycles++;
                logger.info("Starting farm cycle #" + farmCycles);
                
                // Simulate farming actions (click, wait, repeat)
                performFarmingAction();
                
                // Update money counter
                updateMoneyCounter();
                
                // Log progress every 5 cycles
                if (farmCycles % 5 == 0) {
                    logProgress();
                }
                
                // Small delay between cycles
                Thread.sleep(2000);
            } catch (Exception e) {
                logger.error("Error during farming cycle " + farmCycles, e);
            }
        }

        logger.info("Farming session completed. Total cycles: " + farmCycles);
    }

    private void performFarmingAction() {
        try {
            // Click on money/tasks in game
            // This is a placeholder - adjust selectors based on actual game HTML
            driver.findElement(By.xpath("//*[@id='game-container']")).click();
            Thread.sleep(500);
        } catch (Exception e) {
            logger.debug("Could not perform farming action", e);
        }
    }

    private void updateMoneyCounter() {
        try {
            // Parse and update money from game UI
            // This is a placeholder - adjust based on actual game UI
            String moneyText = driver.findElement(By.xpath("//*[contains(text(), 'Money')]")).getText();
            totalMoneyFarmed += 100; // Placeholder increment
            logger.info("Current money: " + totalMoneyFarmed);
        } catch (Exception e) {
            logger.debug("Could not update money counter", e);
        }
    }

    private void logProgress() {
        long elapsedMinutes = (System.currentTimeMillis() - startTime) / 60000;
        long moneyPerMinute = totalMoneyFarmed / Math.max(elapsedMinutes, 1);
        logger.info("Progress - Elapsed: " + elapsedMinutes + "min | Total Money: " + totalMoneyFarmed + " | Rate: " + moneyPerMinute + "/min");
    }

    public void stop() {
        try {
            if (driver != null) {
                driver.quit();
                logger.info("Bot stopped successfully");
            }
        } catch (Exception e) {
            logger.error("Error stopping bot", e);
        }
    }

    public static void main(String[] args) {
        AdoptMeBot bot = new AdoptMeBot();
        try {
            bot.launchGame();
            bot.farmMoney(60); // Farm for 60 minutes
        } finally {
            bot.stop();
        }
    }
}