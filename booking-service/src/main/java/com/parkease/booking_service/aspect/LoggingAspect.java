package com.parkease.booking_service.aspect;


import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
public class LoggingAspect {

    private static final long SLOW_THRESHOLD_MS = 500;


//    1 . PointCut : ALl Mehotds in controller and serviceImpl package

    @Pointcut("within(com.parkease.booking_service.controller..*) || within(com.parkease.booking_service.service.impl..*)")
    public void applicationLayerPointcut(){ }

//    2. Around Advice : Logs Entry , exit , and execution duration
    @Around("applicationLayerPointcut()")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable{
        String className  = joinPoint.getSignature().getDeclaringType().getSimpleName();
        String methodName = joinPoint.getSignature().getName();

        log.info("[AOP] -> Entering {}.{}()",className,methodName);
        long start  = System.currentTimeMillis();

        Object result  = joinPoint.proceed(); // Executes the actual controller/service method
        long durationMs  = System.currentTimeMillis() - start;

        if (durationMs  > SLOW_THRESHOLD_MS){
            log.warn("[AOP] <- SLOW {}.{}() completed in {} ms", className, methodName, durationMs);
        }else {
            log.info("[AOP] <- Exiting {}.{}() in {} ms", className, methodName, durationMs);
        }

        return result;
    }


//    3. After Throwing Advice : Logs any exception thorwn by controller or service

    @AfterThrowing(pointcut = "applicationLayerPointcut", throwing = "ex")
    public void logException(JoinPoint joinPoint, Throwable ex){
        String className  = joinPoint.getSignature().getDeclaringType().getSimpleName();
        String methodName = joinPoint.getSignature().getName();

        log.error("[AOP] !! Exception in {}.{}(): {}", className, methodName, ex.getMessage());
    }

}
