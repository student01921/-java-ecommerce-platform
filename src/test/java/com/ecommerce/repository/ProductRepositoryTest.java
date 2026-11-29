package com.ecommerce.repository;

import com.ecommerce.model.Category;
import com.ecommerce.model.Product;
import com.ecommerce.model.Role;
import com.ecommerce.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ProductRepositoryTest {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void saveAndFindProduct() {
        User seller = userRepository.save(User.builder()
                .name("Seller")
                .email("product.seller@example.com")
                .passwordHash("hash")
                .role(Role.SELLER)
                .build());

        User otherSeller = userRepository.save(User.builder()
                .name("Other Seller")
                .email("other.seller@example.com")
                .passwordHash("hash")
                .role(Role.SELLER)
                .build());

        Category category = categoryRepository.save(Category.builder().name("Test Category").build());

        Product product = Product.builder()
                .seller(seller)
                .category(category)
                .name("Test Product")
                .description("A product used by the repository test.")
                .price(new BigDecimal("49.99"))
                .stockQty(25)
                .imageUrl("/images/test.png")
                .status("ACTIVE")
                .build();

        Product saved = productRepository.saveAndFlush(product);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();

        assertThat(productRepository.findById(saved.getId()))
                .isPresent()
                .get()
                .satisfies(found -> {
                    assertThat(found.getName()).isEqualTo("Test Product");
                    assertThat(found.getPrice()).isEqualByComparingTo("49.99");
                    assertThat(found.getStockQty()).isEqualTo(25);
                    assertThat(found.getSeller().getId()).isEqualTo(seller.getId());
                    assertThat(found.getCategory().getId()).isEqualTo(category.getId());
                });

        assertThat(productRepository.findBySellerId(seller.getId()))
                .extracting(Product::getName)
                .containsExactly("Test Product");

        assertThat(productRepository.findBySellerId(otherSeller.getId())).isEmpty();
    }
}
