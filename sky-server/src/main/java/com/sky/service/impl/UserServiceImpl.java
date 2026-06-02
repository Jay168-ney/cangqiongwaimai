package com.sky.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sky.dto.UserLoginDTO;
import com.sky.entity.User;
import com.sky.mapper.UserMapper;
import com.sky.properties.WeChatProperties;
import com.sky.service.UserService;
import com.sky.utils.HttpClientUtil;
import io.swagger.util.Json;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class UserServiceImpl implements UserService {

    @Autowired
    private WeChatProperties weChatProperties;
    @Autowired
    private UserMapper userMapper;
/**
 * 重写微信登录方法
 *
 * @param userLoginDTO 用户登录数据传输对象，包含微信登录所需的信息
 * @return 返回登录成功的用户对象，如果登录失败则返回null
 */
private static final String Wx_login_url = "https://api.weixin.qq.com/sns/jscode2session";

    public User wxLogin(UserLoginDTO userLoginDTO) {
        log.info("开始微信登录，code: {}", userLoginDTO.getCode());
        String openid = getOpenid(userLoginDTO.getCode());

        log.info("获取到的openid: {}", openid);
        
        // 检查返回结果是否为空
        if (openid == null || openid.isEmpty()) {
            throw new RuntimeException("微信接口调用失败，无法获取openid");
        }

        //判断当前用户是否为新用户，如果为新用户，自动完成注册
        User user = userMapper.getByOpenid(openid);
        if(user == null){
            log.info("新用户，开始注册");
            user=User.builder()
                    .openid(openid)
                    .createTime(LocalDateTime.now())
                    .build();
            userMapper.insert(user);
            log.info("新用户注册成功，userId: {}", user.getId());
        } else {
            log.info("老用户登录，userId: {}", user.getId());
        }

        //返回登录成功的用户对象
        return user;
    }
    private String getOpenid(String code){
        //调用微信接口服务，获取微信登录的openid
        Map<String, String> map = new HashMap<>();
        map.put("appid", weChatProperties.getAppid());
        map.put("secret", weChatProperties.getSecret());
        map.put("js_code", code);
        map.put("grant_type", "authorization_code");

        log.info("调用微信接口，appid: {}", weChatProperties.getAppid());
        String json = HttpClientUtil.doGet(Wx_login_url, map);
        log.info("微信接口原始返回: {}", json);
        
        // 检查返回结果是否为空或无效
        if (json == null || json.isEmpty()) {
            log.error("微信接口返回为空");
            return null;
        }
        
        try {
            JSONObject jsonObject = JSON.parseObject(json);
            
            // 检查是否包含错误码
            if (jsonObject.containsKey("errcode")) {
                log.error("微信接口返回错误: errcode={}, errmsg={}", 
                    jsonObject.getInteger("errcode"), jsonObject.getString("errmsg"));
                return null;
            }
            
            String openid = jsonObject.getString("openid");
            log.info("获取到openid: {}", openid);
            return openid;
        } catch (Exception e) {
            log.error("解析微信接口返回失败: {}", e.getMessage());
            return null;
        }
    }
}
