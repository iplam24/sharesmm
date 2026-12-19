package com.smm.panel.repository;

import com.smm.panel.entity.LicenseKey;
import com.smm.panel.entity.LicenseMachine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LicenseMachineRepository extends JpaRepository<LicenseMachine, Long> {
    
    List<LicenseMachine> findByLicenseKey(LicenseKey licenseKey);
    
    Optional<LicenseMachine> findByLicenseKeyAndHwid(LicenseKey licenseKey, String hwid);
    
    long countByLicenseKey(LicenseKey licenseKey);

    void deleteByLicenseKey(LicenseKey licenseKey);
}
