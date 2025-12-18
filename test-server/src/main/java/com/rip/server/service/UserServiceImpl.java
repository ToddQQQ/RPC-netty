package com.rip.server.service;

import com.rip.api.User;
import com.rip.api.UserService;

public class UserServiceImpl  implements UserService {
    //@Limit(permitsPerSecond = 5,timeout = 0)

    @Override
    public User getUser(Long id){

        if(id<0){
            throw new IllegalArgumentException("id smaller than 0");
        }

        return User.builder()
                .id(++id)
                //.name(IdUtil.fastSimpleUUID())
                .name("张三")
                .build();
    }

}
