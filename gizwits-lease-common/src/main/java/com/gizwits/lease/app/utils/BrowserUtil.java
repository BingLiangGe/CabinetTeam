package com.gizwits.lease.app.utils;

import com.gizwits.lease.constant.ThirdPartyUserType;

import javax.servlet.http.HttpServletRequest;

/**
 * Created by zhl on 2017/8/19.
 */
public class BrowserUtil {
    public static Integer getUserBrowserType(HttpServletRequest request){
        String agent = request.getHeader("User-Agent").toLowerCase();
        Integer browserAgentType = 0;
        if(agent.contains("micromessenger")){//微信
            browserAgentType = ThirdPartyUserType.WEIXIN.getCode();
        }else if(agent.contains("alipay")){//支付宝
            browserAgentType = ThirdPartyUserType.ALIPAY.getCode();
        }else{
            browserAgentType = ThirdPartyUserType.NORMAL.getCode();
        }
        return browserAgentType;
    }
}
