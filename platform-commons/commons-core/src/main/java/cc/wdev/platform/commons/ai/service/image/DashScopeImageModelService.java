package cc.wdev.platform.commons.ai.service.image;

import cc.wdev.platform.commons.ai.config.ModelCommonsConfig;
import cc.wdev.platform.commons.ai.config.ModelImageConfig;
import cc.wdev.platform.commons.ai.domain.request.SimpleImageRequest;
import cc.wdev.platform.commons.ai.domain.response.SimpleImageResponse;
import cc.wdev.platform.commons.ai.enums.AiServiceProvider;
import cc.wdev.platform.commons.ai.service.ModelService;
import cc.wdev.platform.commons.ai.utils.AiDashScopeUtils;
import com.alibaba.dashscope.DashScopeClient;
import com.alibaba.dashscope.errors.DashScopeException;
import com.alibaba.dashscope.resources.jobs.Job;
import com.alibaba.dashscope.types.images.ImageGenerateParams;
import jakarta.annotation.PreDestroy;

import static cc.wdev.platform.commons.ai.AiConstants.DEFAULT_IMAGE_SIZE;
import static cc.wdev.platform.commons.ai.utils.AiUtils.resolveImageModelConfig;
import static cc.wdev.platform.commons.utils.ObjectUtils.nvl;

/**
 * @author elvea
 */
public class DashScopeImageModelService extends AbstractImageModelService {

    private final DashScopeClient client;

    public DashScopeImageModelService(ModelCommonsConfig commonsConfig, ModelImageConfig modelConfig) {
        super(resolveImageModelConfig(commonsConfig, modelConfig));
        this.client = AiDashScopeUtils.createClient(this.config);
    }

    /**
     * @see ModelService#getServiceProvider()
     */
    @Override
    public AiServiceProvider getServiceProvider() {
        return AiServiceProvider.ALIYUN_DASHSCOPE_SDK;
    }

    /**
     * @see ImageModelService#call(SimpleImageRequest)
     */
    @Override
    public SimpleImageResponse<Job> call(SimpleImageRequest request) {
        SimpleImageResponse<Job> response = new SimpleImageResponse<>();
        try {
            Job result = this.client.images().generate(this.buildParam(request));
            response.setRequestId(result.getRequestId());
            response.setTaskId(result.getTaskId());
            response.setResult(result);
        } catch (DashScopeException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        return response;
    }

    /**
     * @see ImageModelService#asyncCall(SimpleImageRequest)
     */
    @Override
    public SimpleImageResponse<Job> asyncCall(SimpleImageRequest request) {
        SimpleImageResponse<Job> response = new SimpleImageResponse<>();
        try {
            Job result = this.client.images().jobs().create(this.buildParam(request));
            response.setRequestId(result.getRequestId());
            response.setTaskId(result.getTaskId());
            response.setResult(result);
        } catch (DashScopeException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        return response;
    }

    private ImageGenerateParams buildParam(SimpleImageRequest request) {
        return ImageGenerateParams.builder()
            .model(this.config.getName())
            .prompt(request.getPrompt())
            .n(request.getN() <= 0 ? 1 : request.getN())
            .size(nvl(request.getSize(), DEFAULT_IMAGE_SIZE))
            .watermark(request.isWatermarkEnabled())
            .build();
    }

    @PreDestroy
    public void close() {
        this.client.close();
    }

}
