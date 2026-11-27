package com.luzihao.infra.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * LLM 调用流水（token 用量 / 耗时 / 成败），对应 DDL 见 功能实现文档/06 §7.1 V5__llm_call_log.sql
 */
@Data
@TableName("llm_call_log")
public class LlmCallLog {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String tenantId;
    private String userId;
    /** CHAT_STREAM / CHAT_SYNC / DIAGNOSE / PLANNER / SUMMARY / PATROL */
    private String scene;
    /** chat 链路=sessionId；诊断链路=taskId */
    private String refId;
    private String model;
    private Integer inputTokens;
    private Integer outputTokens;
    private Integer totalTokens;
    private Long durationMs;
    private String finishReason;
    private String errorMsg;
    private Date createdAt;
}
