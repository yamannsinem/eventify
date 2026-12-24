package com.eventify.order;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketOrderRepository extends JpaRepository<TicketOrder, Long> {

    @EntityGraph(attributePaths = {"tickets", "payment", "coupon"}, type = EntityGraph.EntityGraphType.LOAD)
    List<TicketOrder> findByOwnerEmailIgnoreCaseOrderByCreatedAtDescIdDesc(String email);
}
