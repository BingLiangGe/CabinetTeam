package com.gizwits.lease.stat.web;

import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.entity.SysUserExt;
import com.gizwits.boot.sys.service.SysUserExtService;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.lease.constant.QrcodeType;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.product.entity.Product;
import com.gizwits.lease.stat.dto.StatOrderAnalysisDto;
import com.gizwits.lease.stat.service.StatOrderService;
import com.gizwits.lease.stat.vo.StatOrderAnalysisVo;
import com.gizwits.lease.user.service.UserWeixinService;
import com.gizwits.lease.util.QrcodeUtil;
import com.gizwits.lease.util.WxUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 订单分析统计表 前端控制器
 * </p>
 *
 * @author gagi
 * @since 2017-07-11
 */
@EnableSwagger2
@Api(description = "订单分析图")
@RestController
@RequestMapping("/stat/statOrder")
public class StatOrderController extends BaseController {
    @Autowired
    private StatOrderService statOrderService;
    @Autowired
    private SysUserService sysUserService;
    @Autowired
    private SysUserExtService sysUserExtService;
    @Autowired
    private UserWeixinService userWeixinService;
    @Autowired
    private DeviceService deviceService;

    @ApiOperation(value = "获取折柱图接口（包含金额和数量和增长率,productId必填）")
    @RequestMapping(value = "/analysis", method = RequestMethod.POST)
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    public ResponseObject<List<StatOrderAnalysisVo>> orderAnalysis(@RequestBody @Valid RequestObject<StatOrderAnalysisDto> requestObject) {
        SysUser currentUser = sysUserService.getCurrentUserOwner();
        List<Integer> ids = sysUserService.resolveSysUserAllSubIds(currentUser);
        List<StatOrderAnalysisVo> statOrderAnalysisDtoList = statOrderService.getOrderAnalysis(requestObject.getData(), currentUser, ids);
        return success(statOrderAnalysisDtoList);
    }

    @ApiOperation(value = "测试接口，不要调用")
    @RequestMapping(value = "/test", method = RequestMethod.POST)
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    public ResponseObject<List<StatOrderAnalysisVo>> test() {
        Device device = new Device();
        device.setSno("30000000017897429345");
        device.setMac("862151034194272");
        Product product = new Product();
        product.setId(38081);
        product.setQrcodeType(QrcodeType.WEIXIN.getCode());
        SysUserExt sysUserExt = sysUserExtService.selectById(11);
        Map<String, String> map = QrcodeUtil.createAndSaveQrcode(device, product, sysUserExt);
        device.setWxDid(map.get("wxDid"));
        device.setWxTicket(map.get("content"));
        int code = deviceService.deviceAuthResult(device, sysUserExt);
        return success();
    }

    @ApiOperation(value = "测试接口，不要调用")
    @RequestMapping(value = "/unBind", method = RequestMethod.POST)
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    public ResponseObject<List<StatOrderAnalysisVo>> unBind() {
        SysUserExt sysUserExt = sysUserExtService.selectById(11);
        WxUtil.unBindDev("oGUZBuBn6scqlToxKj2F-EPJZ_N8", "gh_29ffd8a7f58c_4d7d8e5a16eaf1f4", sysUserExt);
        return success();
    }
}
