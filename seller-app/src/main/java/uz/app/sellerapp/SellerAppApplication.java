package uz.app.sellerapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableCaching
@EnableScheduling
public class SellerAppApplication {

    public static void main(String[] args) {
        SpringApplication.run(SellerAppApplication.class, args);
    }

    //	@Scheduled(timeUnit = TimeUnit.HOURS, fixedRate = 2)
//	@CacheEvict(cacheNames = "product",allEntries = true)
//	public void clear(){
//		System.out.println("cache cleared");
//	}
    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        return RedisCacheManager.create(connectionFactory);
    }
}
