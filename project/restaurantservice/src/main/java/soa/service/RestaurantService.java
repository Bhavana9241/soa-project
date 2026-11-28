package soa.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import soa.model.Restaurant;
import soa.repository.RestaurantRepository;

@Service
public class RestaurantService {
RestaurantRepository RR;
	
	public RestaurantService(RestaurantRepository RR)
	{
		this.RR = RR;
	}
	
	//Get All restaurants
	public Object getAllRestaurants()
	{
		Map<String, Object> response = new HashMap<>();
		try
		{
			java.util.List<Restaurant> restaurants = RR.findAll(); 
			response.put("code", 200);
			response.put("restaurants", restaurants);
		}catch(Exception e)
		{
			response.put("code", 500);
			response.put("message", e.getMessage());
		}
		return response;
}
	//Add Restaurant
	public Object addRestaurant(Restaurant R)
	{
	    Map<String, Object> response = new HashMap<>();

	    try
	    {
	        Restaurant restaurant = RR.save(R);

	        response.put("code", 200);
	        response.put("message", "Restaurant added successfully");
	        response.put("restaurant", restaurant);

	    }
	    catch(Exception e)
	    {
	        response.put("code", 500);
	        response.put("message", e.getMessage());
	    }

	    return response;
	}
	//Update Restaurant
	public Object updateRestaurant(Long id, Restaurant R)
	{
	    Map<String, Object> response = new HashMap<>();

	    try
	    {
	        if(RR.existsById(id))
	        {
	            R.setId(id);
	            Restaurant restaurant = RR.save(R);

	            response.put("code", 200);
	            response.put("message", "Restaurant updated successfully");
	            response.put("restaurant", restaurant);
	        }
	        else
	        {
	            response.put("code", 404);
	            response.put("message", "Restaurant not found");
	        }
	    }
	    catch(Exception e)
	    {
	        response.put("code", 500);
	        response.put("message", e.getMessage());
	    }

	    return response;
	}
	//Delete Restaurant
	public Object deleteRestaurant(Long id)
	{
	    Map<String, Object> response = new HashMap<>();

	    try
	    {
	        if(RR.existsById(id))
	        {
	            RR.deleteById(id);

	            response.put("code", 200);
	            response.put("message", "Restaurant deleted successfully");
	        }
	        else
	        {
	            response.put("code", 404);
	            response.put("message", "Restaurant not found");
	        }
	    }
	    catch(Exception e)
	    {
	        response.put("code", 500);
	        response.put("message", e.getMessage());
	    }

	    return response;
	}
}