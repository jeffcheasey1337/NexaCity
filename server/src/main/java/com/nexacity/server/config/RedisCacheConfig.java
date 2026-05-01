// ════════════════════════════════════════════════════════
// RedisCacheConfig.java — настройка кэширования
// ════════════════════════════════════════════════════════
package com.nexacity.server.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.*;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.*;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableCaching
public class RedisCacheConfig {

    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory factory) {
        // Сериализация через JSON (читается в Redis CLI)
        RedisSerializationContext.SerializationPair<Object> jsonSerializer =
            RedisSerializationContext.SerializationPair.fromSerializer(
                new GenericJackson2JsonRedisSerializer());

        RedisCacheConfiguration defaults = RedisCacheConfiguration.defaultCacheConfig()
            .serializeValuesWith(jsonSerializer)
            .disableCachingNullValues();

        // Индивидуальные TTL для каждого кэша
        Map<String, RedisCacheConfiguration> configs = new HashMap<>();

        // Горячие данные — 5 минут
        configs.put("products",         defaults.entryTtl(Duration.ofMinutes(5)));
        configs.put("product",          defaults.entryTtl(Duration.ofMinutes(5)));
        configs.put("restaurants",      defaults.entryTtl(Duration.ofMinutes(5)));
        configs.put("restaurant",       defaults.entryTtl(Duration.ofMinutes(5)));
        configs.put("events",           defaults.entryTtl(Duration.ofMinutes(5)));
        configs.put("event",            defaults.entryTtl(Duration.ofMinutes(5)));

        // Курсы меняются реже — 15 минут
        configs.put("courses",          defaults.entryTtl(Duration.ofMinutes(15)));
        configs.put("course",           defaults.entryTtl(Duration.ofMinutes(15)));

        // Категории почти не меняются — 1 час
        configs.put("categories",       defaults.entryTtl(Duration.ofHours(1)));

        // Избранные товары — 3 минуты (меняются часто)
        configs.put("featured_products",defaults.entryTtl(Duration.ofMinutes(3)));

        // Профиль пользователя — 10 минут
        configs.put("user_profile",     defaults.entryTtl(Duration.ofMinutes(10)));

        // Промокоды — 5 минут
        configs.put("promo_codes",      defaults.entryTtl(Duration.ofMinutes(5)));

        return RedisCacheManager.builder(factory)
            .cacheDefaults(defaults.entryTtl(Duration.ofMinutes(5)))
            .withInitialCacheConfigurations(configs)
            .build();
    }
}

// ════════════════════════════════════════════════════════
// CachingService.java — @Cacheable на сервисах
// ════════════════════════════════════════════════════════
package com.nexacity.server.service;

import org.springframework.cache.annotation.*;
import org.springframework.stereotype.Service;

@Service
public class CachingService {

    // ── ProductService — кэшируемые методы ────────────────

    // Список продуктов — ключ включает все параметры фильтра
    @Cacheable(value = "products",
               key   = "#categoryId + '_' + #searchQuery + '_' + #page + '_' + #size")
    public Object getProducts(Long categoryId, String searchQuery,
                               Double minPrice, Double maxPrice,
                               String sortBy, int page, int size) {
        return null; // реализация в ProductService
    }

    // Один продукт
    @Cacheable(value = "product", key = "#id")
    public Object getProductById(long id) { return null; }

    // Инвалидировать кэш при обновлении продукта
    @CacheEvict(value = {"product", "products", "featured_products"}, key = "#id")
    public void evictProduct(long id) {}

    // Инвалидировать все продукты категории
    @CacheEvict(value = "products", allEntries = true)
    public void evictAllProducts() {}

    // ── RestaurantService ─────────────────────────────────

    @Cacheable(value = "restaurants", key = "#city + '_' + #cuisine + '_' + #page")
    public Object getRestaurants(String city, String cuisine, int page) { return null; }

    @Cacheable(value = "restaurant", key = "#id")
    public Object getRestaurantById(long id) { return null; }

    @CacheEvict(value = {"restaurant", "restaurants"}, key = "#id")
    public void evictRestaurant(long id) {}

    // ── EventService ──────────────────────────────────────

    @Cacheable(value = "events", key = "#city + '_' + #type + '_' + #page")
    public Object getEvents(String city, String type, int page) { return null; }

    @Cacheable(value = "event", key = "#id")
    public Object getEventById(long id) { return null; }

    @CacheEvict(value = {"event", "events"}, key = "#id")
    public void evictEvent(long id) {}

    // ── CourseService ─────────────────────────────────────

    @Cacheable(value = "courses", key = "#level + '_' + #categoryId + '_' + #page")
    public Object getCourses(String level, Long categoryId, int page) { return null; }

    @Cacheable(value = "course", key = "#id")
    public Object getCourseById(long id) { return null; }

    @CacheEvict(value = {"course", "courses"}, key = "#id")
    public void evictCourse(long id) {}

    // ── CategoryService ───────────────────────────────────

    @Cacheable(value = "categories", key = "#module")
    public Object getCategories(String module) { return null; }

    @CacheEvict(value = "categories", allEntries = true)
    public void evictCategories() {}

    // ── Выборочная инвалидация при создании/обновлении ────

    @Caching(evict = {
        @CacheEvict(value = "products",          allEntries = true),
        @CacheEvict(value = "featured_products",  allEntries = true),
        @CacheEvict(value = "product",           key = "#productId")
    })
    public void onProductUpdated(long productId) {}

    @Caching(evict = {
        @CacheEvict(value = "restaurants", allEntries = true),
        @CacheEvict(value = "restaurant",  key = "#restaurantId")
    })
    public void onRestaurantUpdated(long restaurantId) {}

    @Caching(evict = {
        @CacheEvict(value = "events", allEntries = true),
        @CacheEvict(value = "event",  key = "#eventId")
    })
    public void onEventUpdated(long eventId) {}
}
