@ui
Feature: Find doctors and validate appointment booking input
  Patients can search for doctors near a selected locality,
  refine results, inspect doctor profiles, select available slots,
  and validate mobile number input without confirming an appointment.

  Background:
    Given User launches Practo application

  @TC_Doctor_01 @search @smoke
  Scenario Outline: Select a doctor specialization
    When User searches for "<Specialization>" near "<Location>"
    Then Doctor results should match specialization "<Specialization>"

    Examples:
      | Specialization | Location |
      | Dermatologist  | T Nagar  |

  @TC_Doctor_02 @search
  Scenario Outline: Preserve the selected search locality
    When User searches for "<Specialization>" near "<Location>"
    Then The search locality should be "<Location>"

    Examples:
      | Specialization | Location |
      | Dermatologist  | T Nagar  |

  @TC_Doctor_03 @filters
  Scenario Outline: Apply the gender filter
    When User searches for "<Specialization>" near "<Location>"
    And User applies gender filter "<Gender>"
    Then The gender filter "<Gender>" should be applied to doctor results

    Examples:
      | Specialization | Location | Gender |
      | Dermatologist  | T Nagar  | Female |

  @TC_Doctor_04 @filters
  Scenario Outline: Sort consultation fees numerically from highest to lowest
    When User searches for "<Specialization>" near "<Location>"
    And User applies gender filter "<Gender>"
    And User sorts doctors using "<SortOption>"
    Then All displayed consultation fees should be in descending order

    Examples:
      | Specialization | Location | Gender | SortOption                     |
      | Dermatologist  | T Nagar  | Female | Consultation Fee - High to Low |

  @TC_Doctor_05 @booking
  Scenario Outline: Open the first doctor profile
    When User searches for "<Specialization>" near "<Location>"
    And User applies gender filter "<Gender>"
    And User sorts doctors using "<SortOption>"
    And User opens the first available doctor profile
    Then The selected doctor profile should be displayed

    Examples:
      | Specialization | Location | Gender | SortOption                     |
      | Dermatologist  | T Nagar  | Female | Consultation Fee - High to Low |

  @TC_Doctor_06 @booking
  Scenario Outline: Select a live appointment slot
    When User searches for "<Specialization>" near "<Location>"
    And User applies gender filter "<Gender>"
    And User sorts doctors using "<SortOption>"
    And User opens the first available doctor profile
    And User selects an available slot
    Then User should be redirected to mobile verification page

    Examples:
      | Specialization | Location | Gender | SortOption                     |
      | Dermatologist  | T Nagar  | Female | Consultation Fee - High to Low |

  @TC_Doctor_07 @booking @negative
  Scenario Outline: Reject an invalid mobile number before booking confirmation
    When User searches for "<Specialization>" near "<Location>"
    And User applies gender filter "<Gender>"
    And User sorts doctors using "<SortOption>"
    And User opens the first available doctor profile
    And User selects an available slot
    Then User should be redirected to mobile verification page
    When User enters invalid mobile number "<InvalidMobileNumber>"
    And User clicks Continue To Booking
    Then User should see "<ErrorMessage>"
    And Mobile guidance should contain "<NationalGuidance>" and "<InternationalGuidance>"
    And Booking confirmation should remain blocked

    Examples:
      | Specialization | Location | Gender | SortOption                     | InvalidMobileNumber | ErrorMessage              | NationalGuidance               | InternationalGuidance                |
      | Dermatologist  | T Nagar  | Female | Consultation Fee - High to Low | 676767676           | Not a valid mobile number | National number Eg: 08123456789 | International number Eg: +15107488230 |