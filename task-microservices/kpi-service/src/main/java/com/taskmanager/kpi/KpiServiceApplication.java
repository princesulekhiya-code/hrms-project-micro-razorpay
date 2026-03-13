package com.taskmanager.kpi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication @EnableDiscoveryClient
public class KpiServiceApplication {
    public static void main(String[] args) { SpringApplication.run(KpiServiceApplication.class, args); }
}
