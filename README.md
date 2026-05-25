# SauceDemo UI Automation Framework

> Enterprise-grade Selenium WebDriver + TestNG + Page Object Model framework for [SauceDemo](https://www.saucedemo.com).

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 11 |
| Browser Automation | Selenium WebDriver 4.x |
| Test Framework | TestNG 7.x |
| Build Tool | Maven 3.x |
| Driver Management | WebDriverManager |
| Reporting | Extent Reports 5.x |
| Logging | Log4j2 |
| Boilerplate Reduction | Lombok |
| Assertions | TestNG Assert + AssertJ |

---

## Project Structure

```
saucedemo-framework/
├── pom.xml
├── README.md
└── src/
    └── test/
        ├── java/com/saucedemo/
        │   ├── config/
        │   │   └── ConfigReader.java          # Singleton config reader (config.properties)
        │   ├── driver/
        │   │   └── DriverFactory.java         # ThreadLocal WebDriver lifecycle
        │   ├── hooks/
        │   │   └── BaseTest.java              # @BeforeMethod / @AfterMethod for all tests
        │   ├── listeners/
        │   │   └── TestListener.java          # Extent Reports + screenshot on failure
        │   ├── models/
        │   │   ├── UserCredentials.java        # Value object for user data
        │   │   └── CheckoutDetails.java        # Value object for checkout form data
        │   ├── pages/
        │   │   ├── BasePage.java              # Parent POM — reusable Selenium actions
        │   │   ├── LoginPage.java
        │   │   ├── InventoryPage.java
        │   │   ├── CartPage.java
        │   │   └── CheckoutPage.java
        │   ├── tests/
        │   │   ├── LoginTest.java
        │   │   ├── CartTest.java
        │   │   └── CheckoutTest.java
        │   └── utils/
        │       ├── WaitUtil.java              # Centralised explicit waits
        │       ├── ScreenshotUtil.java         # Screenshot capture + file management
        │       └── ExtentReportManager.java    # Singleton Extent Reports setup
        └── resources/
            ├── config.properties              # All external configuration
            ├── log4j2.xml                     # Logging config
            ├── testng.xml                     # Full regression suite
            └── testng-smoke.xml               # Smoke suite
```

---

## Prerequisites

- **Java 11+** — `java -version`
- **Maven 3.6+** — `mvn -version`
- **Google Chrome** (latest)

> WebDriverManager downloads the matching ChromeDriver automatically — no manual setup needed.

---

## Running Tests

### Full regression suite
```bash
mvn test
```

### Smoke suite only
```bash
mvn test -Dsurefire.suiteXmlFiles=src/test/resources/testng-smoke.xml
```

### Override browser (Chrome / Firefox / Edge)
```bash
mvn test -Dbrowser=firefox
```

### Run headless (CI-friendly)
```bash
mvn test -Dheadless=true
```

### Override any config at runtime
```bash
mvn test -Dbrowser=edge -Dheadless=true -Dbase.url=https://www.saucedemo.com
```

---

## Viewing Reports

After a test run, open the HTML report:

```
reports/ExtentReport.html
```

Open it in any browser. Screenshots of failures are embedded inline.

Logs are written to:

```
logs/automation.log
```

---

## Framework Design Principles

### 1. Page Object Model (strict)
- Every page has its own class in `pages/`.
- Locators are declared with `@FindBy` and initialised by `PageFactory`.
- Page classes expose **business-level methods**, not raw element accessors.
- Step definitions / test classes **never** contain `driver.findElement(...)`.

### 2. Centralised Driver Management
- `DriverFactory` is the **only** place where `new ChromeDriver()` is called.
- `ThreadLocal<WebDriver>` allows safe parallel test execution.
- `BaseTest.setUp()` / `tearDown()` manage the lifecycle via TestNG hooks.

### 3. Layered Configuration
- All values live in `src/test/resources/config.properties`.
- `ConfigReader` (singleton) exposes typed accessors.
- Any property can be overridden at runtime via `-Dproperty=value`.

### 4. Reusable Abstractions
- `BasePage` provides centralised `click()`, `type()`, `getText()`, etc.
- `WaitUtil` centralises all explicit-wait logic — no `Thread.sleep()`.
- `ScreenshotUtil` captures and saves screenshots in one call.
- `ExtentReportManager` owns the `ExtentReports` singleton.

### 5. SOLID Principles
| Principle | Application |
|---|---|
| Single Responsibility | Each class has one purpose (page, wait, config, driver) |
| Open/Closed | New pages extend `BasePage` without modifying it |
| Liskov Substitution | All page objects are substitutable for `BasePage` |
| Interface Segregation | Utilities expose small, focused interfaces |
| Dependency Inversion | Pages receive `WebDriver` via constructor injection |

---

## Adding a New Page

1. Create `src/test/java/com/saucedemo/pages/MyNewPage.java`.
2. Extend `BasePage`.
3. Inject `WebDriver` via constructor and call `super(driver)`.
4. Declare locators with `@FindBy`.
5. Write business-level public methods.
6. Return `this` (or the next page) for fluent chaining.

```java
public class MyNewPage extends BasePage {

    @FindBy(id = "some-element")
    private WebElement someElement;

    public MyNewPage(WebDriver driver) {
        super(driver);
    }

    public MyNewPage doSomething() {
        click(someElement);
        return this;
    }
}
```

---

## CI/CD Integration (GitHub Actions example)

```yaml
name: UI Tests
on: [push, pull_request]

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          java-version: '11'
          distribution: 'temurin'
      - name: Run tests
        run: mvn test -Dheadless=true
      - uses: actions/upload-artifact@v4
        if: always()
        with:
          name: test-report
          path: reports/
```
