package cc.wdev.platform.commons.ai.service.embedding;

import cc.wdev.platform.commons.ai.config.ModelCommonsConfig;
import cc.wdev.platform.commons.ai.config.ModelEmbeddingConfig;
import cc.wdev.platform.commons.ai.domain.request.SimpleEmbeddingRequest;
import cc.wdev.platform.commons.ai.domain.response.SimpleEmbeddingResponse;
import cc.wdev.platform.commons.ai.enums.AiServiceProvider;
import cc.wdev.platform.commons.ai.service.ModelService;
import cc.wdev.platform.commons.ai.utils.AiDashScopeUtils;
import com.alibaba.dashscope.DashScopeClient;
import com.alibaba.dashscope.errors.DashScopeException;
import com.alibaba.dashscope.types.embeddings.EmbeddingCreateParams;
import com.alibaba.dashscope.types.embeddings.EmbeddingResponse;
import jakarta.annotation.PreDestroy;

import static cc.wdev.platform.commons.ai.utils.AiUtils.resolveEmbeddingModelConfig;

/**
 * @author elvea
 */
public class DashScopeEmbeddingModelService extends AbstractEmbeddingModelService {

    private final DashScopeClient client;

    public DashScopeEmbeddingModelService(ModelCommonsConfig commonsConfig, ModelEmbeddingConfig modelConfig) {
        super(resolveEmbeddingModelConfig(commonsConfig, modelConfig));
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
     * @see EmbeddingModelService#call(SimpleEmbeddingRequest)
     */
    @Override
    public SimpleEmbeddingResponse<EmbeddingResponse> call(SimpleEmbeddingRequest request) {
        SimpleEmbeddingResponse<EmbeddingResponse> response = new SimpleEmbeddingResponse<>();
        try {
            EmbeddingCreateParams param = EmbeddingCreateParams.builder()
                .model(this.config.getName())
                .texts(request.getTexts())
                .build();

            EmbeddingResponse result = this.client.embeddings().create(param);

            response.setRequestId(result.getRequestId());
            response.setResult(result);
        } catch (DashScopeException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        return response;
    }

    @PreDestroy
    public void close() {
        this.client.close();
    }

}
