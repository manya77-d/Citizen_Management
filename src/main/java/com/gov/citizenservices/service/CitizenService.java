package com.gov.citizenservices.service;

import com.gov.citizenservices.model.Citizen;
import com.gov.citizenservices.model.UserAccount;
import com.gov.citizenservices.repository.CitizenRepository;
import com.gov.citizenservices.repository.UserAccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CitizenService {

    @Autowired
    private CitizenRepository citizenRepository;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public Citizen registerCitizen(Citizen citizen, String password) {
        if (citizenRepository.existsByNationalIdNumber(citizen.getNationalIdNumber())) {
            throw new RuntimeException("National ID already registered.");
        }
        if (citizenRepository.existsByEmail(citizen.getEmail())) {
            throw new RuntimeException("Email already registered.");
        }

        Citizen savedCitizen = citizenRepository.save(citizen);

        // Create user account for the citizen
        UserAccount account = new UserAccount();
        account.setUsername(citizen.getEmail());
        account.setPassword(passwordEncoder.encode(password));
        account.setRole(UserAccount.Role.CITIZEN);
        account.setCitizen(savedCitizen);
        userAccountRepository.save(account);

        return savedCitizen;
    }

    public Citizen verifyIdentity(Long citizenId, Citizen.VerificationStatus status) {
        Citizen citizen = citizenRepository.findById(citizenId)
            .orElseThrow(() -> new RuntimeException("Citizen not found"));
        citizen.setVerificationStatus(status);
        return citizenRepository.save(citizen);
    }

    public Citizen updateProfile(Citizen updated) {
        Citizen existing = citizenRepository.findById(updated.getCitizenId())
            .orElseThrow(() -> new RuntimeException("Citizen not found"));
        existing.setFullName(updated.getFullName());
        existing.setPhone(updated.getPhone());
        existing.setAddress(updated.getAddress());
        existing.setDistrict(updated.getDistrict());
        return citizenRepository.save(existing);
    }

    public Optional<Citizen> getCitizenById(Long id) {
        return citizenRepository.findById(id);
    }

    public Optional<Citizen> getCitizenByEmail(String email) {
        return citizenRepository.findByEmail(email);
    }

    public List<Citizen> getAllCitizens() {
        return citizenRepository.findAll();
    }

    public List<Citizen> getCitizensByStatus(Citizen.VerificationStatus status) {
        return citizenRepository.findByVerificationStatus(status);
    }

    public long countAll() {
        return citizenRepository.count();
    }
}
