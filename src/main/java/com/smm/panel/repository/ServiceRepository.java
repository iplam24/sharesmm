package com.smm.panel.repository;

import com.smm.panel.entity.Service;
import com.smm.panel.entity.SmmProvider;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ServiceRepository extends JpaRepository<Service, Long> {
    
    @org.springframework.data.jpa.repository.Query("SELECT DISTINCT s.network FROM Service s WHERE s.network IS NOT NULL AND s.provider.isActive = true")
    java.util.List<String> findDistinctNetworks();

    @org.springframework.data.jpa.repository.Query("SELECT DISTINCT s.category FROM Service s WHERE s.network = :network AND s.provider.isActive = true")
    java.util.List<String> findDistinctCategoriesByNetwork(@org.springframework.data.repository.query.Param("network") String network);

    Page<Service> findByProviderIsActiveTrueAndNetworkAndCategoryContainingIgnoreCase(String network, String category, Pageable pageable);
    Page<Service> findByProviderIsActiveTrueAndNetworkContainingIgnoreCase(String network, Pageable pageable);
    Page<Service> findByProviderIsActiveTrueAndCategoryContainingIgnoreCase(String category, Pageable pageable);
    Page<Service> findByProviderIsActiveTrueAndNameContainingIgnoreCase(String name, Pageable pageable);
    Page<Service> findByProviderIsActiveTrueAndActiveTrue(Pageable pageable);
    java.util.List<Service> findByProviderIsActiveTrueAndActiveTrue();
    java.util.List<Service> findByCategory(String category);
    Page<Service> findByProviderIsActiveTrue(Pageable pageable);
    long countByProviderIsActiveTrueAndActiveTrue();
    void deleteByProvider(SmmProvider provider);
}
