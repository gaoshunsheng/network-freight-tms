package com.tms.common.aspect;

import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class WebLogAspect {

    private static final Logger log = LoggerFactory.getLogger(WebLogAspect.class);

    private static final String TRACE_ID = "traceId";

    @Pointcut("execution(public * com.tms..controller..*.*(..))")
    public void webLog() {
    }

    @Around("webLog()")
    public Object doAround(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        
        // Ensure traceId exists
        if (MDC.get(TRACE_ID) == null) {
            MDC.put(TRACE_ID, IdUtil.fastSimpleUUID());
        }

        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes.getRequest();

        Object result = null;
        try {
            log.info("========================================== Start ==========================================");
            log.info("URL            : {}", request.getRequestURL().toString());
            log.info("HTTP Method    : {}", request.getMethod());
            log.info("Class Method   : {}.{}", joinPoint.getSignature().getDeclaringTypeName(), joinPoint.getSignature().getName());
            log.info("IP             : {}", request.getRemoteAddr());
            log.info("Request Args   : {}", JSONUtil.toJsonStr(joinPoint.getArgs()));

            result = joinPoint.proceed();
            
            log.info("Response       : {}", JSONUtil.toJsonStr(result));
            log.info("Time-Consuming : {} ms", System.currentTimeMillis() - startTime);
            log.info("=========================================== End ===========================================");
            
            return result;
        } catch (Throwable e) {
            log.error("Request Failed : {} ms, Error: {}", System.currentTimeMillis() - startTime, e.getMessage());
            throw e;
        } finally {
            // Optional: Clear MDC if we set it. 
            // In a filter it's better, but here we just leave it for the rest of the thread usually, 
            // or clear it if we want to be clean. 
            // However, Spring Boot might reuse threads, so clearing is safer IF we are the ones setting it.
            // For now, let's keep it simple.
        }
    }
}
