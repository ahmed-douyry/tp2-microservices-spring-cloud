package ma.douyry.billingservice.web;

import ma.douyry.billingservice.entities.*;
import ma.douyry.billingservice.feign.*;
import ma.douyry.billingservice.repository.BillRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@RestController
@RequestMapping("/bills")
public class BillRestController {
 private final BillRepository invoices;
 private final CustomerRestClient customers;
 private final ProductRestClient products;
 public BillRestController(BillRepository invoices, CustomerRestClient customers, ProductRestClient products) {
  this.invoices=invoices; this.customers=customers; this.products=products;
 }
 @GetMapping public List<Bill> list(@RequestParam(required=false) Long customerId) {
  return customerId==null ? invoices.findAll() : invoices.findAll().stream().filter(b -> b.getCustomerId()==customerId).toList();
 }
 @GetMapping("/{id}") public Bill detail(@PathVariable Long id) {
  Bill invoice=invoices.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Facture introuvable"));
  invoice.setCustomer(customers.getCustomerById(invoice.getCustomerId()));
  invoice.getProductItems().forEach(line -> line.setProduct(products.getProductById(line.getProductId())));
  return invoice;
 }
 public record LineRequest(String productId, int quantity) {}
 public record InvoiceRequest(Long customerId, List<LineRequest> lines) {}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) @Transactional
 public Bill create(@RequestBody InvoiceRequest request) {
  if(request.customerId()==null || request.lines()==null || request.lines().isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Client et lignes obligatoires");
  var buyer=customers.getCustomerById(request.customerId());
  Bill invoice=new Bill(); invoice.setCustomerId(buyer.getId()); invoice.setBillingDate(new Date());
  for(var entry:request.lines()) {
   if(entry.productId()==null || entry.quantity()<=0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Quantité positive obligatoire");
   var product=products.getProductById(entry.productId());
   ProductItem line=new ProductItem(); line.setBill(invoice); line.setProductId(product.getId()); line.setQuantity(entry.quantity()); line.setUnitPrice(product.getPrice());
   invoice.getProductItems().add(line);
  }
  return invoices.save(invoice);
 }
 @ExceptionHandler(feign.FeignException.class)
 @ResponseStatus(HttpStatus.BAD_GATEWAY)
 public Map<String,String> upstream(feign.FeignException ex) { return Map.of("message","Client ou produit indisponible auprès du service distant"); }
}
