package cc.wdev.platform.system.ai.controller.webapp;

import cc.wdev.platform.commons.ai.AiConstants;
import cc.wdev.platform.commons.ai.AiManager;
import cc.wdev.platform.commons.ai.domain.chat.SimpleChatResponse;
import cc.wdev.platform.commons.ai.domain.request.AiAnswerSubmitRequest;
import cc.wdev.platform.commons.ai.domain.request.SimpleChatRequest;
import cc.wdev.platform.commons.ai.enums.AiChatBizType;
import cc.wdev.platform.commons.ai.enums.AiChatType;
import cc.wdev.platform.commons.ai.enums.AiContentType;
import cc.wdev.platform.commons.ai.enums.AiResponseType;
import cc.wdev.platform.commons.ai.question.WebQuestionService;
import cc.wdev.platform.commons.annotations.Authenticated;
import cc.wdev.platform.commons.annotations.OperationLog;
import cc.wdev.platform.commons.domain.GetRequest;
import cc.wdev.platform.commons.domain.R;
import cc.wdev.platform.commons.utils.CollectionUtils;
import cc.wdev.platform.commons.utils.SecurityUtils;
import cc.wdev.platform.commons.utils.StringUtils;
import cc.wdev.platform.commons.web.servlet.controller.AbstractController;
import cc.wdev.platform.system.ai.api.AiAgentApi;
import cc.wdev.platform.system.ai.api.AiChatApi;
import cc.wdev.platform.system.ai.api.AiModelApi;
import cc.wdev.platform.system.ai.api.AiSessionApi;
import cc.wdev.platform.system.ai.domain.entity.AiSessionEntity;
import cc.wdev.platform.system.ai.domain.request.*;
import cc.wdev.platform.system.ai.domain.vo.*;
import cc.wdev.platform.system.ai.enums.AiToolBizTypeEnum;
import cc.wdev.platform.system.ai.service.AiSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;
import reactor.core.scheduler.Schedulers;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static cc.wdev.platform.commons.utils.StringUtils.nvl;
import static cc.wdev.platform.system.commons.constants.SystemMappingConstants.API_V1_PREFIX;

/**
 * @author elvea
 */
@Slf4j
@RestController
@AllArgsConstructor
@Tag(name = "AiChatController", description = "智能聊天控制器")
public class AiChatWebController extends AbstractController {

    private final AiManager aiManager;

    private final AiChatApi aiChatApi;

    private final AiModelApi aiModelApi;

    private final AiAgentApi aiAgentApi;

    private final AiSessionService aiSessionService;

    private final AiSessionApi aiSessionApi;

    private final WebQuestionService webQuestionService;

    @Authenticated
    @Operation(summary = "分页查询我的对话记录")
    @ApiResponse(description = "分页查询我的对话记录")
    @GetMapping(API_V1_PREFIX + "/ai/chat/list")
    public R<Page<AiChatVo>> chatList(@Parameter(description = "查询请求") @Valid AiChatSearchRequest request) {
        request.setTenantId(SecurityUtils.getTid());
        request.setUserId(SecurityUtils.getUid());
        return R.success(aiChatApi.findMyChats(request));
    }

    @Authenticated
    @Operation(summary = "获取单个对话记录")
    @ApiResponse(description = "获取单个对话记录")
    @GetMapping(API_V1_PREFIX + "/ai/chat/details")
    public R<AiChatVo> chatDetails(@Parameter(description = "查询请求") @Valid AiChatGetRequest request) {
        if (StringUtils.isEmpty(request.getChatType())) {
            request.setChatType(AiChatType.CHAT.getValue());
        }
        return R.success(aiChatApi.getChat(request));
    }

    @Authenticated
    @Operation(summary = "分页查询对话消息记录")
    @ApiResponse(description = "分页查询对话消息记录（按时间倒序分页，第 1 页为最新消息）")
    @GetMapping(API_V1_PREFIX + "/ai/chat/message-list")
    public R<Page<AiSessionEventVo>> chatMessagesList(@Parameter(description = "查询请求") @Valid AiSessionEventRequest request) {
        request.setBizType(nvl(request.getBizType(), AiChatBizType.DEFAULT.getValue()));
        request.setChatType(nvl(request.getChatType(), AiChatType.STATIC.getValue()));
        request.setTenantId(SecurityUtils.getTid());
        request.setUserId(SecurityUtils.getUid());
        // 处理开场白
        if (request.getPage() <= 1) {
            request.setSessionId(this.aiSessionApi.resolveGreetingEvent(request));
        }
        // 查询消息记录
        return R.success(aiSessionApi.findCurrent(request));
    }

    @Authenticated
    @OperationLog("删除对话记录")
    @Operation(summary = "删除对话记录")
    @ApiResponse(description = "删除对话记录")
    @PostMapping(API_V1_PREFIX + "/ai/chat/delete")
    public R<?> delete(@Parameter(description = "删除请求") @Valid AiChatDeleteRequest request) {
        if (request != null && request.getIds() != null) {
            request.setTenantId(SecurityUtils.getTid());
            aiChatApi.deleteChat(request);
        }
        return R.success();
    }

    @Authenticated
    @Operation(summary = "发起新对话")
    @ApiResponse(description = "发起新对话")
    @GetMapping(API_V1_PREFIX + "/ai/chat/start")
    public R<SimpleChatResponse> start(@Parameter(description = "会话ID") @RequestParam(value = "conversationId", defaultValue = "") String conversationId,
                                       @Parameter(description = "智能体编号") @RequestParam(value = "code", defaultValue = "", required = false) String code) {
        List<Message> messages = Lists.newArrayList();
        if (StringUtils.isNotEmpty(conversationId)) {
            log.debug("Start conversation with id - {}", conversationId);
            // 归属校验：仅能续接本人 + 本租户的会话
            AiSessionEntity session = this.aiSessionService.getSession(
                conversationId, SecurityUtils.getUid(), SecurityUtils.getTid());
            if (session != null) {
                messages.addAll(this.aiManager.getSessionService().getMessages(conversationId));
            }
        } else {
            conversationId = StringUtils.uuid();
            log.debug("Start new conversation with id - {}", conversationId);

            if (StringUtils.isNotEmpty(code)) {
                AiAgentVo aiAgentVo = aiAgentApi.getAiAgent(GetRequest.builder().code(code).build());
                if (null != aiAgentVo && StringUtils.isNotBlank(aiAgentVo.getGreeting())) {
                    messages.add(AssistantMessage.builder().content(aiAgentVo.getGreeting()).build());
                }
            }
        }

        SimpleChatResponse response = SimpleChatResponse.builder()
            .conversationId(conversationId)
            .messages(messages)
            .build();
        return R.success(response);
    }

    @Authenticated
    @Operation(summary = "普通对话")
    @ApiResponse(description = "普通对话")
    @PostMapping(API_V1_PREFIX + "/ai/chat/text")
    public String chatText(@RequestBody SimpleChatRequest request) {
        return aiChatApi.chatText(request);
    }

    @Authenticated
    @Operation(summary = "流式对话")
    @ApiResponse(description = "流式对话")
    @PostMapping(value = API_V1_PREFIX + "/ai/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> chatStream(@RequestBody SimpleChatRequest request) {
        try {
            request.setConversationId(nvl(request.getConversationId(), StringUtils.uuid()));
            request.setBizType(nvl(request.getBizType(), AiChatBizType.DEFAULT.getValue()));
            request.setChatType(nvl(request.getChatType(), AiChatType.STATIC.getValue()));
            request.setResponseType(nvl(request.getResponseType(), AiResponseType.JSON.getValue()));
            request.setUserId(SecurityUtils.getUid());
            request.setTenantId(SecurityUtils.getTid());
            request.setWithSession(Boolean.TRUE);
            request.setWithRag(Boolean.TRUE);
            // 未指定工具时加载全部工具
            if (CollectionUtils.isEmpty(request.getToolNames())) {
                request.setToolNames(Arrays.stream(AiToolBizTypeEnum.values()).map(AiToolBizTypeEnum::getToolName).toList());
            }
            // 仅空时填充默认提示词，保留前端/智能体已配置的系统提示词，文件缺失时回退常量
            request.setSystemPrompt(nvl(request.getSystemPrompt(),
                this.aiManager.loadDefaultPrompt(AiConstants.DEFAULT_PROMPT_NAME, AiConstants.DEFAULT_PROMPT))
            );
            // 其他参数
            request.getParams().putAll(Map.of());

            // 注册提问发射器
            Sinks.Many<ServerSentEvent<String>> sink = Sinks.many().unicast().onBackpressureBuffer();
            String conversationId = request.getConversationId();
            webQuestionService.registerEmitter(conversationId, sink::tryEmitNext);

            Flux<String> publisher = aiChatApi.chatStream(request);
            // 保存订阅句柄，客户端断开时取消上游模型生成，避免后台空跑继续产出与落库
            reactor.core.Disposable subscription = publisher.subscribeOn(Schedulers.boundedElastic()).subscribe(
                content -> sink.tryEmitNext(ServerSentEvent.builder(content).event(AiContentType.TEXT.getValue()).build()),
                error -> {
                    log.error("Chat error in stream", error);
                    sink.tryEmitNext(ServerSentEvent.builder("Connection Timeout")
                        .event(AiContentType.ERROR.getValue())
                        .build());
                    sink.tryEmitNext(ServerSentEvent.builder(AiContentType.END.getValue()).event(AiContentType.TEXT.getValue()).build());
                    sink.tryEmitComplete();
                },
                () -> {
                    sink.tryEmitNext(ServerSentEvent.builder(AiContentType.END.getValue()).event(AiContentType.TEXT.getValue()).build());
                    sink.tryEmitComplete();
                }
            );
            // 正常完成后再 dispose 是无操作；异常断开/取消时才真正中断模型流
            return sink.asFlux().doFinally(_ -> {
                if (!subscription.isDisposed()) {
                    subscription.dispose();
                }
                // 携带聊天请求租户清理挂起提问，避免完成回调线程与请求线程租户上下文不一致导致清理落空
                webQuestionService.removeSession(conversationId, request.getTenantId());
            });
        } catch (Exception e) {
            log.error("Chat error", e);
            return Flux.just(ServerSentEvent.builder("Connection Timeout")
                .event(AiContentType.ERROR.getValue()).build()
            ).concatWithValues(ServerSentEvent.builder(AiContentType.END.getValue())
                .event(AiContentType.TEXT.getValue()).build()
            );
        }
    }

    @Authenticated
    @Operation(summary = "更新交互卡片动作状态")
    @ApiResponse(description = "持久化开场白/UI 组件的选中态，供历史回放还原")
    @PostMapping(API_V1_PREFIX + "/ai/chat/action")
    public R<Boolean> chatAction(@RequestBody AiSessionEventMetadataSaveRequest request) {
        request.setTenantId(SecurityUtils.getTid());
        request.setUserId(SecurityUtils.getUid());
        return R.success(this.aiSessionApi.updateEventMetadata(request));
    }

    @Authenticated
    @Operation(summary = "提交问答卡片作答")
    @ApiResponse(description = "唤醒挂起的提问工具调用，作答内容由后端落库为 QUESTION 事件")
    @PostMapping(API_V1_PREFIX + "/ai/chat/answer")
    public R<String> chatAnswer(@RequestBody @Valid AiAnswerSubmitRequest request) {
        request.setUserId(SecurityUtils.getUid());

        boolean success = this.webQuestionService.submitAnswers(request);
        if (success) {
            return R.success();
        } else {
            return R.error("Timeout");
        }
    }

    @Authenticated
    @Operation(summary = "文本补全")
    @ApiResponse(description = "文本补全")
    @PostMapping(value = API_V1_PREFIX + "/ai/chat/completion", produces = MediaType.TEXT_PLAIN_VALUE)
    public Flux<String> completion(@RequestBody SimpleChatRequest request) {
        return aiChatApi.chatStream(request);
    }

    @Authenticated
    @Operation(summary = "模型列表")
    @ApiResponse(description = "模型列表")
    @GetMapping(API_V1_PREFIX + "/ai/chat/models")
    public R<List<AiModelSimpleVo>> aiModels() {
        return R.success(aiModelApi.getModels());
    }

    @Authenticated
    @Operation(summary = "智能体列表")
    @ApiResponse(description = "智能体列表")
    @GetMapping(API_V1_PREFIX + "/ai/chat/agents")
    public R<List<AiAgentSimpleVo>> aiAgents() {
        return R.success(aiAgentApi.getAgents());
    }

}
