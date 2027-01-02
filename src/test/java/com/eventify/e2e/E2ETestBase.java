package com.eventify.e2e;

import com.eventify.event.ArtistRepository;
import com.eventify.event.CategoryRepository;
import com.eventify.event.EventRepository;
import com.eventify.event.VenueRepository;
import com.eventify.ticket.TicketRepository;
import com.eventify.user.OrganizerApplicationRepository;
import com.eventify.user.Role;
import com.eventify.user.User;
import com.eventify.user.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.time.Duration;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(PageVisitRecorder.class)
abstract class E2ETestBase {

    @LocalServerPort
    private int port;

    @Autowired
    protected UserRepository userRepository;

    @Autowired
    protected TicketRepository ticketRepository;

    @Autowired
    protected EventRepository eventRepository;

    @Autowired
    protected CategoryRepository categoryRepository;

    @Autowired
    protected ArtistRepository artistRepository;

    @Autowired
    protected VenueRepository venueRepository;

    @Autowired
    protected OrganizerApplicationRepository applicationRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    protected WebDriver driver;
    protected WebDriverWait wait;

    @BeforeEach
    void openBrowser() {
        applicationRepository.deleteAll();
        ticketRepository.deleteAll();
        eventRepository.deleteAll();
        venueRepository.deleteAll();
        artistRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--window-size=1280,900", "--no-sandbox", "--force-prefers-reduced-motion");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterEach
    void closeBrowser() {
        if (driver != null) {
            driver.quit();
        }
        applicationRepository.deleteAll();
    }

    protected void open(String path) {
        driver.get("http://localhost:" + port + path);
    }

    protected User createUser(String fullName, String email, String password, Role role) {
        return userRepository.save(new User(fullName, email, passwordEncoder.encode(password), role));
    }

    protected void type(String id, String text) {
        WebElement field = waitFor(id);
        field.clear();
        field.sendKeys(text);
    }

    protected void choose(String id, String visibleText) {
        new Select(waitFor(id)).selectByVisibleText(visibleText);
    }

    protected void click(String id) {
        wait.until(ExpectedConditions.elementToBeClickable(By.id(id))).click();
    }

    protected WebElement waitFor(String id) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.id(id)));
    }

    protected void login(String email, String password) {
        open("/login");
        type("email", email);
        type("password", password);
        click("login-button");
    }

    protected void logout() {
        click("user-menu-toggle");
        click("logout-button");
        wait.until(ExpectedConditions.urlContains("/login?logout"));
    }

    protected String textOf(String id) {
        return waitFor(id).getDomProperty("textContent").trim();
    }

    protected String menuName() {
        return driver.findElement(By.cssSelector("#user-menu-toggle .user-name")).getDomProperty("textContent").trim();
    }
}
