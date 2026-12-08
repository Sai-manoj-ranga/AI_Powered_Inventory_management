
package com.inventory.inventory_management.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.inventory.inventory_management.dto.CustomerRequest;
import com.inventory.inventory_management.dto.CustomerResponse;
import com.inventory.inventory_management.entity.Customer;
import com.inventory.inventory_management.repository.CustomerRepository;

@Service
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerServiceImpl(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public List<CustomerResponse> getAllCustomers() {

        return customerRepository.findByStatusTrue()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Override
    public CustomerResponse getCustomerById(Integer id) {

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Customer not found with ID: " + id));

        return convertToResponse(customer);
    }

    @Override
    public CustomerResponse createCustomer(CustomerRequest request) {

        validateCustomer(request);

        String phone = request.getPhone().trim();
        String email = normalizeEmail(request.getEmail());

        if (customerRepository.existsByPhone(phone)) {
            throw new RuntimeException("Phone number already exists");
        }

        if (email != null && customerRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }

        Customer customer = new Customer();

        customer.setCustomerName(request.getCustomerName().trim());
        customer.setEmail(email);
        customer.setPhone(phone);
        customer.setAddress(request.getAddress());
        customer.setCity(request.getCity());
        customer.setStatus(true);

        return convertToResponse(customerRepository.save(customer));
    }

    @Override
    public CustomerResponse updateCustomer(
            Integer id, CustomerRequest request) {

        validateCustomer(request);

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Customer not found with ID: " + id));

        String phone = request.getPhone().trim();
        String email = normalizeEmail(request.getEmail());

        if (!customer.getPhone().equals(phone)
                && customerRepository.existsByPhone(phone)) {
            throw new RuntimeException("Phone number already exists");
        }

        if (email != null && !email.equals(customer.getEmail())
                && customerRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }

        customer.setCustomerName(request.getCustomerName().trim());
        customer.setEmail(email);
        customer.setPhone(phone);
        customer.setAddress(request.getAddress());
        customer.setCity(request.getCity());

        return convertToResponse(customerRepository.save(customer));
    }

    @Override
    public CustomerResponse updateCustomerStatus(
            Integer id, Boolean status) {

        if (status == null) {
            throw new RuntimeException("Customer status is required");
        }

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Customer not found with ID: " + id));

        customer.setStatus(status);

        return convertToResponse(customerRepository.save(customer));
    }

    @Override
    public void deleteCustomer(Integer id) {

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Customer not found with ID: " + id));

        customer.setStatus(false);

        customerRepository.save(customer);
    }

    private void validateCustomer(CustomerRequest request) {

        if (request == null) {
            throw new RuntimeException("Customer request cannot be empty");
        }

        if (request.getCustomerName() == null
                || request.getCustomerName().isBlank()) {
            throw new RuntimeException("Customer name is required");
        }

        if (request.getCustomerName().trim().length() > 150) {
            throw new RuntimeException("Customer name cannot exceed 150 characters");
        }

        if (request.getPhone() == null || request.getPhone().isBlank()) {
            throw new RuntimeException("Phone number is required");
        }

        if (request.getPhone().trim().length() > 15) {
            throw new RuntimeException("Phone number cannot exceed 15 characters");
        }

        if (request.getEmail() != null
                && !request.getEmail().isBlank()
                && request.getEmail().trim().length() > 100) {
            throw new RuntimeException("Email cannot exceed 100 characters");
        }

        if (request.getAddress() != null
                && request.getAddress().length() > 255) {
            throw new RuntimeException("Address cannot exceed 255 characters");
        }

        if (request.getCity() != null
                && request.getCity().length() > 100) {
            throw new RuntimeException("City cannot exceed 100 characters");
        }
    }

    private String normalizeEmail(String email) {

        if (email == null || email.isBlank()) {
            return null;
        }

        return email.trim().toLowerCase();
    }

    private CustomerResponse convertToResponse(Customer customer) {

        CustomerResponse response = new CustomerResponse();

        response.setCustomerId(customer.getCustomerId());
        response.setCustomerName(customer.getCustomerName());
        response.setEmail(customer.getEmail());
        response.setPhone(customer.getPhone());
        response.setAddress(customer.getAddress());
        response.setCity(customer.getCity());
        response.setStatus(customer.getStatus());
        response.setCreatedAt(customer.getCreatedAt());

        return response;
    }
}
