# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

A Selenium + TestNG E2E automation framework for `https://www.saucedemo.com/`.

This project sits inside a larger Eclipse workspace (`../`) that also contains `javaTest/`, an
unrelated scratch project — ignore it unless specifically asked about it. `Prject/`, directly
under this directory, is an empty stray nested Eclipse project (metadata + `pom.xml` only, no
source) — leftover clutter, not a real module.

## Commands

Build/test with Maven (Java 17), run from this directory:

```bash
mvn compile              # compile src/main/java (page objects)
mvn test-compile         # compile src/main + src/test
mvn test                 # run the full suite via testng.xml (requires Maven Central access for the surefire-testng provider)
mvn test -Dtest=LoginTest   # run a single test class
```

**Network-restricted environments:** `mvn test` needs to download `org.apache.maven.surefire:surefire-testng` the first time, which fails if Maven Central isn't reachable (common in sandboxed setups where only already-cached `.m2` artifacts resolve). When that happens, bypass Surefire and drive TestNG directly:

```bash
# 1. Force a classpath dump via a debug compile, extract the -classpath argument
mvn -X test-compile > xdebug.txt 2>&1
# (pull the string between "-classpath " and " -sourcepath" out of xdebug.txt into cp.txt)

# 2. Run TestNG directly against that classpath
java -cp "$(cat cp.txt)" org.testng.TestNG -testclass com.saucelabs.tests.LoginTest
```

This actually launches Chrome and runs against the live site — it's not a dry run.

A real Chrome install is required locally; `WebDriverManager` resolves the matching chromedriver at runtime (no manual driver setup needed). Firefox is also wired up (see `ConfigReader`/`BaseTest`) but Chrome is the default.

## Architecture

**Package split is the load-bearing convention:**
- `src/main/java/com.saucelabs.pages` — Page Objects only (`BasePage`, `LoginPage`, `InventoryPage`, `ProductDetailPage`, `CartPage`, `CheckoutStepOnePage`, `CheckoutOverviewPage`, `CheckoutCompletePage`). These compile as main sources, so they must never depend on anything under `src/test` — notably `utils.ConfigReader` is off-limits here, which is why page-level waits use a hardcoded `Duration.ofSeconds(10)` in `BasePage` instead of a configurable value.
- `src/test/java/com.saucelabs.tests` — `BaseTest` (driver lifecycle) plus one test class per functional area (`LoginTest`, `SessionSecurityTest`, `CatalogTest`, `SortTest`, `CartTest`, `CheckoutTest`, `LogoutTest`).
- `src/test/java/utils` — cross-cutting test infrastructure: `ConfigReader` (reads `src/test/resources/config.properties`), `DataProvider` (TestNG data providers), `ScreenshotUtil` (failure screenshots to `test-output/screenshots/`), `TestListener` (wired into `testng.xml`, calls `ScreenshotUtil` on failure by casting the test instance to `BaseTest`).

**`BasePage` doubles as the shared app header/nav component.** Since every logged-in SauceDemo page shares the same cart badge and hamburger menu, `getCartBadgeCount()`, `openCart()`, and `logout()` live on `BasePage` rather than being duplicated per page — page classes just extend it and inherit these.

**`utils.DataProvider` intentionally shadows `org.testng.annotations.DataProvider`.** The class is named `DataProvider` per the framework spec, which collides with TestNG's own annotation if both are imported in one file. The fix: `utils.DataProvider` references the annotation fully-qualified (`@org.testng.annotations.DataProvider`) internally and never imports it. Consuming test classes just `import utils.DataProvider;` and pass `dataProviderClass = DataProvider.class` — no import conflict there since they don't declare their own `@DataProvider` methods.

**`BaseTest.buildChromeOptions()` disables Chrome's Password Manager.** The test credentials (e.g. `secret_sauce`) match Chrome's known-leaked-password list, so Chrome pops a "Change your password" dialog after every login that silently blocks all subsequent clicks. `@BeforeMethod setUp()` launches Chrome with prefs/flags that disable the password manager, leak detection, and the save-password bubble so the suite runs unattended. If tests start failing on element-not-found right after login, check this first before assuming a locator broke.

**Suite composition lives in `testng.xml`**, not annotations — it lists one `<test>` per test class and registers `utils.TestListener` as the suite listener. Adding a new test class means adding it there too, or it won't run under `mvn test`.

**Test data:** `unauthenticatedUrlData` in `utils.DataProvider` intentionally covers only 3 URL paths even though the original test spec had 4 rows for this scenario — two of the spec's test case IDs (`TC_LOGIN_022`, `TC_CATALOG_007`) describe the identical check (unauthenticated access to `inventory.html`), so they collapsed into one data row instead of a duplicate.

## CI/CD

`.github/workflows/ci.yml` runs the full suite via `mvn test` on every push to `main`, then uploads `test-output/` (TestNG's HTML report, including `index.html`) as a build artifact via `if: always()` — so the report is available whether tests pass or fail. `BaseTest` detects `CI=true` (set automatically by GitHub Actions) and switches Chrome to `--headless=new` with an explicit `1920x1080` window size, since Actions runners have no display — this is the only behavioral difference between local and CI runs.
