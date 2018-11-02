package com.gizwits.lease.user.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.user.entity.MtUserLog;

/**
 * <p>
  * 用户表,不要前缀,因为用户模块计划抽象成通用功能 Mapper 接口
 * </p>
 *
 * @author syh 美团用户日志
 * @since 2017-06-28
 */
public interface MtUserLogDao extends BaseMapper<MtUserLog> {


}