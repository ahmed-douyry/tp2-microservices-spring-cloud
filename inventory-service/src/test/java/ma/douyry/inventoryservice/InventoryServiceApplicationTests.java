package ma.douyry.inventoryservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {"spring.cloud.config.enabled=false", "eureka.client.enabled=false"})
class InventoryServiceApplicationTests {

    @Test
    void contextLoads() {
    }

}
