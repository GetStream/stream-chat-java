package io.getstream.chat.java;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.getstream.chat.java.models.User;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Needs no server, so it does not extend BasicTest. */
public class UserTokenTest {
  private static final String SECRET = "a-test-secret-of-at-least-32-bytes";

  @DisplayName("A user token carries the user id")
  @Test
  void whenCreatingToken_thenCarriesUserId() {
    var claims =
        Jwts.parser()
            .verifyWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)))
            .build()
            .parseSignedClaims(User.createToken(SECRET, "john", null, null))
            .getPayload();
    assertEquals("john", claims.get("user_id"));
  }

  @DisplayName("A user token needs a user id")
  @Test
  void whenCreatingTokenWithoutUserId_thenThrows() {
    for (String userId : new String[] {null, "", "  "}) {
      assertThrows(
          IllegalArgumentException.class, () -> User.createToken(SECRET, userId, null, null));
    }
  }
}
