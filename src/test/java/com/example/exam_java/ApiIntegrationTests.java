package com.example.exam_java;

import com.example.exam_java.entity.Role;
import com.example.exam_java.entity.User;
import com.example.exam_java.repository.ProductRepository;
import com.example.exam_java.repository.UserRepository;
import com.example.exam_java.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiIntegrationTests {

    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired ProductRepository products;
    @Autowired PasswordEncoder encoder;
    @Autowired JwtService jwtService;

    String adminToken;
    String userToken;

    @BeforeEach
    void setUp() {
        products.deleteAll();
        users.deleteAll();
        User admin = users.save(User.builder().name("Admin Test").email("admin@exemple.local")
                .passwordHash(encoder.encode("AdminPass!123")).role(Role.ADMIN).build());
        User user = users.save(User.builder().name("User Test").email("user@exemple.local")
                .passwordHash(encoder.encode("UserPass!1234")).role(Role.USER).build());
        adminToken = jwtService.generateToken(admin);
        userToken = jwtService.generateToken(user);
    }

    private ResultActions json(org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder b,
                               String token, String body) throws Exception {
        if (token != null) b.header("Authorization", "Bearer " + token);
        return mvc.perform(b.contentType(MediaType.APPLICATION_JSON).content(body));
    }

    @Test
    void registerCreatesUserRoleAndHidesSecrets() throws Exception {
        json(post("/api/auth/register"), null,
                "{\"name\":\"  Awa Diop \",\"email\":\"  AWA@Exemple.LOCAL \",\"password\":\"MotDePasse!1\"}")
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.name").value("Awa Diop"))
                .andExpect(jsonPath("$.email").value("awa@exemple.local"))
                .andExpect(content().string(not(containsString("password"))))
                .andExpect(content().string(not(containsString("$2"))));
    }

    @Test
    void registerWithRoleIsRejected() throws Exception {
        json(post("/api/auth/register"), null,
                "{\"name\":\"Awa\",\"email\":\"a@exemple.local\",\"password\":\"MotDePasse!1\",\"role\":\"ADMIN\"}")
                .andExpect(status().isBadRequest());
        org.junit.jupiter.api.Assertions.assertFalse(users.existsByEmail("a@exemple.local"));
    }

    @Test
    void registerDuplicateEmailAfterNormalizationReturns409() throws Exception {
        json(post("/api/auth/register"), null,
                "{\"name\":\"Dup\",\"email\":\" USER@exemple.local\",\"password\":\"MotDePasse!1\"}")
                .andExpect(status().isConflict());
    }

    @Test
    void loginSuccessAndGenericFailures() throws Exception {
        json(post("/api/auth/login"), null, "{\"email\":\"USER@exemple.local\",\"password\":\"UserPass!1234\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(900))
                .andExpect(jsonPath("$.accessToken").isNotEmpty());
        json(post("/api/auth/login"), null, "{\"email\":\"inconnu@exemple.local\",\"password\":\"x\"}")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Identifiants invalides"));
        json(post("/api/auth/login"), null, "{\"email\":\"user@exemple.local\",\"password\":\"mauvais\"}")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Identifiants invalides"));
        json(post("/api/auth/login"), null, "{mal formé")
                .andExpect(status().isBadRequest());
    }

    @Test
    void tokensMissingOrInvalidReturn401() throws Exception {
        mvc.perform(get("/api/products")).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
        mvc.perform(get("/api/products").header("Authorization", "Bearer abc.def.ghi"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/products").header("Authorization", "Bearer " + adminToken + "x"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void userCanReadProductsButNotWriteNorListUsers() throws Exception {
        mvc.perform(get("/api/products").header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk());
        json(post("/api/products"), userToken, "{\"name\":\"Clavier\",\"price\":12.34}")
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/users").header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
        org.junit.jupiter.api.Assertions.assertEquals(0, products.count());
    }

    @Test
    void adminProductCrudAndValidation() throws Exception {
        String loc = json(post("/api/products"), adminToken,
                "{\"name\":\"  Clavier  \",\"description\":null,\"price\":12.34}")
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.name").value("Clavier"))
                .andExpect(jsonPath("$.price").value(12.34))
                .andReturn().getResponse().getHeader("Location");

        mvc.perform(get(loc).header("Authorization", "Bearer " + adminToken)).andExpect(status().isOk());
        json(put(loc), adminToken, "{\"name\":\"Souris\",\"price\":1}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Souris"));
        json(put(loc), adminToken, "{\"name\":\"Souris\",\"price\":1.230}")
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.price").exists());
        json(post("/api/products"), adminToken, "{\"name\":\"A\",\"price\":0}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.price").exists());
        mvc.perform(delete(loc).header("Authorization", "Bearer " + adminToken)).andExpect(status().isNoContent());
        mvc.perform(get(loc).header("Authorization", "Bearer " + adminToken)).andExpect(status().isNotFound());
        mvc.perform(get("/api/products/abc").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/products").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void adminUserCrudPasswordAndRoleRules() throws Exception {
        String loc = json(post("/api/users"), adminToken,
                "{\"name\":\"Nouveau\",\"email\":\"n@exemple.local\",\"password\":\"MotDePasse!1\",\"role\":\"USER\"}")
                .andExpect(status().isCreated()).andReturn().getResponse().getHeader("Location");
        String before = users.findByEmail("n@exemple.local").orElseThrow().getPasswordHash();

        // password omis : hachage conservé ; l'utilisateur garde son email
        json(put(loc), adminToken, "{\"name\":\"Nouveau 2\",\"email\":\"n@exemple.local\",\"role\":\"ADMIN\"}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.role").value("ADMIN"));
        org.junit.jupiter.api.Assertions.assertEquals(before,
                users.findByEmail("n@exemple.local").orElseThrow().getPasswordHash());

        // email d'un autre compte : 409
        json(put(loc), adminToken, "{\"name\":\"Xy\",\"email\":\"USER@exemple.local\",\"role\":\"USER\"}")
                .andExpect(status().isConflict());
        // password null ou invalide, rôle inconnu : 400
        json(put(loc), adminToken, "{\"name\":\"Xy\",\"email\":\"n@exemple.local\",\"role\":\"USER\",\"password\":null}")
                .andExpect(status().isBadRequest());
        json(put(loc), adminToken, "{\"name\":\"Xy\",\"email\":\"n@exemple.local\",\"role\":\"USER\",\"password\":\"court\"}")
                .andExpect(status().isBadRequest());
        json(put(loc), adminToken, "{\"name\":\"Xy\",\"email\":\"n@exemple.local\",\"role\":\"ROOT\"}")
                .andExpect(status().isBadRequest());

        // changement de mot de passe : nouvelle valeur acceptée, ancienne refusée
        json(put(loc), adminToken,
                "{\"name\":\"X2\",\"email\":\"n@exemple.local\",\"role\":\"USER\",\"password\":\"NouveauPass!2\"}")
                .andExpect(status().isOk());
        json(post("/api/auth/login"), null, "{\"email\":\"n@exemple.local\",\"password\":\"NouveauPass!2\"}")
                .andExpect(status().isOk());
        json(post("/api/auth/login"), null, "{\"email\":\"n@exemple.local\",\"password\":\"MotDePasse!1\"}")
                .andExpect(status().isUnauthorized());

        mvc.perform(delete(loc).header("Authorization", "Bearer " + adminToken)).andExpect(status().isNoContent());
        mvc.perform(get(loc).header("Authorization", "Bearer " + adminToken)).andExpect(status().isNotFound());
    }

    @Test
    void deletedOrDemotedAccountLosesAccessWithExistingToken() throws Exception {
        User admin = users.findByEmail("admin@exemple.local").orElseThrow();
        admin.setRole(Role.USER);
        users.save(admin);
        mvc.perform(get("/api/users").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isForbidden());
        users.delete(admin);
        mvc.perform(get("/api/products").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void documentationIsPublic() throws Exception {
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
    }

    @Test
    void emailLengthLimits() throws Exception {
        String local = "a".repeat(64);
        String domain = "b".repeat(63) + "." + "c".repeat(63) + "." + "d".repeat(57) + ".com";
        String email254 = local + "@" + domain;
        org.junit.jupiter.api.Assertions.assertEquals(254, email254.length());
        json(post("/api/users"), adminToken,
                "{\"name\":\"Long\",\"email\":\"" + email254 + "\",\"password\":\"MotDePasse!1\",\"role\":\"USER\"}")
                .andExpect(status().isCreated());
        json(post("/api/users"), adminToken,
                "{\"name\":\"Long\",\"email\":\"a" + email254 + "\",\"password\":\"MotDePasse!1\",\"role\":\"USER\"}")
                .andExpect(status().isBadRequest());
    }
}

