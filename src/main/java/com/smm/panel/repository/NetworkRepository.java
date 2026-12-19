package com.smm.panel.repository;

import com.smm.panel.entity.Network;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface NetworkRepository extends JpaRepository<Network, Long> {
    Optional<Network> findByName(String name);
}
