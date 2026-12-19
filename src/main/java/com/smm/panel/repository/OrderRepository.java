package com.smm.panel.repository;

import com.smm.panel.entity.Order;
import com.smm.panel.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
    Page<Order> findByUser(User user, Pageable pageable);
    Page<Order> findByUserAndServiceIdIn(User user, java.util.Collection<Long> serviceIds, Pageable pageable);

    @org.springframework.data.jpa.repository.Query("SELECT SUM(o.charge) FROM Order o WHERE LOWER(o.status) = 'completed'")
    java.math.BigDecimal calculateTotalRevenue();

    @org.springframework.data.jpa.repository.Query("SELECT o FROM Order o WHERE LOWER(o.status) = 'completed' AND o.createdAt >= :startDate")
    java.util.List<Order> findCompletedOrdersSince(@org.springframework.data.repository.query.Param("startDate") java.time.LocalDateTime startDate);

    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.data.jpa.repository.Query("UPDATE Order o SET o.provider = null WHERE o.provider = :provider")
    void setProviderToNullForProvider(@org.springframework.data.repository.query.Param("provider") com.smm.panel.entity.SmmProvider provider);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("SELECT o FROM Order o WHERE o.id = :id")
    java.util.Optional<Order> findByIdForUpdate(@org.springframework.data.repository.query.Param("id") Long id);
}
