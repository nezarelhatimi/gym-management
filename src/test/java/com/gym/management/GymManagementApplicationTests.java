package com.gym.management;

import com.gym.management.model.User;
import com.gym.management.model.enums.Role;
import com.gym.management.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
class GymManagementApplicationTests {

    private static final String MEMBER_EMAIL = "yassine@gym.ma";
    private static final String MEMBER_PASSWORD = "member123";
    private static final String TEST_PASSWORD = "test-password";
    private static final String LOGIN_URL = "http://localhost/login";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void contextLoads() {
    }

    @ParameterizedTest
    @ValueSource(strings = {"/subscriptions/my", "/member/checkins", "/member/sessions"})
    void unauthenticatedRequestRedirectsToLogin(String path) throws Exception {
        mvc.perform(get(path))
                .andExpect(redirectedUrl(LOGIN_URL));
    }

    @ParameterizedTest
    @CsvSource({
            "/subscriptions/my, subscription/my",
            "/member/checkins, member/checkins",
            "/member/sessions, member/sessions"
    })
    void signedInMemberCanOpenPersonalPage(String path, String template) throws Exception {
        MockHttpSession session = signIn(MEMBER_EMAIL, MEMBER_PASSWORD);

        mvc.perform(get(path).session(session))
                .andExpect(status().isOk())
                .andExpect(view().name(template));
    }

    @ParameterizedTest
    @CsvSource({
            "GET, /subscriptions/my",
            "GET, /member/checkins",
            "GET, /member/sessions",
            "POST, /subscriptions/subscribe/1",
            "POST, /member/checkins/entry",
            "POST, /member/sessions/1/book"
    })
    void sessionForRemovedAccountRedirectsToLogin(String method, String path) throws Exception {
        User member = new User("Integration", "Member", "stale-session@example.test",
                passwordEncoder.encode(TEST_PASSWORD), null);
        member.addRole(Role.MEMBER);
        Long memberId = userRepository.saveAndFlush(member).getId();
        MockHttpSession session;
        try {
            session = signIn(member.getEmail(), TEST_PASSWORD);
        } finally {
            userRepository.deleteById(memberId);
        }

        mvc.perform(request(HttpMethod.valueOf(method), path).session(session).with(csrf()))
                .andExpect(redirectedUrl(LOGIN_URL));

        assertTrue(session.isInvalid());
    }

    @Test
    void logoutInvalidatesSessionAndRequiresSignInAgain() throws Exception {
        MockHttpSession session = signIn(MEMBER_EMAIL, MEMBER_PASSWORD);

        mvc.perform(post("/logout").session(session).with(csrf()))
                .andExpect(redirectedUrl("/login?logout"));

        assertTrue(session.isInvalid());
        mvc.perform(get("/subscriptions/my"))
                .andExpect(redirectedUrl(LOGIN_URL));
    }

    private MockHttpSession signIn(String email, String password) throws Exception {
        return (MockHttpSession) mvc.perform(formLogin().user(email).password(password))
                .andExpect(redirectedUrl("/dashboard"))
                .andReturn().getRequest().getSession(false);
    }
}
