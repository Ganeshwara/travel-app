package com.insurance.travel_app.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Data
public class InsuranceRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long policyId; // Primary Key for the DB

    @NotBlank(message = "Coverage is required.")
    private String coverageType;

    @NotBlank(message = "Area of Travel is required.")
    private String areaOfTravel;

    @NotNull(message = "Start Date is required.")
    private LocalDate startDate;

    @NotNull(message = "End Date is required.")
    private LocalDate endDate;

    @NotBlank(message = "A plan must be selected.")
    private String selectedPlan;

    private double finalPrice;

    @NotBlank(message = "Full Name is required.")
    private String fullName;

    @Pattern(regexp = "\\d{12}", message = "NRIC must be 12 digits (yymmddxxxxxx).")
    private String nric;

    private LocalDate dateOfBirth;
    private String gender;

    @Email(message = "Invalid email format (aa@bb.ccc).")
    private String email;

    @Pattern(regexp = "01\\d{7,9}", message = "Mobile must start with 01 and be 9-11 digits.")
    private String mobileNo;

    @NotBlank(message = "Address line 1 is required.")
    private String address1;

    private String address2;

    @Pattern(regexp = "\\d{5}", message = "Post Code must be 5 digits.")
    private String postCode;

    private LocalDate purchaseDate = LocalDate.now();
}
