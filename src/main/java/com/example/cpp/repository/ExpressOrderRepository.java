package com.example.cpp.repository;

import com.example.cpp.entity.ExpressOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;
import java.math.BigDecimal;
import java.util.Collection;


public interface ExpressOrderRepository extends JpaRepository<ExpressOrder, Long> {

    Page<ExpressOrder> findByPublisherIdOrderByIdDesc(Long publisherId, Pageable pageable);

    @Modifying
    @Query("update ExpressOrder o set o.courierId = :courierId, o.status = '已接单' " +
            "where o.id = :orderId and o.status = '待接单' and o.courierId is null and o.publisherId <> :courierId")
    int grabOrder(@Param("orderId") Long orderId, @Param("courierId") Long courierId);

    java.util.List<ExpressOrder> findByCourierIdOrderByIdDesc(Long courierId);

    Page<ExpressOrder> findByCourierIdOrderByIdDesc(Long courierId, Pageable pageable);

    long countByCourierIdAndStatus(Long courierId, String status);

    @Query("select coalesce(sum(o.reward),0) from ExpressOrder o where o.courierId=:courierId and o.status='已完成'")
    BigDecimal sumFinishedReward(@Param("courierId") Long courierId);

    @Query("select coalesce(sum(o.reward),0) from ExpressOrder o where o.publisherId=:publisherId and o.status in :statuses")
    BigDecimal sumRewardByPublisherIdAndStatusIn(@Param("publisherId") Long publisherId, @Param("statuses") Collection<String> statuses);

    @Query("select o from ExpressOrder o where " +
            "(:status is null or o.status = :status) and " +
            "(:building is null or o.deliveryBuilding like %:building%) " +
            "order by o.id desc")
    Page<ExpressOrder> searchAll(@Param("status") String status,
                                 @Param("building") String building,
                                 Pageable pageable);

    @Query("select o from ExpressOrder o where " +
            "(o.publisherId = :userId or o.courierId = :userId) and " +
            "(:status is null or o.status = :status) and " +
            "(:building is null or o.deliveryBuilding like %:building%) " +
            "order by o.id desc")
    Page<ExpressOrder> searchMine(@Param("userId") Long userId,
                                  @Param("status") String status,
                                  @Param("building") String building,
                                  Pageable pageable);

    /**
     * 统计接单者的活跃订单数，排除已提交待审核申诉的订单
     * 申诉中的订单释放接单额度，允许接新单
     */
    @Query("select count(o) from ExpressOrder o where o.courierId = :courierId and o.status in :statuses " +
            "and not exists (select 1 from OrderAppeal a where a.orderId = o.id and a.status = '待审核')")
    long countActiveNotAppealed(@Param("courierId") Long courierId, @Param("statuses") Collection<String> statuses);
}
