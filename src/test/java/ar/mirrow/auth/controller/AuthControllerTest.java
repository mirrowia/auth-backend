package ar.mirrow.auth.controller;

import ar.mirrow.auth.application.dto.auth.LoginResponse;
import ar.mirrow.auth.application.dto.auth.TokenResponse;
import ar.mirrow.auth.application.dto.user.UserApplicationRoleResponse;
import ar.mirrow.auth.domain.model.RefreshToken;
import ar.mirrow.auth.domain.repository.RefreshTokenRepository;
import ar.mirrow.auth.infrastructure.security.JwtService;
import ar.mirrow.auth.infrastructure.security.TokenHashService;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import static java.util.Objects.requireNonNull;

@SpringBootTest
@AutoConfigureMockMvc
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private TokenHashService tokenHashService;

    //login
    //refresh
    //logout
    //me
    //test
    //users

    // ============================================================
    // LOGIN - CREDENCIALES INCORRECTAS
    // ============================================================

    @Test
    void shouldReturn401WhenLoginWithInvalidPassword()
            throws Exception {

        mockMvc
                .perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                    {
                                        "username": "mirrow",
                                        "password": "password-incorrecta",
                                        "applicationCode": "AUTH"
                                    }
                                    """)
                )
                .andExpect(
                        status().isUnauthorized()
                );
    }

    // ============================================================
    // LOGIN - USUARIO INEXISTENTE
    // ============================================================

    @Test
    void shouldReturn401WhenLoginWithNonExistingUser()
            throws Exception {

        mockMvc
                .perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                    {
                                        "username": "usuario-inexistente",
                                        "password": "Password.1",
                                        "applicationCode": "AUTH"
                                    }
                                    """)
                )
                .andExpect(
                        status().isUnauthorized()
                );
    }

    // ============================================================
    // LOGIN - USERNAME VACÍO
    // ============================================================

    @Test
    void shouldReturn400WhenLoginWithEmptyUsername()
            throws Exception {

        mockMvc
                .perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                    {
                                        "username": "",
                                        "password": "Password.1",
                                        "applicationCode": "AUTH"
                                    }
                                    """)
                )
                .andExpect(
                        status().isBadRequest()
                );
    }

    // ============================================================
    // LOGIN - PASSWORD VACÍO
    // ============================================================

    @Test
    void shouldReturn400WhenLoginWithEmptyPassword()
            throws Exception {

        mockMvc
                .perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                    {
                                        "username": "mirrow",
                                        "password": "",
                                        "applicationCode": "AUTH"
                                    }
                                    """)
                )
                .andExpect(
                        status().isBadRequest()
                );
    }

    // ============================================================
    // LOGIN - BODY VACÍO
    // ============================================================

    @Test
    void shouldReturn400WhenLoginWithoutBody()
            throws Exception {

        mockMvc
                .perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(
                        status().isBadRequest()
                );
    }

    // ============================================================
    // LOGIN - USERNAME AUSENTE
    // ============================================================

    @Test
    void shouldReturn400WhenLoginWithoutUsername()
            throws Exception {

        mockMvc
                .perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                    {
                                        "password": "Password.1",
                                        "applicationCode": "AUTH"
                                    }
                                    """)
                )
                .andExpect(
                        status().isBadRequest()
                );
    }

    // ============================================================
    // LOGIN - PASSWORD AUSENTE
    // ============================================================

    @Test
    void shouldReturn400WhenLoginWithoutPassword()
            throws Exception {

        mockMvc
                .perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                    {
                                        "username": "mirrow",
                                        "applicationCode": "AUTH"
                                    }
                                    """)
                )
                .andExpect(
                        status().isBadRequest()
                );
    }

    // ============================================================
    // LOGIN - CONTENT TYPE INCORRECTO
    // ============================================================

    @Test
    void shouldReturn415WhenLoginWithIncorrectContentType()
            throws Exception {

        mockMvc
                .perform(
                        post("/api/auth/login")
                                .contentType(MediaType.TEXT_PLAIN)
                                .content("usuario=mirrow&password=password")
                )
                .andExpect(
                        status().isUnsupportedMediaType()
                );
    }

    // ============================================================
    // LOGIN - JSON INVÁLIDO
    // ============================================================

    @Test
    void shouldReturn400WhenLoginWithInvalidJson()
            throws Exception {

        mockMvc
                .perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                    {
                                        "username": "mirrow",
                                        "password":
                                    }
                                    """)
                )
                .andExpect(
                        status().isBadRequest()
                );
    }

    // ============================================================
    // LOGOUT - REFRESH TOKEN REVOCADO
    // ============================================================

    @Test
    void shouldRejectRefreshAfterLogout()
            throws Exception {

        // ========================================================
        // LOGIN
        // ========================================================

        MvcResult loginResult =
                mockMvc
                        .perform(
                                post("/api/auth/login")
                                        .contentType(
                                                MediaType.APPLICATION_JSON
                                        )
                                        .content(
                                                """
                                                {
                                                    "username": "mirrow",
                                                    "password": "Password.1"
                                                }
                                                """
                                        )
                        )
                        .andExpect(
                                status().isOk()
                        )
                        .andExpect(
                                cookie().exists("accessToken")
                        )
                        .andReturn();

        // ========================================================
        // OBTENER COOKIE DEL PORTAL
        // ========================================================

        Cookie portalAccessToken =
                loginResult
                        .getResponse()
                        .getCookie("accessToken");

        assertNotNull(portalAccessToken);

        // ========================================================
        // SELECCIONAR APLICACIÓN
        // ========================================================

        MvcResult selectApplicationResult =
                mockMvc
                        .perform(
                                post("/api/auth/select-application")
                                        .cookie(portalAccessToken)
                                        .contentType(
                                                MediaType.APPLICATION_JSON
                                        )
                                        .content(
                                                """
                                                {
                                                    "applicationCode":
                                                        "AUTH"
                                                }
                                                """
                                        )
                        )
                        .andExpect(
                                status().isOk()
                        )
                        .andExpect(
                                cookie().exists("accessToken")
                        )
                        .andExpect(
                                cookie().exists("refreshToken")
                        )
                        .andReturn();

        // ========================================================
        // OBTENER COOKIES DE LA APLICACIÓN
        // ========================================================

        Cookie applicationAccessToken =
                selectApplicationResult
                        .getResponse()
                        .getCookie("accessToken");

        assertNotNull(applicationAccessToken);

        Cookie refreshToken =
                selectApplicationResult
                        .getResponse()
                        .getCookie("refreshToken");

        assertNotNull(refreshToken);

        // ========================================================
        // LOGOUT
        // ========================================================

        mockMvc
                .perform(
                        post("/api/auth/logout")
                                .cookie(
                                        applicationAccessToken,
                                        refreshToken
                                )
                )
                .andExpect(
                        status().isOk()
                );

        // ========================================================
        // INTENTAR UTILIZAR EL REFRESH TOKEN REVOCADO
        // ========================================================

        mockMvc
                .perform(
                        post("/api/auth/refresh")
                                .cookie(refreshToken)
                )
                .andExpect(
                        status().isUnauthorized()
                );
    }

    // ============================================================
    // LOGOUT - REFRESH TOKEN INEXISTENTE
    // ============================================================

    @Test
    void shouldReturn401WhenLoggingOutWithNonExistingRefreshToken()
            throws Exception {

        MvcResult loginResult =
                mockMvc
                        .perform(
                                post("/api/auth/login")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content("""
                                            {
                                                "username": "mirrow",
                                                "password": "Password.1"
                                            }
                                            """)
                        )
                        .andExpect(status().isOk())
                        .andExpect(cookie().exists("accessToken"))
                        .andReturn();

        Cookie accessToken =
                requireNonNull(
                        loginResult.getResponse()
                                .getCookie("accessToken")
                );

        Cookie refreshToken =
                new Cookie(
                        "refreshToken",
                        "refresh-token-inexistente"
                );

        mockMvc
                .perform(
                        post("/api/auth/logout")
                                .cookie(
                                        accessToken,
                                        refreshToken
                                )
                )
                .andExpect(
                        status().isUnauthorized()
                );
    }

    // ============================================================
    // LOGOUT - REFRESH TOKEN YA REVOCADO
    // ============================================================

    @Test
    void shouldReturn401WhenLoggingOutWithAlreadyRevokedRefreshToken()
            throws Exception {

        // ========================================================
        // 1. LOGIN
        // ========================================================

        MvcResult loginResult =
                mockMvc
                        .perform(
                                post("/api/auth/login")
                                        .contentType(
                                                MediaType.APPLICATION_JSON
                                        )
                                        .content(
                                                """
                                                {
                                                    "username": "mirrow",
                                                    "password": "Password.1"
                                                }
                                                """
                                        )
                        )
                        .andExpect(
                                status().isOk()
                        )
                        .andExpect(
                                cookie().exists("accessToken")
                        )
                        .andReturn();

        // ========================================================
        // 2. OBTENER COOKIE DEL PORTAL
        // ========================================================

        Cookie portalAccessToken =
                requireNonNull(
                        loginResult
                                .getResponse()
                                .getCookie("accessToken")
                );

        // ========================================================
        // 3. SELECCIONAR APLICACIÓN
        // ========================================================

        MvcResult selectApplicationResult =
                mockMvc
                        .perform(
                                post("/api/auth/select-application")
                                        .cookie(portalAccessToken)
                                        .contentType(
                                                MediaType.APPLICATION_JSON
                                        )
                                        .content(
                                                """
                                                {
                                                    "applicationCode":
                                                        "AUTH"
                                                }
                                                """
                                        )
                        )
                        .andExpect(
                                status().isOk()
                        )
                        .andExpect(
                                cookie().exists("accessToken")
                        )
                        .andExpect(
                                cookie().exists("refreshToken")
                        )
                        .andReturn();

        // ========================================================
        // 4. OBTENER COOKIES DE LA APLICACIÓN
        // ========================================================

        Cookie applicationAccessToken =
                requireNonNull(
                        selectApplicationResult
                                .getResponse()
                                .getCookie("accessToken")
                );

        Cookie refreshToken =
                requireNonNull(
                        selectApplicationResult
                                .getResponse()
                                .getCookie("refreshToken")
                );

        // ========================================================
        // 5. PRIMER LOGOUT
        // ========================================================

        mockMvc
                .perform(
                        post("/api/auth/logout")
                                .cookie(
                                        applicationAccessToken,
                                        refreshToken
                                )
                )
                .andExpect(
                        status().isOk()
                );

        // ========================================================
        // 6. SEGUNDO LOGOUT CON EL MISMO REFRESH TOKEN
        // ========================================================

        mockMvc
                .perform(
                        post("/api/auth/logout")
                                .cookie(
                                        applicationAccessToken,
                                        refreshToken
                                )
                )
                .andExpect(
                        status().isUnauthorized()
                );
    }

    // ============================================================
    // REFRESH TOKEN - CAMPO AUSENTE
    // ============================================================

    @Test
    void shouldReturn401WhenRefreshWithoutRefreshToken()
            throws Exception {

        mockMvc
                .perform(
                        post("/api/auth/refresh")
                )
                .andExpect(
                        status().isUnauthorized()
                );
    }

    // ============================================================
    // REFRESH TOKEN - CAMPO VACÍO
    // ============================================================

    @Test
    void shouldReturn401WhenRefreshWithEmptyRefreshToken()
            throws Exception {

        Cookie refreshToken =
                new Cookie(
                        "refreshToken",
                        ""
                );

        mockMvc
                .perform(
                        post("/api/auth/refresh")
                                .cookie(refreshToken)
                )
                .andExpect(
                        status().isUnauthorized()
                );
    }

    // ============================================================
    // REFRESH TOKEN - TOKEN INVÁLIDO
    // ============================================================

    @Test
    void shouldReturn401WhenRefreshWithInvalidRefreshToken()
            throws Exception {

        mockMvc
                .perform(
                        post("/api/auth/refresh")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                    {
                                        "refreshToken": "refresh-token-invalido"
                                    }
                                    """)
                )
                .andExpect(
                        status().isUnauthorized()
                );
    }

    // ============================================================
    // REFRESH TOKEN - TOKEN INEXISTENTE
    // ============================================================

    @Test
    void shouldReturn401WhenRefreshWithNonExistingRefreshToken()
            throws Exception {

        mockMvc
                .perform(
                        post("/api/auth/refresh")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                    {
                                        "refreshToken": "refresh-token-que-no-existe"
                                    }
                                    """)
                )
                .andExpect(
                        status().isUnauthorized()
                );
    }

    // ============================================================
    // REFRESH TOKEN - JWT DE ACCESS TOKEN
    // ============================================================

    @Test
    void shouldReturn401WhenRefreshWithAccessToken()
            throws Exception {

        UserApplicationRoleResponse application =
                new UserApplicationRoleResponse(
                        1L,
                        "test-user",
                        1L,
                        "Auth",
                        "AUTH",
                        1L,
                        "ADMIN"
                );

        String accessToken = jwtService.generateToken(
                "test-user",
                List.of(application)
        );

        mockMvc
                .perform(
                        post("/api/auth/refresh")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                        {
                                            "refreshToken": "%s"
                                        }
                                        """.formatted(accessToken)
                                )
                )
                .andExpect(
                        status().isUnauthorized()
                );
    }
    // ============================================================
    // REFRESH TOKEN - TOKEN VÁLIDO
    // ============================================================

    @Test
    void shouldReturn200WhenRefreshTokenIsValid()
            throws Exception {

        // ========================================================
        // LOGIN
        // ========================================================

        MvcResult loginResult =
                mockMvc
                        .perform(
                                post("/api/auth/login")
                                        .contentType(
                                                MediaType.APPLICATION_JSON
                                        )
                                        .content(
                                                """
                                                {
                                                    "username": "mirrow",
                                                    "password": "Password.1"
                                                }
                                                """
                                        )
                        )
                        .andDo(
                                print()
                        )
                        .andExpect(
                                status().isOk()
                        )
                        .andExpect(
                                cookie().exists("accessToken")
                        )
                        .andReturn();

        // ========================================================
        // OBTENER COOKIE DEL PORTAL
        // ========================================================

        Cookie portalAccessToken =
                requireNonNull(
                        loginResult
                                .getResponse()
                                .getCookie("accessToken")
                );

        // ========================================================
        // SELECCIONAR APLICACIÓN
        // ========================================================

        MvcResult selectApplicationResult =
                mockMvc
                        .perform(
                                post("/api/auth/select-application")
                                        .cookie(portalAccessToken)
                                        .contentType(
                                                MediaType.APPLICATION_JSON
                                        )
                                        .content(
                                                """
                                                {
                                                    "applicationCode":
                                                        "AUTH"
                                                }
                                                """
                                        )
                        )
                        .andDo(
                                print()
                        )
                        .andExpect(
                                status().isOk()
                        )
                        .andExpect(
                                cookie().exists("accessToken")
                        )
                        .andExpect(
                                cookie().exists("refreshToken")
                        )
                        .andReturn();

        // ========================================================
        // OBTENER REFRESH TOKEN
        // ========================================================

        Cookie applicationAccessToken =
                requireNonNull(
                        selectApplicationResult
                                .getResponse()
                                .getCookie("accessToken")
                );

        Cookie refreshToken =
                requireNonNull(
                        selectApplicationResult
                                .getResponse()
                                .getCookie("refreshToken")
                );

        // Guardamos el valor original para compararlo
        String originalRefreshToken =
                refreshToken.getValue();

        // ========================================================
        // REFRESH
        // ========================================================

        MvcResult refreshResult =
                mockMvc
                        .perform(
                                post("/api/auth/refresh")
                                        .cookie(refreshToken)
                        )
                        .andDo(
                                print()
                        )
                        .andExpect(
                                status().isOk()
                        )
                        .andExpect(
                                cookie().exists("accessToken")
                        )
                        .andExpect(
                                cookie().exists("refreshToken")
                        )
                        .andReturn();

        // ========================================================
        // OBTENER NUEVAS COOKIES
        // ========================================================

        Cookie newAccessToken =
                requireNonNull(
                        refreshResult
                                .getResponse()
                                .getCookie("accessToken")
                );

        Cookie newRefreshToken =
                requireNonNull(
                        refreshResult
                                .getResponse()
                                .getCookie("refreshToken")
                );

        // ========================================================
        // VERIFICAR NUEVO ACCESS TOKEN
        // ========================================================

        assertNotNull(
                newAccessToken.getValue()
        );

        // ========================================================
        // VERIFICAR NUEVO REFRESH TOKEN
        // ========================================================

        assertNotNull(
                newRefreshToken.getValue()
        );

        // Debe ser diferente al refresh token anterior
        assertNotEquals(
                originalRefreshToken,
                newRefreshToken.getValue()
        );
    }

    // ============================================================
    // REFRESH TOKEN - TOKEN REVOCADO
    // ============================================================

    @Test
    void shouldReturn401WhenRefreshingWithRevokedRefreshToken()
            throws Exception {

        // ========================================================
        // LOGIN
        // ========================================================

        MvcResult loginResult =
                mockMvc
                        .perform(
                                post("/api/auth/login")
                                        .contentType(
                                                MediaType.APPLICATION_JSON
                                        )
                                        .content(
                                                """
                                                {
                                                    "username": "mirrow",
                                                    "password": "Password.1"
                                                }
                                                """
                                        )
                        )
                        .andExpect(
                                status().isOk()
                        )
                        .andExpect(
                                cookie().exists("accessToken")
                        )
                        .andExpect(
                                jsonPath("$.applications")
                                        .isArray()
                        )
                        .andReturn();

        // ========================================================
        // OBTENER COOKIE DEL PORTAL
        // ========================================================

        Cookie portalAccessToken =
                requireNonNull(
                        loginResult
                                .getResponse()
                                .getCookie("accessToken")
                );

        // ========================================================
        // SELECCIONAR APLICACIÓN AUTH
        // ========================================================

        MvcResult selectApplicationResult =
                mockMvc
                        .perform(
                                post("/api/auth/select-application")
                                        .cookie(portalAccessToken)
                                        .contentType(
                                                MediaType.APPLICATION_JSON
                                        )
                                        .content(
                                                """
                                                {
                                                    "applicationCode": "AUTH"
                                                }
                                                """
                                        )
                        )
                        .andExpect(
                                status().isOk()
                        )
                        .andExpect(
                                cookie().exists("accessToken")
                        )
                        .andExpect(
                                cookie().exists("refreshToken")
                        )
                        .andReturn();

        // ========================================================
        // OBTENER COOKIES DE LA APLICACIÓN
        // ========================================================

        Cookie applicationAccessToken =
                requireNonNull(
                        selectApplicationResult
                                .getResponse()
                                .getCookie("accessToken")
                );

        Cookie refreshToken =
                requireNonNull(
                        selectApplicationResult
                                .getResponse()
                                .getCookie("refreshToken")
                );

        // ========================================================
        // LOGOUT → REVOCAR REFRESH TOKEN
        // ========================================================

        mockMvc
                .perform(
                        post("/api/auth/logout")
                                .cookie(
                                        applicationAccessToken,
                                        refreshToken
                                )
                )
                .andExpect(
                        status().isOk()
                );

        // ========================================================
        // INTENTAR REFRESH CON TOKEN REVOCADO
        // ========================================================

        mockMvc
                .perform(
                        post("/api/auth/refresh")
                                .cookie(refreshToken)
                )
                .andExpect(
                        status().isUnauthorized()
                );
    }

    // ============================================================
    // REFRESH TOKEN - DEVUELVE NUEVOS TOKENS
    // ============================================================

    @Test
    void shouldReturnNewAccessAndRefreshTokenWhenRefreshTokenIsValid()
            throws Exception {

        // ========================================================
        // LOGIN
        // ========================================================

        MvcResult loginResult =
                mockMvc
                        .perform(
                                post("/api/auth/login")
                                        .contentType(
                                                MediaType.APPLICATION_JSON
                                        )
                                        .content(
                                                """
                                                {
                                                    "username": "mirrow",
                                                    "password": "Password.1"
                                                }
                                                """
                                        )
                        )
                        .andExpect(
                                status().isOk()
                        )
                        .andExpect(
                                cookie().exists("accessToken")
                        )
                        .andExpect(
                                jsonPath("$.applications")
                                        .isArray()
                        )
                        .andReturn();

        // ========================================================
        // OBTENER COOKIE DEL PORTAL
        // ========================================================

        Cookie portalAccessToken =
                requireNonNull(
                        loginResult
                                .getResponse()
                                .getCookie("accessToken")
                );

        // ========================================================
        // SELECCIONAR APLICACIÓN AUTH
        // ========================================================

        MvcResult selectApplicationResult =
                mockMvc
                        .perform(
                                post("/api/auth/select-application")
                                        .cookie(portalAccessToken)
                                        .contentType(
                                                MediaType.APPLICATION_JSON
                                        )
                                        .content(
                                                """
                                                {
                                                    "applicationCode": "AUTH"
                                                }
                                                """
                                        )
                        )
                        .andExpect(
                                status().isOk()
                        )
                        .andExpect(
                                cookie().exists("accessToken")
                        )
                        .andExpect(
                                cookie().exists("refreshToken")
                        )
                        .andReturn();

        // ========================================================
        // OBTENER REFRESH TOKEN ORIGINAL
        // ========================================================

        Cookie oldRefreshToken =
                requireNonNull(
                        selectApplicationResult
                                .getResponse()
                                .getCookie("refreshToken")
                );

        String oldRefreshTokenValue =
                oldRefreshToken.getValue();

        // ========================================================
        // REFRESH
        // ========================================================

        MvcResult refreshResult =
                mockMvc
                        .perform(
                                post("/api/auth/refresh")
                                        .cookie(oldRefreshToken)
                        )
                        .andExpect(
                                status().isOk()
                        )
                        .andExpect(
                                cookie().exists("accessToken")
                        )
                        .andExpect(
                                cookie().exists("refreshToken")
                        )
                        .andReturn();

        // ========================================================
        // OBTENER NUEVAS COOKIES
        // ========================================================

        Cookie newAccessToken =
                requireNonNull(
                        refreshResult
                                .getResponse()
                                .getCookie("accessToken")
                );

        Cookie newRefreshToken =
                requireNonNull(
                        refreshResult
                                .getResponse()
                                .getCookie("refreshToken")
                );

        // ========================================================
        // VERIFICAR NUEVO ACCESS TOKEN
        // ========================================================

        assertNotNull(
                newAccessToken.getValue()
        );

        // ========================================================
        // VERIFICAR NUEVO REFRESH TOKEN
        // ========================================================

        assertNotNull(
                newRefreshToken.getValue()
        );

        // Debe ser diferente al refresh token anterior
        assertNotEquals(
                oldRefreshTokenValue,
                newRefreshToken.getValue()
        );
    }

    // ============================================================
    // AUTH/LOGOUT - SIN AUTENTICACIÓN
    // ============================================================

    @Test
    void shouldReturn401WhenLoggingOutWithoutAuthentication()
            throws Exception {

        mockMvc
                .perform(
                        post("/api/auth/logout")
                )
                .andExpect(
                        status().isUnauthorized()
                );
    }

    // ============================================================
    // AUTH/LOGOUT - JWT INVÁLIDO
    // ============================================================

    @Test
    void shouldReturn401WhenLoggingOutWithInvalidJwt()
            throws Exception {

        mockMvc
                .perform(
                        post("/api/auth/logout")
                                .header(
                                        "Authorization",
                                        "Bearer token-invalido"
                                )
                )
                .andExpect(
                        status().isUnauthorized()
                );
    }

    // ============================================================
    // LOGOUT - REFRESH TOKEN AUSENTE
    // ============================================================

    @Test
    void shouldReturn200WhenLoggingOutWithoutRefreshToken()
            throws Exception {

        MvcResult loginResult =
                mockMvc
                        .perform(
                                post("/api/auth/login")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content("""
                                            {
                                                "username": "mirrow",
                                                "password": "Password.1"
                                            }
                                            """)
                        )
                        .andExpect(status().isOk())
                        .andExpect(cookie().exists("accessToken"))
                        .andReturn();

        Cookie accessToken =
                requireNonNull(
                        loginResult.getResponse()
                                .getCookie("accessToken")
                );

        mockMvc
                .perform(
                        post("/api/auth/logout")
                                .cookie(accessToken)
                )
                .andExpect(
                        status().isOk()
                )
                .andExpect(
                        jsonPath("$.message")
                                .value(
                                        "Logout realizado correctamente"
                                )
                )
                .andExpect(
                        cookie().maxAge("accessToken", 0)
                )
                .andExpect(
                        cookie().maxAge("refreshToken", 0)
                );
    }

    // ============================================================
    // LOGOUT - REFRESH TOKEN VACÍO
    // ============================================================

    @Test
    void shouldReturn200WhenLoggingOutWithEmptyRefreshToken()
            throws Exception {

        MvcResult loginResult =
                mockMvc
                        .perform(
                                post("/api/auth/login")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content("""
                                            {
                                                "username": "mirrow",
                                                "password": "Password.1"
                                            }
                                            """)
                        )
                        .andExpect(status().isOk())
                        .andExpect(cookie().exists("accessToken"))
                        .andReturn();

        Cookie accessToken =
                requireNonNull(
                        loginResult.getResponse()
                                .getCookie("accessToken")
                );

        Cookie refreshToken =
                new Cookie(
                        "refreshToken",
                        ""
                );

        mockMvc
                .perform(
                        post("/api/auth/logout")
                                .cookie(
                                        accessToken,
                                        refreshToken
                                )
                )
                .andExpect(
                        status().isOk()
                )
                .andExpect(
                        jsonPath("$.message")
                                .value(
                                        "Logout realizado correctamente"
                                )
                )
                .andExpect(
                        cookie().maxAge("accessToken", 0)
                )
                .andExpect(
                        cookie().maxAge("refreshToken", 0)
                );
    }

    // ============================================================
    // LOGOUT - VÁLIDO
    // ============================================================

    @Test
    void shouldReturn200WhenLoggingOutWithValidTokens()
            throws Exception {

        // ========================================================
        // LOGIN
        // ========================================================

        MvcResult loginResult =
                mockMvc
                        .perform(
                                post("/api/auth/login")
                                        .contentType(
                                                MediaType.APPLICATION_JSON
                                        )
                                        .content(
                                                """
                                                {
                                                    "username": "mirrow",
                                                    "password": "Password.1"
                                                }
                                                """
                                        )
                        )
                        .andExpect(
                                status().isOk()
                        )
                        .andExpect(
                                cookie().exists("accessToken")
                        )
                        .andExpect(
                                jsonPath("$.applications")
                                        .isArray()
                        )
                        .andReturn();

        // ========================================================
        // OBTENER COOKIE DEL PORTAL
        // ========================================================

        Cookie portalAccessToken =
                requireNonNull(
                        loginResult
                                .getResponse()
                                .getCookie("accessToken")
                );

        // ========================================================
        // SELECCIONAR APLICACIÓN AUTH
        // ========================================================

        MvcResult selectApplicationResult =
                mockMvc
                        .perform(
                                post("/api/auth/select-application")
                                        .cookie(portalAccessToken)
                                        .contentType(
                                                MediaType.APPLICATION_JSON
                                        )
                                        .content(
                                                """
                                                {
                                                    "applicationCode": "AUTH"
                                                }
                                                """
                                        )
                        )
                        .andExpect(
                                status().isOk()
                        )
                        .andExpect(
                                cookie().exists("accessToken")
                        )
                        .andExpect(
                                cookie().exists("refreshToken")
                        )
                        .andReturn();

        // ========================================================
        // OBTENER COOKIES DE LA APLICACIÓN
        // ========================================================

        Cookie applicationAccessToken =
                requireNonNull(
                        selectApplicationResult
                                .getResponse()
                                .getCookie("accessToken")
                );

        Cookie refreshToken =
                requireNonNull(
                        selectApplicationResult
                                .getResponse()
                                .getCookie("refreshToken")
                );

        String refreshTokenValue =
                refreshToken.getValue();

        // ========================================================
        // VERIFICAR QUE EL REFRESH TOKEN FUE PERSISTIDO
        // ========================================================

        String tokenHash =
                tokenHashService.hash(refreshTokenValue);

        Optional<RefreshToken> storedToken =
                refreshTokenRepository.findByTokenHash(
                        tokenHash
                );

        assertTrue(
                storedToken.isPresent()
        );

        // ========================================================
        // LOGOUT
        // ========================================================

        mockMvc
                .perform(
                        post("/api/auth/logout")
                                .cookie(
                                        applicationAccessToken,
                                        refreshToken
                                )
                )
                .andExpect(
                        status().isOk()
                )
                .andExpect(
                        jsonPath("$.message")
                                .value(
                                        "Logout realizado correctamente"
                                )
                );
    }

    // ============================================================
    // AUTH/ME - SIN AUTENTICACIÓN
    // ============================================================

    @Test
    void shouldReturn401WhenAccessingMeWithoutAuthentication()
            throws Exception {

        mockMvc
                .perform(
                        get("/api/auth/me")
                )
                .andExpect(
                        status().isUnauthorized()
                );
    }

    // ============================================================
    // AUTH/ME - JWT INVÁLIDO
    // ============================================================

    @Test
    void shouldReturn401WhenAccessingMeWithInvalidJwt()
            throws Exception {

        mockMvc
                .perform(
                        get("/api/auth/me")
                                .header(
                                        "Authorization",
                                        "Bearer token-invalido"
                                )
                )
                .andExpect(
                        status().isUnauthorized()
                );
    }

    // ============================================================
    // AUTH/ME - JWT VÁLIDO
    // ============================================================

    @Test
    void shouldAllowAuthenticatedUserToAccessMe()
            throws Exception {

        UserApplicationRoleResponse application =
                new UserApplicationRoleResponse(
                        1L,
                        "mirrow",
                        1L,
                        "Auth",
                        "AUTH",
                        1L,
                        "ADMIN"
                );

        String token = jwtService.generateToken(
                "mirrow",
                List.of(application)
        );

        mockMvc
                .perform(
                        get("/api/auth/me")
                                .header(
                                        "Authorization",
                                        "Bearer " + token
                                )
                )
                .andExpect(
                        status().isOk()
                );
    }

    // ============================================================
    // AUTH/ME - AUTH + CONSULTA
    // ============================================================

    @Test
    void shouldAllowAuthConsultaToAccessMe()
            throws Exception {

        String token = jwtService.generateToken(
                "mirrow",
                List.of(
                        new UserApplicationRoleResponse(
                                1L,
                                "mirrow",
                                1L,
                                "Auth",
                                "AUTH",
                                2L,
                                "CONSULTA"
                        )
                )
        );

        mockMvc
                .perform(
                        get("/api/auth/me")
                                .header(
                                        "Authorization",
                                        "Bearer " + token
                                )
                )
                .andExpect(
                        status().isOk()
                );
    }

    // ============================================================
    // AUTH/ME - INTERBANKING + ADMIN
    // ============================================================

    @Test
    void shouldAllowInterbankingAdminToAccessMe()
            throws Exception {

        String token = jwtService.generateToken(
                "mirrow",
                List.of(
                        new UserApplicationRoleResponse(
                                1L,
                                "mirrow",
                                2L,
                                "Interbanking",
                                "INTERBANKING",
                                1L,
                                "ADMIN"
                        )
                )
        );

        mockMvc
                .perform(
                        get("/api/auth/me")
                                .header(
                                        "Authorization",
                                        "Bearer " + token
                                )
                )
                .andExpect(
                        status().isOk()
                );
    }

    // ============================================================
    // AUTH/ME - PAGO_PROVEEDORES + ADMIN
    // ============================================================

    @Test
    void shouldAllowPagoProveedoresAdminToAccessMe()
            throws Exception {

        String token = jwtService.generateToken(
                "mirrow",
                List.of(
                        new UserApplicationRoleResponse(
                                1L,
                                "mirrow",
                                3L,
                                "Pago Proveedores",
                                "PAGO_PROVEEDORES",
                                1L,
                                "ADMIN"
                        )
                )
        );

        mockMvc
                .perform(
                        get("/api/auth/me")
                                .header(
                                        "Authorization",
                                        "Bearer " + token
                                )
                )
                .andExpect(
                        status().isOk()
                );
    }

    // ============================================================
    // AUTH/TEST - SIN AUTENTICACIÓN
    // ============================================================

    @Test
    void shouldReturn401WhenAccessingJwtTestWithoutAuthentication()
            throws Exception {

        mockMvc
                .perform(
                        get("/api/auth/test")
                )
                .andExpect(
                        status().isUnauthorized()
                );
    }

    // ============================================================
    // AUTH/TEST - JWT INVÁLIDO
    // ============================================================

    @Test
    void shouldReturn401WhenAccessingJwtTestWithInvalidJwt()
            throws Exception {

        mockMvc
                .perform(
                        get("/api/auth/test")
                                .header(
                                        "Authorization",
                                        "Bearer token-invalido"
                                )
                )
                .andExpect(
                        status().isUnauthorized()
                );
    }
    // ============================================================
    // AUTH/TEST - JWT VÁLIDO
    // ============================================================

    @Test
    void shouldAllowAuthenticatedUserToAccessJwtTest()
            throws Exception {

        String token = jwtService.generateToken(
                "mirrow",
                List.of(
                        new UserApplicationRoleResponse(
                                1L,
                                "mirrow",
                                1L,
                                "Auth",
                                "AUTH",
                                1L,
                                "ADMIN"
                        )
                )
        );

        mockMvc
                .perform(
                        get("/api/auth/test")
                                .header(
                                        "Authorization",
                                        "Bearer " + token
                                )
                )
                .andExpect(
                        status().isOk()
                );
    }

    // ============================================================
    // AUTH/TEST - AUTH + CONSULTA
    // ============================================================

    @Test
    void shouldAllowAuthConsultaToAccessJwtTest()
            throws Exception {

        String token = jwtService.generateToken(
                "mirrow",
                List.of(
                        new UserApplicationRoleResponse(
                                1L,
                                "mirrow",
                                1L,
                                "Auth",
                                "AUTH",
                                2L,
                                "CONSULTA"
                        )
                )
        );

        mockMvc
                .perform(
                        get("/api/auth/test")
                                .header(
                                        "Authorization",
                                        "Bearer " + token
                                )
                )
                .andExpect(
                        status().isOk()
                );
    }

    // ============================================================
    // AUTH/TEST - INTERBANKING + ADMIN
    // ============================================================

    @Test
    void shouldAllowInterbankingAdminToAccessJwtTest()
            throws Exception {

        String token = jwtService.generateToken(
                "mirrow",
                List.of(
                        new UserApplicationRoleResponse(
                                1L,
                                "mirrow",
                                2L,
                                "Interbanking",
                                "INTERBANKING",
                                1L,
                                "ADMIN"
                        )
                )
        );

        mockMvc
                .perform(
                        get("/api/auth/test")
                                .header(
                                        "Authorization",
                                        "Bearer " + token
                                )
                )
                .andExpect(
                        status().isOk()
                );
    }

    // ============================================================
    // AUTH/TEST - PAGO_PROVEEDORES + ADMIN
    // ============================================================

    @Test
    void shouldAllowPagoProveedoresAdminToAccessJwtTest()
            throws Exception {

        String token = jwtService.generateToken(
                "mirrow",
                List.of(
                        new UserApplicationRoleResponse(
                                1L,
                                "mirrow",
                                3L,
                                "Pago Proveedores",
                                "PAGO_PROVEEDORES",
                                1L,
                                "ADMIN"
                        )
                )
        );

        mockMvc
                .perform(
                        get("/api/auth/test")
                                .header(
                                        "Authorization",
                                        "Bearer " + token
                                )
                )
                .andExpect(
                        status().isOk()
                );
    }
    // ============================================================
    // USERS - SIN AUTENTICACIÓN
    // ============================================================

    @Test
    void shouldReturn401WhenAccessingUsersWithoutAuthentication()
            throws Exception {

        mockMvc
                .perform(
                        get("/api/users")
                )
                .andExpect(
                        status().isUnauthorized()
                );
    }

    // ============================================================
    // USERS - JWT INVÁLIDO
    // ============================================================

    @Test
    void shouldReturn401WhenAccessingUsersWithInvalidJwt()
            throws Exception {

        mockMvc
                .perform(
                        get("/api/users")
                                .header(
                                        "Authorization",
                                        "Bearer token-invalido"
                                )
                )
                .andExpect(
                        status().isUnauthorized()
                );
    }

    // ============================================================
    // USERS - AUTH + ADMIN
    // ============================================================

    @Test
    void shouldAllowAuthAdminToAccessUsers()
            throws Exception {

        String token = jwtService.generateToken(
                "mirrow",
                List.of(
                        new UserApplicationRoleResponse(
                                1L,
                                "mirrow",
                                1L,
                                "Auth",
                                "AUTH",
                                1L,
                                "ADMIN"
                        )
                )
        );

        mockMvc
                .perform(
                        get("/api/users")
                                .header(
                                        "Authorization",
                                        "Bearer " + token
                                )
                )
                .andExpect(
                        status().isOk()
                );
    }

    // ============================================================
    // USERS - AUTH + CONSULTA
    // ============================================================

    @Test
    void shouldDenyAuthConsultaFromAccessingUsers()
            throws Exception {

        String token = jwtService.generateToken(
                "mirrow",
                List.of(
                        new UserApplicationRoleResponse(
                                1L,
                                "mirrow",
                                1L,
                                "Auth",
                                "AUTH",
                                2L,
                                "CONSULTA"
                        )
                )
        );

        mockMvc
                .perform(
                        get("/api/users")
                                .header(
                                        "Authorization",
                                        "Bearer " + token
                                )
                )
                .andExpect(
                        status().isForbidden()
                );
    }

    // ============================================================
    // USERS - AUTH SIN ROLES
    // ============================================================

    @Test
    void shouldDenyAuthUserWithoutRolesFromAccessingUsers()
            throws Exception {

        String token = jwtService.generateToken(
                "mirrow",
                List.of()
        );

        mockMvc
                .perform(
                        get("/api/users")
                                .header(
                                        "Authorization",
                                        "Bearer " + token
                                )
                )
                .andExpect(
                        status().isForbidden()
                );
    }

    // ============================================================
    // USERS - INTERBANKING + ADMIN
    // ============================================================

    @Test
    void shouldDenyInterbankingAdminFromAccessingUsers()
            throws Exception {

        String token = jwtService.generateToken(
                "mirrow",
                List.of(
                        new UserApplicationRoleResponse(
                                1L,
                                "mirrow",
                                2L,
                                "Interbanking",
                                "INTERBANKING",
                                1L,
                                "ADMIN"
                        )
                )
        );

        mockMvc
                .perform(
                        get("/api/users")
                                .header(
                                        "Authorization",
                                        "Bearer " + token
                                )
                )
                .andExpect(
                        status().isForbidden()
                );
    }

    // ============================================================
    // USERS - PAGO_PROVEEDORES + ADMIN
    // ============================================================

    @Test
    void shouldDenyPagoProveedoresAdminFromAccessingUsers()
            throws Exception {

        String token = jwtService.generateToken(
                "mirrow",
                List.of(
                        new UserApplicationRoleResponse(
                                1L,
                                "mirrow",
                                3L,
                                "Pago Proveedores",
                                "PAGO_PROVEEDORES",
                                1L,
                                "ADMIN"
                        )
                )
        );

        mockMvc
                .perform(
                        get("/api/users")
                                .header(
                                        "Authorization",
                                        "Bearer " + token
                                )
                )
                .andExpect(
                        status().isForbidden()
                );
    }
}
