package com.gov.citizenservices.repository;

import com.gov.citizenservices.model.Citizen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CitizenRepository extends JpaRepository<Citizen, Long> {
    Optional<Citizen> findByNationalIdNumber(String nationalIdNumber);
    Optional<Citizen> findByEmail(String email);
    List<Citizen> findByDistrict(String district);
    List<Citizen> findByVerificationStatus(Citizen.VerificationStatus status);
    boolean existsByNationalIdNumber(String nationalIdNumber);
    boolean existsByEmail(String email);
}
