package soa.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import soa.model.MenuItem;
import soa.service.MenuItemService;

@RestController
@RequestMapping("api")
public class MenuItemController {

    MenuItemService MS;

    public MenuItemController(MenuItemService MS)
    {
        this.MS = MS;
    }

    @GetMapping("menuitems")
    public Object getAllMenuItems()
    {
        return MS.getAllMenuItems();
    }
    @PostMapping("menuitems")
    public Object addMenuItem(@RequestBody MenuItem M)
    {
        return MS.addMenuItem(M);
    }
}