package cn.sorryqin.xtimer.service.trigger;

import cn.sorryqin.xtimer.model.TaskModel;
import cn.sorryqin.common.redis.ReentrantDistributeLock;
import cn.sorryqin.xtimer.service.executor.ExecutorWorker;
import cn.sorryqin.xtimer.utils.TimerUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class TriggerPoolTask {

    private static final Logger log = LoggerFactory.getLogger(TriggerPoolTask.class);

    @Autowired
    ReentrantDistributeLock reentrantDistributeLock;

    @Autowired
    ExecutorWorker executorWorker;

    @Async("triggerPool")
    public void runExecutor(TaskModel task) {
        if(task == null){
            return;
        }
        log.info("start runExecutor");

        executorWorker.work(TimerUtils.UnionTimerIDUnix(task.getTimerId(),task.getRunTimer()));

        log.info("end executeAsync");
    }
}
