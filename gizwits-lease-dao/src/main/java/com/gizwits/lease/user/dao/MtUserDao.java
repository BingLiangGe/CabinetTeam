package com.gizwits.lease.user.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.user.dto.UserForQueryDto;
import com.gizwits.lease.user.entity.MtUser;
import com.gizwits.lease.user.entity.MtUserLog;
import com.gizwits.lease.user.entity.User;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * <p>
  * 用户表,不要前缀,因为用户模块计划抽象成通用功能 Mapper 接口
 * </p>
 *
 * @author syh 美团用户列表
 * @since 2017-06-28
 */
public interface MtUserDao extends BaseMapper<MtUser> {

    MtUser findByOpenidAndSno(@Param("openid") String openid,@Param("sno") String sno);


}