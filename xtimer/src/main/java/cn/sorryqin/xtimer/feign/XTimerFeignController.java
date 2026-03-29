package cn.sorryqin.xtimer.feign;

import cn.sorryqin.api.dto.xtimer.TimerDTO;
import cn.sorryqin.api.feign.XTimerClient;
import cn.sorryqin.xtimer.service.XTimerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class XTimerFeignController implements XTimerClient {

    @Autowired
    XTimerService xTimerService;

    @Override
    public Long createTimer(TimerDTO timerDTO) {
        return xTimerService.CreateTimer(timerDTO);
    }

    @Override
    public void enableTimer(String app, Long timerId, MultiValueMap<String, String> headers) {
        xTimerService.EnableTimer(app, timerId);
    }
}
