package com.rip.rpc.annotation;


import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
//标注注解能放在哪
@Target(ElementType.METHOD)

@Retention(RetentionPolicy.RUNTIME)
public @interface Retry {
    Class<?extends Throwable> value() default Exception.class;

    int maxAttempts() default 3;
    int delay() default 0;

}
