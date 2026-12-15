package com.example.props;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootConfiguration
@EnableAutoConfiguration
@EnableConfigurationProperties(ClassProperties.class)
public class PropsApp {
}
