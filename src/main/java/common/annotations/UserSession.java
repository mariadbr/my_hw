package common.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface UserSession {
    int value() default 1;

    /**
     * Номер пользователя для авторизации в UI. Значение 0 отключает авторизацию.
     */
    int auth() default 0;
}
