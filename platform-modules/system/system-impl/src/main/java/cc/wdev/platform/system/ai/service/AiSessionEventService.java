package cc.wdev.platform.system.ai.service;

import cc.wdev.platform.commons.service.CachingEntityService;
import cc.wdev.platform.system.ai.domain.entity.AiSessionEventEntity;
import cc.wdev.platform.system.ai.domain.request.AiSessionEventRequest;
import cc.wdev.platform.system.ai.domain.vo.AiSessionEventVo;
import org.springframework.data.domain.Page;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author elvea
 */
public interface AiSessionEventService extends CachingEntityService<AiSessionEventEntity, Long> {

    /**
     * 删除会话事件
     */
    void deleteBySessionId(String sessionId);

    /**
     * 查询会话的未归档事件
     */
    List<AiSessionEventEntity> findBySessionId(String sessionId);

    /**
     * 根据事件ID查询事件
     */
    AiSessionEventEntity findBySessionEventId(String sessionEventId);

    /**
     * 根据事件ID查询事件
     */
    List<AiSessionEventEntity> findBySessionEventIds(List<String> sessionEventIds);

    /**
     * 批量查询多个会话的用户消息事件（用于列表页批量生成会话标题，避免逐会话查询）
     */
    List<AiSessionEventEntity> findUserMessagesBySessionIds(List<String> sessionIds);

    /**
     * 获取会话历史记录
     */
    Page<AiSessionEventVo> findHistory(AiSessionEventRequest request);

    /**
     * 获取当前会话记录
     */
    Page<AiSessionEventVo> findCurrent(AiSessionEventRequest request);

    /**
     * 判断会话是否存在事件记录
     */
    boolean hasEvent(String sessionId);

    /**
     * 判断会话是否存在真实对话消息记录（仅统计 MESSAGE 事件，排除 GREETING 等合成事件）
     */
    boolean hasMessageEvent(String sessionId);

    /**
     * 判断会话在指定时间之后是否已有事件（包含普通消息和开场白）
     */
    boolean hasEventSince(String sessionId, LocalDateTime since);

}
