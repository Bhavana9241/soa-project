package soa.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import soa.model.Orders;
import soa.service.OrdersService;

@RestController
@RequestMapping("api")
public class OrdersController {
OrdersService OS;
public OrdersController(OrdersService OS)
{
	this.OS=OS;
}
@PostMapping("orders")
public Object orders(@RequestBody Orders orders)
{
	return OS.placeOrder(orders);
}
@GetMapping("orders")
public Object getAllOrders()
{
    return OS.getAllOrders();
}
}
