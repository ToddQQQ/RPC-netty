package com.rip.server.service;
import cn.hutool.core.util.IdUtil;
import com.rip.api.User;
import  com.rip.api.UserService;
public class UserServiceImpl  implements UserService {
    @Override
    public User getUser(Long id){
        return User.builder()
                .id(++id)
                //.name(IdUtil.fastSimpleUUID())
                .name("张三")
                .build();
    }

}
