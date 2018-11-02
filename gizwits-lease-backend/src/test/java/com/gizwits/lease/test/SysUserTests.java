package com.gizwits.lease.test;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.gizwits.boot.enums.SysUserType;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.lease.manager.entity.Agent;
import com.gizwits.lease.manager.entity.Manufacturer;
import com.gizwits.lease.manager.entity.Operator;
import com.gizwits.lease.manager.service.AgentService;
import com.gizwits.lease.manager.service.ManufacturerService;
import com.gizwits.lease.manager.service.OperatorService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@SpringBootTest
@RunWith(SpringRunner.class)
@Transactional
public class SysUserTests {

    private static final Logger logger = LoggerFactory.getLogger(SysUserTests.class);

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private ManufacturerService manufacturerService;

    @Autowired
    private AgentService agentService;

    @Autowired
    private OperatorService operatorService;

    /**
     * 更新 sys_user 的 is_admin 和 parent_admin_id 字段
     */
    @Test
    public void updateSysUserAdminRoleAndParentAdmin() {
        updateSysUserAdminRole();
        updateSysUserParentAdmin();
    }

    @Test
    public void updateSysUserAdminRole() {
        {
            Wrapper operatorWrapper = new EntityWrapper();
            operatorWrapper.eq("is_deleted", 0).isNotNull("sys_account_id");
            List<Operator> operatorList = operatorService.selectList(operatorWrapper);
            operatorList.forEach(operator -> {
                updateSysUserAdminRole(operator.getSysAccountId(), SysUserType.OPERATOR);
            });
        }

        {
            Wrapper agentWrapper = new EntityWrapper();
            agentWrapper.eq("is_deleted", 0).isNotNull("sys_account_id");
            List<Agent> agentList = agentService.selectList(agentWrapper);
            agentList.forEach(agent -> {
                updateSysUserAdminRole(agent.getSysAccountId(), SysUserType.AGENT);
            });
        }

        {
            Wrapper manufacturerWrapper = new EntityWrapper();
            manufacturerWrapper.eq("is_deleted", 0).isNotNull("sys_account_id");
            List<Manufacturer> manufacturerList = manufacturerService.selectList(manufacturerWrapper);
            manufacturerList.forEach(manufacturer -> {
                updateSysUserAdminRole(manufacturer.getSysAccountId(), SysUserType.MANUFACTURER);
            });
        }

        SysUser sysUserForUpdate = new SysUser();
        sysUserForUpdate.setId(1);
        sysUserForUpdate.setIsAdmin(SysUserType.SUPERADMIN.getCode());
        sysUserService.updateById(sysUserForUpdate);

        logger.warn("update sys_user is_admin done");
    }

    private void updateSysUserAdminRole(Integer id, SysUserType sysUserType) {
        SysUser sysUserForUpdate = new SysUser();
        sysUserForUpdate.setId(id);
        sysUserForUpdate.setIsAdmin(sysUserType.getCode());
        boolean result = sysUserService.updateById(sysUserForUpdate);
        if (!result) {
            logger.warn("update sys_user {} type {} fail", id, sysUserType.getCode());
        }
    }

    @Test
    public void updateSysUserParentAdmin() {
        List<SysUser> sysUserList = sysUserService.selectList(null);
        sysUserList.forEach(sysUser -> {
            SysUser parentAdmin = getParentAdmin(sysUser);
            if (parentAdmin == null) {
                logger.warn("cannot found parent admin for sysUser {}", sysUser.getId());
            } else {
                SysUser sysUserForUpdate = new SysUser();
                sysUserForUpdate.setId(sysUser.getId());
                sysUserForUpdate.setParentAdminId(parentAdmin.getId());
                sysUserService.updateById(sysUserForUpdate);
            }
        });

        logger.warn("update sys_user parent_admin_id done");
    }

    private SysUser getParentAdmin(SysUser sysUser) {
        if (Objects.equals(sysUser.getSysUserId(), sysUser.getId())) {
            logger.warn("sysUser {} parent is self", sysUser.getId());
            return null;
        }

        SysUser parent = sysUserService.selectById(sysUser.getSysUserId());
        if (parent == null) {
            logger.warn("cannot find sysUser {}", sysUser.getSysUserId());
            return null;
        }

        if (parent.getIsAdmin().equals(SysUserType.NORMAL.getCode())) {
            return getParentAdmin(parent);
        } else {
            return parent;
        }
    }
}
