package com.luzihao.core.patrol;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.luzihao.core.diagnose.TaskStatus;
import com.luzihao.infra.entity.AgentTask;
import com.luzihao.infra.service.AgentTaskService;
import jakarta.annotation.PostConstruct;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

@Component
@Slf4j
public class TaskReaper {

    @Value("${app.diagnose.max-duration-seconds:120}")
    long maxDurationSeconds;

    @Autowired
    private AgentTaskService agentTaskService;

    @Scheduled(fixedDelay = 60_000)
    public void reap(){
        Date deadline = new Date(System.currentTimeMillis() - maxDurationSeconds * 1000L);
        List<AgentTask> stale = agentTaskService.list(new LambdaQueryWrapper<AgentTask>().eq(AgentTask::getStatus, TaskStatus.RUNNING.name()).lt(AgentTask::getStartedAt, deadline));
        for (AgentTask agentTask : stale) {
            agentTask.markFailed(TaskStatus.TIMED_OUT,"TASK_STALE_REAPED");
            agentTaskService.updateById(agentTask);
        }
    }

    @PostConstruct
    public void recoverOnRoot(){
        List<AgentTask> list = agentTaskService.list(new LambdaQueryWrapper<AgentTask>().eq(AgentTask::getStatus, TaskStatus.RUNNING.name()));
        for (AgentTask agentTask : list) {
            agentTask.markFailed(TaskStatus.FAILED,"APP_RESTART_RECOVERY");
            agentTaskService.updateById(agentTask);
        }
    }
}
