import { Component, inject, signal } from "@angular/core";
import { HttpClient } from "@angular/common/http";
import { CommonModule } from "@angular/common";
import { FormsModule } from "@angular/forms";
interface Customer {
  id: number;
  name: string;
  email: string;
}
interface Product {
  id: string;
  name: string;
  price: number;
  quantity: number;
}
interface Invoice {
  id: number;
  customerId: number;
  billingDate: string;
  customer?: Customer;
  productItems: { quantity: number; unitPrice: number; product?: Product }[];
}
@Component({
  selector: "app-root",
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: "./app.html",
})
export class App {
  private http = inject(HttpClient);
  tabs = ["Clients", "Produits", "Factures"];
  view = signal("Clients");
  customers = signal<Customer[]>([]);
  products = signal<Product[]>([]);
  invoices = signal<Invoice[]>([]);
  selected = signal<Invoice | null>(null);
  error = signal("");
  loading = signal(false);
  busy = signal(false);
  contact: Partial<Customer> = { name: "", email: "" };
  article: Partial<Product> = { name: "", price: 0, quantity: 0 };
  buyer: number | null = null;
  filterCustomer: number | null = null;
  lines = [{ productId: "", quantity: 1 }];
  constructor() {
    this.reload();
  }
  fail = () => {
    this.error.set(
      "Opération impossible. Vérifiez les services et les données, puis réessayez.",
    );
    this.loading.set(false);
    this.busy.set(false);
  };
  reload() {
    this.loading.set(true);
    this.http
      .get<{ _embedded: { customers: Customer[] } }>("/api/customers?size=1000")
      .subscribe({
        next: (r) => {
          this.customers.set(r._embedded.customers);
          this.loading.set(false);
        },
        error: this.fail,
      });
    this.http
      .get<{ _embedded: { products: Product[] } }>("/api/products?size=1000")
      .subscribe({
        next: (r) => this.products.set(r._embedded.products),
        error: this.fail,
      });
    this.http
      .get<Invoice[]>("/bills")
      .subscribe({ next: (r) => this.invoices.set(r), error: this.fail });
  }
  editCustomer(c: Customer) {
    this.contact = { id: c.id, name: c.name, email: c.email };
  }
  editProduct(p: Product) {
    this.article = {
      id: p.id,
      name: p.name,
      price: p.price,
      quantity: p.quantity,
    };
  }
  resetProduct() {
    this.article = { name: "", price: 0, quantity: 0 };
  }
  saveCustomer() {
    this.mutate(
      this.contact.id ? "PUT" : "POST",
      "/api/customers" + (this.contact.id ? "/" + this.contact.id : ""),
      this.contact,
      () => (this.contact = { name: "", email: "" }),
    );
  }
  saveProduct() {
    this.mutate(
      this.article.id ? "PUT" : "POST",
      "/api/products" + (this.article.id ? "/" + this.article.id : ""),
      { ...this.article, id: this.article.id || crypto.randomUUID() },
      () => this.resetProduct(),
    );
  }
  remove(path: string) {
    if (confirm("Confirmer la suppression ?"))
      this.mutate("DELETE", path, null, () => {});
  }
  mutate(method: string, url: string, body: unknown, done: () => void) {
    this.busy.set(true);
    this.error.set("");
    this.http.request(method, url, { body }).subscribe({
      next: () => {
        done();
        this.busy.set(false);
        this.reload();
      },
      error: this.fail,
    });
  }
  createInvoice() {
    this.mutate(
      "POST",
      "/bills",
      { customerId: this.buyer, lines: this.lines },
      () => {
        this.lines = [{ productId: "", quantity: 1 }];
      },
    );
  }
  detail(id: number) {
    this.http
      .get<Invoice>("/bills/" + id)
      .subscribe({ next: (b) => this.selected.set(b), error: this.fail });
  }
  total(b: Invoice) {
    return b.productItems.reduce((sum, l) => sum + l.quantity * l.unitPrice, 0);
  }
  filteredInvoices() {
    return this.invoices().filter(
      (b) =>
        this.filterCustomer === null || b.customerId === this.filterCustomer,
    );
  }
  customerName(id: number) {
    return this.customers().find((c) => c.id === id)?.name || "Client #" + id;
  }
}
