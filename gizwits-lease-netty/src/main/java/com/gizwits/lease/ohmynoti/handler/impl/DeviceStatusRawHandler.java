package com.gizwits.lease.ohmynoti.handler.impl;

import com.alibaba.fastjson.JSONObject;
import com.gizwits.lease.util.SpecialProduct;
import com.gizwits.lease.ohmynoti.handler.PushEventHandler;
import com.gizwits.noti.noticlient.bean.resp.body.StatusRAWEventBody;
import com.gizwits.noti.noticlient.util.CommandUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.codec.binary.Hex;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @author Jcxcc
 * @date 3/29/18
 * @email jcliu@gizwits.com
 * @since 1.0
 */
@Slf4j
@Component
public class DeviceStatusRawHandler implements PushEventHandler {

    private static final String HEADER = "00009106";

    @Autowired
    private BoliweiCabinetHandler boliweiCabinetHandler;

    @Override
    public void processPushEventMessage(JSONObject json) {
        StatusRAWEventBody data = CommandUtils.parsePushEvent(json, StatusRAWEventBody.class);
        String
                did = data.getDid(),
                mac = data.getMac(),
                raw = data.getData(),
                productKey = data.getProductKey();

        try {

            raw = JSONObject.parseObject(raw).getString("raw");
            byte[] decode = Base64.decodeBase64(raw);
            raw = Hex.encodeHexString(decode);
            int headerIndex = raw.indexOf(HEADER);
            if (headerIndex != -1) {
                raw = raw.substring(headerIndex + HEADER.length());
            }
            decode = Hex.decodeHex(raw.toCharArray());
            raw = new String(decode, "UTF-8");

        } catch (Exception e) {
            log.error("设备透传1===>pk:{} did:{} mac:{} raw:{}", productKey, did, mac, raw);
            //log.error("数据包解析失败", e);
            return;
        }
        String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss:SSS").format(new Date(data.getCreatedAt() * 1000L));
        //log.info("设备透传2===>pk:{} did:{} mac:{} time:{} raw:{}", productKey, did, mac, time, raw);
        if (SpecialProduct.BOLIWEI_CABINET_PK.equals(productKey)) {
            boliweiCabinetHandler.handle(did, mac, raw, time);
        }
    }
}
