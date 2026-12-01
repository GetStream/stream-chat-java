package io.getstream.chat.java.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.getstream.chat.java.models.framework.StreamRequest;
import io.getstream.chat.java.models.framework.StreamResponseObject;
import io.getstream.chat.java.services.ExportUsersService;
import io.getstream.chat.java.services.framework.Client;
import java.util.Date;
import java.util.List;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import retrofit2.Call;

@Data
@NoArgsConstructor
public class ExportUsers {

  @Builder(
      builderClassName = "ExportUsersRequest",
      builderMethodName = "",
      buildMethodName = "internalBuild")
  @Getter
  @EqualsAndHashCode
  public static class ExportUsersRequestData {
    @JsonProperty("user_ids")
    private List<String> userIds;

    /**
     * Channel CIDs (type:id) to limit the export to. At most 100 entries; the API rejects an empty
     * list. Without it every channel of the users is exported.
     */
    @Nullable
    @JsonProperty("channel_cids")
    @JsonInclude(Include.NON_NULL)
    private List<String> channelCids;

    /**
     * Start of the message window, inclusive: messages created at or after this time are exported.
     * Reactions are selected by the time they were added, in the same window.
     */
    @Nullable
    @JsonProperty("messages_from")
    @JsonInclude(Include.NON_NULL)
    private Date messagesFrom;

    /**
     * End of the message window, exclusive: messages created before this time are exported. Must be
     * after messagesFrom. When any filter is set, calls are omitted from the export.
     */
    @Nullable
    @JsonProperty("messages_to")
    @JsonInclude(Include.NON_NULL)
    private Date messagesTo;

    /**
     * Replace other users' IDs and channel IDs in the export file with deterministic placeholders
     * (user-&lt;hash&gt;, conversation-&lt;hash&gt;) derived from redactSalt. The exported user's
     * own ID is kept. Requires redactSalt and exactly one entry in userIds.
     */
    @Nullable
    @JsonProperty("redact_ids")
    @JsonInclude(Include.NON_NULL)
    private Boolean redactIds;

    /**
     * Secret used to derive the redaction placeholders (at most 255 characters). Required with
     * redactIds and rejected without it.
     */
    @Nullable
    @JsonProperty("redact_salt")
    @JsonInclude(Include.NON_NULL)
    private String redactSalt;

    /**
     * Which messages to export: "sent" (the default) or "sent_and_received". "sent_and_received"
     * also exports each of the user's channels, followed by the messages other users sent there in
     * the message window. It requires exactly one entry in userIds.
     */
    @Nullable
    @JsonProperty("direction")
    @JsonInclude(Include.NON_NULL)
    private String direction;

    /**
     * Leave soft-deleted messages out of the export, in both directions, the user's own messages
     * included. Defaults to false.
     */
    @Nullable
    @JsonProperty("exclude_soft_deleted_messages")
    @JsonInclude(Include.NON_NULL)
    private Boolean excludeSoftDeletedMessages;

    /**
     * Leave soft-deleted channels out of the export, in both directions. Defaults to false. Note
     * that the channel export API uses include_soft_deleted_channels, with the opposite default.
     */
    @Nullable
    @JsonProperty("exclude_soft_deleted_channels")
    @JsonInclude(Include.NON_NULL)
    private Boolean excludeSoftDeletedChannels;

    public static class ExportUsersRequest extends StreamRequest<ExportUsers.ExportUsersResponse> {
      @Override
      protected Call<ExportUsers.ExportUsersResponse> generateCall(Client client) {
        return client.create(ExportUsersService.class).exportUsers(this.internalBuild());
      }
    }
  }

  @Data
  @NoArgsConstructor
  @EqualsAndHashCode(callSuper = true)
  public static class ExportUsersResponse extends StreamResponseObject {
    @NotNull
    @JsonProperty("task_id")
    private String taskId;
  }

  /**
   * Creates a export users request
   *
   * @param userIds list of user IDs to be exported
   * @return the created request
   */
  @NotNull
  public static ExportUsers.ExportUsersRequestData.ExportUsersRequest exportUsers(
      @NotNull List<String> userIds) {
    return new ExportUsers.ExportUsersRequestData.ExportUsersRequest().userIds(userIds);
  }
}
