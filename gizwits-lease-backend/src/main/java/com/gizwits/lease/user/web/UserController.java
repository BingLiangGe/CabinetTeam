package com.gizwits.lease.user.web;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Objects;
import java.util.Random;

import javax.validation.Valid;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.utils.DateKit;
import com.gizwits.lease.common.version.DefaultVersion;
import com.gizwits.lease.common.version.Version;
import com.gizwits.lease.enums.MoveType;
import com.gizwits.lease.stat.service.StatUserLocationService;
import com.gizwits.lease.stat.service.StatUserTrendService;
import com.gizwits.lease.stat.service.StatUserWidgetService;
import com.gizwits.lease.user.dto.UserForDetailDto;
import com.gizwits.lease.user.dto.UserForListDto;
import com.gizwits.lease.user.dto.UserForMoveDto;
import com.gizwits.lease.user.dto.UserForQueryDto;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.work.service.WorkOrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

/**
 * <p>
 * 用户表,不要前缀,因为用户模块计划抽象成通用功能 前端控制器
 * </p>
 *
 * @author rongmc
 * @since 2017-06-28
 */
@EnableSwagger2
@Api(value = "用户管理")
@RestController
@RequestMapping("/user")
public class UserController extends BaseController {

    @Autowired
    private UserService userService;

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "用户列表", notes = "分页查询", consumes = "application/json")
    @PostMapping(value = "/page")
    @DefaultVersion(display = {"id", "avatar", "nickname", "mobile", "openid", "region", "genderDesc", "bindMobile", "authorizationTime"})
    public ResponseObject<Page<UserForListDto>> page(@RequestBody @Valid RequestObject<Pageable<UserForQueryDto>> requestObject) {
        Pageable<UserForQueryDto> pageable = requestObject.getData();
        if (Objects.isNull(pageable.getQuery())) {
            pageable.setQuery(new UserForQueryDto());
        }
        return success(userService.page(pageable));
    }

    @Version(uri = "/page",version = "1.1",display = {"account","nickname","mobile","ctime"})
    public ResponseObject<Page<UserForListDto>> page2(@RequestBody @Valid RequestObject<Pageable<UserForQueryDto>> requestObject) {
        Pageable<UserForQueryDto> pageable = requestObject.getData();
        if (Objects.isNull(pageable.getQuery())) {
            pageable.setQuery(new UserForQueryDto());
        }
        return success(userService.page(pageable));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "详情", consumes = "application/json")
    @PostMapping("/detail")
    @DefaultVersion(display = {"avatar","nickname","openid","region","genderDesc","bindMobile","authorizationTime"})
    public ResponseObject<UserForDetailDto> detail(@RequestBody RequestObject<String> requestObject) {
        return success(userService.detail(requestObject.getData()));
    }

    @Version(uri = "/detail",version = "1.1",display = {"account","nickname","mobile","ctime"})
    public ResponseObject<UserForDetailDto> detail2(@RequestBody RequestObject<String> requestObject) {
        return success(userService.detail(requestObject.getData()));
    }


    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "移入黑名单", consumes = "application/json")
    @PostMapping("/moveIn")
    public ResponseObject moveInBlack(@RequestBody @Valid RequestObject<UserForMoveDto> requestObject) {
        return success(userService.move(requestObject.getData(), MoveType.MOVE_IN_BLACK));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "移出黑名单", consumes = "application/json")
    @PostMapping("/moveOut")
    public ResponseObject moveOutBlack(@RequestBody @Valid RequestObject<UserForMoveDto> requestObject) {
        return success(userService.move(requestObject.getData(), MoveType.MOVE_OUT_BLACK));
    }

    @ApiOperation(value = "短信验证码（忘记密码）", notes = "短信验证码（忘记密码）", consumes = "application/json")
    @RequestMapping(value = "/messageCode", method = RequestMethod.POST)
    public @ResponseBody
    ResponseObject messageCode(@RequestBody @Valid RequestObject<String> requestObject) {
        userService.messageCode(requestObject.getData());
        return success();
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "用户统计触发接口", notes = "用户统计触发接口", consumes = "application/json")
    @RequestMapping(value = "/stat", method = RequestMethod.POST)
    public ResponseObject test(@RequestBody @Valid RequestObject requestObject) {
        makeData();
        return success();
    }


    @Autowired
    private StatUserTrendService statUserTrendService;

    @Autowired
    private StatUserLocationService statUserLocationService;

    @Autowired
    private StatUserWidgetService statUserWidgetService;

    @Autowired
    private WorkOrderService workOrderService;

    private void makeData() {
        String start = "2018-02-1 00:00:00";
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date begin = null;
        try {
            begin = sdf2.parse(start);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        Date now = new Date();
        Random random = new Random();
        String nowTime = sdf.format(now);
        while (!start.equals(nowTime)) {
            System.out.println("========================>>>>>>>>>开始生成数据 time = " + begin);
            int num = random.nextInt(50) + 10;
            for (int i = 0; i < num; i++) {
                Calendar calendar = Calendar.getInstance();
                calendar.setTime(begin);
                calendar.set(Calendar.HOUR_OF_DAY,random.nextInt(24));
                calendar.set(Calendar.MINUTE, random.nextInt(60));
                begin = calendar.getTime();
                //生成工单数据
                workOrderService.insertWorkOrder(begin);
                //生成用户数据
                userService.insertWxUser(begin);
//                userService.insertAppUser(begin);
            }

            begin = DateKit.addDate(begin, 1);
            start = sdf.format(begin);
            //用户趋势
            statUserTrendService.setDataForStatUserTrend(begin);
            //用户分布入库
            statUserLocationService.setDataForLocation(begin);
            //用户看板
            statUserWidgetService.setDataForWidget(begin);
        }
    }
}
