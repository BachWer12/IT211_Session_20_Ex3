package com.session20ex03.repository;

import com.session20ex03.entity.AppUser;
import com.session20ex03.entity.PurchaseOrder;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {

    @EntityGraph(attributePaths = {"items", "items.product"})
    List<PurchaseOrder> findAllByUser(AppUser user);
}
