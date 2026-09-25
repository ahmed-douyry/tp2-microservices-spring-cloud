package ma.douyry.customerservice;

import ma.douyry.customerservice.config.CustomerConfigParams;
import ma.douyry.customerservice.entities.Customer;
import ma.douyry.customerservice.repository.CustomerRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableConfigurationProperties(CustomerConfigParams.class)
public class CustomerServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(CustomerServiceApplication.class, args);
	}

	@Bean
	CommandLineRunner seedCustomers(CustomerRepository customerRepository ){
		return args -> {
            if (customerRepository.count() > 0) return;
			customerRepository.save(Customer.builder()
							.name("Salma Bennani").email("salma@example.test")
					.build());
			customerRepository.save(Customer.builder()
					.name("Omar Idrissi").email("omar@example.test")
					.build());
			customerRepository.save(Customer.builder()
					.name("Lina Amrani").email("lina@example.test")
					.build());

		};
	}

}
