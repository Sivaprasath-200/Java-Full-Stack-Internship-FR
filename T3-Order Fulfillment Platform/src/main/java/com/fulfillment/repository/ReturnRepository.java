package com.fulfillment.repository;

import com.fulfillment.model.Return;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReturnRepository extends JpaRepository<Return, Long> {
    List<Return> findAllByOrderByReturnDateDesc();
    List<Return> findByStatusOrderByReturnDateDesc(String status);
    List<Return> findByOrderId(Long orderId);
}
