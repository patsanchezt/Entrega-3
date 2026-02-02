package com.example.tiendaropa.api.config;

import com.example.tiendaropa.api.entity.Product;
import com.example.tiendaropa.api.entity.User;
import com.example.tiendaropa.api.repository.ProductRepository;
import com.example.tiendaropa.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {
    
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    
    @Override
    public void run(String... args) {
        // Load initial users (matching Android app seed data)
        if (userRepository.count() == 0) {
            User manager = User.builder()
                    .rut("11111111-1")
                    .username("gestor")
                    .password("gestor123")
                    .isManager(true)
                    .build();
            
            userRepository.save(manager);
            System.out.println("Sample manager user created: RUT=11111111-1, username=gestor");
        }
        
        // Load initial products (matching Android app seed data)
        if (productRepository.count() == 0) {
            List<Product> products = Arrays.asList(
                    Product.builder()
                            .name("Camiseta Básica")
                            .description("Camiseta de algodón 100%, disponible en varios colores")
                            .price(9990.0)
                            .stock(50)
                            .category("Camisetas")
                            .imageUrl("")
                            .build(),
                    
                    Product.builder()
                            .name("Jeans Clásicos")
                            .description("Jeans de corte clásico, tela denim resistente")
                            .price(29990.0)
                            .stock(30)
                            .category("Pantalones")
                            .imageUrl("")
                            .build(),
                    
                    Product.builder()
                            .name("Chaqueta de Cuero")
                            .description("Chaqueta de cuero sintético, ideal para el invierno")
                            .price(59990.0)
                            .stock(15)
                            .category("Chaquetas")
                            .imageUrl("")
                            .build(),
                    
                    Product.builder()
                            .name("Zapatillas Deportivas")
                            .description("Zapatillas deportivas cómodas para uso diario")
                            .price(39990.0)
                            .stock(40)
                            .category("Calzado")
                            .imageUrl("")
                            .build(),
                    
                    Product.builder()
                            .name("Vestido de Verano")
                            .description("Vestido ligero perfecto para el verano")
                            .price(24990.0)
                            .stock(25)
                            .category("Vestidos")
                            .imageUrl("")
                            .build(),
                    
                    Product.builder()
                            .name("Camisa Formal")
                            .description("Camisa formal de algodón para ocasiones especiales")
                            .price(19990.0)
                            .stock(35)
                            .category("Camisas")
                            .imageUrl("")
                            .build(),
                    
                    Product.builder()
                            .name("Shorts Deportivos")
                            .description("Shorts deportivos transpirables")
                            .price(14990.0)
                            .stock(45)
                            .category("Shorts")
                            .imageUrl("")
                            .build(),
                    
                    Product.builder()
                            .name("Suéter de Lana")
                            .description("Suéter cálido de lana para el invierno")
                            .price(34990.0)
                            .stock(20)
                            .category("Suéteres")
                            .imageUrl("")
                            .build()
            );
            
            productRepository.saveAll(products);
            System.out.println("Sample products loaded: " + products.size() + " products");
        }
    }
}
