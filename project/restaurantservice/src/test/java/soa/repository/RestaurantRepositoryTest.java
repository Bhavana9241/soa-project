
package soa.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import soa.model.Restaurant;
import soa.model.MenuItem;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class RestaurantRepositoryTest {

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private MenuItemRepository menuItemRepository;

    @Test
    void testSaveRestaurant() {

        Restaurant restaurant = new Restaurant();
        restaurant.setName("Spicy Hub");

        Restaurant saved = restaurantRepository.save(restaurant);

        assertNotNull(saved.getId());
        assertEquals("Spicy Hub", saved.getName());
    }

    @Test
    void testFindRestaurantById() {

        Restaurant restaurant = new Restaurant();
        restaurant.setName("Food Palace");

        Restaurant saved = restaurantRepository.save(restaurant);

        Optional<Restaurant> result =
                restaurantRepository.findById(saved.getId());

        assertTrue(result.isPresent());
        assertEquals("Food Palace", result.get().getName());
    }

    @Test
    void testSaveMenuItem() {

        Restaurant restaurant = new Restaurant();
        restaurant.setName("Test Restaurant");

        Restaurant savedRestaurant =
                restaurantRepository.save(restaurant);

        MenuItem item = new MenuItem();
        item.setName("Chicken Biryani");
        item.setPrice(250.0);
        item.setAvailable(true);
        item.setRestaurantId(savedRestaurant.getId());

        MenuItem savedItem = menuItemRepository.save(item);

        assertNotNull(savedItem.getId());
        assertEquals("Chicken Biryani", savedItem.getName());
        assertEquals(250.0, savedItem.getPrice());
    }

    @Test
    void testFindMenuItemsByRestaurantId() {

        Restaurant restaurant = new Restaurant();
        restaurant.setName("Test Restaurant");

        Restaurant savedRestaurant =
                restaurantRepository.save(restaurant);

        MenuItem item1 = new MenuItem();
        item1.setName("Pizza");
        item1.setPrice(200.0);
        item1.setAvailable(true);
        item1.setRestaurantId(savedRestaurant.getId());

        MenuItem item2 = new MenuItem();
        item2.setName("Burger");
        item2.setPrice(120.0);
        item2.setAvailable(true);
        item2.setRestaurantId(savedRestaurant.getId());

        menuItemRepository.save(item1);
        menuItemRepository.save(item2);

        List<MenuItem> items =
                menuItemRepository.findByRestaurantId(
                        savedRestaurant.getId());

        assertEquals(2, items.size());
    }
}
