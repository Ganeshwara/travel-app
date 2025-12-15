package com.insurance.travel_app.service;

import com.insurance.travel_app.model.InsuranceRequest;
import com.insurance.travel_app.repository.InsuranceRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.util.Map;

@Service
public class InsuranceService {

    private final InsuranceRepository insuranceRepository;

    public InsuranceService(InsuranceRepository insuranceRepository) {
        this.insuranceRepository = insuranceRepository;
    }

    public double getBaseRate(String coverage, String area, String plan) {
        if (coverage == null || area == null || plan == null) return 0.0;

        if ("ANNUAL".equalsIgnoreCase(coverage)) {
            if ("Plan A".equalsIgnoreCase(plan)) {
                return Map.of(
                        "AREA 1", 100.0, "AREA 2", 150.0, "AREA 3", 200.0
                ).getOrDefault(area.toUpperCase(), 0.0);
            } else if ("Plan B".equalsIgnoreCase(plan)) {
                return Map.of(
                        "AREA 1", 150.0, "AREA 2", 200.0, "AREA 3", 250.0
                ).getOrDefault(area.toUpperCase(), 0.0);
            }
        } else if ("SINGLE".equalsIgnoreCase(coverage)) {
            if ("Plan A".equalsIgnoreCase(plan)) {
                return Map.of(
                        "AREA 1", 10.0, "AREA 2", 15.0, "AREA 3", 20.0, "AREA 4", 5.0
                ).getOrDefault(area.toUpperCase(), 0.0);
            } else if ("Plan B".equalsIgnoreCase(plan)) {
                return Map.of(
                        "AREA 1", 20.0, "AREA 2", 30.0, "AREA 3", 40.0, "AREA 4", 10.0
                ).getOrDefault(area.toUpperCase(), 0.0);
            }
        }
        return 0.0;
    }

    public double calculatePremium(String coverage, String area, String plan, LocalDate startDate, LocalDate endDate) {
        double baseRate = getBaseRate(coverage, area, plan);

        if ("ANNUAL".equalsIgnoreCase(coverage)) {
            if (startDate != null && endDate != null &&
                    Period.between(startDate, endDate).getYears() == 1) {
                return baseRate;
            }
        } else if ("SINGLE".equalsIgnoreCase(coverage)) {
            if (startDate != null && endDate != null) {
                long durationDays = Period.between(startDate, endDate).getDays() + 1;
                return baseRate * durationDays;
            }
        }
        return 0.0;
    }

    public void enrichCustomerDataFromNric(InsuranceRequest request) {
        String nric = request.getNric();
        if (nric == null || nric.length() != 12 || !nric.matches("\\d+")) {
            return;
        }

        try {
            int year = Integer.parseInt(nric.substring(0, 2));
            int month = Integer.parseInt(nric.substring(2, 4));
            int day = Integer.parseInt(nric.substring(4, 6));
            int currentTwoDigitYear = LocalDate.now().getYear() % 100;
            int fullYear = (year > currentTwoDigitYear) ? 1900 + year : 2000 + year;
            int lastDigit = Integer.parseInt(nric.substring(11));

            request.setDateOfBirth(LocalDate.of(fullYear, month, day));
            request.setGender((lastDigit % 2 != 0) ? "Male" : "Female");

        } catch (Exception e) {
            System.err.println("Error enriching NRIC data: " + e.getMessage());
            request.setDateOfBirth(null);
            request.setGender(null);
        }
    }

    public InsuranceRequest saveRequest(InsuranceRequest request) {
        enrichCustomerDataFromNric(request);
        return insuranceRepository.save(request);
    }
}
