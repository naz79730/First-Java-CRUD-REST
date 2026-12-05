package com.naz79730.crud.customer;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CustomerService {

    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    public List<Customer> findAll() {
        return repository.findAll(Sort.by("id"));
    }

    /**
     * Returns customers whose first or last name contains the given text (case-insensitive).
     */
    public List<Customer> findByName(String name) {
        String query = name.trim();
        return repository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrderByIdAsc(query, query);
    }

    public Customer findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new CustomerNotFoundException(id));
    }

    @Transactional
    public Customer create(CustomerRequest request) {
        Customer customer = new Customer(request.firstName().trim(), request.lastName().trim(), request.email().trim());
        return repository.save(customer);
    }

    @Transactional
    public Customer update(Long id, CustomerRequest request) {
        Customer customer = findById(id);
        customer.setFirstName(request.firstName().trim());
        customer.setLastName(request.lastName().trim());
        customer.setEmail(request.email().trim());
        return repository.save(customer);
    }

    @Transactional
    public void delete(Long id) {
        Customer customer = findById(id);
        repository.delete(customer);
    }

    /**
     * Total number of customers. Intended for use by statistics features.
     */
    public long count() {
        return repository.count();
    }
}
