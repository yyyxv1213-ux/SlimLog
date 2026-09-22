package com.slimlog.security;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 登录失败计数：同一用户名连续失败 5 次锁 15 分钟。
 * 内存实现，生产环境换 Redis（key=login:fail:{username}）。
 */
@Component
public class LoginAttemptService {

    private static final int MAX_FAIL = 5;
    private static final long LOCK_MILLIS = 15 * 60 * 1000L;

    private final Map<String, FailRecord> records = new ConcurrentHashMap<>();

    /** 记录一次失败，返回剩余可尝试次数（0 表示刚被锁） */
    public int recordFail(String username) {
        FailRecord rec = records.computeIfAbsent(username, k -> new FailRecord());
        synchronized (rec) {
            rec.failCount++;
            rec.lastFailTime = System.currentTimeMillis();
            if (rec.failCount >= MAX_FAIL) {
                rec.lockUntil = System.currentTimeMillis() + LOCK_MILLIS;
            }
            return Math.max(MAX_FAIL - rec.failCount, 0);
        }
    }

    /** 是否被锁定 */
    public boolean isLocked(String username) {
        FailRecord rec = records.get(username);
        if (rec == null) {
            return false;
        }
        synchronized (rec) {
            if (rec.lockUntil == 0) {
                return false;
            }
            if (rec.lockUntil < System.currentTimeMillis()) {
                // 锁过期了，顺手清掉
                rec.failCount = 0;
                rec.lockUntil = 0;
                return false;
            }
            return true;
        }
    }

    /** 登录成功，重置计数 */
    public void reset(String username) {
        records.remove(username);
    }

    private static class FailRecord {
        int failCount;
        long lastFailTime;
        long lockUntil;
    }
}
