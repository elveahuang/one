package cc.wdev.platform.system.ai.api;

import cc.wdev.platform.system.ai.domain.request.AiSessionEventRequest;
import cc.wdev.platform.system.ai.domain.request.AiSessionEventSaveRequest;
import cc.wdev.platform.system.ai.domain.vo.AiSessionEventVo;
import org.springframework.data.domain.Page;

/**
 * @author elvea
 */
public interface AiSessionApi {

    /**
     * 获取会话历史记录
     */
    Page<AiSessionEventVo> findHistory(AiSessionEventRequest request);

    /**
     * 获取当前会话记录
     */
    Page<AiSessionEventVo> findCurrent(AiSessionEventRequest request);

    /**
     * 确保会话存在并在当日无消息时写入开场白事件
     */
    String resolveGreetingEvent(AiSessionEventSaveRequest request);

    /**
     * 写入一条开场白事件（不受“当日仅一条开场白”限制，按 sessionEventId 保证幂等）
     */
    String saveGreetingEvent(AiSessionEventSaveRequest request);

    /**
     * 更新事件 metadata（如开场白/交互卡片的 uiState）
     */
    boolean updateEventMetadata(Long tenantId, Long userId, String sessionId, String eventId, String metadataJson);

    /**
     * 查找用户在指定租户和业务类型下最近一条会话的 ID（不新建，无记录返回 null）
     */
    String findLatestSessionId(Long tenantId, Long userId, String bizType);

    /**
     * 判断会话是否存在事件记录
     */
    boolean hasEvent(String sessionId);

    /**
     * 判断会话是否存在真实对话消息记录（仅统计 MESSAGE 事件，排除 GREETING 等合成事件）
     */
    boolean hasMessageEvent(String sessionId);

}
