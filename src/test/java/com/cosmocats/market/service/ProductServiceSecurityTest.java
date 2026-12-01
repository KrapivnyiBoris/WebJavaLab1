package com.cosmocats.market.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import com.cosmocats.market.domain.Product;
import com.cosmocats.market.mapper.ProductEntityMapper;
import com.cosmocats.market.repository.CategoryRepository;
import com.cosmocats.market.repository.ProductRepository;

/**
 * Verifies the {@code @PreAuthorize} rules of {@link ProductServiceImpl} with a tiny Spring context
 * (method security + the service, repositories are mocks), so no database or Docker is needed.
 */
@SpringJUnitConfig(ProductServiceSecurityTest.TestConfig.class)
class ProductServiceSecurityTest {

    private static final Long PRODUCT_ID = 1L;

    @Configuration
    @EnableMethodSecurity
    @Import(ProductServiceImpl.class)
    static class TestConfig {
    }

    @MockitoBean
    private ProductRepository productRepository;

    @MockitoBean
    private CategoryRepository categoryRepository;

    @MockitoBean
    private ProductEntityMapper productEntityMapper;

    @Autowired
    private ProductService productService;

    // ---- reading: COSMO_CAT and COSMO_ADMIN -------------------------------------------------

    @Test
    @WithMockUser(roles = "COSMO_CAT")
    void shouldAllowCosmoCatToReadProducts() {
        when(productRepository.findAll(any(Pageable.class))).thenReturn(Page.empty());

        PageResult<Product> result = productService.getAllProducts(0, 10);

        assertThat(result.content()).isEmpty();
    }

    @Test
    @WithMockUser(roles = "COSMO_ADMIN")
    void shouldAllowCosmoAdminToReadProducts() {
        when(productRepository.findAll(any(Pageable.class))).thenReturn(Page.empty());

        PageResult<Product> result = productService.getAllProducts(0, 10);

        assertThat(result.content()).isEmpty();
    }

    // ---- writing: COSMO_ADMIN only ----------------------------------------------------------

    @Test
    @WithMockUser(roles = "COSMO_ADMIN")
    void shouldAllowCosmoAdminToDeleteProduct() {
        when(productRepository.existsById(PRODUCT_ID)).thenReturn(true);

        productService.deleteProductById(PRODUCT_ID);

        verify(productRepository).deleteById(PRODUCT_ID);
    }

    @Test
    @WithMockUser(roles = "COSMO_CAT")
    void shouldDenyCosmoCatToModifyProducts() {
        Product product = new Product();

        assertThatThrownBy(() -> productService.createProduct(product)).isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> productService.updateProduct(PRODUCT_ID, product))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> productService.deleteProductById(PRODUCT_ID))
                .isInstanceOf(AccessDeniedException.class);

        verifyNoInteractions(productRepository, categoryRepository);
    }

    // ---- everybody else ---------------------------------------------------------------------

    @Test
    @WithMockUser(roles = "GUEST")
    void shouldDenyUserWithUnknownRoleToReadProducts() {
        assertThatThrownBy(() -> productService.getAllProducts(0, 10)).isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> productService.getProductById(PRODUCT_ID))
                .isInstanceOf(AccessDeniedException.class);

        verifyNoInteractions(productRepository);
    }

    @Test
    @WithAnonymousUser
    void shouldDenyAnonymousUserToReadProducts() {
        assertThatThrownBy(() -> productService.getAllProducts(0, 10)).isInstanceOf(AccessDeniedException.class);

        verifyNoInteractions(productRepository);
    }
}