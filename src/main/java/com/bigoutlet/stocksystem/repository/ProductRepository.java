
package com.bigoutlet.stocksystem.repository;

import com.bigoutlet.stocksystem.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, String> {
    
    Product findBySku(String sku); 
    List<Product> findByQuantityLessThan(Integer cantidadLimite);
    
}