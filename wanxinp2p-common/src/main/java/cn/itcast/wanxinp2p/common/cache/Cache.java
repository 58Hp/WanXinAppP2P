package cn.itcast.wanxinp2p.common.cache;

import java.util.Set;

/**
 * 缓存抽象接口
 */
public interface Cache {

    /**
     * 根据模式获取所有 key
     */
    Set<String> getKeys(String pattern);

    /**
     * 获取所有 key
     */
    Set<String> getKeys();

    /**
     * 判断 key 是否存在
     */
    Boolean exists(String key);

    /**
     * 删除 key
     */
    void del(String key);

    /**
     * 设置 key-value
     */
    void set(String key, String value);

    /**
     * 设置带过期时间的 key-value（秒）
     */
    void set(String key, String value, Integer expire);

    /**
     * 获取 value
     */
    String get(String key);

    /**
     * 设置过期时间（秒）
     */
    void expire(String key, int expire);

    /**
     * 追加 value
     */
    void append(String key, String value);

    /**
     * 获取旧值并设置新值
     */
    String getset(String key, String newValue);

    /**
     * 不存在才设置
     */
    boolean setnx(String key, String value);

    /**
     * 自增
     */
    Long incrBy(String key, Long delta);
}
