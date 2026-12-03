package claye.malounga.tp_rest.repository;

import claye.malounga.tp_rest.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product,Long> {
}
