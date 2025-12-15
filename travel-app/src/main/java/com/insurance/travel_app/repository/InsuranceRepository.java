package com.insurance.travel_app.repository;

import com.insurance.travel_app.model.InsuranceRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

public interface InsuranceRepository extends JpaRepository<InsuranceRequest, Long> {
}
