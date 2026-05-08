package com.enterprise.core.order;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {

  @Query("select o from CustomerOrder o join fetch o.lines where o.id = :id")
  Optional<CustomerOrder> findByIdWithLines(@Param("id") Long id);

  List<CustomerOrder> findByStatus(OrderStatus status);
}
