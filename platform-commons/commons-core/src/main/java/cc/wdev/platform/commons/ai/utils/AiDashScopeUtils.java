package cc.wdev.platform.commons.ai.utils;

import cc.wdev.platform.commons.ai.domain.response.SimpleTranscriptionResponse;
import cc.wdev.platform.commons.ai.model.ModelConfig;
import cc.wdev.platform.commons.utils.StringUtils;
import com.alibaba.dashscope.DashScopeClient;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author elvea
 */
public abstract class AiDashScopeUtils {

    private static final String FILE_URL = "file_url";

    private static final Pattern COMPATIBLE_MODE_BASE_URL = Pattern.compile("^(https?://[^/]+)/compatible-mode/v[0-9]+/?$");

    /**
     * 创建 DashScope 原生 SDK 客户端
     */
    public static DashScopeClient createClient(ModelConfig config) {
        DashScopeClient.Builder builder = DashScopeClient.builder();
        if (config != null) {
            if (StringUtils.isNotEmpty(config.getApiKey())) {
                builder.apiKey(config.getApiKey());
            }
            String baseUrl = resolveNativeBaseUrl(config.getBaseUrl());
            if (StringUtils.isNotEmpty(baseUrl)) {
                builder.baseUrl(baseUrl);
            }
            if (StringUtils.isNotEmpty(config.getWorkspaceId())) {
                builder.workspace(config.getWorkspaceId());
            }
            if (config.getTimeout() != null) {
                builder.timeout(config.getTimeout());
            }
            if (config.getMaxRetries() >= 0) {
                builder.maxRetries(config.getMaxRetries());
            }
        }
        return builder.build();
    }

    /**
     * 将 OpenAI 兼容模式地址（如 <a href="https://dashscope.aliyuncs.com/compatible-mode/v1">...</a>）
     * 归一化为 DashScope 原生接口根地址（<a href="https://dashscope.aliyuncs.com/api/v1">...</a>）。
     * 3.0 SDK 不会为显式 baseUrl 追加 /api/v1，直接复用兼容模式地址会导致请求路径错误。
     */
    public static String resolveNativeBaseUrl(String baseUrl) {
        if (StringUtils.isEmpty(baseUrl)) {
            return null;
        }
        String url = baseUrl.trim();
        Matcher matcher = COMPATIBLE_MODE_BASE_URL.matcher(url);
        if (matcher.matches()) {
            return matcher.group(1) + "/api/v1";
        }
        return url;
    }

    public static SimpleTranscriptionResponse.Response getTranscriptionResponse(JsonObject jsonObject) {
        SimpleTranscriptionResponse.Response content = new SimpleTranscriptionResponse.Response();
        if (jsonObject.has(FILE_URL)) {
            content.setFileUrl(jsonObject.get(FILE_URL).getAsString());
        }
        if (jsonObject.has("transcripts")) {
            JsonArray array = jsonObject.get("transcripts").getAsJsonArray();

            for (JsonElement object : array) {
                JsonObject transcript = object.getAsJsonObject();
                if (transcript.has("text")) {
                    content.setText(transcript.get("text").getAsString());
                }
                if (transcript.has("sentences")) {
                    content.setSentences(getTranscriptionSentences(transcript));
                }
            }
        }
        return content;
    }

    public static List<SimpleTranscriptionResponse.Sentence> getTranscriptionSentences(JsonObject jsonObject) {
        List<SimpleTranscriptionResponse.Sentence> sentences = new ArrayList<>();
        if (jsonObject.has("sentences")) {
            JsonArray array = jsonObject.get("sentences").getAsJsonArray();
            for (JsonElement object : array) {
                SimpleTranscriptionResponse.Sentence sentence = new SimpleTranscriptionResponse.Sentence();

                JsonObject transcript = object.getAsJsonObject();
                if (transcript.has("sentence_id")) {
                    sentence.setId(transcript.get("sentence_id").getAsLong());
                }
                if (transcript.has("begin_time")) {
                    sentence.setBeginTime(transcript.get("begin_time").getAsLong());
                }
                if (transcript.has("end_time")) {
                    sentence.setEndTime(transcript.get("end_time").getAsLong());
                }
                if (transcript.has("text")) {
                    sentence.setText(transcript.get("text").getAsString());
                }

                sentences.add(sentence);
            }
        }
        return sentences;
    }

}
