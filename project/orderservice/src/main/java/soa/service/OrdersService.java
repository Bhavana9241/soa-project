package soa.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import soa.model.OrderItems;
import soa.model.Orders;
import soa.repository.OrdersRepository;

@Service
public class OrdersService {
OrdersRepository OR;
public OrdersService(OrdersRepository OR)
{
	this.OR=OR;
}
public Object placeOrder(Orders orders)
{
	Map<String, Object> response=new HashMap<>();
	try
	{
	for(OrderItems item:orders.getItems())
		item.setOrders(orders);//set parent reference
	OR.save(orders);//Insert
	response.put("code", 200);
	response.put("orderId", orders.getOrderId());
	response.put("status", "order placed successfully");
	
}catch(Exception e)
	{
	response.put("code", 500);
	response.put("message", e.getMessage());
	}
	return response;
}
public Object getAllOrders()
{
    Map<String, Object> response = new HashMap<>();

    try
    {
        response.put("code", 200);
        response.put("orders", OR.findAll());
    }
    catch(Exception e)
    {
        response.put("code", 500);
        response.put("message", e.getMessage());
    }

    return response;
}
}
