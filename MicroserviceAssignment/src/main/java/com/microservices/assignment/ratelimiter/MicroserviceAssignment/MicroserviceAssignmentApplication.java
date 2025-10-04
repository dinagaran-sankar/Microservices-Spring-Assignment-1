package com.microservices.assignment.ratelimiter.MicroserviceAssignment;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import reactor.core.publisher.Mono;

@SpringBootApplication
@Slf4j
public class MicroserviceAssignmentApplication {

	private static final Logger logger = LoggerFactory.getLogger(MicroserviceAssignmentApplication.class);

	public static void main(String[] args) {
		SpringApplication.run(MicroserviceAssignmentApplication.class, args);
	}

	@Bean
	public RouteLocator routeLocator(RouteLocatorBuilder routeLocatorBuilder)
	{
		 return routeLocatorBuilder.routes()
				 .route("order-Service",
						 p->p.path("/order/**")
								 .filters(f->
										 f.requestRateLimiter(
												 config -> config.setRateLimiter(redisRateLimiter())
														 .setKeyResolver(compositeKeyResolver())))
								 .uri("http://localhost:8001/order/orderUser"))
								 .build();
	}

	@Bean
	public RedisRateLimiter redisRateLimiter()
	{
		return new RedisRateLimiter(20,50,1);
	}

	@Bean
	public KeyResolver compositeKeyResolver()
	{
		return exchange -> {
			String userId = exchange.getRequest().getHeaders().getFirst("X-USER-ID");
			String clientId	 = exchange.getRequest().getHeaders().getFirst("X-CLIENT-ID");
			String ip = exchange.getRequest().getRemoteAddress() != null ?
					exchange.getRequest().getRemoteAddress().getAddress().getHostAddress() : "API";
			String path = exchange.getRequest().getPath().value();

			log.warn("Throttled Request : User Id={} | Cilent Id={} | Ip={} | Path={}",
					userId,clientId, ip, path);

			return Mono.just(String.format("%s:%s:%s:%s",
					userId != null ? userId : "API",
					clientId != null ? clientId: "API",
					ip,
					path));
		};
	}

}
