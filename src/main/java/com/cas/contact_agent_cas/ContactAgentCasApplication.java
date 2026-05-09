package com.cas.contact_agent_cas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class ContactAgentCasApplication {

	public static void main(String[] args) {
		SpringApplication.run(ContactAgentCasApplication.class, args);
	}

}
