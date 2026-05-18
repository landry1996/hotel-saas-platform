package com.toltect.hotelplatform.finance;

import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(
        scanBasePackages = {
                "com.toltect.hotelplatform.finance",
                "com.toltect.hotelplatform.technical.multitenancy",
                "com.toltect.hotelplatform.shared.kernel"
        },
        excludeName = {
                "org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration",
                "org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration",
                "org.springframework.boot.security.autoconfigure.servlet.SecurityAutoConfiguration"
        }
)
public class TestApplication {
}
