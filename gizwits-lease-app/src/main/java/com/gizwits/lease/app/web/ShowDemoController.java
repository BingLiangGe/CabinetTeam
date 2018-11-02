package com.gizwits.lease.app.web;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.exceptions.SystemException;
import com.gizwits.boot.utils.HttpUtil;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.app.utils.LeaseUtil;
import com.gizwits.lease.common.version.DefaultVersion;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.TradeOrderType;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.vo.DeviceOpenDoorVo;
import com.gizwits.lease.product.service.ProductService;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.user.dao.MtUserDao;
import com.gizwits.lease.user.entity.MtUser;
import com.gizwits.lease.user.service.MtUserLogService;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.util.BoliweiUtil;
import com.gizwits.lease.util.DeviceControlAPI;
import com.gizwits.lease.util.SpecialProduct;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.validation.Valid;
import java.util.*;
import java.util.Map;

import static java.lang.Integer.parseInt;

/**
 * syh 美团测试 打开指定舱门
 */
@RestController
@EnableSwagger2
@Api(description = "打开指定舱门")
@RequestMapping("/app/show")
public class ShowDemoController extends BaseController {

    private static final Logger logger = LoggerFactory.getLogger("MSG_LOGGER");
    private static RedisService redisService;


    @Autowired
    private UserService userService;

    @Autowired
    private ProductService productService;

    @Autowired
    private DeviceService deviceService;


    @Autowired
    private MtUserLogService mtUserService;

    @ApiOperation(value = "打开舱门", notes = "打开舱门")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/open", method = RequestMethod.POST)
    @DefaultVersion
    public
    @ResponseBody
    ResponseObject<DeviceOpenDoorVo> open(@RequestBody @Valid ResponseObject<DeviceOpenDoorVo> responseObject) {

        DeviceOpenDoorVo dto = responseObject.getData();

        String orderNo = LeaseUtil.generateOrderNo(TradeOrderType.CONSUME.getCode()); //这里orderNo指随机数前部分
        String controlNo = BoliweiUtil.generatorCtrlNumber(orderNo);

        int index = dto.getDoorId();
        String sno = dto.getSno();

        //User user = userService.getCurrentUser();
        //String userOpenId = user.getOpenid();
        String userOpenId = dto.getUserOpenId();

        logger.info("美团openid:" + userOpenId);

        boolean canHanle = false;

        MtUser mtUser = mtUserService.getMtUserByOpenidAndSno(userOpenId,sno);

        if(mtUser != null) {
            index = mtUser.getIndex();
            canHanle = true;
            logger.info("美团用户匹配成功,open id:" + userOpenId);
            dto.setDoorId(index);
            logger.info("美团index:" + index);
        }

        /*
        String mtUserList = SysConfigUtils.get(CommonSystemConfig.class).getMtUsers();
        logger.info("美团用户列表:" + mtUserList);

        boolean canHanle = false;

        JSONObject jsonObj = JSON.parseObject(mtUserList);
        for (Map.Entry<String, Object> entry : jsonObj.entrySet()) {
            if (entry.getKey().equals(userOpenId)) {
                canHanle = true;
                logger.info("美团用户匹配成功,open id:" + userOpenId);
                index = parseInt(entry.getValue().toString());
                dto.setDoorId(index);
                logger.info("美团index:" + index);
                break;
            }
        }
        */

        if (canHanle) {
            String raw = "{\"op\":\"ctrl_ac\",\"ver\":\"1.7.0\"" + ",\"ctrl_number\":\"" + controlNo +
                    "\",\"param\":{\"ctrl_type\":\"charge\",\"device_type\":\"d_lock\",\"voltage\":48000,\"bat_type\":2,\"charge_time\":60,\"device_number\":1,\"index\":" + index + "}}";

            logger.info("raw信息:" + raw);
            logger.info("raw order :" + orderNo);
            logger.info("raw信息,sno:" + sno + ",index:" + index);

            Device device = deviceService.selectById(sno);

            String url = "http://enterpriseapi.gizwits.com/v1/products/" + SpecialProduct.BOLIWEI_CABINET_PK + "/devices/" + device.getGizDid()
                    + "/control";

            String accessToken = DeviceControlAPI.getPlatformAccessToken(SpecialProduct.BOLIWEI_CABINET_PK);

            //发送请求
            //public static HttpRespObject sendPost(String uri, String constant, Map<String, String> headers) {

            byte[] rawBytes = raw.getBytes();
            List<Byte> rawList = new LinkedList<>();
            rawList.add((byte) 0X05);
            for (byte b : rawBytes) {
                rawList.add(b);
            }

            String sendContent = Arrays.toString(rawList.toArray(new Byte[rawList.size()]));

            Map<String, String> headerMap = new HashMap<String, String>();
            headerMap.put("Authorization", accessToken);
            headerMap.put("Content-Type", "application/json");
            // public static HttpRespObject sendPost(String uri, String constant, Map<String, String> headers) {

            HttpUtil.sendPost(url, "{\"raw\":" + sendContent + "}", headerMap);

            //JSONObject jsonObject = JSON.parseObject(rs.getContent().toString());

            //插入记录
            logger.info("开始插入开舱记录:");
            mtUserService.InsertChargeLog(userOpenId);
            logger.info("插入完成");

            return success(dto);
        } else {
            throw new SystemException("1223", "没有权限");
        }
    }

    @ApiOperation(value = "获取舱门编号", notes = "获取舱门编号")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/getDoorId", method = RequestMethod.POST)
    @DefaultVersion
    public
    @ResponseBody
    ResponseObject<DeviceOpenDoorVo> getDoorId(@RequestBody @Valid ResponseObject<DeviceOpenDoorVo> responseObject) {


        DeviceOpenDoorVo dto = responseObject.getData();

        String userOpenId = dto.getUserOpenId();
        String sno = dto.getSno();
        int doorId = 0;

        MtUser mtUser = mtUserService.getMtUserByOpenidAndSno(userOpenId,sno);

        if(mtUser != null) {
            doorId = mtUser.getIndex();
            logger.info("meituan:" + doorId);
        }else{
            logger.info("meituan: null");
        }

        /*String mtUserList = SysConfigUtils.get(CommonSystemConfig.class).getMtUsers();



        JSONObject jsonObj = JSON.parseObject(mtUserList);
        for (Map.Entry<String, Object> entry : jsonObj.entrySet()) {
            if (entry.getKey().equals(userOpenId)) {

                doorId = parseInt(entry.getValue().toString());
                dto.setDoorId(doorId);
                logger.info("美团用户已绑定门:" + doorId);
                break;
            }
        }
        */
        if (doorId > 0) {
            return success(dto);
        } else {
            throw new SystemException("1224", "没有权限2");
        }
    }

}
