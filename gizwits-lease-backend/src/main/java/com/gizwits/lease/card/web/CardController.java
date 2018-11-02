package com.gizwits.lease.card.web;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.lease.card.dto.*;
import com.gizwits.lease.card.service.CardService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;

/**
 * <p>
 * 卡券 前端控制器
 * </p>
 *
 * @author ${author}
 * @since 2018-01-04
 */
@Api("卡券")
@RestController
@RequestMapping("/card/card")
public class CardController extends BaseController {

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private CardService cardService;

    @ApiOperation(value = "同步卡券")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @PostMapping(value = "/sync")
    public ResponseObject<CardSyncDto> syncCards(@RequestBody @Valid RequestObject requestObject) {
        SysUser sysUser = sysUserService.getCurrentUser();
        CardSyncActionDto syncAction = cardService.syncCards(sysUser);
        if (syncAction.getNeedSync()) {
            cardService.updateWxCards(syncAction.getSysUserExt(), syncAction.getCardIdList(), syncAction.getSyncStatus());
        }
        return success(syncAction.getSyncStatus());
    }

    @ApiOperation(value = "查询卡券同步状态")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @PostMapping(value = "/sync/status")
    public ResponseObject<CardSyncDto> getSyncStatus(@RequestBody @Valid RequestObject<CardSyncQueryDto> requestObject) {
        SysUser sysUser = sysUserService.getCurrentUser();
        return success(cardService.getSyncStatus(sysUser, requestObject.getData()));
    }

    @ApiOperation(value = "查询卡券列表")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @PostMapping(value = "/list")
    public ResponseObject<Page<CardDto>> getList(@RequestBody @Valid RequestObject<Pageable<CardListQueryDto>> requestObject) {
        SysUser sysUser = sysUserService.getCurrentUserOwner();
        return success(cardService.getList(sysUser, requestObject.getData()));
    }

    @ApiOperation(value = "查询卡券详情")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @PostMapping(value = "/detail")
    public ResponseObject<CardDetailDto> getDetail(@RequestBody @Valid RequestObject<CardDetailQueryDto> requestObject) {
        SysUser sysUser = sysUserService.getCurrentUser();
        return success(cardService.getDetail(sysUser, requestObject.getData()));
    }

    @ApiOperation(value = "投放卡券")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @PostMapping(value = "/dispatch")
    public ResponseObject dispatch(@RequestBody @Valid RequestObject<CardDispatchDto> requestObject) {
        SysUser sysUser = sysUserService.getCurrentUser();
        cardService.dispatchCard(sysUser, requestObject.getData());
        return success();
    }

    @ApiOperation(value = "查询卡券投放管理信息")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @PostMapping(value = "/dispatch/info")
    public ResponseObject<CardDispatchInfoDto> getDispatchInfo(@RequestBody @Valid RequestObject<CardDetailQueryDto> requestObject) {
        SysUser sysUser = sysUserService.getCurrentUser();
        return success(cardService.getDispatchInfo(sysUser, requestObject.getData()));
    }

    @ApiOperation(value = "上传卡券封面")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @PostMapping(value = "/cover/upload")
    public ResponseObject<CardCoverDto> uploadCover(@RequestParam("cover") MultipartFile cover) {
        return success(cardService.uploadCover(cover));
    }
}
