package cc.wdev.webapp.ai.agent;

import cc.wdev.platform.commons.ai.AiManager;
import cc.wdev.webapp.BaseTests;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.ai.agent.Agent;
import org.springframework.ai.agent.AgentRunResult;
import org.springframework.ai.agent.chatclient.ChatClientAgent;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author elvea
 */
public class AgentTest extends BaseTests {

    @Autowired
    private AiManager aiManager;

    @Test
    public void baseTest() throws Exception {
        Agent<String, String> agent = ChatClientAgent.builder(aiManager.getChatClient()).build();
        AgentRunResult<String> result = agent.result("你好");
        Assertions.assertNotNull(result);
    }

}
