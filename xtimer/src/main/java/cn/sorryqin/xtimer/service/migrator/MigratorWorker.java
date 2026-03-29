package cn.sorryqin.xtimer.service.migrator;

import cn.sorryqin.xtimer.common.conf.MigratorAppConf;
import cn.sorryqin.xtimer.enums.TimerStatus;
import cn.sorryqin.xtimer.manager.MigratorManager;
import cn.sorryqin.xtimer.mapper.TimerMapper;
import cn.sorryqin.xtimer.model.TimerModel;
import cn.sorryqin.common.redis.ReentrantDistributeLock;
import cn.sorryqin.xtimer.utils.TimerUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Component
public class MigratorWorker {

    private static final Logger log = LoggerFactory.getLogger(MigratorWorker.class);

    @Autowired
    TimerMapper timerMapper;

    @Autowired
    MigratorAppConf migratorAppConf;

    @Autowired
    MigratorManager migratorManager;

    @Autowired
    ReentrantDistributeLock reentrantDistributeLock;

    @Scheduled(fixedRate = 10*1000) // 60*60*1000 一小时执行一次
    public void work() {
        log.info("开始迁移时间：" + LocalDateTime.now());
        Date startHour = getStartHour(new Date());
        String lockToken = TimerUtils.GetTokenStr();
        boolean ok = reentrantDistributeLock.lock(
                TimerUtils.GetMigratorLockKey(startHour),
                lockToken,
                60L*migratorAppConf.getMigrateTryLockMinutes());
        if(!ok){
            log.warn("migrator get lock failed！"+TimerUtils.GetMigratorLockKey(startHour));
            return;
        }

        //迁移
        migrate();
    }

    private Date getStartHour(Date date){
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH");
        try {
            return sdf.parse(sdf.format(date));
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }


    private void migrate(){
        List<TimerModel> timers= timerMapper.getTimersByStatus(TimerStatus.Enable.getStatus());
        if(CollectionUtils.isEmpty(timers)){
            log.info("migrate timers is empty");
            return;
        }

        for (TimerModel timerModel:timers) {
            migratorManager.migrateTimer(timerModel);
        }
    }
}

