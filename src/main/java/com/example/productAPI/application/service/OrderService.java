package com.example.productAPI.application.service;

import com.example.productAPI.application.port.repository.AddressRepositoryPort;
import com.example.productAPI.application.port.repository.CustomerRepositoryPort;
import com.example.productAPI.application.port.repository.OrderRepositoryPort;
import com.example.productAPI.application.port.repository.ProductRepositoryPort;
import com.example.productAPI.application.port.usecase.OrderUsecase;
import com.example.productAPI.domain.exception.*;
import com.example.productAPI.domain.model.*;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Service
public class OrderService implements OrderUsecase {

	private final OrderRepositoryPort orderRepositoryPort;
	private final CustomerRepositoryPort customerRepositoryPort;
	private final AddressRepositoryPort addressRepositoryPort;
	private final ProductRepositoryPort productRepositoryPort;

	private final static Map<OrderStatus, Set<OrderStatus>> VALID_TRANSITIONS = Map.of(
			OrderStatus.CREATED, Set.of(OrderStatus.PAID, OrderStatus.CANCELLED),
			OrderStatus.PAID, Set.of(OrderStatus.SHIPPED, OrderStatus.CANCELLED)
	);

	public OrderService(OrderRepositoryPort orderRepositoryPort, CustomerRepositoryPort customerRepositoryPort, AddressRepositoryPort addressRepositoryPort, ProductRepositoryPort productRepositoryPort) {
		this.orderRepositoryPort = orderRepositoryPort;
		this.customerRepositoryPort = customerRepositoryPort;
		this.addressRepositoryPort = addressRepositoryPort;
		this.productRepositoryPort = productRepositoryPort;
	}

	@Transactional
	@Override
	public Order createOrder(Order order) {
		log.debug("Creating order for customer ID: {}", order.getCustomerId());
		Long customerId = order.getCustomerId();
		Long addressId = order.getAddressId();
		BigDecimal total = BigDecimal.ZERO;
		Customer customer = customerRepositoryPort.findCustomerById(customerId)
				.orElseThrow(() -> new CustomerNotFoundException(
								"/api/orders",
								"The customer ["+customerId+"] not found ",
								Map.of("field", "ID: " + customerId, "message", "Must to be registered")
						));
		Address address = addressRepositoryPort.findAddressById(addressId)
				.orElseThrow(() -> new AddressNotFoundException(
						"/api/orders/",
						"The address ["+addressId+"] not found",
						Map.of("field", "ID: " + addressId,
								"message", "The address must to be registered")
				));
		log.debug("Validating address ID: {} for customer ID: {}", addressId, customerId);
		if (!customer.getAddresses().contains(address)) {
			log.error("Address ID: {} does not belong to Customer ID: {}", addressId, customerId);
			throw new AddressNotFoundException(
					"/api/orders/",
					"The address ["+addressId+"] not found in the Customer's addresses list",
					Map.of("field", "ID: " + addressId,
							"message", "The customer must have registered the address")
			);
		}

		if (order.getItems().isEmpty()) {
			log.error("Order creation failed: No items in the order for Customer ID: {}", customerId);
			throw new InsuficientStockException(
					"/api/orders/",
					"The list of items product is empty",
					Map.of("message", "Orders cannot be created without products."
					));
		}

		for (OrderItem oi : order.getItems()) {
			Long productId = oi.getProductId();
			log.debug("Validating product ID: {} for order", productId);
			Product product = productRepositoryPort.findProductById(productId)
					.orElseThrow(() -> new ProductNotFoundException(
							"/api/orders/",
							"The product ["+productId+"] not found ",
							Map.of("field", "ID: " + productId, "message", "Must to be registered")
					));
			if (product.getStock() < oi.getQuantity()) {
				log.error("Insufficient stock for product ID: {}. Available: {}, Requested: {}", productId, product.getStock(), oi.getQuantity());
				throw new InsuficientStockException(
						"/api/orders/",
						"The product ["+productId+"] has not enough stock to send",
						Map.of("stock", product.getStock().toString(),
								"quantityOrder", oi.getQuantity().toString(),
								"message", "The selected quantity is greater than the available stock of the product."
						)
				);
			}
			if (!product.isActive()) {
				log.error("Product ID: {} is not active", productId);
				throw new ProductNotFoundException(
						"/api/orders/",
						"The product ["+productId+"] is not active",
						Map.of("field", "ID: " + productId,
								"message", "The product " + productId + "is not available")
				);
			}

			oi.setUnitPrice(product.getPrice());
			total = total.add(product.getPrice().multiply(BigDecimal.valueOf(oi.getQuantity())));

			product.setStock(product.getStock() - oi.getQuantity());
			productRepositoryPort.updateProduct(product);
			log.info("Product ID: {} stock updated. New stock: {}", productId, product.getStock());
		}

		order.setOrderDate(LocalDateTime.now());
		order.setStatus(OrderStatus.CREATED);
		order.setTotal(total);
		log.info("Order created successfully for Customer ID: {} with total amount: {}", customerId, total);
		return orderRepositoryPort.createOrder(order);
	}

	@Override
	public List<Order> findAllOrders(Long customerId, LocalDateTime fromDate, LocalDateTime toDate, OrderStatus status) {
		log.debug("Finding orders with filters - Customer ID: {}, From Date: {}, To Date: {}, Status: {}", customerId, fromDate, toDate, status);
		if (customerId == null && fromDate == null && toDate == null && status == null) {
			log.info("No filters provided. Retrieving all orders.");
			return orderRepositoryPort.findAll();
		}
		log.info("Retrieving orders with provided filters. CustomerId: {}, From Date: {}, To Date: {}, Status: {}", customerId, fromDate, toDate, status);
		return orderRepositoryPort.findOrdersByFilters(customerId, fromDate, toDate, status);
	}

	@Override
	public Order findOrderById(Long id) {
		log.info("Finding order by ID: {}", id);
		return orderRepositoryPort.findOrderById(id)
				.orElseThrow(() -> new OrderNotFoundException(
						"/api/orders/" + id,
						"The order ["+id+"] not found ",
						Map.of("field", "ID: " + id, "message", "Must to be registered")
				));
	}

	@Transactional
	@Override
	public Order updateOrderStatus(Long id, OrderStatus newStatus) {
		log.debug("Updating order ID: {} to new status: {}", id, newStatus);
		Order order = orderRepositoryPort.findOrderById(id)
				.orElseThrow(() -> new OrderNotFoundException(
						"/api/orders/" + id + "/status?status=" + newStatus.toString(),
						"The order ["+id+"] not found ",
						Map.of("field", "ID: " + id, "message", "Must to be registered")
				));
		OrderStatus actualStatus = order.getStatus();
		log.debug("Current status of Order ID: {} is {}", id, actualStatus);
		if (actualStatus == OrderStatus.SHIPPED || actualStatus == OrderStatus.CANCELLED) {
			log.error("Order ID: {} has ended status: {}. No further updates allowed.", id, actualStatus);
			throw new UpdateOrderException(
					"/api/orders/" + id + "/status?status=" + newStatus.toString(),
					"The order ["+id+"] has an ended status",
					Map.of("field", "ID: " + id,
							"Actual STATUS" ,order.getStatus().toString(),
							"message", "The order has been completed. The state is NOT MODIFIED")
			);
		}
			log.debug("Validating status transition for Order ID: {} from {} to {}", id, actualStatus, newStatus);
		if (!VALID_TRANSITIONS.get(actualStatus).contains(newStatus)) {
			log.error("Invalid status transition for Order ID: {} from {} to {}", id, actualStatus, newStatus);
			throw new UpdateOrderException(
					"/api/orders/" + id + "/status?status=" + newStatus.toString(),
					"The transition in order ["+id+"] is not valid",
					Map.of("field", "ID: " + id,
							"Actual STATUS" ,order.getStatus().toString(),
							"Transition STATUS", newStatus.toString(),
							"message", "The order must to have a valid transition")
			);
		}

		if (newStatus == OrderStatus.CANCELLED && order.getItems() != null) {
			log.info("Restocking products for cancelled Order ID: {}", id);
			updateProductsStock(order);
		}
		order.setStatus(newStatus);
		log.info("Order ID: {} status updated to {}", id, newStatus);
		return orderRepositoryPort.updateOrder(order);
	}

	private void updateProductsStock(Order order) {
		log.debug("Restocking products for Order ID: {}", order.getId());
		for (OrderItem oi : order.getItems()) {
			Product product = productRepositoryPort.findProductById(oi.getProductId())
					.orElseThrow(() -> new ProductNotFoundException(
							"/api/orders/" + order.getId() + "/status/status=" + OrderStatus.CANCELLED,
							"The product ["+oi.getProductId()+"] not found ",
							Map.of("field", "ID: " + oi.getProductId(), "message", "Must to be registered")
					));
			product.setStock(product.getStock() + oi.getQuantity());
			productRepositoryPort.updateProduct(product);
			log.info("Product ID: {} restocked. New stock: {}", product.getId(), product.getStock());
		}
	}

}
