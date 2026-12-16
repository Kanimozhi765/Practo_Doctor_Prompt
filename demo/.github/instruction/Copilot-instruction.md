# Copilot Instructions - Practo Doctor Consultation Booking Automation

## Project Overview

Application Name: Practo

Application URL:
https://www.practo.com/

Module Under Test:
https://www.practo.com/doctors

Automation Framework:
Java + Selenium + Cucumber + TestNG + Maven + Page Object Model (POM)

---

# Framework Structure

src/test/java

├── com.setup
│   ├── BaseSteps.java
│   └── Hooks.java
│
├── com.parameters
│   ├── ExcelReader.java
│   ├── PropertyReader.java
│   └── DataProviders.java
│
├── com.pages
│   ├── BasePage.java
│   ├── HomePage.java
│   ├── DoctorSearchPage.java
│   ├── DoctorProfilePage.java
│   └── BookingPage.java
│
├── com.stepDefinitionTestNG
│   └── DoctorConsultationSteps.java
│
└── com.runner
    ├── TestRunnerTestNG.java
    ├── FrameworkUnitTest.java
    └── TestRunnerParallelTest.java

src/test/resources

├── Features
│   └── DoctorConsultationBookingFeature.feature
│
├── ExcelData
│   └── TestData.xlsx
│
├── PropertiesFiles
│   ├── practo.properties
│   ├── doctorsearch.properties
│   └── booking.properties
│
└── extent.properties

target

├── Reports
│   ├── CucumberReport.html
│   ├── ExtentReport
│   ├── Json
│   └── JUnit
│
└── Runner.xml

---

# Business Workflow

Scenario Name:
End-to-End Doctor Consultation Booking

Workflow:

1. Launch Practo application.
2. Click Find Doctors.
3. Select Doctor Specialization.
4. Select Location.
5. Apply Gender Filter.
6. Sort Consultation Fee High To Low.
7. Open First Doctor Profile.
8. Select Available Appointment Slot.
9. Click Book Appointment.
10. Navigate to Mobile Number Verification Page.
11. Enter Invalid Mobile Number.
12. Click Continue To Booking.
13. Validate Mobile Number Error Message.

---

# Test Data

Use the following static test data while generating automation scripts.

| Field | Value |
|---------|---------|
| Specialization | Dermatologist |
| Location | T Nagar |
| Gender | Female |
| Sort Option | Consultation Fee High To Low |
| Invalid Mobile Number | 676767676 |

---

# Expected Validation

## TC_Doctor_01

Validate Dermatologist specialization selection.

Expected:
Dermatologist doctors should be displayed.

---

## TC_Doctor_02

Validate T Nagar location selection.

Expected:
Doctors available in T Nagar should be be displayed.

---

## TC_Doctor_03

Validate Female gender filter.

Expected:
Only Female doctors should be displayed.

---

## TC_Doctor_04

Validate Consultation Fee Sorting.

Expected:
Doctors must be displayed from highest consultation fee to lowest consultation fee.

Automation Assertion:

- Capture all consultation fees.
- Remove currency symbols.
- Convert values into numeric format.
- Verify list is sorted in descending order.

---

## TC_Doctor_05

Validate View Profile Navigation.

Expected:
Doctor profile page should open successfully.

Automation Assertion:

- Doctor Profile heading visible.
- URL contains doctor profile information.

---

## TC_Doctor_06

Validate Slot Selection.

Expected:
User should be redirected to Mobile Number Verification page.

Automation Assertion:

- Mobile Number input field displayed.
- Continue To Booking button displayed.

---

## TC_Doctor_07

Validate Invalid Mobile Number Error Handling.

Test Data:

676767676

Expected Error:

Not a valid mobile number

Expected Guidance Text:

National number Eg: 08123456789

International number Eg: +15107488230

Automation Assertion:

- Error message should be displayed.
- User should not proceed to booking confirmation page.
- Continue button should remain disabled or validation should block further navigation.

---

# Feature File Generation Rules

Generate feature files using Scenario Outline.

Store all test values inside Examples section.

Do not hardcode test data inside Step Definitions.

Example:

Scenario Outline: Verify end-to-end doctor consultation booking workflow

Given User launches Practo application
When User performs doctor search using below data

| Specialization | Location | Gender |
| <Specialization> | <Location> | <Gender> |

And User sorts doctors using "<SortOption>"
And User opens the first available doctor profile
And User selects available slot
Then User should be redirected to mobile verification page
When User enters "<InvalidMobileNumber>"
And User clicks Continue To Booking
Then User should see "<ErrorMessage>"

Examples:

| Specialization | Location | Gender | SortOption | InvalidMobileNumber | ErrorMessage |
| Dermatologist | T Nagar | Female | Fee High To Low | 676767676 | Not a valid mobile number |

---

# Automation Standards

## Selenium

- Use Explicit Wait only.
- Avoid Thread.sleep().
- Use reusable wait methods from BasePage.
- Use Page Object Model.

---

## Locator Strategy

Preferred order:

1. ID
2. Name
3. CSS Selector
4. XPath

Avoid dynamic XPath whenever possible.

---

## Assertions

Use TestNG Assertions.

Every validation should contain meaningful assertion messages.

---

## Logging

Generate informative logs for every major action:

Example:

Launching Application

Selecting Dermatologist Specialization

Selecting T Nagar Location

Applying Female Filter

Sorting Fee High To Low

Opening Doctor Profile

Selecting Available Slot

Validating Error Message

---

## Error Handling

Implement try-catch only where necessary.

Capture screenshots on failure.

Attach screenshots to reports.

---

## Test Data Rules

IMPORTANT:

Never hardcode any business test data in:

- Step Definition
- Page Classes
- Utility Classes

Business data must always originate from:

- Feature File Examples Table
OR
- ExcelData/TestData.xlsx

If both sources exist:

Priority:

Feature File > Excel File

---

# Page Object Rules

HomePage.java

Responsibilities:

- Click Find Doctors

DoctorSearchPage.java

Responsibilities:

- Select Specialization
- Select Location
- Apply Gender Filter
- Sort Fee High To Low
- Open Doctor Profile

DoctorProfilePage.java

Responsibilities:

- View Doctor Details
- Select Available Slot
- Click Book Appointment

BookingPage.java

Responsibilities:

- Enter Mobile Number
- Click Continue
- Validate Error Messages

---

Browser Execution Rule: Execute all automation tests in visible browser mode (Non-Headless). Headless execution is strictly prohibited unless explicitly requested.

# Agent Output Expectations

Whenever generating automation code:

1. Create Feature File.
2. Create Step Definitions.
3. Create Page Objects.
4. Create Locators.
5. Create Assertions.
6. Create Reusable Methods.
7. Follow Existing Framework Structure.
8. Follow POM Design Pattern.
9. Use Explicit Waits only.
10. Keep code production ready and maintainable.