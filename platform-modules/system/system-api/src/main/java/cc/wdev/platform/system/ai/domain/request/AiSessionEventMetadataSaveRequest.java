package cc.wdev.platform.system.ai.domain.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;

/**
 * @author elvea
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Schema(title = "保存消息事件元数据", description = "保存消息事件元数据")
public class AiSessionEventMetadataSaveRequest implements Serializable {
    /**
     * 租户ID
     */
    @Schema(title = "租户ID")
    private Long tenantId;
    /**
     * 用户ID
     */
    @Schema(title = "用户ID")
    private Long userId;
    /**
     * 对话ID
     */
    @Schema(title = "对话ID")
    private String sessionId;
    /**
     * 事件ID
     */
    @Schema(title = "业务类型")
    private String eventId;
    /**
     * 元数据
     */
    @Schema(title = "元数据")
    private String metadata;
}
