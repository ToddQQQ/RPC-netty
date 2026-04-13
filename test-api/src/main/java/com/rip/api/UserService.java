package com.rip.api;

import com.rip.rpc.annotation.Breaker;
import com.rip.rpc.annotation.Cacheable;

public interface UserService {
    //@Retry(maxAttempts = 4,delay = 5000)
    @Breaker(windowTime = 30000)
    @Cacheable(ttlMs = 60000, jitterMs = 0)
    User getUser(Long id);
}
