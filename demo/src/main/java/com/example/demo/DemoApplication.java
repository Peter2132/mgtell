package com.example.demo;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;

@SpringBootApplication
@RequiredArgsConstructor
public class DemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }

    @Bean
    CommandLineRunner init(RoleRepository roleRepository,
                           UserRepository userRepository,
                           BrandRepository brandRepository,
                           CategoryRepository categoryRepository,
                           PhoneRepository phoneRepository,
                           OrderRepository orderRepository,
                           PasswordEncoder passwordEncoder) {
        return args -> {

            if (roleRepository.count() == 0) {
                Role roleAdmin = new Role();
                roleAdmin.setName("ROLE_ADMIN");

                Role roleManager = new Role();
                roleManager.setName("ROLE_MANAGER");

                Role roleUser = new Role();
                roleUser.setName("ROLE_USER");

                roleRepository.saveAll(Arrays.asList(roleAdmin, roleManager, roleUser));
                System.out.println("Роли созданы: ADMIN, MANAGER, USER");
            }


            if (userRepository.count() == 0) {
                Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                        .orElseThrow(() -> new RuntimeException("Роль ADMIN не найдена"));
                Role managerRole = roleRepository.findByName("ROLE_MANAGER")
                        .orElseThrow(() -> new RuntimeException("Роль MANAGER не найдена"));
                Role userRole = roleRepository.findByName("ROLE_USER")
                        .orElseThrow(() -> new RuntimeException("Роль USER не найдена"));


                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setName("Администратор Системы");
                admin.setEmail("admin@phoneshop.ru");
                admin.setRoles(new HashSet<>(Arrays.asList(adminRole, managerRole, userRole)));

                User manager = new User();
                manager.setUsername("manager");
                manager.setPassword(passwordEncoder.encode("manager123"));
                manager.setName("Менеджер Магазина");
                manager.setEmail("manager@phoneshop.ru");
                manager.setRoles(new HashSet<>(Arrays.asList(managerRole, userRole)));

                User user = new User();
                user.setUsername("user");
                user.setPassword(passwordEncoder.encode("user123"));
                user.setName("Иван Иванов");
                user.setEmail("user@example.com");
                user.setRoles(new HashSet<>(Arrays.asList(userRole)));

                userRepository.saveAll(Arrays.asList(admin, manager, user));
                System.out.println("Тестовые пользователи созданы");
                System.out.println("Админ: admin / admin123");
                System.out.println("Менеджер: manager / manager123");
                System.out.println("Пользователь: user / user123");
            }


            if (brandRepository.count() == 0) {
                Brand apple = new Brand();
                apple.setName("Apple");
                apple.setCountry("США");

                Brand samsung = new Brand();
                samsung.setName("Samsung");
                samsung.setCountry("Южная Корея");

                Brand xiaomi = new Brand();
                xiaomi.setName("Xiaomi");
                xiaomi.setCountry("Китай");

                brandRepository.saveAll(Arrays.asList(apple, samsung, xiaomi));

                Category smartphones = new Category();
                smartphones.setName("Смартфоны");

                Category tablets = new Category();
                tablets.setName("Планшеты");

                Category accessories = new Category();
                accessories.setName("Аксессуары");

                categoryRepository.saveAll(Arrays.asList(smartphones, tablets, accessories));


                Brand savedApple = brandRepository.findByName("Apple").orElse(apple);
                Brand savedSamsung = brandRepository.findByName("Samsung").orElse(samsung);
                Brand savedXiaomi = brandRepository.findByName("Xiaomi").orElse(xiaomi);

                Category savedSmartphones = categoryRepository.findByName("Смартфоны").orElse(smartphones);


                Phone phone1 = new Phone();
                phone1.setModel("iPhone 15 Pro");
                phone1.setPrice(BigDecimal.valueOf(99990));
                phone1.setColor("Титан");
                phone1.setStorage(256);
                phone1.setRam(8);
                phone1.setScreenSize("6.1\"");
                phone1.setCamera("48 Мп");
                phone1.setBattery("3274 mAh");
                phone1.setProcessor("A17 Pro");
                phone1.setOs("iOS 17");
                phone1.setStock(50);
                phone1.setBrand(savedApple);
                phone1.setCategory(savedSmartphones);

                Phone phone2 = new Phone();
                phone2.setModel("Samsung Galaxy S24");
                phone2.setPrice(BigDecimal.valueOf(79990));
                phone2.setColor("Черный");
                phone2.setStorage(256);
                phone2.setRam(12);
                phone2.setScreenSize("6.2\"");
                phone2.setCamera("50 Мп");
                phone2.setBattery("4000 mAh");
                phone2.setProcessor("Snapdragon 8 Gen 3");
                phone2.setOs("Android 14");
                phone2.setStock(30);
                phone2.setBrand(savedSamsung);
                phone2.setCategory(savedSmartphones);

                Phone phone3 = new Phone();
                phone3.setModel("Xiaomi 14");
                phone3.setPrice(BigDecimal.valueOf(59990));
                phone3.setColor("Зеленый");
                phone3.setStorage(256);
                phone3.setRam(12);
                phone3.setScreenSize("6.36\"");
                phone3.setCamera("50 Мп");
                phone3.setBattery("4610 mAh");
                phone3.setProcessor("Snapdragon 8 Gen 3");
                phone3.setOs("Android 14");
                phone3.setStock(40);
                phone3.setBrand(savedXiaomi);
                phone3.setCategory(savedSmartphones);

                phoneRepository.saveAll(Arrays.asList(phone1, phone2, phone3));
                System.out.println("Тестовые телефоны созданы");
            }

            if (orderRepository.count() == 2) {

                User user = userRepository.findByUsername("admin")
                        .orElseThrow(() -> new RuntimeException("Тестовый пользователь не найден"));

                Order order = new Order();
                order.setUser(user);
                order.setStatus("DELIVERED");
                order.setTotalAmount(BigDecimal.valueOf(99990));
                order.setShippingAddress("г. Москва, ул. Тверская, д. 1, кв. 10");
                order.setPaymentMethod("CARD");
                order.setOrderDate(LocalDateTime.now());
                order.setOrderNumber("ORD-TEST-1");

                orderRepository.save(order);

                System.out.println("Тестовый заказ создан для пользователя user");
            }


        };
    }
}