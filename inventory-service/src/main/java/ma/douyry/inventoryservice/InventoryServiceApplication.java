package ma.douyry.inventoryservice;

import ma.douyry.inventoryservice.entities.Product;
import ma.douyry.inventoryservice.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.UUID;

@SpringBootApplication
public class InventoryServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(InventoryServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner seedCatalog(ProductRepository productRepository){
        return args -> {
            if (productRepository.count() > 0) return;
            productRepository.save(Product.builder()
                            .id(UUID.randomUUID().toString())
                            .name("Station de travail Atlas")
                            .price(7200)
                            .quantity(11)
                    .build());
            productRepository.save(Product.builder()
                    .id(UUID.randomUUID().toString())
                    .name("Imprimante laser")
                    .price(1850)
                    .quantity(10)
                    .build());
            productRepository.save(Product.builder()
                    .id(UUID.randomUUID().toString())
                    .name("Tablette graphique")
                    .price(2450)
                    .quantity(8)
                    .build());


        };
    }

}
