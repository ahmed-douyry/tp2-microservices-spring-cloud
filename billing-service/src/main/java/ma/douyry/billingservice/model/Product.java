package ma.douyry.billingservice.model;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class Product {
    private String id;
    private String name;
    private java.math.BigDecimal price;
    private int quantity;
}
