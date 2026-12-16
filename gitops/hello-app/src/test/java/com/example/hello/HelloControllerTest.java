package com.example.hello;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class HelloControllerTest {

    @Test
    void helloShowsVersionAndEnvironment() {
        HelloController controller = new HelloController("1.0.0", "dev");
        assertThat(controller.hello()).isEqualTo("hello-app v1.0.0 (dev)\n");
    }
}
