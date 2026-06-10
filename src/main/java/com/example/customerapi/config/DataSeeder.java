package com.example.customerapi.config;

import com.example.customerapi.entity.Customer;
import com.example.customerapi.entity.CustomerStatus;
import com.example.customerapi.repository.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
// AI Generated
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final CustomerRepository repository;

    public DataSeeder(CustomerRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }

        repository.save(
                new Customer(
                        "Alice",
                        "Smith",
                        "alice@example.com",
                        CustomerStatus.ACTIVE,
                        "sales"
                )
        );

        repository.save(
                new Customer(
                        "Bob",
                        "Johnson",
                        "bob@example.com",
                        CustomerStatus.ACTIVE,
                        "sales"
                )
        );

        repository.save(
                new Customer(
                        "Charlie",
                        "Brown",
                        "charlie@example.com",
                        CustomerStatus.INACTIVE,
                        "engineering"
                )
        );

        repository.save(
                new Customer(
                        "Diana",
                        "Prince",
                        "diana@example.com",
                        CustomerStatus.ACTIVE,
                        "engineering"
                )
        );

        repository.save(
                new Customer(
                        "Eve",
                        "Wilson",
                        "eve@example.com",
                        CustomerStatus.ACTIVE,
                        "marketing"
                )
        );

        log.info("Seeded {} customers", repository.count());
    }
}