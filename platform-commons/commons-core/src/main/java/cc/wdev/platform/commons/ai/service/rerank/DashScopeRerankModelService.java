package cc.wdev.platform.commons.ai.service.rerank;

import cc.wdev.platform.commons.ai.config.ModelCommonsConfig;
import cc.wdev.platform.commons.ai.config.ModelRerankConfig;
import cc.wdev.platform.commons.ai.domain.request.SimpleRerankRequest;
import cc.wdev.platform.commons.ai.domain.response.SimpleRerankResponse;
import cc.wdev.platform.commons.ai.enums.AiServiceProvider;
import cc.wdev.platform.commons.ai.service.ModelService;
import cc.wdev.platform.commons.ai.utils.AiDashScopeUtils;
import com.alibaba.dashscope.DashScopeClient;
import com.alibaba.dashscope.errors.DashScopeException;
import com.alibaba.dashscope.types.rerank.RerankCreateParams;
import com.alibaba.dashscope.types.rerank.RerankResponse;
import jakarta.annotation.PreDestroy;

import static cc.wdev.platform.commons.ai.utils.AiUtils.resolveRerankModelConfig;

/**
 * 阿里云 DashScope 文档重排服务
 *
 * @author elvea
 */
public class DashScopeRerankModelService extends AbstractRerankModelService {

    private final DashScopeClient client;

    public DashScopeRerankModelService(ModelCommonsConfig commonsConfig, ModelRerankConfig modelConfig) {
        super(resolveRerankModelConfig(commonsConfig, modelConfig));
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
     * @see RerankModelService#call(SimpleRerankRequest)
     */
    @Override
    public SimpleRerankResponse<RerankResponse> call(SimpleRerankRequest request) {
        SimpleRerankResponse<RerankResponse> response = new SimpleRerankResponse<>();
        try {
            RerankCreateParams.Builder builder = RerankCreateParams.builder()
                .model(this.config.getName())
                .query(request.getQuery())
                .documents(request.getDocuments())
                .returnDocuments(false);
            if (request.getTopN() != null && request.getTopN() > 0) {
                builder.topN(request.getTopN());
            }

            RerankResponse result = this.client.rerank().create(builder.build());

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
