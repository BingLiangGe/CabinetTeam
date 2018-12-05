package com.gizwits.lease.ohmynoti.service;

import com.alibaba.fastjson.JSONObject;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.event.RemoteControlEvent;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.ohmynoti.handler.PushEventRouter;
import com.gizwits.lease.product.entity.Product;
import com.gizwits.lease.product.service.ProductService;
import com.gizwits.lease.util.SpecialProduct;
import com.gizwits.noti.noticlient.OhMyNotiClient;
import com.gizwits.noti.noticlient.OhMyNotiClientImpl;
import com.gizwits.noti.noticlient.bean.req.NotiReqPushEvents;
import com.gizwits.noti.noticlient.bean.req.body.AuthorizationData;
import com.gizwits.noti.noticlient.bean.resp.NotiRespPushEvents;
import com.gizwits.noti.noticlient.config.SnotiCallback;
import com.gizwits.noti.noticlient.config.SnotiConfig;
import io.netty.channel.ChannelHandlerContext;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Stream;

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

    @Value("${config.productType}")
    @Getter
    private String productType;

    @Value("${gizwits.noti.enable:false}")
    private boolean notiEnable;

    @Autowired
    private ProductService productService;

    @Autowired
    private PushEventRouter pushEventRouter;

    public void pushEventProcess(JSONObject json) {
        pushEventRouter.dispatch(json);
    }

    private static AuthorizationData convertLoginAuthorize(Product product) {
        return
                new AuthorizationData()
                        .setSubkey(product.getSubkey())
                        .setAuth_id(product.getAuthId())
                        //.addEvents(NotiReqPushEvents.values())
                        .addEvents(Stream.of(NotiReqPushEvents.values()).filter(
                                NotiReqPushEvents -> !StringUtils.contains(NotiReqPushEvents.getCode(), "app2dev"))
                                .toArray(NotiReqPushEvents[]::new))
                        .setAuth_secret(product.getAuthSecret())
                        .setProduct_key(product.getGizwitsProductKey());
    }

    /**
     * 获取所有noti启动信息
     *
     * @return
     */
    private AuthorizationData[] getLoginAuthorizes() {
        log.info("=======================>获取noti登录信息");
        List<Product> orgData = productService.getAllUseableProduct();
        if (CollectionUtils.isEmpty(orgData)) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        Product mProduct = null;
        if ("cabinet".equals(getProductType())) {
            for (Product product : orgData) {
                if (SpecialProduct.BOLIWEI_CABINET_PK.equals(product.getGizwitsProductKey())) {
                    mProduct = product;
                    break;
                }
            }
        }

        if (!Objects.isNull(mProduct)) {
            orgData.clear();
            orgData.add(mProduct);
        }
        return
                orgData.stream()
                        .map(NotiService::convertLoginAuthorize)
                        .toArray(AuthorizationData[]::new);
    }

    /**
     * 启动noti
     */
    private void startup() {
        log.info("开始准备启动snoti 客户端");

        if (Objects.nonNull(client)) {
            log.warn("snoti 客户端已经初始化，启动snoti 客户端失败");
            return;
        }

        SnotiConfig snotiConfig = new SnotiConfig();
        snotiConfig.setHost("snoti.gizwits.com");
        snotiConfig.setPort(2017);
        snotiConfig.setEnableCheckNoData(true);
        snotiConfig.setNoDataWarningMinutes(1);

        snotiConfig.setEnableMessageCounting(true);

        client = new OhMyNotiClientImpl().setSnotiConfig(snotiConfig);
        client.addLoginAuthorizes(getLoginAuthorizes());

        client.setCallback(new SnotiCallback() {
            @Override
            public void startup() {
                log.info("snoti 客户端启动成功");
            }

            @Override
            public void loginSuccessful() {
                log.info("snoti 客户端登陆成功");
            }

            @Override
            public void loginFailed(String errorMessage) {
                log.info("snoti 客户端登陆失败");
            }

            @Override
            public void disconnected() {
                log.info("snoti 客户端断开连接");
            }

//            @Override
//            public void reload(AuthorizationData... authorizationData) {
//                log.info("snoti reload...");
//            }

            @Override
            public void stop() {
                log.info("snoti 客户端停止运行");
            }

            @Override
            public void noDataForAWhile(Long minutes, ChannelHandlerContext ctx) {
                log.info("snoti 客户端 no data for a while ");
                ctx.channel().close();
            }
        });

        client.doStart();

        executor.execute(() -> {
            while (true) {
//                if (!client.getRunning()) {
//                    executor.shutdownNow();
//                    log.info("consume thread is about to shutdown...");
//                    break;
//                }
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
