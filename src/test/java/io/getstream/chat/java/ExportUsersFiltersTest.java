package io.getstream.chat.java;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.util.StdDateFormat;
import io.getstream.chat.java.models.ExportUsers;
import io.getstream.chat.java.models.ExportUsers.ExportUsersRequestData;
import java.lang.reflect.Method;
import java.time.Instant;
import java.util.Arrays;
import java.util.Date;
import java.util.TimeZone;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class ExportUsersFiltersTest {

  // Mirrors the visibility and date configuration of DefaultClient's mapper.
  private static final ObjectMapper MAPPER =
      new ObjectMapper()
          .setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.NONE)
          .setVisibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY)
          .setDateFormat(
              new StdDateFormat()
                  .withColonInTimeZone(true)
                  .withTimeZone(TimeZone.getTimeZone("UTC")));

  // Serializes the request body exactly as generateCall builds it.
  private static String body(ExportUsersRequestData.ExportUsersRequest request) throws Exception {
    Method build = request.getClass().getDeclaredMethod("internalBuild");
    build.setAccessible(true);
    ExportUsersRequestData data = (ExportUsersRequestData) build.invoke(request);
    return MAPPER.writeValueAsString(data);
  }

  @DisplayName("Export users sends channel_cids, messages_from and messages_to when set")
  @Test
  void whenFiltersSet_thenBodyCarriesThem() throws Exception {
    String json =
        body(
            ExportUsers.exportUsers(Arrays.asList("user-1"))
                .channelCids(Arrays.asList("messaging:held-1", "messaging:held-2"))
                .messagesFrom(Date.from(Instant.parse("2026-01-01T00:00:00Z")))
                .messagesTo(Date.from(Instant.parse("2026-07-01T00:00:00Z"))));

    Assertions.assertTrue(
        json.contains("\"channel_cids\":[\"messaging:held-1\",\"messaging:held-2\"]"), json);
    Assertions.assertTrue(
        json.contains("\"messages_from\":\"2026-01-01T00:00:00.000+00:00\""), json);
    Assertions.assertTrue(json.contains("\"messages_to\":\"2026-07-01T00:00:00.000+00:00\""), json);
  }

  @DisplayName("Export users sends redaction, direction and soft-delete exclusions when set")
  @Test
  void whenRedactionAndDirectionSet_thenBodyCarriesThem() throws Exception {
    String json =
        body(
            ExportUsers.exportUsers(Arrays.asList("user-1"))
                .redactIds(true)
                .redactSalt("salt-1")
                .direction("sent_and_received")
                .excludeSoftDeletedMessages(true)
                .excludeSoftDeletedChannels(false));

    Assertions.assertTrue(json.contains("\"redact_ids\":true"), json);
    Assertions.assertTrue(json.contains("\"redact_salt\":\"salt-1\""), json);
    Assertions.assertTrue(json.contains("\"direction\":\"sent_and_received\""), json);
    Assertions.assertTrue(json.contains("\"exclude_soft_deleted_messages\":true"), json);
    Assertions.assertTrue(json.contains("\"exclude_soft_deleted_channels\":false"), json);
  }

  @DisplayName("Export users omits the filters when unset")
  @Test
  void whenFiltersUnset_thenBodyOmitsThem() throws Exception {
    String json = body(ExportUsers.exportUsers(Arrays.asList("user-1")));

    Assertions.assertEquals("{\"user_ids\":[\"user-1\"]}", json);
  }
}
