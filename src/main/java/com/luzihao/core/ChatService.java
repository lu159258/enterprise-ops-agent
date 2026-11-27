package com.luzihao.core;

import com.luzihao.core.ai.LlmUsageRecorder;
import com.luzihao.core.ai.OpsAssistant;
import com.luzihao.core.user.UserContext;
import com.luzihao.core.user.UserInfo;
import com.luzihao.core.user.UserSessionRegistry;
import dev.langchain4j.service.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class ChatService {
    @Autowired
    private OpsAssistant opsAssistant;
    @Autowired
    private UserSessionRegistry userSessionRegistry;
    @Autowired
    private ChatSessionService chatSessionService;
    @Autowired
    private LlmUsageRecorder llmUsageRecorder;

    public String chat(String sessionId,String message){
        if (!StringUtils.hasText(sessionId)) throw new IllegalArgumentException("sessionId 不能为空");
        if (!StringUtils.hasText(message)) throw new IllegalArgumentException("message 不能为空");

        sessionId = sessionId.trim();
        chatSessionService.assertOwnerOrNew(sessionId,UserContext.require().getUserId());
        message = message.trim();
        userSessionRegistry.register(sessionId, UserContext.require());
        Result<String> result = opsAssistant.chat(sessionId, message);
        long t0 = System.currentTimeMillis();
        UserInfo user = UserContext.require();
        llmUsageRecorder.record(user.getTenantId(), user.getUserId(), "CHAT_SYNC",sessionId,result.tokenUsage(),System.currentTimeMillis() - t0,result.finishReason().name(),null);
        return result.content();

    }
}
