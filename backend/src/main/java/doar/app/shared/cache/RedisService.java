package doar.app.shared.cache;

import org.springframework.data.redis.core.SetOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
public class RedisService implements CacheService {

    private final StringRedisTemplate stringRedisTemplate;
    private final ValueOperations<String, String> valueOps;
    private final SetOperations<String, String> setOps;

    public RedisService(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.valueOps = stringRedisTemplate.opsForValue();
        this.setOps = stringRedisTemplate.opsForSet();
    }

    @Override
    public void save(String key, String value) {
        valueOps.set(key, value);
    }

    @Override
    public void save(String key, String value, long timeout, TimeUnit unit) {
        valueOps.set(key, value, timeout, unit);
    }

    @Override
    public String find(String key) {
        return valueOps.get(key);
    }

    @Override
    public void delete(String key) {
        stringRedisTemplate.delete(key);
    }

    @Override
    public boolean hasKey(String key) {
        return stringRedisTemplate.hasKey(key);
    }

    @Override
    public Long increment(String key) {
        return valueOps.increment(key);
    }

    @Override
    public void expire(String key, long timeout, TimeUnit unit) {
        stringRedisTemplate.expire(key, timeout, unit);
    }

    @Override
    public void addToSet(String key, String... values) {
        setOps.add(key, values);
    }

    @Override
    public void removeFromSet(String key, String... values) {
        setOps.remove(key, values);
    }

    @Override
    public Long getSetSize(String key) {
        return setOps.size(key);
    }

    @Override
    public Set<String> getSetMembers(String key) {
        return setOps.members(key);
    }
}
