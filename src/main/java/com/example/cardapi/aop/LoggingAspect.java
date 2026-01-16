package com.example.cardapi.aop;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    // Matches any execution within the controller package and subpackages
    @Before("within(com.example.cardapi.controller..*)")
    public void logAop() {
        System.out.println("AOP activated");
    }
}

