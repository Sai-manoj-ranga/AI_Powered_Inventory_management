
package com.inventory.inventory_management.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.inventory.inventory_management.entity.Supplier;

@Repository
public interface SupplierRepository
        extends JpaRepository<Supplier, Integer> {

    List<Supplier> findByStatusTrue();

    List<Supplier> findByCityIgnoreCase(String city);

    boolean existsByPhone(String phone);

    boolean existsByEmail(String email);
}
