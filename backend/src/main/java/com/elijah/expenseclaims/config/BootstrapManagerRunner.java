package com.elijah.expenseclaims.config;

import com.elijah.expenseclaims.data.models.Employee;
import com.elijah.expenseclaims.data.models.Role;
import com.elijah.expenseclaims.data.repositories.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class BootstrapManagerRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(BootstrapManagerRunner.class);

    private final EmployeeRepository employeeRepository;
    private final String name;
    private final String email;
    private final String key;

    public BootstrapManagerRunner(
            EmployeeRepository employeeRepository,
            @Value("${app.bootstrap.manager-name}") String name,
            @Value("${app.bootstrap.manager-email}") String email,
            @Value("${app.bootstrap.manager-key}") String key) {
        this.employeeRepository = employeeRepository;
        this.name = name;
        this.email = email;
        this.key = key;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (employeeRepository.count() > 0) {
            return;
        }

        boolean generated = key == null || key.isBlank();
        String accessKey = generated ? UUID.randomUUID().toString() : key;

        Employee manager = new Employee();
        manager.setName(name);
        manager.setEmail(email.trim().toLowerCase());
        manager.setRole(Role.MANAGER);
        manager.setAccessKey(accessKey);
        Employee saved = employeeRepository.save(manager);

        if (generated) {
            log.warn("First manager created: id={} accessKey={} (shown once, save it now)",
                    saved.getId(), accessKey);
        } else {
            log.info("First manager created from configuration: id={}", saved.getId());
        }
    }
}