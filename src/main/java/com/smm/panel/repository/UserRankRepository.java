package com.smm.panel.repository;

import com.smm.panel.entity.UserRank;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UserRankRepository extends JpaRepository<UserRank, Long> {
    List<UserRank> findAllByOrderByMinDepositDesc();
    UserRank findByName(String name);
}
