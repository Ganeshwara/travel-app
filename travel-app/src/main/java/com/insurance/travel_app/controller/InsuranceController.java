package com.insurance.travel_app.controller;

import com.insurance.travel_app.model.InsuranceRequest;
import com.insurance.travel_app.service.InsuranceService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.support.SessionStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
@Controller
@SessionAttributes("insuranceRequest")
public class InsuranceController {
    private final InsuranceService insuranceService;

    public InsuranceController(InsuranceService insuranceService) {
        this.insuranceService = insuranceService;
    }

    @ModelAttribute("insuranceRequest")
    public InsuranceRequest setupForm() {
        return new InsuranceRequest();
    }

// PAGE 1: Choose coverage, area, and dates

    @GetMapping("/")
    public String stepOne(Model model) {
        return "page1";
    }

    @PostMapping("/page2")
    public String processStepOne(
            @Valid @ModelAttribute("insuranceRequest") InsuranceRequest request,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors() && (result.hasFieldErrors("coverageType") || result.hasFieldErrors("areaOfTravel") || result.hasFieldErrors("startDate") || result.hasFieldErrors("endDate"))) {
            return "step1";
        }

        // Ensure annual coverage duration is exactly 1 year (+1 day due to date calculation)
        if ("ANNUAL".equalsIgnoreCase(request.getCoverageType())) {
            LocalDate expectedEndDate = request.getStartDate().plusYears(1).minusDays(1);
            if (!request.getEndDate().isEqual(expectedEndDate)) {
                // If dates are wrong, add a manual error
                model.addAttribute("dateError", "Annual trip must be for exactly 1 year (365 days).");
                return "step1";
            }
        }

        long durationDays = ChronoUnit.DAYS.between(request.getStartDate(), request.getEndDate()) + 1;

        double priceA = insuranceService.calculatePremium(
                request.getCoverageType(),
                request.getAreaOfTravel(),
                "Plan A",
                request.getStartDate(),
                request.getEndDate()
        );
        double priceB = insuranceService.calculatePremium(
                request.getCoverageType(),
                request.getAreaOfTravel(),
                "Plan B",
                request.getStartDate(),
                request.getEndDate()
        );

        model.addAttribute("durationDays", durationDays);
        model.addAttribute("priceA", priceA);
        model.addAttribute("priceB", priceB);

        return "page2";
    }

    // PAGE 2: Choose Plan (A or B)

    @PostMapping("/page3")
    public String processStepTwo(
            @ModelAttribute("insuranceRequest") InsuranceRequest request,
            @RequestParam("selectedPlan") String selectedPlan,
            @RequestParam("finalPrice") double finalPrice) {

        request.setSelectedPlan(selectedPlan);
        request.setFinalPrice(finalPrice);

        return "page3";
    }

    //PAGE 3: Enter Customer Details

    @PostMapping("/page4")
    public String processStepThree(
            @Valid @ModelAttribute("insuranceRequest") InsuranceRequest request,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            return "page3"; // Return to page3.html to show validation errors
        }

        insuranceService.enrichCustomerDataFromNric(request);

        return "page4";
    }

    // PAGE 4: Summary and Confirmation

    @PostMapping("/confirm")
    public String confirmPurchase(
            @ModelAttribute("insuranceRequest") InsuranceRequest finalRequest,
            SessionStatus status,
            RedirectAttributes redirectAttributes) {

        InsuranceRequest savedRequest = insuranceService.saveRequest(finalRequest);

        status.setComplete();

        redirectAttributes.addFlashAttribute("policyId", savedRequest.getPolicyId());
        return "redirect:/page5";
    }

    @GetMapping("/page5")
    public String showSuccess() {
        return "page5";
    }
}
