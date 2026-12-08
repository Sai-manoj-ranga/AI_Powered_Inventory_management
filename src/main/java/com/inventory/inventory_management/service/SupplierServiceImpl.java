
package com.inventory.inventory_management.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.inventory.inventory_management.dto.SupplierRequest;
import com.inventory.inventory_management.dto.SupplierResponse;
import com.inventory.inventory_management.entity.Supplier;
import com.inventory.inventory_management.repository.SupplierRepository;

@Service
public class SupplierServiceImpl implements SupplierService {

    private final SupplierRepository supplierRepository;

    public SupplierServiceImpl(SupplierRepository supplierRepository) {
        this.supplierRepository = supplierRepository;
    }

    // Get all active suppliers
    @Override
    public List<SupplierResponse> getAllSuppliers() {

        return supplierRepository.findByStatusTrue()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Get supplier by ID
    @Override
    public SupplierResponse getSupplierById(Integer id) {

        Supplier supplier = findSupplierById(id);

        return convertToResponse(supplier);
    }

    // Add a new supplier
    @Override
    public SupplierResponse addSupplier(SupplierRequest request) {

        validateSupplierRequest(request);

        Supplier supplier = new Supplier();

        supplier.setSupplierName(request.getSupplierName().trim());
        supplier.setContactPerson(request.getContactPerson());
        supplier.setEmail(request.getEmail());
        supplier.setPhone(request.getPhone().trim());
        supplier.setAddress(request.getAddress());
        supplier.setCity(request.getCity());
        supplier.setState(request.getState());
        supplier.setPincode(request.getPincode());
        supplier.setStatus(true);

        Supplier savedSupplier = supplierRepository.save(supplier);

        return convertToResponse(savedSupplier);
    }

    // Update supplier details
    @Override
    public SupplierResponse updateSupplier(
            Integer id, SupplierRequest request) {

        validateSupplierRequest(request);

        Supplier existingSupplier = findSupplierById(id);

        existingSupplier.setSupplierName(request.getSupplierName().trim());
        existingSupplier.setContactPerson(request.getContactPerson());
        existingSupplier.setEmail(request.getEmail());
        existingSupplier.setPhone(request.getPhone().trim());
        existingSupplier.setAddress(request.getAddress());
        existingSupplier.setCity(request.getCity());
        existingSupplier.setState(request.getState());
        existingSupplier.setPincode(request.getPincode());

        Supplier updatedSupplier =
                supplierRepository.save(existingSupplier);

        return convertToResponse(updatedSupplier);
    }

    // Update supplier status
    @Override
    public SupplierResponse updateSupplierStatus(
            Integer id, Boolean status) {

        if (status == null) {
            throw new IllegalArgumentException(
                    "Supplier status cannot be empty");
        }

        Supplier supplier = findSupplierById(id);

        supplier.setStatus(status);

        Supplier updatedSupplier = supplierRepository.save(supplier);

        return convertToResponse(updatedSupplier);
    }

    // Delete supplier (soft delete)
    @Override
    public void deleteSupplier(Integer id) {

        Supplier supplier = findSupplierById(id);

        supplier.setStatus(false);

        supplierRepository.save(supplier);
    }

    // Find supplier by ID
    private Supplier findSupplierById(Integer id) {

        if (id == null) {
            throw new IllegalArgumentException(
                    "Supplier ID cannot be null");
        }

        return supplierRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Supplier not found with ID: " + id));
    }

    // Validate supplier request
    private void validateSupplierRequest(SupplierRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Supplier request cannot be empty");
        }

        if (request.getSupplierName() == null
                || request.getSupplierName().isBlank()) {
            throw new IllegalArgumentException(
                    "Supplier name is required");
        }

        if (request.getPhone() == null
                || request.getPhone().isBlank()) {
            throw new IllegalArgumentException(
                    "Supplier phone number is required");
        }

        if (request.getSupplierName().trim().length() > 150) {
            throw new IllegalArgumentException(
                    "Supplier name cannot exceed 150 characters");
        }

        if (request.getPhone().trim().length() > 15) {
            throw new IllegalArgumentException(
                    "Phone number cannot exceed 15 characters");
        }
    }

    // Convert Supplier entity into SupplierResponse DTO
    private SupplierResponse convertToResponse(Supplier supplier) {

        SupplierResponse response = new SupplierResponse();

        response.setSupplierId(supplier.getSupplierId());
        response.setSupplierName(supplier.getSupplierName());
        response.setContactPerson(supplier.getContactPerson());
        response.setEmail(supplier.getEmail());
        response.setPhone(supplier.getPhone());
        response.setAddress(supplier.getAddress());
        response.setCity(supplier.getCity());
        response.setState(supplier.getState());
        response.setPincode(supplier.getPincode());
        response.setStatus(supplier.getStatus());
        response.setCreatedAt(supplier.getCreatedAt());

        return response;
    }
}
