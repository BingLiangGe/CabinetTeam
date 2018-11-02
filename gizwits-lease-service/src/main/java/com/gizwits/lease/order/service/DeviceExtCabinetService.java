package com.gizwits.lease.order.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.entity.dto.*;

import java.util.List;

/**
 * <p>
 * 电池柜详细信息 服务类
 * </p>
 *
 * @author Joke
 * @since 2018-04-17
 */
public interface DeviceExtCabinetService {

    Page<DeviceExtCabinetDto> list(Pageable<DeviceExtCabinetQueryDto> queryDto);

    DeviceExtCabinetDto get(String sno);

    int update(DeviceExtCabinetUpdateDto updateDto);

    List<DeviceExtCabinetPositionDto> findByPosition(DevicePositionQueryDto queryDto);

    DeviceExtCabinetDto getForApp(String sno);

    void checkAvail(String mac, String ctrlType);

    /* syh 宝保项目 */
    DeviceExtCabinetDto getForCharge(String sno);
    void checkAvailCharge(String mac, String ctrlType);
}
