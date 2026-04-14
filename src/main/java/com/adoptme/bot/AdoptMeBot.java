package com.adoptme.bot;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.github.bonigarcia.wdm.WebDriverManager;
import com.typesafe.config.Config;
import com.typesafe.config.ConfigFactory;

public class AdoptMeBot {
    private static final Logger logger = LoggerFactory.getLogger(AdoptMeBot.class);
    
    private WebDriver driver;
    private Config config;
    private RobloxAuthenticator authenticator;
    private GameAutomation gameAutomation;

    public AdoptMeBot() {
        this.config = ConfigFactory.load();
        this.authenticator = new RobloxAuthenticator();
        this.gameAutomation = new GameAutomation();
    }

    public void start() {
        logger.info("Starting Adopt Me Bot...");
        try {
            initializeDriver();
            authenticateRoblox();
            launchAdoptMe();
            runFarmingLoop();
        } catch (Exception e) {
            logger.error("Error during bot execution", e);
        } finally {
            shutdown();
        }
    }

    private void initializeDriver() {
        logger.info("Initializing WebDriver...");
        WebDriverManager.chromedriver().setup();
        
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.addArguments("--start-maximized");
        options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
        
        this.driver = new ChromeDriver(options);
        logger.info("WebDriver initialized successfully");
    }

    private void authenticateRoblox() throws InterruptedException {
        logger.info("Authenticating with Roblox...");
        String username = config.getString("roblox.username");
        String password = config.getString("roblox.password");
        
        authenticator.login(driver, username, password);
        logger.info("Authentication successful");
        Thread.sleep(2000);
    }

    private void launchAdoptMe() throws InterruptedException {
        logger.info("Launching Adopt Me game...");
        driver.get("https://www.roblox.com/games/920587237/Adopt-Me");
        
        Thread.sleep(5000);
        logger.info("Adopt Me loaded");
    }

    private void runFarmingLoop() throws InterruptedException {
        logger.info("Starting farming loop...");
        int farmingDuration = config.getInt("bot.farming.duration-minutes");
        long endTime = System.currentTimeMillis() + (farmingDuration * 60 * 1000);
        
        while (System.currentTimeMillis() < endTime) {
            try {
                gameAutomation.feedPets(driver);
                gameAutomation.hatchEggs(driver);
                gameAutomation.collectCurrency(driver);
                
                int interval = config.getInt("bot.farming.interval-seconds");
                Thread.sleep(interval * 1000);
            } catch (Exception e) {
                logger.error("Error in farming cycle", e);
            }
        }
    }

    public void shutdown() {
        logger.info("Shutting down bot...");
        if (driver != null) {
            driver.quit();
        }
        logger.info("Bot shutdown complete");
    }

    public static void main(String[] args) {
        AdoptMeBot bot = new AdoptMeBot();
        bot.start();
    }
}