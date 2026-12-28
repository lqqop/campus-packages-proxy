package com.example.cpp.repository;

import com.example.cpp.entity.ExpressOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Collection;


public interface ExpressOrderRepository extends JpaRepository<ExpressOrder, Long> {
    List<ExpressOrder> findByPublisherIdOrderByIdDesc(Long publisherId);

    @Modifying
    @Query("update ExpressOrder o set o.courierId = :courierId, o.status = '已接单', o.version = o.version + 1 " +
            "where o.id = :orderId and o.status = '待接单' and o.courierId is null and o.publisherId <> :courierId")
    int grabOrder(@Param("orderId") Long orderId, @Param("courierId") Long courierId);

    long countByCourierIdAndStatusIn(Long courierId, Collection<String> statuses);

    List<ExpressOrder> findByCourierIdOrderByIdDesc(Long courierId);

    Page<ExpressOrder> findByStatusAndDeliveryBuilding(String status, String deliveryBuilding, Pageable pageable);

    Page<ExpressOrder> findByStatus(String status, Pageable pageable);

    Page<ExpressOrder> findByDeliveryBuilding(String deliveryBuilding, Pageable pageable);

    long countByCourierIdAndStatus(Long courierId, String status);

    @Query("select coalesce(sum(o.reward),0) from ExpressOrder o where o.courierId=:courierId and o.status='已完成'")
    BigDecimal sumFinishedReward(@Param("courierId") Long courierId);
}
