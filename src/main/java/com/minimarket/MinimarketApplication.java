package com.minimarket;

import com.minimarket.entity.*;
import com.minimarket.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.*;

@SpringBootApplication
public class MinimarketApplication {

	public static void main(String[] args) {
		SpringApplication.run(MinimarketApplication.class, args);
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	CommandLineRunner initDatabase(
			UsuarioRepository usuarioRepo, 
			RolRepository rolRepo, 
			CategoriaRepository catRepo, 
			ProductoRepository prodRepo, 
			CarritoRepository carritoRepo, 
			InventarioRepository invRepo, 
			PasswordEncoder passwordEncoder) {
		return args -> {
			// 1. Crear Roles
			Rol adminRole = new Rol(); adminRole.setNombre("ROLE_ADMIN");
			Rol userRole = new Rol(); userRole.setNombre("ROLE_USER");
			rolRepo.save(adminRole);
			rolRepo.save(userRole);

			// 2. Crear Usuarios
			if (usuarioRepo.findByUsername("admin").isEmpty()) {
				Usuario admin = new Usuario();
				admin.setUsername("admin");
				admin.setPassword(passwordEncoder.encode("admin123"));
				admin.setRoles(Set.of(adminRole));
				usuarioRepo.save(admin);
				System.out.println("User created: admin / admin123");
			}

			if (usuarioRepo.findByUsername("cliente1").isEmpty()) {
				Usuario cliente = new Usuario();
				cliente.setUsername("cliente1");
				cliente.setPassword(passwordEncoder.encode("cliente123"));
				cliente.setRoles(Set.of(userRole));
				usuarioRepo.save(cliente);
				System.out.println("User created: cliente1 / cliente123");
			}

			// 3. Crear Categorías
			if (catRepo.count() == 0) {
				Categoria cat1 = new Categoria(); cat1.setNombre("Bebidas");
				Categoria cat2 = new Categoria(); cat2.setNombre("Snacks");
				catRepo.save(cat1);
				catRepo.save(cat2);
			}

			// 4. Crear Productos
			if (prodRepo.count() == 0) {
				Categoria catBebidas = catRepo.findAll().get(0);
				Categoria catSnacks = catRepo.findAll().get(1);

				Producto p1 = new Producto();
				p1.setNombre("Coca Cola"); p1.setPrecio(1.50); p1.setStock(100); p1.setCategoria(catBebidas);
				prodRepo.save(p1);

				Producto p2 = new Producto();
				p2.setNombre("Papas Fritas"); p2.setPrecio(1.00); p2.setStock(50); p2.setCategoria(catSnacks);
				prodRepo.save(p2);
			}

			// 5. Crear Carrito de prueba
			if (carritoRepo.count() == 0) {
				Usuario cliente = usuarioRepo.findByUsername("cliente1").orElseThrow();
				Producto prod = prodRepo.findAll().get(0);
				
				Carrito c = new Carrito();
				c.setUsuario(cliente);
				c.setProducto(prod);
				c.setCantidad(2);
				carritoRepo.save(c);
			}

			// 6. Crear Movimientos de Inventario
			if (invRepo.count() == 0) {
				List<Producto> prods = prodRepo.findAll();
				for (Producto p : prods) {
					Inventario inv = new Inventario();
					inv.setProducto(p);
					inv.setCantidad(p.getStock());
					inv.setTipoMovimiento("ENTRADA");
					inv.setFechaMovimiento(new Date());
					invRepo.save(inv);
				}
			}
			System.out.println(">>> Base de datos de prueba poblada exitosamente <<<");
		};
	}
}
