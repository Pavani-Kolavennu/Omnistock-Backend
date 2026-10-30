package com.omnistock;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

class EurekaServerApplicationTest {

    @Test
    void applicationClassIsAvailable() {
        assertNotNull(EurekaServerApplication.class);
    }

    @Test
    void applicationEnablesEurekaServer() {
        assertNotNull(EurekaServerApplication.class.getAnnotation(EnableEurekaServer.class));
    }

}
