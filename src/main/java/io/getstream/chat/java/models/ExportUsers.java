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
