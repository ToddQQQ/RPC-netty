package com.rip.api;

import com.rip.rpc.annotation.Breaker;

public interface UserService {
    //@Retry(maxAttempts = 4,delay = 5000)
    @Breaker(windowTime = 30000)
    User getUser(Long id);
}
