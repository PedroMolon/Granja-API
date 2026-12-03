package com.pedromolon.granjaapi;

import org.springframework.boot.SpringApplication;

public class TestGranjaApiApplication {

    public static void main(String[] args) {
        SpringApplication.from(GranjaApiApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
