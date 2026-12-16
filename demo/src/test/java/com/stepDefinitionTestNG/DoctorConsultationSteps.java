package com.stepDefinitionTestNG;

import com.pages.BookingPage;
import com.pages.DoctorProfilePage;
import com.pages.DoctorSearchPage;
import com.pages.HomePage;
import com.parameters.DataProviders;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;

public final class DoctorConsultationSteps {
    private static final Logger LOG = LoggerFactory.getLogger(DoctorConsultationSteps.class);
    private DoctorSearchPage search;
    private DoctorProfilePage profile;
    private BookingPage booking;
    private String selectedDoctor;

    @Given("User launches Practo application")
    public void launch() {
        LOG.info("Launching Practo and selecting Find Doctors");
        HomePage home = new HomePage();
        home.open();
        home.findDoctors();
        search = new DoctorSearchPage();
        profile = new DoctorProfilePage();
        booking = new BookingPage();
    }

    @When("User searches for {string} near {string}")
    public void search(String specialization, String location) {
        Map<String, String> data = DataProviders.resolveExamples(
                Map.of("Specialization", specialization, "Location", location));
        LOG.info("Searching {} near {}", data.get("Specialization"), data.get("Location"));
        search.search(data.get("Specialization"), data.get("Location"));
    }

    @Then("Doctor results should match specialization {string}")
    public void specialization(String specialization) {
        search.assertSpecialization(specialization);
    }

    @Then("The search locality should be {string}")
    public void locality(String locality) {
        search.assertLocality(locality);
    }

    @When("User applies gender filter {string}")
    public void gender(String gender) {
        LOG.info("Applying {} doctor filter", gender);
        search.gender(gender);
    }

    @Then("The gender filter {string} should be applied to doctor results")
    public void genderApplied(String gender) {
        search.assertGender(gender);
    }

    @When("User sorts doctors using {string}")
    public void sort(String option) {
        LOG.info("Sorting by {}", option);
        search.sort(option);
    }

    @Then("All displayed consultation fees should be in descending order")
    public void feesSorted() {
        List<Integer> fees = search.fees();
        LOG.info("Displayed consultation fees: {}", fees);
        Assert.assertTrue(DoctorSearchPage.descending(fees),
                "All displayed consultation fees must be numerically descending: " + fees);
    }

    @When("User opens the first available doctor profile")
    public void openProfile() {
        selectedDoctor = search.openFirstProfile();
        LOG.info("Opening profile for {}", selectedDoctor);
    }

    @Then("The selected doctor profile should be displayed")
    public void profileDisplayed() {
        profile.assertDoctor(selectedDoctor);
    }

    @When("User selects an available slot")
    public void slot() {
        LOG.info("Selecting a live available appointment slot without confirming a booking");
        profile.assertDoctor(selectedDoctor);
        profile.selectAvailableSlot();
    }

    @Then("User should be redirected to mobile verification page")
    public void mobilePage() {
        booking.assertMobilePage();
    }

    @When("User enters invalid mobile number {string}")
    public void mobile(String number) {
        LOG.info("Entering incomplete mobile number for negative validation");
        booking.enterInvalid(number);
    }

    @When("User clicks Continue To Booking")
    public void continueBooking() {
        booking.continueBooking();
    }

    @Then("User should see {string}")
    public void error(String error) {
        booking.assertError(error);
    }

    @Then("Mobile guidance should contain {string} and {string}")
    public void guidance(String national, String international) {
        booking.assertGuidance(national, international);
    }

    @Then("Booking confirmation should remain blocked")
    public void blocked() {
        booking.assertBlocked();
    }
}
