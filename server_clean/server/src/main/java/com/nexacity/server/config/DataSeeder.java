package com.nexacity.server.config;
import com.nexacity.server.entity.*;
import com.nexacity.server.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
@Slf4j @Component @RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {
    private final ProductRepository products;
    private final RestaurantRepository restaurants;
    private final MenuItemRepository menuItems;
    private final CourseRepository courses;
    private final PostRepository posts;
    @Override public void run(String... args) {
        seedProducts(); seedRestaurants(); seedCourses(); seedPosts();
        log.info("Data seeded OK: {} products, {} restaurants, {} courses",
            products.count(), restaurants.count(), courses.count());
    }
    private void seedProducts() {
        if (products.count() > 0) return;
        Object[][] data = {
            {"iPhone 15 Pro", "Apple smartphone 256GB", "https://images.unsplash.com/photo-1695048133142-1a20484d2569?w=400", "Electronics", "Apple", 89990.0, 99990.0},
            {"Samsung Galaxy S24", "Samsung flagship smartphone", "https://images.unsplash.com/photo-1706439136492-8dc6fcbe5658?w=400", "Electronics", "Samsung", 79990.0, 89990.0},
            {"Nike Air Max 270", "Comfortable running shoes", "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400", "Shoes", "Nike", 12990.0, 15990.0},
            {"Adidas Ultraboost 23", "Performance running shoes", "https://images.unsplash.com/photo-1608231387042-66d1773070a5?w=400", "Shoes", "Adidas", 14990.0, 17990.0},
            {"MacBook Air M2", "Apple laptop 8GB/256GB", "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=400", "Electronics", "Apple", 129990.0, 149990.0},
            {"Sony WH-1000XM5", "Wireless noise-cancelling headphones", "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400", "Electronics", "Sony", 29990.0, 34990.0},
            {"Levis 501 Jeans", "Classic straight jeans", "https://images.unsplash.com/photo-1542272604-787c3835535d?w=400", "Clothes", "Levis", 4990.0, 6990.0},
            {"PlayStation 5", "Sony gaming console", "https://images.unsplash.com/photo-1606813907291-d86efa9b94db?w=400", "Electronics", "Sony", 49990.0, 59990.0},
            {"iPad Pro 12.9", "Apple tablet M2 chip", "https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?w=400", "Electronics", "Apple", 99990.0, 119990.0},
            {"AirPods Pro 2", "Wireless earbuds with ANC", "https://images.unsplash.com/photo-1600294037681-c80b4cb5b434?w=400", "Electronics", "Apple", 19990.0, 24990.0}
        };
        for (Object[] d : data) {
            Product p = new Product();
            p.setTitle((String)d[0]); p.setDescription((String)d[1]); p.setImageUrl((String)d[2]);
            p.setCategory((String)d[3]); p.setBrand((String)d[4]);
            p.setPrice((double)d[5]); p.setOldPrice((double)d[6]);
            p.setStock(100); p.setRating(5); p.setActive(true);
            products.save(p);
        }
    }
    private void seedRestaurants() {
        if (restaurants.count() > 0) return;
        Object[][] data = {
            {"Burger King", "Fast food burgers and fries", "https://images.unsplash.com/photo-1571091718767-18b5b1457add?w=400", "FastFood", 300.0, 149.0, 20, 35},
            {"Pizza Hut", "Italian pizza and pasta", "https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?w=400", "Pizza", 500.0, 199.0, 30, 50},
            {"Sushi Master", "Fresh Japanese sushi rolls", "https://images.unsplash.com/photo-1579871494447-9811cf80d66c?w=400", "Sushi", 400.0, 149.0, 25, 45},
            {"KFC", "Crispy fried chicken", "https://images.unsplash.com/photo-1562967914-608f82629710?w=400", "FastFood", 250.0, 99.0, 15, 30},
            {"Grill House", "Caucasian grill cuisine", "https://images.unsplash.com/photo-1529193591184-b1d58069ecdd?w=400", "Grill", 600.0, 0.0, 35, 60},
            {"Wok & Roll", "Asian noodles and wok", "https://images.unsplash.com/photo-1569058242252-623df8f6d070?w=400", "Asian", 350.0, 99.0, 20, 40}
        };
        for (Object[] d : data) {
            Restaurant r = new Restaurant();
            r.setName((String)d[0]); r.setDescription((String)d[1]);
            r.setImageUrl((String)d[2]); r.setLogoUrl((String)d[2]);
            r.setCuisineType((String)d[3]); r.setMinOrder((double)d[4]);
            r.setDeliveryFee((double)d[5]);
            r.setDeliveryTimeMin((int)d[6]); r.setDeliveryTimeMax((int)d[7]);
            r.setRating(4.5); r.setOpen(true); r.setActive(true);
            Restaurant saved = restaurants.save(r);
            seedMenu(saved.getId(), saved.getName());
        }
    }
    private void seedMenu(Long restaurantId, String name) {
        Object[][] items = {
            {"Classic Burger", "Beef patty, lettuce, tomato, cheese", "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=400", 350.0, 300},
            {"French Fries", "Crispy golden fries", "https://images.unsplash.com/photo-1573080496219-bb080dd4f877?w=400", 150.0, 200},
            {"Cola 0.5L", "Coca-Cola classic", "https://images.unsplash.com/photo-1581636625402-29b2a704ef13?w=400", 100.0, 500},
            {"Combo Set", "Burger + fries + drink", "https://images.unsplash.com/photo-1594212699903-ec8a3eca368f?w=400", 550.0, 800},
            {"Caesar Salad", "Fresh romaine with caesar dressing", "https://images.unsplash.com/photo-1546793665-c74683f339c1?w=400", 280.0, 250}
        };
        for (Object[] d : items) {
            MenuItem m = new MenuItem();
            m.setRestaurantId(restaurantId); m.setName((String)d[0]);
            m.setDescription((String)d[1]); m.setImageUrl((String)d[2]);
            m.setPrice((double)d[3]); m.setWeightGrams((int)d[4]);
            m.setAvailable(true);
            menuItems.save(m);
        }
    }
    private void seedCourses() {
        if (courses.count() > 0) return;
        Object[][] data = {
            {"Android Development", "Build your first Android app", "https://images.unsplash.com/photo-1607252650355-f7fd0460ccdb?w=400", "Programming", "Beginner", 2990.0},
            {"Python for Beginners", "Learn programming basics", "https://images.unsplash.com/photo-1526379879527-8559ecfcaec0?w=400", "Programming", "Beginner", 1990.0},
            {"UI/UX Design", "Design modern interfaces", "https://images.unsplash.com/photo-1561070791-2526d30994b5?w=400", "Design", "Intermediate", 3490.0},
            {"English A1", "Start speaking English today", "https://images.unsplash.com/photo-1434030216411-0b793f4b4173?w=400", "Languages", "Beginner", 0.0},
            {"Machine Learning", "ML with Python and TensorFlow", "https://images.unsplash.com/photo-1555949963-ff9fe0c870eb?w=400", "Programming", "Advanced", 4990.0},
            {"Web Development", "HTML CSS JavaScript React", "https://images.unsplash.com/photo-1547658719-da2b51169166?w=400", "Programming", "Beginner", 2490.0}
        };
        for (Object[] d : data) {
            Course c = new Course();
            c.setTitle((String)d[0]); c.setDescription((String)d[1]); c.setImageUrl((String)d[2]);
            c.setCategory((String)d[3]); c.setLevel((String)d[4]); c.setPrice((double)d[5]);
            c.setFree((double)d[5] == 0); c.setPublished(true);
            c.setTotalLessons(20); c.setStudentsCount(1500); c.setRating(4.8f);
            c.setInstructorName("NexaCity Academy"); c.setDuration(40);
            courses.save(c);
        }
    }
    private void seedPosts() {
        if (posts.count() > 0) return;
        String[] content = {
            "Great day! Just finished the Android development course!",
            "Anyone tried the new Grill House restaurant? Highly recommend!",
            "Made my first order via NexaCity - delivered in 25 minutes!",
            "Learning programming for 3 months now. Making progress!",
            "NexaCity is the best app for city life!"
        };
        for (String c : content) {
            Post p = new Post();
            p.setUserId(1L); p.setContent(c); p.setType("TEXT");
            p.setLikesCount((int)(Math.random()*100));
            posts.save(p);
        }
    }
}