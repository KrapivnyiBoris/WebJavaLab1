package com.cosmocats.market.security;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.cosmocats.market.controller.ProblemDetailsUtils;
import com.cosmocats.market.controller.ProductController;
import com.cosmocats.market.mapper.ProductDtoMapper;
import com.cosmocats.market.service.PageResult;
import com.cosmocats.market.service.ProductService;

/** The {@code no-auth} profile lets requests through without any authorization header. */
@WebMvcTest(ProductController.class)
@ActiveProfiles("no-auth")
@Import(NoAuthSecurityConfig.class)
class NoAuthSecurityConfigTest {

    private static final String PRODUCTS_URL = "/api/v1/products";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @MockitoBean
    private ProductDtoMapper productMapper;

    @Test
    void shouldReturn200WithoutApiKeyAndBearerToken() throws Exception {
        when(productService.getAllProducts(0, 10)).thenReturn(new PageResult<>(List.of(), 0, 10, 0, 0));

        mockMvc.perform(get(PRODUCTS_URL))
                .andExpect(status().isOk());

        verify(productService).getAllProducts(0, 10);
    }

    @Test
    void shouldStillDenyPathsThatAreNotExplicitlyAllowed() throws Exception {
        mockMvc.perform(get("/not-allowed"))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value(ProblemDetailsUtils.FORBIDDEN_TYPE.toString()))
                .andExpect(jsonPath("$.instance").value("/not-allowed"));
    }
}
