package com.smm.panel.repository;

import com.smm.panel.entity.NginxConfig;
import com.smm.panel.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NginxConfigRepository extends JpaRepository<NginxConfig, Long> {
    List<NginxConfig> findByUserOrderByCreatedAtDesc(User user);
    Optional<NginxConfig> findByDomainAndUser(String domain, User user);
    void deleteByDomainAndUser(String domain, User user);
}
