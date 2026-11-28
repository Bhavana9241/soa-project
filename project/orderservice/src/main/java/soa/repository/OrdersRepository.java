package soa.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import soa.model.Orders;

public interface OrdersRepository extends JpaRepository<Orders, Long> {

}
