
package com.inventory.inventory_management.service;

import java.util.List;

import com.inventory.inventory_management.dto.CustomerRequest;
import com.inventory.inventory_management.dto.CustomerResponse;

public interface CustomerService {

    List<CustomerResponse> getAllCustomers();

    CustomerResponse getCustomerById(Integer id);

    CustomerResponse createCustomer(CustomerRequest request);

    CustomerResponse updateCustomer(Integer id, CustomerRequest request);

    CustomerResponse updateCustomerStatus(Integer id, Boolean status);

    void deleteCustomer(Integer id);
}
