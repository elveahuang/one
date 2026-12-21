package cc.wdev.platform.commons.ai.service.audio;

import cc.wdev.platform.commons.ai.config.ModelCommonsConfig;
import cc.wdev.platform.commons.ai.config.ModelTranscriptionConfig;
import cc.wdev.platform.commons.ai.domain.request.SimpleTranscriptionRequest;
import cc.wdev.platform.commons.ai.domain.response.SimpleTranscriptionResponse;
import cc.wdev.platform.commons.ai.enums.AiServiceProvider;
import cc.wdev.platform.commons.ai.utils.AiDashScopeUtils;
import cc.wdev.platform.commons.exception.ServiceException;
import cc.wdev.platform.commons.utils.CollectionUtils;
import cc.wdev.platform.commons.utils.GsonUtils;
import cc.wdev.platform.commons.utils.StringUtils;
import com.alibaba.dashscope.DashScopeClient;
import com.alibaba.dashscope.RequestOptions;
import com.alibaba.dashscope.resources.jobs.Job;
import com.alibaba.dashscope.resources.jobs.JobResult;
import com.alibaba.dashscope.types.audio.AsrTranscribeParams;
import com.google.gson.JsonObject;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;

import static cc.wdev.platform.commons.ai.utils.AiUtils.resolveTranscriptionModelConfig;

/**
 * @author elvea
 */
@Slf4j
public class DashScopeTranscriptionModelService extends AbstractTranscriptionModelService {

    private final DashScopeClient client;

    public DashScopeTranscriptionModelService(ModelCommonsConfig commonsConfig, ModelTranscriptionConfig modelConfig) {
        super(resolveTranscriptionModelConfig(commonsConfig, modelConfig));
        this.client = AiDashScopeUtils.createClient(this.config);
    }

    /**
     * @see TranscriptionModelService#getServiceProvider()
     */
    @Override
    public AiServiceProvider getServiceProvider() {
        return AiServiceProvider.ALIYUN_DASHSCOPE_SDK;
    }

    /**
     * @see TranscriptionModelService#call(SimpleTranscriptionRequest)
     */
    @Override
    public SimpleTranscriptionResponse<Job, Job> call(SimpleTranscriptionRequest request) {
        SimpleTranscriptionResponse<Job, Job> response = new SimpleTranscriptionResponse<>();
        try {
            Job result;
            if (StringUtils.isNotEmpty(request.getTaskId())) {
                result = this.client.audio().asr().jobs().wait(request.getTaskId(), RequestOptions.NONE);
            } else {
                AsrTranscribeParams param = AsrTranscribeParams.builder()
                    .model(this.config.getName())
                    .fileUrls(List.of(request.getFileUrl()))
                    .parameters(Map.of("language_hints", new String[]{"zh", "en"}))
                    .build();
                result = this.client.audio().asr().transcribe(param);
            }
            log.info("DashScope transcription finished, taskId={}, status={}",
                result.getTaskId(), result.getTaskStatus());
            if (!result.isSucceeded()) {
                throw new ServiceException("DashScope transcription failed, taskId=" + result.getTaskId()
                    + ", status=" + result.getTaskStatus() + ", output=" + result.getOutput(), null);
            }

            response.setPostResult(result);
            response.setTaskResult(result);
            response.setRequestId(result.getRequestId());
            response.setTaskId(result.getTaskId());

            // 处理任务结果
            List<JobResult> results = result.getResults();
            if (CollectionUtils.isNotEmpty(results)) {
                String transcriptionUrl = results.getFirst().getTranscriptionUrl();
                if (StringUtils.isNotEmpty(transcriptionUrl)) {
                    JsonObject jsonObject = GsonUtils.fromUrl(transcriptionUrl);
                    SimpleTranscriptionResponse.Response content = AiDashScopeUtils.getTranscriptionResponse(jsonObject);
                    response.setResponse(content);
                }
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("DashScope transcription failed, model={}", this.config.getName(), e);
            throw new ServiceException(e.getMessage(), e);
        }
        return response;
    }

    @PreDestroy
    public void close() {
        this.client.close();
    }

}
