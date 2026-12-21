package cc.wdev.platform.commons.ai.sdk;

import cc.wdev.platform.commons.ai.AiManager;
import cc.wdev.platform.commons.ai.AiServiceManager;
import cc.wdev.platform.commons.ai.model.ModelConfig;
import cc.wdev.platform.commons.ai.utils.AiDashScopeUtils;
import cc.wdev.platform.commons.utils.GsonUtils;
import cc.wdev.webapp.BaseTests;
import com.alibaba.dashscope.DashScopeClient;
import com.alibaba.dashscope.resources.jobs.Job;
import com.alibaba.dashscope.resources.jobs.JobResult;
import com.alibaba.dashscope.types.audio.AsrTranscribeParams;
import com.alibaba.dashscope.types.rerank.RerankCreateParams;
import com.alibaba.dashscope.types.rerank.RerankResponse;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static cc.wdev.platform.commons.ai.enums.AiServiceProvider.ALIYUN_DASHSCOPE_SDK;

/**
 * @author elvea
 */
@Slf4j
public class AliyunSdkTests extends BaseTests {

    @Autowired
    private AiManager aiManager;

    @Autowired
    private AiServiceManager aiServiceManager;

    @Test
    public void baseTest() throws Exception {
        Assertions.assertNotNull(this.aiServiceManager);
    }

    @Test
    public void baseChatTest() {
        ChatClient chatClient = this.aiManager.getChatModelFactory().getChatClient();
        Assertions.assertNotNull(chatClient);
    }

    @Test
    public void transcriptionTest() {
        ModelConfig config = this.aiServiceManager.getTranscriptionModelService(ALIYUN_DASHSCOPE_SDK).getModelConfig();
        AsrTranscribeParams param = AsrTranscribeParams.builder()
            .model(config.getName())
            .parameters(Map.of("language_hints", new String[]{"zh", "en"}))
            .fileUrls(Arrays.asList(
                "https://dashscope.oss-cn-beijing.aliyuncs.com/samples/audio/paraformer/hello_world_female2.wav",
                "https://dashscope.oss-cn-beijing.aliyuncs.com/samples/audio/paraformer/hello_world_male2.wav"))
            .build();
        try (DashScopeClient client = AiDashScopeUtils.createClient(config)) {
            Job result = client.audio().asr().transcribe(param);
            log.info("taskId={}, status={}, output={}",
                result.getTaskId(), result.getTaskStatus(), result.getOutput());
            Assertions.assertNotNull(result);
            List<JobResult> taskResultList = result.getResults();
            Assertions.assertNotNull(taskResultList);
        }
    }

    @Test
    public void reRankTest() {
        List<String> documents = Lists.newArrayList(
            "重排序模型广泛应用于搜索引擎和推荐系统，按相关性对候选文本进行排序",
            "量子计算是计算科学的前沿领域",
            "预训练语言模型的发展为重排序模型带来了新的进展"
        );
        ModelConfig config = this.aiServiceManager.getRerankModelService(ALIYUN_DASHSCOPE_SDK).getModelConfig();
        RerankCreateParams param = RerankCreateParams.builder()
            .model(config.getName())
            .query("什么是重排序模型")
            .documents(documents)
            .topN(2)
            .returnDocuments(false)
            .build();
        try (DashScopeClient client = AiDashScopeUtils.createClient(config)) {
            RerankResponse result = client.rerank().create(param);
            log.info(GsonUtils.toJson(result));
            Assertions.assertNotNull(result);
        }
    }

}
