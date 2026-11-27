package com.luzihao.infra.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.luzihao.infra.entity.LlmCallLog;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface LlmCallLogService extends IService<LlmCallLog> {

    /** 按 场景×天 聚合 token 用量 */
    List<Map<String, Object>> aggregate(String tenantId, Date from, Date to);
}
