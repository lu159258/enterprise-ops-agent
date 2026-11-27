package com.luzihao.infra.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.luzihao.infra.entity.LlmCallLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Mapper
public interface LlmCallLogMapper extends BaseMapper<LlmCallLog> {

    /**
     * 按 场景×天 聚合 token 用量（06 文档 §7.4）
     * 返回列：scene, stat_date, calls, input_tokens, output_tokens, total_tokens
     */
    @Select("""
            SELECT scene, DATE(created_at) AS stat_date, COUNT(*) AS calls,
                   COALESCE(SUM(input_tokens),0)  AS input_tokens,
                   COALESCE(SUM(output_tokens),0) AS output_tokens,
                   COALESCE(SUM(total_tokens),0)  AS total_tokens
            FROM llm_call_log
            WHERE tenant_id = #{tenantId} AND created_at >= #{from} AND created_at < #{to}
            GROUP BY scene, DATE(created_at)
            """)
    List<Map<String, Object>> aggregate(@Param("tenantId") String tenantId,
                                        @Param("from") Date from,
                                        @Param("to") Date to);
}
