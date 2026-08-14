package com.ecommerce.config;

import com.ecommerce.entity.Category;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.Role;
import com.ecommerce.entity.User;
import com.ecommerce.repository.CategoryRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;

@Component
@Profile({"dev", "test"})
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email:}")
    private String adminEmail;

    @Value("${app.admin.password:}")
    private String adminPassword;

    @Value("${app.customer.email:}")
    private String customerEmail;

    @Value("${app.customer.password:}")
    private String customerPassword;

    @Override
    public void run(String... args) throws Exception {
        seedUsers();
        seedCategoriesAndProducts();
    }

    private void seedUsers() {
        if (StringUtils.hasText(adminEmail) && StringUtils.hasText(adminPassword) && !userRepository.existsByEmail(adminEmail.toLowerCase())) {
            User admin = User.builder()
                    .name("System Admin")
                    .email(adminEmail.toLowerCase())
                    .password(passwordEncoder.encode(adminPassword))
                    .role(Role.ROLE_ADMIN)
                    .build();
            userRepository.save(admin);
            log.info("Seeded initial Admin user: {}", adminEmail);
        }

        if (StringUtils.hasText(customerEmail) && StringUtils.hasText(customerPassword) && !userRepository.existsByEmail(customerEmail.toLowerCase())) {
            User customer = User.builder()
                    .name("John Doe")
                    .email(customerEmail.toLowerCase())
                    .password(passwordEncoder.encode(customerPassword))
                    .role(Role.ROLE_CUSTOMER)
                    .build();
            userRepository.save(customer);
            log.info("Seeded initial Customer user: {}", customerEmail);
        }
    }

    private void seedCategoriesAndProducts() {
        if (categoryRepository.count() == 0) {
            Category electronics = categoryRepository.save(Category.builder()
                    .name("Electronics")
                    .description("Gadgets, laptops, smartphones and accessories")
                    .build());

            Category fashion = categoryRepository.save(Category.builder()
                    .name("Fashion")
                    .description("Clothing, shoes and fashion apparel")
                    .build());

            if (productRepository.count() == 0) {
                productRepository.save(Product.builder()
                        .name("Wireless Noise-Canceling Headphones")
                        .description("High quality bluetooth noise-canceling headphones with 30-hour battery life")
                        .price(new BigDecimal("299.99"))
                        .stock(50)
                        .imageUrl("https://images.unsplash.com/photo-1505740420928-5e560c06d30e")
                        .category(electronics)
                        .build());

                productRepository.save(Product.builder()
                        .name("Ergonomic Mechanical Keyboard")
                        .description("RGB backlit mechanical gaming and typing keyboard")
                        .price(new BigDecimal("129.50"))
                        .stock(30)
                        .imageUrl("https://images.unsplash.com/photo-1587829741301-dc798b83add3")
                        .category(electronics)
                        .build());

                productRepository.save(Product.builder()
                        .name("Classic Denim Jacket")
                        .description("Stylish vintage dark blue denim jacket")
                        .price(new BigDecimal("79.95"))
                        .stock(100)
                        .imageUrl("https://images.unsplash.com/photo-1576995853123-5a10305d93c0")
                        .category(fashion)
                        .build());

                log.info("Seeded initial categories and products into database");
            }
        }
    }
}
