package com.buy.user_service.security;

import com.buy.user_service.model.Role;
import com.buy.user_service.model.User;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Optional;

public class JwtServiceTest {

    private static final String SECRET = "une-cle-secrete-de-test-d-au-moins-32-octets!";
    private static final String OTHER_SECRET = "une-autre-cle-secrete-de-test-32-octets-min!";

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secretKey", SECRET);
        ReflectionTestUtils.setField(jwtService, "expiration", 60L);
        jwtService.init();
    }

    private User createUser() {
        User user = new User();
        user.setId("u1");
        user.setRole(Role.SELLER);
        return user;
    }

    @Test
    @DisplayName("init avec une cle trop courte - leve IllegalStateException")
    void initShortSecretTest() {
        JwtService service = new JwtService();
        ReflectionTestUtils.setField(service, "secretKey", "trop-court");

        Assertions.assertThrows(IllegalStateException.class, service::init);
    }

    @Test
    @DisplayName("generateToken puis parseToken - retrouve l'id et le role")
    void generateAndParseTokenTest() {
        String token = jwtService.generateToken(createUser());

        Optional<UserClaims> claims = jwtService.parseToken(token);

        Assertions.assertTrue(claims.isPresent());
        Assertions.assertEquals("u1", claims.get().id());
        Assertions.assertEquals("SELLER", claims.get().role());
    }

    @Test
    @DisplayName("parseToken d'un token expire - renvoie Optional vide")
    void parseExpiredTokenTest() {
        ReflectionTestUtils.setField(jwtService, "expiration", -1L);
        String token = jwtService.generateToken(createUser());

        Assertions.assertTrue(jwtService.parseToken(token).isEmpty());
    }

    @Test
    @DisplayName("parseToken d'un token modifie - renvoie Optional vide")
    void parseTamperedTokenTest() {
        String token = jwtService.generateToken(createUser());
        String tampered = token.substring(0, token.length() - 2) + "xx";

        Assertions.assertTrue(jwtService.parseToken(tampered).isEmpty());
    }

    @Test
    @DisplayName("parseToken d'un token signe avec une autre cle - renvoie Optional vide")
    void parseTokenWrongKeyTest() {
        SecretKey otherKey = Keys.hmacShaKeyFor(OTHER_SECRET.getBytes(StandardCharsets.UTF_8));
        String token = Jwts.builder().subject("u1").claim("role", "SELLER").signWith(otherKey).compact();

        Assertions.assertTrue(jwtService.parseToken(token).isEmpty());
    }

    @Test
    @DisplayName("parseToken d'un token sans role - renvoie Optional vide")
    void parseTokenWithoutRoleTest() {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        String token = Jwts.builder().subject("u1").expiration(new Date(System.currentTimeMillis() + 60_000)).signWith(key).compact();

        Assertions.assertTrue(jwtService.parseToken(token).isEmpty());
    }

    @Test
    @DisplayName("parseToken d'un token sans subject - renvoie Optional vide")
    void parseTokenWithoutSubjectTest() {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        String token = Jwts.builder().claim("role", "SELLER").expiration(new Date(System.currentTimeMillis() + 60_000)).signWith(key).compact();

        Assertions.assertTrue(jwtService.parseToken(token).isEmpty());
    }

    @Test
    @DisplayName("parseToken d'une chaine quelconque ou vide - renvoie Optional vide")
    void parseGarbageTokenTest() {
        Assertions.assertTrue(jwtService.parseToken("n'importe quoi").isEmpty());
        Assertions.assertTrue(jwtService.parseToken("").isEmpty());
    }
}
