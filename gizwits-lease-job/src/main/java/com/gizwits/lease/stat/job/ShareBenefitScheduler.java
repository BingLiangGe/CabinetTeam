package com.gizwits.lease.stat.job;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.boot.enums.ShareBenefitType;
import com.gizwits.boot.sys.entity.SysRole;
import com.gizwits.boot.sys.entity.SysUserExt;
import com.gizwits.boot.sys.entity.SysUserToRole;
import com.gizwits.boot.sys.service.SysRoleService;
import com.gizwits.boot.sys.service.SysUserExtService;
import com.gizwits.boot.sys.service.SysUserToRoleService;
import com.gizwits.boot.utils.IdGenerator;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.app.utils.LeaseUtil;
import com.gizwits.lease.benefit.dto.ShareBenefitOperator;
import com.gizwits.lease.benefit.entity.dto.ShareBenefitRuleDeviceVo;
import com.gizwits.lease.benefit.entity.dto.ShareBenefitRuleListDto;
import com.gizwits.lease.benefit.entity.ShareBenefitRule;
import com.gizwits.lease.benefit.entity.ShareBenefitRuleDetail;
import com.gizwits.lease.benefit.entity.ShareBenefitRuleDetailDevice;
import com.gizwits.lease.benefit.entity.ShareBenefitSheet;
import com.gizwits.lease.benefit.entity.ShareBenefitSheetOrder;
import com.gizwits.lease.benefit.service.ShareBenefitRuleDetailDeviceService;
import com.gizwits.lease.benefit.service.ShareBenefitRuleDetailService;
import com.gizwits.lease.benefit.service.ShareBenefitRuleService;
import com.gizwits.lease.benefit.service.ShareBenefitSheetOrderService;
import com.gizwits.lease.benefit.service.ShareBenefitSheetService;
import com.gizwits.lease.config.CronConfig;
import com.gizwits.lease.constant.PayType;
import com.gizwits.lease.constant.TradeOrderType;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.enums.ShareBenefitRuleFrequency;
import com.gizwits.lease.enums.ShareBenefitSheetStatusType;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.manager.entity.Agent;
import com.gizwits.lease.manager.entity.Operator;
import com.gizwits.lease.manager.service.AgentService;
import com.gizwits.lease.manager.service.OperatorService;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.service.OrderBaseService;
import org.apache.commons.collections.CollectionUtils;

import org.apache.commons.collections.map.HashedMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Created by zhl on 2017/8/4.
 */
@Component
public class ShareBenefitScheduler {

    private static Logger logger = LoggerFactory.getLogger("BENEFIT_LOGGER");

    @Autowired
    private ShareBenefitSheetService shareBenefitSheetService;


    @Autowired
    private CronConfig cronConfig;


    /**
     * 生成分润账单
     * 1.查询系统中所有可用的分润规则
     * 2.判断分润规则是否到了执行时间
     * 3.加载分润规则中相应设备的订单
     * 4.计算并生成分润单
     */
    @Scheduled(cron = "#{cronConfig.getDaily()}")
    public void schedulerShareBenefit(){
        shareBenefitSheetService.executeAllShareBenefit();
    }

}
