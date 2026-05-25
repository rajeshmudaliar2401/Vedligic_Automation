package com.saucedemo.api.client;

import com.saucedemo.config.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.BeforeClass;

/**
 * BaseApiTest — abstract parent for every API test class.
 *
 * Separation guarantee:
 *  - UI tests extend {@code com.saucedemo.hooks.BaseTest}  (WebDriver lifecycle).
 *  - API tests extend this class                            (no WebDriver, no browser).
 *  - The two hierarchies are completely independent; mixing them is a compile error.
 *
 * What lives here:
 *  - Shared ConfigReader reference available to all subclasses.
 *  - A @BeforeClass hook that subclasses may override (call super first).
 *  - No RestAssured static config here — that is ApiClient's responsibility.
 */
public abstract class BaseApiTest {


    private static final Logger log = LogManager.getLogger(BaseApiTest.class);

    /** Shared config — subclasses read API settings through this reference. */
    protected final ConfigReader config = ConfigReader.getInstance();

    @BeforeClass(alwaysRun = true)
    public void initApiLayer() {
        log.info("Initialising API test class: {}", getClass().getSimpleName());
        // ApiClient initialises itself lazily on first use.
        // Override this method in subclasses to perform per-class setup
        // such as creating test data or fetching auth tokens.


    }
}
