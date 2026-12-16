# Practo Find Doctors - Selenium Java BDD

Maven + Selenium WebDriver + Cucumber + TestNG, using Page Objects and explicit
waits. Java 17+ is required. The default browser is **visible Chrome**; visible
Edge is also supported. Selenium Manager resolves the matching driver.
No credentials, valid phone numbers, OTPs, payments or confirmed bookings are used.

## Structure

```text
demo/
  pom.xml
  Runner.xml                         optional IDE TestNG suite
  src/test/java/com/
    setup/                           thread-local browser, lifecycle, screenshots
    parameters/                      properties, Excel, Examples-first data resolution
    pages/                           Home, DoctorSearch, DoctorProfile, Booking
    stepDefinitionTestNG/            Cucumber steps, TestNG assertions
    runner/                          TestNG, parallel, JUnit, framework unit tests
  src/test/resources/
    Features/                        seven Scenario Outline cases in three features
    ExcelData/TestData.xlsx           optional fallback, generated from Examples
    PropertiesFiles/                 environment and live-site locators
    extent.properties
  target/Reports/
    CucumberReport.html              embedded step screenshots
    ExtentReport/Spark.html           Extent Spark report
    Screenshots/                     every step, success and failure PNGs
    Json/cucumber.json
    JUnit/cucumber.xml
    rerun.txt
  target/surefire-reports/            TestNG and Maven test results
```

## Run (PowerShell, from this directory)

```powershell
mvn -B test
mvn -B test "-Dbrowser=edge"
mvn -B test "-Dcucumber.filter.tags=@TC_Doctor_07"
mvn -B test "-Dcucumber.filter.tags=@smoke"
mvn -B test "-Dtest=FrameworkUnitTest"
```

All browser runs are non-headless. `-Dheadless=true` fails explicitly instead of
silently changing execution mode. A desktop session and internet access to Practo,
Practo Accounts, Maven Central and Selenium driver downloads are necessary.
Browser sessions are closed after each scenario, even on assertion failure.

Optional runners (choose only one per invocation to avoid duplicate execution):

```powershell
mvn -B test -Pparallel "-Ddataproviderthreadcount=2"
mvn -B test -Pjunit
```

Serial execution is recommended against the public production site. Parallel
execution uses a separate visible browser and thread-local driver per scenario.
The JUnit profile explicitly selects the JUnit provider; assertions still use
TestNG as required. `Runner.xml` is an alternative for IDE TestNG execution;
default Maven execution selects the TestNG runner directly.

## Coverage and assertions

| Case | Checks |
|------|--------|
| TC_Doctor_01 | Specialization in result page title and every displayed doctor card |
| TC_Doctor_02 | Selected locality in input, search request and result title; nonempty results |
| TC_Doctor_03 | Selected gender label, server-request filter and nonempty results |
| TC_Doctor_04 | Every displayed card's consultation fee, parsed numerically, descending with ties |
| TC_Doctor_05 | First result navigates to a doctor URL with matching profile heading |
| TC_Doctor_06 | Dynamically available slot opens mobile verification input and Continue |
| TC_Doctor_07 | Invalid-number error and national/international guidance in Accounts iframe; no confirmation |

### Live-site boundaries

- This is an external UI test framework, not a migrated application. Docker,
  databases, app startup and Playwright are not execution dependencies.
  The browser tier is explicitly Selenium, as requested.
- Locality searches include nearby clinics. The locality test verifies the
  chosen search scope, **not** that every clinic address equals that locality.
- Result cards do not expose a reliable gender field. The gender test verifies
  the selected UI filter and outgoing search URL, **not** the demographic
  correctness of each doctor. Never infer gender from names or photographs.
- Sorting checks all cards on the current results page, not unseen pagination.
  Fewer than two cards fails rather than passing vacuously.
- Availability is live. The first sorted doctor is used, with up to five
  three-day windows checked. No availability fails with an explicit diagnostic;
  it is not skipped or replaced with fabricated data.
- Choosing a slot currently opens booking directly; an additional confirmation
  click is not fabricated. Initial booking uses `Continue`, followed by an
  Accounts iframe whose CTA varies between `Continue to booking` and
  `Continue to request`. Invalid input is submitted once; no OTP action is taken.
- Accounts guidance contains formatting whitespace (e.g. `081234 56789`).
  Guidance assertions normalize whitespace only, preserving wording and digits.
- Network blocks, CAPTCHA, rate limiting and upstream failures remain visible
  test failures. No anti-bot evasion or automatic retries conceal them.

## Data and configuration

Business data lives in feature Examples, not Java steps or Page Objects.
The supplied workbook is derived from the full booking Examples row:

```powershell
mvn -B test-compile exec:java "-Dexec.mainClass=com.parameters.DataProviders" "-Dexec.classpathScope=test"
```

`DataProviders.resolveExamples` supports blank search Examples values falling
back to the single `Booking` workbook row. Nonblank feature values always win.
Other steps receive their business values directly from Examples. The generic
`DataProviders.resolve` helper is available for additional Excel-driven scenarios.
Phone cells are text, preserving formatting and leading zeroes.

Configuration properties can be overridden with `-Dwait.seconds=45`,
`-Dpage.load.seconds=90`, `-Dslot.date.windows=5`, or `-Dbase.url=...`.
Maintain locators in the property resources when the live UI changes.
There are no implicit waits, fixed sleeps, swallowed test failures or fake passes.
The reporting adapter's obsolete transitive Lombok processor is excluded: this
project does not use Lombok, and that processor is incompatible with JDK 25 IDE
compilation. Selenium may warn about an unavailable matching Chrome DevTools
version; the suite uses standard WebDriver APIs and does not require CDP.
If VS Code still displays cached Lombok errors or "Project configuration is not
up-to-date", reload the Maven project in the Java extension (or reload the VS Code
window). The final Maven dependency graph contains no Lombok dependency.

## Reports and screenshots

Open `target/Reports/CucumberReport.html` or `target/Reports/ExtentReport/Spark.html`
after execution. Expand scenario steps to see embedded screenshots. Individual
PNGs are retained under `target/Reports/Screenshots`. Maven `clean` removes generated
reports, so copy evidence elsewhere first if needed.
