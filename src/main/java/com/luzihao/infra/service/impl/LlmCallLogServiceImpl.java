package com.luzihao.infra.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.luzihao.infra.entity.LlmCallLog;
import com.luzihao.infra.mapper.LlmCallLogMapper;
import com.luzihao.infra.service.LlmCallLogService;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class LlmCallLogServiceImpl extends ServiceImpl<LlmCallLogMapper, LlmCallLog> implements LlmCallLogService {

    @Override
    public List<Map<String, Object>> aggregate(String tenantId, Date from, Date to) {
        return baseMapper.aggregate(tenantId, from, to);
    }
}
