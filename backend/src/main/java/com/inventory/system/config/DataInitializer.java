package com.inventory.system.config;

import com.inventory.system.entity.*;
import com.inventory.system.repository.CategoryRepository;
import com.inventory.system.repository.ProductRepository;
import com.inventory.system.repository.StockTransactionRepository;
import com.inventory.system.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final StockTransactionRepository transactionRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.enabled:true}")
    private boolean seedEnabled;

    public DataInitializer(
            UserRepository userRepository,
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            StockTransactionRepository transactionRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.transactionRepository = transactionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!seedEnabled) {
            return;
        }

        if (userRepository.count() == 0) {
            User admin = new User(
                    "System Administrator",
                    "admin",
                    "admin@inventory.local",
                    passwordEncoder.encode("Admin@123"),
                    Role.ROLE_ADMIN
            );
            User staff = new User(
                    "Warehouse Staff",
                    "staff",
                    "staff@inventory.local",
                    passwordEncoder.encode("Staff@123"),
                    Role.ROLE_STAFF
            );
            userRepository.saveAll(List.of(admin, staff));
        }

        if (categoryRepository.count() == 0) {
            Category electronics = categoryRepository.save(new Category("Electronics", "Computing hardware, peripherals, and smart devices"));
            Category office = categoryRepository.save(new Category("Office Supplies", "Stationery, printing, and workspace essentials"));
            Category furniture = categoryRepository.save(new Category("Furniture", "Ergonomic desks, chairs, and storage cabinets"));
            Category networking = categoryRepository.save(new Category("Networking", "Routers, switches, cables, and server accessories"));

            Product p1 = createProduct("PRD-1001", "Dell UltraSharp 27\" 4K Monitor", "IPS 4K UHD USB-C hub monitor", new BigDecimal("549.99"), 28, 10, electronics);
            Product p2 = createProduct("PRD-1002", "Logitech MX Master 3S Mouse", "Wireless ergonomic productivity mouse", new BigDecimal("99.50"), 7, 10, electronics);
            Product p3 = createProduct("PRD-1003", "Keychron K8 Mechanical Keyboard", "Hot-swappable wireless mechanical keyboard", new BigDecimal("89.00"), 42, 12, electronics);
            Product p4 = createProduct("PRD-2001", "A4 Premium Copy Paper (Box)", "5000 sheets 80gsm multipurpose paper", new BigDecimal("44.00"), 5, 15, office);
            Product p5 = createProduct("PRD-2002", "HP LaserJet Pro Toner Cartridge", "High-yield black toner cartridge", new BigDecimal("119.00"), 0, 8, office);
            Product p6 = createProduct("PRD-3001", "Herman Miller Aeron Chair", "Ergonomic mesh task chair size B", new BigDecimal("1295.00"), 14, 5, furniture);
            Product p7 = createProduct("PRD-3002", "Standing Desk Dual Motor Frame", "Adjustable sit-stand steel frame", new BigDecimal("420.00"), 9, 10, furniture);
            Product p8 = createProduct("PRD-4001", "Ubiquiti UniFi 24-Port PoE Switch", "Managed gigabit Layer 2 PoE+ switch", new BigDecimal("379.00"), 18, 6, networking);
            Product p9 = createProduct("PRD-4002", "Cat6A Shielded Patch Cable 5m", "10Gbps S/FTP Ethernet patch cord", new BigDecimal("14.99"), 0, 20, networking);

            List<Product> savedProducts = productRepository.saveAll(List.of(p1, p2, p3, p4, p5, p6, p7, p8, p9));

            if (transactionRepository.count() == 0) {
                LocalDateTime now = LocalDateTime.now();
                List<StockTransaction> txs = List.of(
                        buildTx(savedProducts.get(0), TransactionType.IN, 30, 0, 30, "Initial warehouse restock", "admin", now.minusDays(5)),
                        buildTx(savedProducts.get(0), TransactionType.OUT, 2, 30, 28, "Issued to Engineering Dept", "staff", now.minusDays(3)),
                        buildTx(savedProducts.get(1), TransactionType.IN, 15, 0, 15, "Vendor shipment #V-402", "admin", now.minusDays(4)),
                        buildTx(savedProducts.get(1), TransactionType.OUT, 8, 15, 7, "New hire onboarding kits", "staff", now.minusDays(2)),
                        buildTx(savedProducts.get(3), TransactionType.IN, 20, 0, 20, "Monthly stationery replenishment", "admin", now.minusDays(4)),
                        buildTx(savedProducts.get(3), TransactionType.OUT, 15, 20, 5, "Floor 2 & 3 print room allocation", "staff", now.minusDays(1)),
                        buildTx(savedProducts.get(4), TransactionType.IN, 6, 0, 6, "IT consumables batch", "admin", now.minusDays(2)),
                        buildTx(savedProducts.get(4), TransactionType.OUT, 6, 6, 0, "Printer maintenance replacements", "staff", now.minusHours(8)),
                        buildTx(savedProducts.get(7), TransactionType.IN, 18, 0, 18, "Data center expansion stock", "admin", now.minusDays(1))
                );
                transactionRepository.saveAll(txs);
            }
        }
    }

    private Product createProduct(String code, String name, String desc, BigDecimal price, int qty, int threshold, Category category) {
        Product p = new Product();
        p.setProductCode(code);
        p.setName(name);
        p.setDescription(desc);
        p.setPrice(price);
        p.setQuantity(qty);
        p.setLowStockThreshold(threshold);
        p.setCategory(category);
        return p;
    }

    private StockTransaction buildTx(Product product, TransactionType type, int qty, int prev, int next, String notes, String by, LocalDateTime date) {
        StockTransaction tx = new StockTransaction();
        tx.setProduct(product);
        tx.setTransactionType(type);
        tx.setQuantity(qty);
        tx.setPreviousQuantity(prev);
        tx.setNewQuantity(next);
        tx.setNotes(notes);
        tx.setPerformedBy(by);
        tx.setTransactionDate(date);
        return tx;
    }
}
