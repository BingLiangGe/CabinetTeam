package com.gizwits.lease.ohmynoti.service;

import com.alibaba.fastjson.JSONObject;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.event.RemoteControlEvent;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.ohmynoti.handler.PushEventRouter;
import com.gizwits.lease.product.entity.Product;
import com.gizwits.lease.product.service.ProductService;
import com.gizwits.noti.noticlient.OhMyNotiClient;
import com.gizwits.noti.noticlient.OhMyNotiClientImpl;
import com.gizwits.noti.noticlient.bean.req.NotiReqPushEvents;
import com.gizwits.noti.noticlient.bean.req.body.LoginAuthorizeInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * noti Services
 *
 * @author Jcxcc
 * @date 17-11-24
 * @email jcliu@gizwits.com
 * @since 1.0
 */
@Slf4j
@Service
public class NotiService implements InitializingBean, ApplicationListener<RemoteControlEvent> {

    ExecutorService executor = Executors.newSingleThreadExecutor();

    private volatile OhMyNotiClient client;

    @Value("${gizwits.noti.enable:false}")
    private boolean notiEnable;

    @Autowired
    private ProductService productService;

    @Autowired
    private PushEventRouter pushEventRouter;

    public void pushEventProcess(JSONObject json) {
        pushEventRouter.dispatch(json);
    }

    /**
     * 获取所有noti启动信息
     *
     * @return
     */
    private LoginAuthorizeInfo[] getLoginAuthorizes() {
        log.info("=======================>获取noti登录信息");
        List<Product> orgData = productService.getAllUseableProduct();
        if (CollectionUtils.isEmpty(orgData)) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        return
                orgData.stream()
                        .map(NotiService::convertLoginAuthorize)
                        .toArray(LoginAuthorizeInfo[]::new);
    }

    private static LoginAuthorizeInfo convertLoginAuthorize(Product product) {
        return
                new LoginAuthorizeInfo()
                        .setSubkey(product.getSubkey())
                        .setAuth_id(product.getAuthId())
                        .addEvents(NotiReqPushEvents.values())
                        .setAuth_secret(product.getAuthSecret())
                        .setProduct_key(product.getGizwitsProductKey());
    }

    /**
     * 启动noti
     */
    private void startup() {
        client =
                new OhMyNotiClientImpl()
                        .addLoginAuthorizes(getLoginAuthorizes());
        client.doStart();

        executor.execute(() -> {
            while (true) {
                if (!client.getRunning()) {
                    executor.shutdownNow();
                    log.info("consume thread is about to shutdown...");
                    break;
                }
                try {
                    pushEventProcess(client.receiveMessage());
                }catch (Exception e){
                    log.error("noti处理失败", e);
                }
            }
        });

    }

    /**
     * 结束noti
     */
    public void stop() {
        client.doStop();
        executor.shutdown();
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        if (notiEnable) {
            log.info("启动noti客户端...");
            startup();
        }
    }

    @Override
    public void onApplicationEvent(RemoteControlEvent event) {

        // TODO 暂时只支持透传
        String rawStr = event.getRaw();
        byte[] rawBytes = rawStr.getBytes();
        List<Byte> rawList = new LinkedList<>();
        // 拼接上05，为啥？别问我，云端文档也没有说明，但就是拼上了才正常
        rawList.add((byte) 0X05);
        for (byte b:rawBytes) {
            rawList.add(b);
        }
        Device device = event.getDevice();
        Product product = productService.selectById(device.getProductId());
        client.control(product.getGizwitsProductKey(),device.getMac(),device.getGizDid(),rawList.toArray(new Byte[rawList.size()]));
    }
}
