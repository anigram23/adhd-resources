package io.github.anigaut.adhdresources.core.security;

import io.github.anigaut.adhdresources.admin.AdminService;
import io.github.anigaut.adhdresources.core.security.auth.AuthController;
import io.github.anigaut.adhdresources.core.security.jwt.JwtUtil;
import io.github.anigaut.adhdresources.review.ReviewController;
import io.github.anigaut.adhdresources.review.ReviewService;
import io.github.anigaut.adhdresources.reviewer.ReviewerService;
import io.github.anigaut.adhdresources.staticPage.StaticPageController;
import io.github.anigaut.adhdresources.staticPage.StaticPageService;
import io.github.anigaut.adhdresources.staticPageSection.StaticPageSectionController;
import io.github.anigaut.adhdresources.staticPageSection.StaticPageSectionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = {StaticPageController.class, StaticPageSectionController.class, ReviewController.class, AuthController.class},
        properties = "logging.level.root=INFO")
@Import({SecurityConfig.class, CorsConfig.class})
class SecurityConfigTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtUtil jwtUtil;
    @MockitoBean
    private StaticPageService staticPageService;
    @MockitoBean
    private StaticPageSectionService staticPageSectionService;
    @MockitoBean
    private ReviewService reviewService;
    @MockitoBean
    private AdminService adminService;
    @MockitoBean
    private ReviewerService reviewerService;

    @ParameterizedTest
    @ValueSource(strings = {"/static-page/", "/static-page-section/", "/review/"})
    void anonymousCannotCreate(String path) throws Exception {
        mockMvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/static-page/", "/static-page-section/"})
    void reviewerCannotCreateStaticContent(String path) throws Exception {
        mockMvc.perform(post(path).with(user("reviewer@example.com").roles("REVIEWER"))
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanCreateStaticContent() throws Exception {
        mockMvc.perform(post("/static-page/").with(user("admin@example.com").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"slug": "what-is-adhd", "title": "What is ADHD?"}"""))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/static-page-section/").with(user("admin@example.com").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"staticPageId": "7b0c2b52-5f0e-4a51-9c55-0f3f0f6f7a11", "content": "Text", "orderIndex": 0}"""))
                .andExpect(status().isCreated());
    }

    @Test
    void publicRoutesStayOpen() throws Exception {
        mockMvc.perform(get("/static-page/")).andExpect(status().isOk());
        // AuthController itself answers 400 when nobody is logged in.
        mockMvc.perform(get("/auth/me")).andExpect(status().isBadRequest());
    }

    @Test
    void routeWithoutMatcherIsDenied() throws Exception {
        mockMvc.perform(get("/route-without-matcher").with(user("admin@example.com").roles("ADMIN")))
                .andExpect(status().isForbidden());
    }
}
