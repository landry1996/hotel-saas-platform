package com.toltect.hotelplatform.identity.access;

import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(
        scanBasePackages = {
                "com.toltect.hotelplatform.identity.access",
                "com.toltect.hotelplatform.technical.multitenancy"
        },
        excludeName = {
                "org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration",
                "org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration",
                "org.springframework.boot.security.autoconfigure.servlet.SecurityAutoConfiguration"
        }
)
public class TestApplication {
}
