package com.smm.panel.repository;

import com.smm.panel.entity.SavedServer;
import com.smm.panel.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SavedServerRepository extends JpaRepository<SavedServer, Long> {
    List<SavedServer> findByUserOrderByIdDesc(User user);
    Optional<SavedServer> findByUserAndIpAndUsername(User user, String ip, String username);
}
