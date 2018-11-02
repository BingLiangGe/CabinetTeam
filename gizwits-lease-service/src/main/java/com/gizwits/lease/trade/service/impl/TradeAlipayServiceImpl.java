package com.gizwits.lease.trade.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.domain.AlipayTradeAppPayModel;
import com.alipay.api.domain.AlipayTradeWapPayModel;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.*;
import com.alipay.api.response.AlipayFundTransToaccountTransferResponse;
import com.alipay.api.response.AlipayTradeAppPayResponse;
import com.alipay.api.response.AlipayTradeRefundResponse;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.entity.SysUserExt;
import com.gizwits.boot.sys.service.SysUserExtService;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.boot.utils.DateKit;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.app.utils.LeaseUtil;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.*;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.install.entity.InstallFeeOrder;
import com.gizwits.lease.install.service.InstallFeeOrderService;
import com.gizwits.lease.order.dto.PrePayDto;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.trade.dao.TradeAlipayDao;
import com.gizwits.lease.trade.entity.TradeAlipay;
import com.gizwits.lease.trade.entity.TradeBase;
import com.gizwits.lease.trade.service.TradeAlipayService;
import com.gizwits.lease.trade.service.TradeBaseService;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.wallet.entity.UserWalletChargeOrder;
import com.gizwits.lease.wallet.service.UserWalletChargeOrderService;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.*;

/**
 * <p>
 * 支付宝交易表 服务实现类
 * </p>
 *
 * @author yinhui
 * @since 2017-08-15
 */
@Service
public class TradeAlipayServiceImpl extends ServiceImpl<TradeAlipayDao, TradeAlipay> implements TradeAlipayService {

    private static Logger logger = LoggerFactory.getLogger("PAY_LOGGER");
    private final static String ALIPAYGATEWAYURL = "https://openapi.alipay.com/gateway.do";

    @Autowired
    private TradeAlipayDao tradeAlipayDao;

    @Autowired
    private TradeBaseService tradeBaseService;

    @Autowired
    private OrderBaseService orderBaseService;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private UserService userService;

    @Autowired
    private SysUserExtService sysUserExtService;

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private  UserWalletChargeOrderService userWalletChargeOrderService;

    @Autowired
    private InstallFeeOrderService installFeeOrderService;

    @Autowired
    private TimePackageOrderService timePackageOrderService;

    @Override
    public TradeAlipay selectLastTrade(String orderNo) {
        if(ParamUtil.isNullOrEmptyOrZero(orderNo))
            return null;
        return tradeAlipayDao.selectLastTrade(orderNo);
    }


    /**
     * 支付宝预支付
     *
     * @param prePayDto
     * @param browserAgentType
     * @return
     */
    @Override
    @Transactional
    public String prePay(PrePayDto prePayDto, Integer browserAgentType) {
        //根据订单号获取订单类型
        Integer orderType = LeaseUtil.getOrderType(prePayDto.getOrderNo());

        User user = userService.getCurrentUser();
        if (Objects.isNull(user)) {
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        }
        logger.info("orderType = " + orderType);

        String orderNo = null;
        BigDecimal fee = null;
        SysUserExt sysUserExt = null;
        String subject = null;
        String body = null;

        //判断订单类型
        if (orderType.equals(TradeOrderType.CONSUME.getCode())) {//消费订单
            OrderBase orderBase = orderBaseService.selectById(prePayDto.getOrderNo());
            if (Objects.isNull(orderBase)) {
                logger.info("订单不存在 orderNo = " + prePayDto.getOrderNo());
                LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
            }
            //syh 0812
            //Map<String, Object> result = orderBaseService.checkBeforeOrder(orderBase.getSno(), browserAgentType);
            Map<String, Object> result = orderBaseService.checkBeforeOrderCharge(orderBase.getSno(), browserAgentType);
            Boolean canRenew = (Boolean) result.get("canRenew");
            //判断订单、设备、用户
            orderNo = orderBase.getOrderNo();
            fee = BigDecimal.valueOf(orderBase.getAmount());
            sysUserExt = (SysUserExt) result.get("sysUserExt");
            subject = orderBase.getServiceModeName();
            body = orderBase.getMac();
            // #16948 支付前判断设备状态
           /* Device device = deviceService.getDeviceInfoBySno(prePayDto.getSno());
            if (Objects.isNull(device) || DeviceStatus.USING.getCode().equals(device.getWorkStatus()) || DeviceStatus.OFFLINE.getCode().equals(device.getOnlineStatus())) {
                LeaseException.throwSystemException(LeaseExceEnums.DEVICE_INUSING_FAIL);
            }*/
            deviceService.checkDeviceIsRenting(prePayDto.getSno(), canRenew);

            orderBase.setPayType(prePayDto.getPayType());
            orderBase.setUtime(new Date());
            orderBaseService.updateOrderStatusAndHandle(orderBase, OrderStatus.PAYING.getCode());
        } else if (orderType.equals(TradeOrderType.CHARGE.getCode())) {//充值订单
            UserWalletChargeOrder chargeOrder = userWalletChargeOrderService.selectOne(new EntityWrapper<UserWalletChargeOrder>().eq("charge_order_no", prePayDto.getOrderNo()));
            if (Objects.isNull(chargeOrder)) {
                LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
            }
            chargeOrder.setUtime(new Date());
            userWalletChargeOrderService.updateChargeOrderStatus(chargeOrder, UserWalletChargeOrderType.PAYING.getCode());

            orderNo = chargeOrder.getChargeOrderNo();
            fee = BigDecimal.valueOf(chargeOrder.getFee());
            sysUserExt = deviceService.getWxConfigByDeviceId(prePayDto.getSno());
            subject = chargeOrder.getWalletType() + "";
            body = chargeOrder.getWalletName();
        } else if (orderType.equals(TradeOrderType.INSTALL_FEE.getCode())) {//初装费订单
            InstallFeeOrder order = installFeeOrderService.selectById(prePayDto.getOrderNo());
            if (Objects.isNull(order)) {
                logger.info("初装费订单订单不存在 orderNo = " + prePayDto.getOrderNo());
                LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
            }
            InstallFeeOrder forUpdate = new InstallFeeOrder();
            forUpdate.setOrderNo(order.getOrderNo());
            forUpdate.setPayType(prePayDto.getPayType());
            forUpdate.setUtime(new Date());
            installFeeOrderService.updateById(forUpdate);
            installFeeOrderService.changeStatus(order, OrderStatus.PAYING);

            orderNo = order.getOrderNo();
            fee =  order.getFee();
            sysUserExt = deviceService.getWxConfigByDeviceId(order.getSno());
            subject = TradeOrderType.INSTALL_FEE.getName();
            body = order.getSno();
        } else if (orderType.equals(TradeOrderType.TIME_PACKAGE.getCode())) {//包时套餐订单
            Map<String, Object> map =
                    timePackageOrderService.prePay(prePayDto.getOrderNo(), prePayDto.getPayType());
            orderNo = (String) map.get("orderNo");
            fee =  new BigDecimal(map.get("fee") + "");
            sysUserExt = (SysUserExt) map.get("sysUserExt");
            subject = (String) map.get("subject");
            body = (String) map.get("body");
        } else {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }

        TradeBase tradeBase = tradeBaseService.createTrade(orderNo, fee.doubleValue(), sysUserExt.getAlipayNotifyUrl(), orderType);
        TradeAlipay tradeAlipay = new TradeAlipay();
        tradeAlipay.setSubject(subject);
        tradeAlipay.setAppid(sysUserExt.getAlipayAppid());
        tradeAlipay.setTradeNo(tradeBase.getTradeNo());
        insert(tradeAlipay);

        if(browserAgentType.equals(ThirdPartyUserType.APP.getCode())){
            return executePayForApp(sysUserExt, tradeBase.getTradeNo(), fee, subject);
        }else {
            return executePay(sysUserExt, tradeBase.getTradeNo(), fee, subject, body, orderType);
        }
    }

    private String executePayForApp(SysUserExt sysUserExt, String tradeNo, BigDecimal fee, String subject){
        logger.info("executePayForApp...");
        if(Objects.isNull(sysUserExt)){
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_INUSING_FAIL);
        }

        if (ParamUtil.isNullOrEmptyOrZero(sysUserExt.getAlipayAppid()) ||
                ParamUtil.isNullOrEmptyOrZero(sysUserExt.getAlipayPrivateKey()) ||
                ParamUtil.isNullOrEmptyOrZero(sysUserExt.getAlipayPublicKey()) ||
                ParamUtil.isNullOrEmptyOrZero(sysUserExt.getAlipayNotifyUrl())) {
            LeaseException.throwSystemException(LeaseExceEnums.ALIPAY_PARAM_IS_NULL);
        }

        /**
         * 支付宝订单签名
         */
        AlipayClient alipayClient = new DefaultAlipayClient(ALIPAYGATEWAYURL, sysUserExt.getAlipayAppid(), sysUserExt.getAlipayPrivateKey(), "json", "utf-8", sysUserExt.getAlipayPublicKey(), "RSA2");
        AlipayTradeAppPayRequest request = new AlipayTradeAppPayRequest();
        AlipayTradeAppPayModel model = new AlipayTradeAppPayModel();
        model.setSubject(subject);
        model.setOutTradeNo(tradeNo);
        BigDecimal totalAmount = fee.setScale(2, BigDecimal.ROUND_HALF_UP);
        model.setTotalAmount(totalAmount.toString());
        model.setProductCode("QUICK_MSECURITY_PAY");
        request.setBizModel(model);
        request.setNotifyUrl(sysUserExt.getAlipayNotifyUrl());

        try {
            AlipayTradeAppPayResponse response = alipayClient.sdkExecute(request);
            logger.info("Alipay response body: " + response.getBody());

            if (response.isSuccess()) {
                return response.getBody();
            } else {
                logger.info("Alipay sign is failure, reason code: " + response.getCode() + " reason :" + response.getMsg());
                return response.getBody();
            }
        } catch (AlipayApiException e) {
            logger.error("Alipay sign is failure!");
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public String executePay(SysUserExt sysUserExt, String tradeNo, BigDecimal fee, String subject, String body, Integer orderType){
        logger.info("executePay...");
        if(Objects.isNull(sysUserExt)){
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_INUSING_FAIL);
        }
        
        //获得初始化的AlipayClient
        AlipayClient alipayClient = new DefaultAlipayClient(SysConfigUtils.get(CommonSystemConfig.class).getAlipayGetwayUrl(),
                sysUserExt.getAlipayAppid(), sysUserExt.getAlipayPrivateKey(), "json",
                SysConfigUtils.get(CommonSystemConfig.class).getAlipaySignCharset(), sysUserExt.getAlipayPublicKey(), SysConfigUtils.get(CommonSystemConfig.class).getAlipaySignType());
        //设置请求参数
        AlipayTradePagePayRequest alipayRequest = new AlipayTradePagePayRequest();
        alipayRequest.setReturnUrl(sysUserExt.getAlipayReturnUrl());
        alipayRequest.setNotifyUrl(sysUserExt.getAlipayNotifyUrl());

        AlipayTradeWapPayRequest alipay_request=new AlipayTradeWapPayRequest();

        // 封装请求支付信息
        AlipayTradeWapPayModel model=new AlipayTradeWapPayModel();
        model.setOutTradeNo(tradeNo);
        model.setSubject(subject);
        BigDecimal totalAmount = fee.setScale(2, BigDecimal.ROUND_HALF_UP);
        model.setTotalAmount(totalAmount.toString() );
        model.setBody(body);
        model.setProductCode("QUICK_WAP_PAY");
        alipay_request.setBizModel(model);
        // 设置异步通知地址
        alipay_request.setNotifyUrl(sysUserExt.getAlipayNotifyUrl());
        // 设置同步地址
        alipay_request.setReturnUrl(sysUserExt.getAlipayReturnUrl());

        alipayRequest.setBizContent("{\"out_trade_no\":\"" + tradeNo + "\","
                + "\"total_amount\":\"" + totalAmount.toString() + "\","
                + "\"subject\":\"" + subject + "\","
                + "\"body\":\"" + body + "\","
                + "\"product_code\":\"QUICK_WAP_PAY\"}");

        String form = "";
        try {
            form = alipayClient.pageExecute(alipay_request).getBody(); //调用SDK生成表单
            logger.info("alipayClient.pageExecute请求form = \n" + form);
        } catch (AlipayApiException e) {
            logger.info("alipayClient.pageExecute请求失败!");
            e.printStackTrace();
            LeaseException.throwSystemException(LeaseExceEnums.ALIPAY_PAY_FAILUR);
        }

        return form;
    }

    /**
     * 支付回调
     */
    @Override
    public void alipayNotify(HttpServletRequest request, HttpServletResponse response) {
        logger.info("支付宝支付完成回调...");
        try {
            Map<String, String> params = new HashMap<String, String>();
            Map<String, String[]> requestParams = request.getParameterMap();
            for (Iterator<String> iter = requestParams.keySet().iterator(); iter.hasNext(); ) {
                String name = iter.next();
                String[] values = requestParams.get(name);
                String valueStr = "";
                for (int i = 0; i < values.length; i++) {
                    valueStr = (i == values.length - 1) ? valueStr + values[i]
                            : valueStr + values[i] + ",";
                }
                params.put(name, valueStr);
            }
            logger.info("parame = " + params);
            SysUserExt sysUserExt = verifySignature(params);
            if (Objects.nonNull(sysUserExt)) {
                //商户订单号
                String out_trade_no = request.getParameter("out_trade_no");
                //支付宝交易号
                String alipay_trade_no = request.getParameter("trade_no");
                logger.info("支付宝交易号："+alipay_trade_no);
                //交易状态
                String trade_status = request.getParameter("trade_status");
                //appId
                String appId = request.getParameter("app_id");
                logger.info("交易状态："+trade_status+",appId:"+appId);
                //判断appId是否是商户appId
                if (!Objects.equals(appId, sysUserExt.getAlipayAppid())) {
                    response.getWriter().write("fail");
                    return;
                }
                //交易金额
                Double totalAmount = Double.parseDouble(request.getParameter("total_amount"));
                //收款支付宝账号对应的支付宝唯一用户号
                String sellerId = request.getParameter("seller_id");
                //支付时间
                String time = params.get("gmt_payment");

                if (alipayCallbackInnerLogic(sysUserExt, out_trade_no, totalAmount, trade_status, appId, alipay_trade_no, sellerId, time)) {
                    response.getWriter().write("success");
                } else {
                    response.getWriter().write("fail");
                }

            } else {
                logger.info("sysUserExt null");
                response.getWriter().write("fail");
                return;
            }
        } catch (Exception e) {
            logger.info("parame 解析报错!");
            e.printStackTrace();
        }
    }

    private SysUserExt verifySignature(Map<String, String> params) {
        String tradeNo = params.get("trade_no");
        String orderNo = params.get("out_trade_no");
        OrderBase orderBase = orderBaseService.getOrderBaseByOrderNo(orderNo);
        if (ParamUtil.isNullOrEmptyOrZero(orderBase)) {
            logger.info("验签失败 orderbase null , no = " + tradeNo);
            return null;
        }
        SysUserExt sysUserExt = deviceService.getWxConfigByDeviceId(orderBase.getSno());

        if (sysUserExt == null) {
            logger.info("验签失败 sysuserext null!");
            return null;
        }
        try {
            //由于微信验证的回调无法确定是哪个公众号,因此需要一个一个的循环验证,只要有一个验证通过就可以
            if (StringUtils.isNotBlank(sysUserExt.getAlipayAppid())
                    &&StringUtils.isNotBlank(sysUserExt.getAlipayPublicKey())
                    && AlipaySignature.rsaCheckV1(params, sysUserExt.getAlipayPublicKey(),
                    SysConfigUtils.get(CommonSystemConfig.class).getAlipaySignCharset(), SysConfigUtils.get(CommonSystemConfig.class).getAlipaySignType())) {
                return sysUserExt;
            }
        } catch (Exception e) {
            e.printStackTrace();
            LeaseException.throwSystemException(LeaseExceEnums.ALIPAY_NOTIFY_FAILUR);
            logger.error("===> 支付宝Token失败");
            return null;
        }
        return null;
    }

    /**
     * 回调内部逻辑处理
     */
    private boolean alipayCallbackInnerLogic(SysUserExt sysUserExt, String tradeNo, Double fee, String tradeStatus, String appId, String alipay_trade_no, String sellerId, String time) {
        logger.warn("===========>交易单:" + tradeNo + "回调内部逻辑处理");
        String notify_url = sysUserExt.getAlipayNotifyUrl();
        TradeAlipay tradeAlipay = selectById(tradeNo);
        TradeBase tradeBase = tradeBaseService.selectById(tradeNo);
        if (Objects.isNull(tradeAlipay) || Objects.isNull(tradeBase)) {
            logger.error("====>>>>> 交易单tradeNo[" + tradeNo + "]在系统中未找到");
            return false;
        }
        //如果交易单的状态为SUCCESS则不执行下面的操作
        if (TradeStatus.SUCCESS.getCode().equals(tradeBase.getStatus())) {
            logger.warn("===========>交易单:" + tradeBase.getTradeNo() + "已经交易成功，此次操作不做处理");
            return false;
        }
        tradeBase.setUtime(new Date());
        tradeBase.setNotifyUrl(notify_url);
        tradeBase.setNofifyTime(DateKit.formatString2DateByDateTimePattern(time));
        if (!tradeBaseService.updateTradeStatus(tradeBase, TradeStatus.SUCCESS.getCode())) {
            logger.error("===============>修改交易号:" + tradeNo + "的状态失败");
        }

        tradeAlipay.setAlipayId(alipay_trade_no);
        tradeAlipay.setAppid(appId);
        tradeAlipay.setSellerId(sellerId);
        tradeAlipay.setTradeStatus(tradeStatus);
        updateById(tradeAlipay);

        Integer orderType = LeaseUtil.getOrderType(tradeBase.getOrderNo());
        logger.info("处理订单类型 orderType ："+orderType);
        //处理不同类型订单
        if (TradeOrderType.CONSUME.getCode().equals(orderType)) {
            if (!orderBaseService.checkAndUpdateConsumeOrder(tradeBase.getOrderNo(),fee)) {
                logger.info("消费订单处理失败 orderNo :[]",tradeBase.getOrderNo());
                return false;
            }
        } else if (TradeOrderType.CHARGE.getCode().equals(orderType)) {
            if (!userWalletChargeOrderService.checkAndUpdateChargeOrder(fee,tradeBase.getOrderNo(),PayType.WEIXINPAY.getCode(), tradeBase.getTradeNo())) {
               logger.info("充值订单处理失败 orderNo :[]",tradeBase.getOrderNo());
                return false;
            }
        } else if (TradeOrderType.INSTALL_FEE.getCode().equals(orderType)) {
            InstallFeeOrder installFeeOrder = installFeeOrderService.selectById(tradeBase.getOrderNo());
            if(installFeeOrder == null) LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
            installFeeOrderService.changeStatus(installFeeOrder, OrderStatus.PAYED);
        } else if (TradeOrderType.TIME_PACKAGE.getCode().equals(orderType)) {
            TimePackageOrder timePackageOrder = timePackageOrderService.selectById(tradeBase.getOrderNo());
            if(timePackageOrder == null) LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
            timePackageOrderService.finishPay(tradeBase.getOrderNo());
        }

        return true;
    }

    public boolean executePayStatusQuery(OrderBase orderBase){
        if(orderBase.getPayType().equals(PayType.ALIPAY.getCode())){
            TradeAlipay tradeAlipay = selectLastTrade(orderBase.getOrderNo());

            SysUserExt sysUserExt = deviceService.getWxConfigByDeviceId(orderBase.getSno());
            if(Objects.isNull(sysUserExt)){
                LeaseException.throwSystemException(LeaseExceEnums.DEVICE_INUSING_FAIL);
            }

            //获得初始化的AlipayClient
            AlipayClient alipayClient = new DefaultAlipayClient(SysConfigUtils.get(CommonSystemConfig.class).getAlipayGetwayUrl(), sysUserExt.getAlipayAppid(),
                    sysUserExt.getAlipayPrivateKey(), "json", SysConfigUtils.get(CommonSystemConfig.class).getAlipaySignCharset(),
                    sysUserExt.getAlipayPublicKey(), SysConfigUtils.get(CommonSystemConfig.class).getAlipaySignType());

            //设置请求参数
            AlipayTradeQueryRequest alipayRequest = new AlipayTradeQueryRequest();

            //商户订单号，商户网站订单系统中唯一订单号
            alipayRequest.setBizContent("{\"out_trade_no\":\""+ tradeAlipay.getTradeNo() +"\"}");

            String result = "";
            try {
                result = alipayClient.execute(alipayRequest).getBody();
            } catch (AlipayApiException e) {
                e.printStackTrace();
                LeaseException.throwSystemException(LeaseExceEnums.ALIPAY_PAY_FAILUR);
            }

            if(ParamUtil.isNullOrEmptyOrZero(result)){
                LeaseException.throwSystemException(LeaseExceEnums.ALIPAY_ORDER_QUERY_FAIL);
            }
            JSONObject jsonObject = JSON.parseObject(result);
            JSONObject body = jsonObject.getJSONObject("alipay_trade_query_response");
            if(body.containsKey("code")&&!body.getString("code").equals("10000")){
                LeaseException.throwSystemException(LeaseExceEnums.ALIPAY_ORDER_QUERY_FAIL);
            }
            if(body.containsKey("trade_status")&&body.getString("trade_status").equals("TRADE_SUCCESS")){
                return true;
            }
        }

        return false;
    }

    /**
     * 支付宝退款  此方法未经生产环境测试,如要使用请自测 Joey
     * @param tradeNo 支付的时候对应的交易号
     * @return
     */
    public AlipayTradeRefundResponse refund(String tradeNo) {
        if(ParamUtil.isNullOrEmptyOrZero(tradeNo)){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        TradeBase tradeBase = tradeBaseService.selectByTradeNo(tradeNo);
        if(Objects.isNull(tradeBase)){
            LeaseException.throwSystemException(LeaseExceEnums.TRADE_BASE_NOT_EXIST);
        }
        OrderBase orderBase = orderBaseService.getOrderBaseByOrderNo(tradeBase.getOrderNo());
        if(Objects.isNull(orderBase)){
            LeaseException.throwSystemException(LeaseExceEnums.ENTITY_NOT_EXISTS);
        }
        refund(orderBase, tradeBase);
        return null;
    }

    /**
     * 单笔转账到支付宝账户接口
     */
    @Override
    public void transfer(String orderNo, String subject, Double amount, String account, String realName, Integer sysUserId){
        // 查找支付宝配置
        SysUser sysUser = sysUserService.selectById(sysUserId);
        String[] parentIds = (sysUser.getTreePath()+sysUser.getId()).split(",");
        SysUserExt alipayConfig = sysUserExtService.selectOne(new EntityWrapper<SysUserExt>().in("sys_user_id", parentIds)
                .isNotNull("alipay_appid").orderBy("sys_user_id", false).last("limit 1"));
        if(alipayConfig == null){
            LeaseException.throwSystemException(LeaseExceEnums.ALIPAY_PARAM_IS_NULL);
        }
        //创建跟踪单
        TradeBase tradeBase = tradeBaseService.createTrade(orderNo, amount, alipayConfig.getAlipayNotifyUrl(), TradeOrderType.REFUND.getCode());
        TradeAlipay tradeAlipay = new TradeAlipay();
        tradeAlipay.setSubject(subject);
        tradeAlipay.setAppid(alipayConfig.getAlipayAppid());
        tradeAlipay.setTradeNo(tradeBase.getTradeNo());
        insert(tradeAlipay);

        // 调用打款接口
        CommonSystemConfig systemConfig = SysConfigUtils.get(CommonSystemConfig.class);
        AlipayClient alipayClient = new DefaultAlipayClient(systemConfig.getAlipayGetwayUrl(), alipayConfig.getAlipayAppid()
                , alipayConfig.getAlipayPrivateKey(), "json", systemConfig.getAlipaySignCharset(), alipayConfig.getAlipayPublicKey(), systemConfig.getAlipaySignType());
        AlipayFundTransToaccountTransferRequest request = new AlipayFundTransToaccountTransferRequest();
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"out_biz_no\":\"").append(tradeBase.getTradeNo()).append("\",");
        sb.append("\"payee_type\":\"ALIPAY_LOGONID\",");
        sb.append("\"payee_account\":\"").append(account).append("\",");
        if (StringUtils.isNotBlank(realName)) {
            sb.append("\"payee_real_name\":\"").append(realName).append("\"");
        }
        sb.append("\"amount\":\"").append(amount).append("\"");
        sb.append("  }");
        request.setBizContent(sb.toString());
        try {
            AlipayFundTransToaccountTransferResponse response = alipayClient.execute(request);
            logger.info("单笔转账到支付宝账户接口: Alipay response body: " + response.getBody());

            if (!response.isSuccess()) {
                logger.info("Alipay transfer is failure, reason code: " + response.getCode() + " reason :" + response.getMsg());
                LeaseException.throwSystemException(LeaseExceEnums.REFUND_FAIL);
            }
        } catch (AlipayApiException e) {
            logger.error("Alipay transfer is failure!", e);
            LeaseException.throwSystemException(LeaseExceEnums.REFUND_FAIL);
        }
    }

    @Override
    public void refund(OrderBase orderBase, TradeBase tradeBase) {
        SysUserExt sysUserExt = deviceService.getWxConfigByDeviceId(orderBase.getSno());
        if(Objects.isNull(sysUserExt)){
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_INUSING_FAIL);
        }

        //获得初始化的AlipayClient
        AlipayClient alipayClient = new DefaultAlipayClient(SysConfigUtils.get(CommonSystemConfig.class).getAlipayGetwayUrl(),
                sysUserExt.getAlipayAppid(), sysUserExt.getAlipayPrivateKey(), "json",
                SysConfigUtils.get(CommonSystemConfig.class).getAlipaySignCharset(), sysUserExt.getAlipayPublicKey(), SysConfigUtils.get(CommonSystemConfig.class).getAlipaySignType());
        //验证参数

        TradeAlipay tradeAlipay = selectById(tradeBase.getTradeNo());
        if(Objects.isNull(tradeAlipay)){
            LeaseException.throwSystemException(LeaseExceEnums.TRADE_BASE_NOT_EXIST);
        }

        //设置请求参数
        AlipayTradeRefundRequest request = new AlipayTradeRefundRequest();

        //支付宝交易号
        String trade_no = tradeAlipay.getAlipayId();
        //支付宝交易金额
        String refund_amount = tradeBase.getTotalFee().toString();
        request.setBizContent("{" +
                "\"out_trade_no\":\"" + tradeBase.getTradeNo() + "\"," +
                "\"trade_no\":\"" + trade_no + "\"," +
                "\"refund_amount\":" + refund_amount + "," +
                "\"refund_reason\":\"正常退款\"," +
                "  }");

        //请求
        AlipayTradeRefundResponse response = null;
        try {
            response = alipayClient.execute(request);
            logger.info("支付宝退款结果："+response.getBody());
            if(!response.isSuccess())
                LeaseException.throwSystemException(LeaseExceEnums.ORDER_REFUND_FAIL);
        } catch (AlipayApiException e) {
            logger.error("支付宝退款报错", e);
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_REFUND_FAIL);
        }
    }
}
