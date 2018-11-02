package com.gizwits.lease.weixin.dto;

import com.gizwits.lease.user.dto.TokenDto;

public class WXOpenidDto {
    private String openid;

    private TokenDto token;

    public String getOpenid() {
        return openid;
    }

    public void setOpenid(String openid) {
        this.openid = openid;
    }

    public TokenDto getToken() {
        return token;
    }

    public void setToken(TokenDto token) {
        this.token = token;
    }
}
