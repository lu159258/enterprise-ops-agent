package com.luzihao.core.ai;

import com.luzihao.infra.entity.LlmCallLog;
import com.luzihao.infra.service.LlmCallLogService;
import dev.langchain4j.model.output.TokenUsage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class LlmUsageRecorder {
    @Autowired
    private LlmCallLogService llmCallLogService;

    public void record(String tenantId, String userId, String scene, String refId, TokenUsage usage,long durationMs,String finishReason,String errMsg){
        LlmCallLog row = new LlmCallLog();
        row.setTenantId(tenantId);
        row.setUserId(userId);
        row.setScene(scene);
        row.setRefId(refId);
        row.setInputTokens(usage == null ? null : usage.inputTokenCount());     // Integer 可空
        row.setOutputTokens(usage == null ? null : usage.outputTokenCount());
        row.setTotalTokens(usage == null ? null : usage.totalTokenCount());
        row.setDurationMs(durationMs);
        row.setFinishReason(finishReason);
        row.setErrorMsg(errMsg);
        llmCallLogService.save(row);
    }
}
