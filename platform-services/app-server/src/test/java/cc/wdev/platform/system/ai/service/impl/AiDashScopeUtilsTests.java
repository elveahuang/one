package cc.wdev.platform.system.ai.service.impl;

import cc.wdev.platform.commons.ai.model.SimpleModelConfig;
import cc.wdev.platform.commons.ai.utils.AiDashScopeUtils;
import com.alibaba.dashscope.DashScopeClient;
import com.alibaba.dashscope.config.ResolvedConfig;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.Duration;

/**
 * DashScope SDK 3.x 客户端配置适配单元测试
 *
 * @author elvea
 */
class AiDashScopeUtilsTests {

    @Test
    void testCompatibleModeUrlNormalizedToNativeBaseUrl() {
        Assertions.assertEquals(
            "https://dashscope.aliyuncs.com/api/v1",
            AiDashScopeUtils.resolveNativeBaseUrl("https://dashscope.aliyuncs.com/compatible-mode/v1"));
        Assertions.assertEquals(
            "https://dashscope.aliyuncs.com/api/v1",
            AiDashScopeUtils.resolveNativeBaseUrl("https://dashscope.aliyuncs.com/compatible-mode/v1/"));
        Assertions.assertEquals(
            "https://dashscope-intl.aliyuncs.com/api/v1",
            AiDashScopeUtils.resolveNativeBaseUrl("https://dashscope-intl.aliyuncs.com/compatible-mode/v1"));
    }

    @Test
    void testNativeAndEmptyBaseUrlPreserved() {
        Assertions.assertEquals(
            "https://dashscope.aliyuncs.com/api/v1",
            AiDashScopeUtils.resolveNativeBaseUrl("https://dashscope.aliyuncs.com/api/v1"));
        Assertions.assertNull(AiDashScopeUtils.resolveNativeBaseUrl(null));
        Assertions.assertNull(AiDashScopeUtils.resolveNativeBaseUrl(""));
    }

    @Test
    void testCreateClientAllowsMissingApiKey() {
        SimpleModelConfig config = SimpleModelConfig.builder()
            .baseUrl("https://dashscope.aliyuncs.com/compatible-mode/v1")
            .build();
        try (DashScopeClient client = AiDashScopeUtils.createClient(config)) {
            Assertions.assertEquals("https://dashscope.aliyuncs.com/api/v1", client.config().getBaseUrl());
        }
    }

    @Test
    void testCreateClientAppliesModelConfig() {
        SimpleModelConfig config = SimpleModelConfig.builder()
            .apiKey("test-key")
            .baseUrl("https://dashscope.aliyuncs.com/compatible-mode/v1")
            .workspaceId("ws-test")
            .timeout(Duration.ofSeconds(30))
            .maxRetries(1)
            .build();
        try (DashScopeClient client = AiDashScopeUtils.createClient(config)) {
            ResolvedConfig resolved = client.config();
            Assertions.assertEquals("test-key", resolved.getApiKey());
            Assertions.assertEquals("https://dashscope.aliyuncs.com/api/v1", resolved.getBaseUrl());
            Assertions.assertEquals("ws-test", resolved.getWorkspace());
            Assertions.assertEquals(Duration.ofSeconds(30), resolved.getTimeout());
            Assertions.assertEquals(1, resolved.getMaxRetries());
        }
    }

}
