package com.luzihao.core.user;

import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 会话级用户上下文注册表。
 * 流式链路（/api/chat/stream）中，工具执行与记忆写入发生在 SDK 回调线程，
 * ThreadLocal 的 UserContext 不可用，需按 memoryId(sessionId) 显式恢复用户身份。
 * 入口（ChatService/ChatController）在请求线程注册，工具执行器按 sessionId 取回。
 */
@Component
public class UserSessionRegistry {

    private static final int MAX_SESSIONS = 10_000;

    private final Map<String, UserInfo> sessions = new ConcurrentHashMap<>();

    public void register(String sessionId, UserInfo userInfo) {
        if (sessionId == null || userInfo == null) {
            return;
        }
        if (sessions.size() >= MAX_SESSIONS) {
            sessions.clear();    // 简单兜底防内存泄漏：内部运维场景会话量有限
        }
        sessions.put(sessionId, userInfo);
    }

    public UserInfo resolve(String sessionId) {
        return sessionId == null ? null : sessions.get(sessionId);
    }

    public void removeByUser(String userId){
        if (!StringUtils.hasText(userId)){
            return;
        }

        sessions.entrySet().removeIf(e -> userId.equals(e.getValue().getUserId()));
    }
}
