package soa.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import soa.model.MenuItem;
import soa.repository.MenuItemRepository;

@Service
public class MenuItemService {

    MenuItemRepository MR;

    public MenuItemService(MenuItemRepository MR)
    {
        this.MR = MR;
    }

    // Get All Menu Items
    public Object getAllMenuItems()
    {
        Map<String, Object> response = new HashMap<>();

        try
        {
            List<MenuItem> menuItems = MR.findAll();

            response.put("code", 200);
            response.put("menuItems", menuItems);
        }
        catch(Exception e)
        {
            response.put("code", 500);
            response.put("message", e.getMessage());
        }

        return response;
    }
    public Object addMenuItem(MenuItem menuItem)
    {
        Map<String, Object> response = new HashMap<>();

        try
        {
            MenuItem savedMenuItem = MR.save(menuItem);

            response.put("code", 200);
            response.put("menuItem", savedMenuItem);
        }
        catch(Exception e)
        {
            response.put("code", 500);
            response.put("message", e.getMessage());
        }

        return response;
    }
}