package cc.wdev.platform.commons.ai;

import cc.wdev.platform.commons.ai.config.AgentConfig;
import cc.wdev.platform.commons.ai.config.MemoryConfig;
import cc.wdev.platform.commons.ai.enums.AiServiceProvider;
import cc.wdev.platform.commons.ai.enums.AiVectorStoreType;
import cc.wdev.platform.commons.ai.factory.audio.SpeechModelFactory;
import cc.wdev.platform.commons.ai.factory.audio.TranscriptionModelFactory;
import cc.wdev.platform.commons.ai.factory.chat.ChatModelFactory;
import cc.wdev.platform.commons.ai.factory.embedding.EmbeddingModelFactory;
import cc.wdev.platform.commons.ai.factory.vectorstore.VectorStoreFactory;
import cc.wdev.platform.commons.ai.model.ModelConfig;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.tool.resolution.ToolCallbackResolver;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.ObjectProvider;

import java.util.List;

/**
 * @author elvea
 */
public interface AiManager {

    // ------------------------------------------------------------------------
    // 基础方法
    // ------------------------------------------------------------------------

    /**
     * 获取配置
     */
    AiConfig getConfig();

    /**
     * Spring AI Session - SessionService
     */
    SessionService getSessionService();

    /**
     * Spring AI Session - SessionMemoryAdvisor
     */
    List<Advisor> getSessionAdvisor();

    /**
     * QuestionAnswerAdvisor
     */
    QuestionAnswerAdvisor getQuestionAnswerAdvisor();

    /**
     * RetrievalAugmentationAdvisor
     */
    RetrievalAugmentationAdvisor getRetrievalAugmentationAdvisor();

    /**
     * ToolCallbackResolver
     */
    ObjectProvider<ToolCallbackResolver> getToolCallbackResolver();

    // ------------------------------------------------------------------------
    // 文本模型
    // ------------------------------------------------------------------------

    /**
     * 获取默认对话模型工厂
     */
    ChatModelFactory getChatModelFactory();

    /**
     * 获取指定对话模型工厂
     */
    ChatModelFactory getChatModelFactory(AiServiceProvider serviceProvider);

    /**
     * 获取指定对话模型工厂
     */
    ChatModelFactory getChatModelFactory(ModelConfig config);

    /**
     * 获取指定对话客户端
     */
    ChatClient getChatClient();

    /**
     * 获取指定对话客户端
     */
    ChatClient getChatClient(AiServiceProvider serviceProvider);

    /**
     * 获取指定对话客户端
     */
    ChatClient getChatClient(ModelConfig config);

    /**
     * 获取指定对话模型
     */
    ChatModel getChatModel();

    /**
     * 获取指定对话模型
     */
    ChatModel getChatModel(AiServiceProvider serviceProvider);

    /**
     * 获取指定对话模型
     */
    ChatModel getChatModel(ModelConfig config);

    // ------------------------------------------------------------------------
    // 向量模型
    // ------------------------------------------------------------------------

    /**
     * 获取默认向量模型工厂
     */
    EmbeddingModelFactory getEmbeddingModelFactory();

    /**
     * 获取指定向量模型工厂
     */
    EmbeddingModelFactory getEmbeddingModelFactory(ModelConfig config);

    /**
     * 获取指定向量模型工厂
     */
    EmbeddingModelFactory getEmbeddingModelFactory(AiServiceProvider serviceProvider);

    /**
     * 获取指定向量模型
     */
    EmbeddingModel getEmbeddingModel();

    /**
     * 获取指定向量模型
     */
    EmbeddingModel getEmbeddingModel(AiServiceProvider serviceProvider);

    /**
     * 获取指定向量模型
     */
    EmbeddingModel getEmbeddingModel(ModelConfig config);

    // ------------------------------------------------------------------------
    // 转录模型
    // ------------------------------------------------------------------------

    /**
     * 获取默认转录模型工厂
     */
    TranscriptionModelFactory getTranscriptionModelFactory();

    /**
     * 获取指定转录模型工厂
     */
    TranscriptionModelFactory getTranscriptionModelFactory(AiServiceProvider serviceProvider);

    /**
     * 获取指定转录模型工厂
     */
    TranscriptionModelFactory getTranscriptionModelFactory(ModelConfig config);

    // ------------------------------------------------------------------------
    // 转录模型
    // ------------------------------------------------------------------------

    /**
     * 获取默认转录模型工厂
     */
    SpeechModelFactory getSpeechModelFactory();

    /**
     * 获取指定转录模型工厂
     */
    SpeechModelFactory getSpeechModelFactory(AiServiceProvider serviceProvider);

    /**
     * 获取指定转录模型工厂
     */
    SpeechModelFactory getSpeechModelFactory(ModelConfig config);

    // ------------------------------------------------------------------------
    // Vector Store & RAG
    // ------------------------------------------------------------------------

    /**
     * 获取默认向量库工厂
     */
    VectorStoreFactory getVectorStoreFactory();

    /**
     * 获取指定类型向量库工厂
     */
    VectorStoreFactory getVectorStoreFactory(AiVectorStoreType storeType);

    /**
     * 获取指定向量存储
     */
    VectorStore getVectorStore();

    /**
     * 获取指定向量存储
     */
    VectorStore getVectorStore(String collectionName);

    /**
     * 获取指定向量存储
     */
    VectorStore getVectorStore(AiServiceProvider serviceProvider);

    /**
     * 获取指定向量存储
     */
    VectorStore getVectorStore(AiServiceProvider serviceProvider, String collectionName);

    /**
     * 获取指定向量存储
     */
    VectorStore getVectorStore(ModelConfig config);

    /**
     * 获取指定向量存储
     */
    VectorStore getVectorStore(ModelConfig config, String collectionName);

    /**
     * 获取文档切分器
     */
    TextSplitter getDocumentTransformer();

    // ------------------------------------------------------------------------
    // Agent Utils
    // ------------------------------------------------------------------------

    /**
     * 增加自定义的工具管理器
     */
    void applyBaseTools(ChatClient.Builder builder);

    /**
     * 增加子智能体和能力的支持
     */
    void applyAgentTool(ChatClient.Builder builder);

    /**
     * 增加子智能体和能力的支持
     */
    void applyAgentTool(ChatClient.Builder builder, AgentConfig config);

    /**
     * 增加长期记忆存储支持
     */
    void applyMemoryAdvisor(ChatClient.Builder builder, ChatClient.Builder dreamBuilder);

    /**
     * 增加长期记忆存储支持
     */
    void applyMemoryAdvisor(ChatClient.Builder builder, ChatClient.Builder dreamBuilder, MemoryConfig config);

    /**
     * 对话增加会话存储和日志的支持
     */
    void applyBaseAdvisors(ChatClient.Builder builder);

    /**
     * 对话增加会话存储和日志的支持
     */
    void applyTools(ChatClient.Builder builder, final List<String> toolNames);

    /**
     * 静态对话增加知识检索支持
     */
    void applyRagAdvisors(ChatClient.Builder builder);

    /**
     * 加载系统默认提示词
     */
    String loadDefaultPrompt();

    /**
     * 按名称加载提示词目录下的提示词文件
     *
     * @param name           提示词文件名（位于提示词目录下，缺省补 .md 扩展名）
     * @param fallbackPrompt 文件缺失或读取失败时的回退提示词
     */
    String loadDefaultPrompt(String name, String fallbackPrompt);

}
