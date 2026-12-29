package com.wtn.lab;
import org.junit.jupiter.api.Test;import io.github.resilience4j.circuitbreaker.*;import java.time.Duration;import java.util.*;import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.jupiter.api.Assertions.*;import static org.mockito.Mockito.*;
class CircuitBreakerFallbackTest{
 @Test void failureFallbackAndRecovery() throws Exception{
 StudentService service=mock(StudentService.class);when(service.get(1L)).thenReturn(new Student());AtomicBoolean available=new AtomicBoolean(true);
 CourseClient fake=()->{if(!available.get())throw new IllegalStateException("Simulated course outage");return List.of(Map.of("courseName","Embedded Systems"));};
 var config=CircuitBreakerConfig.custom().slidingWindowSize(3).minimumNumberOfCalls(3).failureRateThreshold(50).waitDurationInOpenState(Duration.ofMillis(300)).permittedNumberOfCallsInHalfOpenState(1).automaticTransitionFromOpenToHalfOpenEnabled(true).build();
 CircuitBreakerRegistry registry=CircuitBreakerRegistry.of(config);StudentController controller=new StudentController(service,fake,registry);
 assertEquals(false,((Map<?,?>)controller.courses(1)).get("fallback"));System.out.println("CLOSED: successful controller call");
 available.set(false);for(int i=0;i<3;i++)assertEquals(true,((Map<?,?>)controller.courses(1)).get("fallback"));
 var cb=registry.circuitBreaker("courses");assertEquals(CircuitBreaker.State.OPEN,cb.getState());System.out.println("OPEN: fallback returned after simulated failures");
 for(int i=0;i<50&&cb.getState()!=CircuitBreaker.State.HALF_OPEN;i++)Thread.sleep(25);
 assertEquals(CircuitBreaker.State.HALF_OPEN,cb.getState());System.out.println("HALF_OPEN: trial call permitted");
 available.set(true);assertEquals(false,((Map<?,?>)controller.courses(1)).get("fallback"));assertEquals(CircuitBreaker.State.CLOSED,cb.getState());System.out.println("CLOSED: recovered");
 }
}
