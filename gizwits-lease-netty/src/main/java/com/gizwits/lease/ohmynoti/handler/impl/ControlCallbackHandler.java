package com.gizwits.lease.ohmynoti.handler.impl;

import com.alibaba.fastjson.JSONObject;
import com.gizwits.lease.ohmynoti.handler.PushEventHandler;
import com.gizwits.noti.noticlient.bean.resp.body.ControlCallbackEventBody;
import com.gizwits.noti.noticlient.util.CommandUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author Jcxcc
 * @date 18-4-24
 * @email jcliu@gizwits.com
 * @since 1.0
 */
@Component
@Slf4j(topic = "设备控制回调handler")
public class ControlCallbackHandler implements PushEventHandler {
    @Override
    public void processPushEventMessage(JSONObject json) {
        //ControlCallbackEventBody data = CommandUtils.parsePushEvent(json, ControlCallbackEventBody.class); 升级客户端1.8.2，机智云要求去除此行
        log.info("设备控制回调 {}", json.toJSONString());
        //todo
    }
}
