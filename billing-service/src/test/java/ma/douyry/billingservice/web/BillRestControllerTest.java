package ma.douyry.billingservice.web;

import ma.douyry.billingservice.entities.*;
import ma.douyry.billingservice.feign.*;
import ma.douyry.billingservice.model.*;
import ma.douyry.billingservice.repository.BillRepository;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BillRestControllerTest {
 final BillRepository invoices=mock(BillRepository.class);
 final CustomerRestClient customers=mock(CustomerRestClient.class);
 final ProductRestClient products=mock(ProductRestClient.class);
 final BillRestController controller=new BillRestController(invoices,customers,products);
 @Test void missingInvoiceReturns404() {
  when(invoices.findById(42L)).thenReturn(Optional.empty());
  assertEquals(404,assertThrows(ResponseStatusException.class,()->controller.detail(42L)).getStatusCode().value());
  verifyNoInteractions(customers,products);
 }
 @Test void emptyInvoiceIsRejectedBeforeRemoteCalls() {
  assertThrows(ResponseStatusException.class,()->controller.create(new BillRestController.InvoiceRequest(1L,List.of())));
  verifyNoInteractions(invoices,customers,products);
 }
 @Test void invoiceUsesCatalogPriceAndLinksLines() {
  Customer buyer=new Customer();buyer.setId(7L);
  Product article=new Product();article.setId("atlas");article.setPrice(new BigDecimal("19.95"));
  when(customers.getCustomerById(7L)).thenReturn(buyer);
  when(products.getProductById("atlas")).thenReturn(article);
  when(invoices.save(any())).thenAnswer(invocation->invocation.getArgument(0));
  Bill result=controller.create(new BillRestController.InvoiceRequest(7L,List.of(new BillRestController.LineRequest("atlas",3))));
  assertEquals(7L,result.getCustomerId());
  assertEquals(new BigDecimal("19.95"),result.getProductItems().getFirst().getUnitPrice());
  assertEquals(3,result.getProductItems().getFirst().getQuantity());
  assertSame(result,result.getProductItems().getFirst().getBill());
 }
}
