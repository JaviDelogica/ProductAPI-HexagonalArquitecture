package com.example.productAPI.application.service;

import com.example.productAPI.application.port.repository.AddressRepositoryPort;
import com.example.productAPI.application.port.repository.CustomerRepositoryPort;
import com.example.productAPI.application.port.repository.OrderRepositoryPort;
import com.example.productAPI.application.port.repository.ProductRepositoryPort;
import com.example.productAPI.domain.exception.*;
import com.example.productAPI.domain.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

	@Mock
	OrderRepositoryPort orderRepositoryPort;
	@Mock
	CustomerRepositoryPort customerRepositoryPort;
	@Mock
	AddressRepositoryPort addressRepositoryPort;
	@Mock
	ProductRepositoryPort productRepositoryPort;

	@InjectMocks
	OrderService orderService;

	Customer customer;
	Address address;
	Product product;

	@BeforeEach
	void setup() {
		customer = new Customer();
		customer.setId(1L);
		customer.setAddresses(new ArrayList<>());

		address = new Address();
		address.setId(2L);

		product = new Product();
		product.setId(3L);
		product.setPrice(BigDecimal.valueOf(5));
		product.setStock(10);
		product.setActive(true);
	}

	// --- CREATE ORDER TESTS ---

	@Test
	void createOrder_whenCustomerNotFound_thenThrow() {
		Order order = new Order();
		order.setCustomerId(9L);
		when(customerRepositoryPort.findCustomerById(9L)).thenReturn(Optional.empty());
		assertThrows(CustomerNotFoundException.class, () -> orderService.createOrder(order));
	}

	@Test
	void createOrder_whenAddressNotFound_thenThrow() {
		Order order = new Order();
		order.setCustomerId(1L);
		order.setAddressId(99L);
		order.setItems(List.of(new OrderItem()));
		when(customerRepositoryPort.findCustomerById(1L)).thenReturn(Optional.of(customer));
		when(addressRepositoryPort.findAddressById(99L)).thenReturn(Optional.empty());
		assertThrows(AddressNotFoundException.class, () -> orderService.createOrder(order));
	}

	@Test
	void createOrder_whenAddressNotInCustomer_thenThrow() {
		Order order = new Order();
		order.setCustomerId(1L);
		order.setAddressId(2L);
		order.setItems(List.of(new OrderItem()));
		when(customerRepositoryPort.findCustomerById(1L)).thenReturn(Optional.of(customer));
		when(addressRepositoryPort.findAddressById(2L)).thenReturn(Optional.of(address));
		assertThrows(AddressNotFoundException.class, () -> orderService.createOrder(order));
	}

	@Test
	void createOrder_whenEmptyItems_thenThrow() {
		customer.getAddresses().add(address);
		Order order = new Order();
		order.setCustomerId(1L);
		order.setAddressId(2L);
		order.setItems(Collections.emptyList());
		when(customerRepositoryPort.findCustomerById(1L)).thenReturn(Optional.of(customer));
		when(addressRepositoryPort.findAddressById(2L)).thenReturn(Optional.of(address));
		assertThrows(InsuficientStockException.class, () -> orderService.createOrder(order));
	}

	@Test
	void createOrder_whenProductNotFound_thenThrow() {
		customer.getAddresses().add(address);
		Order order = new Order();
		order.setCustomerId(1L);
		order.setAddressId(2L);
		OrderItem item = new OrderItem();
		item.setProductId(99L);
		item.setQuantity(1);
		order.setItems(List.of(item));

		when(customerRepositoryPort.findCustomerById(1L)).thenReturn(Optional.of(customer));
		when(addressRepositoryPort.findAddressById(2L)).thenReturn(Optional.of(address));
		when(productRepositoryPort.findProductById(99L)).thenReturn(Optional.empty());

		assertThrows(ProductNotFoundException.class, () -> orderService.createOrder(order));
	}

	@Test
	void createOrder_whenInsufficientStock_thenThrow() {
		customer.getAddresses().add(address);
		Order order = new Order();
		order.setCustomerId(1L);
		order.setAddressId(2L);
		OrderItem item = new OrderItem();
		item.setProductId(3L);
		item.setQuantity(20);
		order.setItems(List.of(item));

		when(customerRepositoryPort.findCustomerById(1L)).thenReturn(Optional.of(customer));
		when(addressRepositoryPort.findAddressById(2L)).thenReturn(Optional.of(address));
		when(productRepositoryPort.findProductById(3L)).thenReturn(Optional.of(product));

		assertThrows(InsuficientStockException.class, () -> orderService.createOrder(order));
	}

	@Test
	void createOrder_whenProductInactive_thenThrow() {
		customer.getAddresses().add(address);
		product.setActive(false);
		Order order = new Order();
		order.setCustomerId(1L);
		order.setAddressId(2L);
		OrderItem item = new OrderItem();
		item.setProductId(3L);
		item.setQuantity(1);
		order.setItems(List.of(item));

		when(customerRepositoryPort.findCustomerById(1L)).thenReturn(Optional.of(customer));
		when(addressRepositoryPort.findAddressById(2L)).thenReturn(Optional.of(address));
		when(productRepositoryPort.findProductById(3L)).thenReturn(Optional.of(product));

		assertThrows(ProductNotFoundException.class, () -> orderService.createOrder(order));
	}

	@Test
	void createOrder_success_updatesStock_andCreatesOrder() {
		customer.getAddresses().add(address);
		Order order = new Order();
		order.setCustomerId(1L);
		order.setAddressId(2L);
		OrderItem item = new OrderItem();
		item.setProductId(3L);
		item.setQuantity(2);
		order.setItems(List.of(item));

		when(customerRepositoryPort.findCustomerById(1L)).thenReturn(Optional.of(customer));
		when(addressRepositoryPort.findAddressById(2L)).thenReturn(Optional.of(address));
		when(productRepositoryPort.findProductById(3L)).thenReturn(Optional.of(product));
		when(productRepositoryPort.updateProduct(any())).thenAnswer(i -> i.getArgument(0));
		when(orderRepositoryPort.createOrder(any())).thenAnswer(i -> i.getArgument(0));

		Order result = orderService.createOrder(order);
		assertNotNull(result);
		assertEquals(OrderStatus.CREATED, result.getStatus());
		verify(productRepositoryPort).updateProduct(any());
		verify(orderRepositoryPort).createOrder(any());
	}

	// --- FIND ALL ORDERS (FULL BRANCH COVERAGE) ---
	@Test
	void findAllOrders_whenAllParamsNull_thenCallsFindAll() {
		when(orderRepositoryPort.findAll()).thenReturn(List.of(new Order()));
		List<Order> result = orderService.findAllOrders(null, null, null, null);
		assertEquals(1, result.size());
		verify(orderRepositoryPort).findAll();
	}

	@Test
	void findAllOrders_whenOnlyCustomerIdNotNull_thenCallsFindByFilters() {
		when(orderRepositoryPort.findOrdersByFilters(any(), any(), any(), any()))
				.thenReturn(List.of(new Order()));
		List<Order> result = orderService.findAllOrders(1L, null, null, null);
		assertEquals(1, result.size());
		verify(orderRepositoryPort).findOrdersByFilters(eq(1L), isNull(), isNull(), isNull());
	}

	@Test
	void findAllOrders_whenOnlyFromDateNotNull_thenCallsFindByFilters() {
		LocalDateTime now = LocalDateTime.now();
		when(orderRepositoryPort.findOrdersByFilters(any(), any(), any(), any()))
				.thenReturn(List.of(new Order()));
		List<Order> result = orderService.findAllOrders(null, now, null, null);
		assertEquals(1, result.size());
		verify(orderRepositoryPort).findOrdersByFilters(isNull(), eq(now), isNull(), isNull());
	}

	@Test
	void findAllOrders_whenOnlyToDateNotNull_thenCallsFindByFilters() {
		LocalDateTime now = LocalDateTime.now();
		when(orderRepositoryPort.findOrdersByFilters(any(), any(), any(), any()))
				.thenReturn(List.of(new Order()));
		List<Order> result = orderService.findAllOrders(null, null, now, null);
		assertEquals(1, result.size());
		verify(orderRepositoryPort).findOrdersByFilters(isNull(), isNull(), eq(now), isNull());
	}

	@Test
	void findAllOrders_whenOnlyStatusNotNull_thenCallsFindByFilters() {
		when(orderRepositoryPort.findOrdersByFilters(any(), any(), any(), any()))
				.thenReturn(List.of(new Order()));
		List<Order> result = orderService.findAllOrders(null, null, null, OrderStatus.CREATED);
		assertEquals(1, result.size());
		verify(orderRepositoryPort).findOrdersByFilters(isNull(), isNull(), isNull(), eq(OrderStatus.CREATED));
	}

	// --- FIND ORDER BY ID ---
	@Test
	void findOrderById_whenFound_thenReturnOrder() {
		Order o = new Order();
		o.setId(1L);
		when(orderRepositoryPort.findOrderById(1L)).thenReturn(Optional.of(o));
		Order result = orderService.findOrderById(1L);
		assertEquals(o, result);
	}

	@Test
	void findOrderById_whenNotFound_thenThrow() {
		when(orderRepositoryPort.findOrderById(1L)).thenReturn(Optional.empty());
		assertThrows(OrderNotFoundException.class, () -> orderService.findOrderById(1L));
	}

	// --- UPDATE ORDER STATUS (FULL BRANCH COVERAGE) ---
	@Test
	void updateOrderStatus_whenOrderNotFound_thenThrow() {
		when(orderRepositoryPort.findOrderById(10L)).thenReturn(Optional.empty());
		assertThrows(OrderNotFoundException.class, () -> orderService.updateOrderStatus(10L, OrderStatus.PAID));
	}

	@Test
	void updateOrderStatus_whenOrderAlreadyEnded_thenThrow() {
		Order o = new Order();
		o.setId(1L);
		o.setStatus(OrderStatus.SHIPPED);
		when(orderRepositoryPort.findOrderById(1L)).thenReturn(Optional.of(o));
		assertThrows(UpdateOrderException.class, () -> orderService.updateOrderStatus(1L, OrderStatus.CANCELLED));
	}

	@Test
	void updateOrderStatus_whenOrderAlreadyCancelled_thenThrow() {
		Order o = new Order();
		o.setId(2L);
		o.setStatus(OrderStatus.CANCELLED);
		when(orderRepositoryPort.findOrderById(2L)).thenReturn(Optional.of(o));
		assertThrows(UpdateOrderException.class, () -> orderService.updateOrderStatus(2L, OrderStatus.PAID));
	}

	@Test
	void updateOrderStatus_whenTransitionInvalid_thenThrow() {
		Order o = new Order();
		o.setId(1L);
		o.setStatus(OrderStatus.CREATED);
		when(orderRepositoryPort.findOrderById(1L)).thenReturn(Optional.of(o));
		assertThrows(UpdateOrderException.class, () -> orderService.updateOrderStatus(1L, OrderStatus.SHIPPED));
	}

	@Test
	void updateOrderStatus_whenCancelWithNullItems_thenUpdateStatusWithoutStockUpdate() {
		Order o = new Order();
		o.setId(3L);
		o.setStatus(OrderStatus.CREATED);
		o.setItems(null);
		when(orderRepositoryPort.findOrderById(3L)).thenReturn(Optional.of(o));
		when(orderRepositoryPort.updateOrder(any())).thenAnswer(i -> i.getArgument(0));

		Order result = orderService.updateOrderStatus(3L, OrderStatus.CANCELLED);

		assertEquals(OrderStatus.CANCELLED, result.getStatus());
		verify(productRepositoryPort, never()).updateProduct(any());
		verify(orderRepositoryPort).updateOrder(any());
	}

	@Test
	void updateOrderStatus_whenCancel_thenRestoreStock() {
		Order o = new Order();
		o.setId(1L);
		o.setStatus(OrderStatus.CREATED);
		OrderItem item = new OrderItem();
		item.setProductId(3L);
		item.setQuantity(3);
		o.setItems(List.of(item));

		Product p = new Product();
		p.setId(3L);
		p.setStock(5);

		when(orderRepositoryPort.findOrderById(1L)).thenReturn(Optional.of(o));
		when(productRepositoryPort.findProductById(3L)).thenReturn(Optional.of(p));
		when(productRepositoryPort.updateProduct(any())).thenAnswer(i -> i.getArgument(0));
		when(orderRepositoryPort.updateOrder(any())).thenAnswer(i -> i.getArgument(0));

		Order result = orderService.updateOrderStatus(1L, OrderStatus.CANCELLED);
		assertEquals(OrderStatus.CANCELLED, result.getStatus());
		verify(productRepositoryPort).updateProduct(any());
	}

	@Test
	void updateOrderStatus_whenCancel_andProductMissing_thenThrow() {
		Order order = new Order();
		order.setId(77L);
		order.setStatus(OrderStatus.CREATED);
		OrderItem oi = new OrderItem();
		oi.setProductId(999L);
		oi.setQuantity(2);
		order.setItems(List.of(oi));

		when(orderRepositoryPort.findOrderById(77L)).thenReturn(Optional.of(order));
		when(productRepositoryPort.findProductById(999L)).thenReturn(Optional.empty());

		assertThrows(ProductNotFoundException.class, () ->
				orderService.updateOrderStatus(77L, OrderStatus.CANCELLED));

		verify(productRepositoryPort, never()).updateProduct(any());
		verify(orderRepositoryPort, never()).updateOrder(any());
	}

	@Test
	void updateOrderStatus_whenValidTransition_thenUpdateStatus() {
		Order o = new Order();
		o.setId(1L);
		o.setStatus(OrderStatus.CREATED);
		when(orderRepositoryPort.findOrderById(1L)).thenReturn(Optional.of(o));
		when(orderRepositoryPort.updateOrder(any())).thenAnswer(i -> i.getArgument(0));

		Order updated = orderService.updateOrderStatus(1L, OrderStatus.PAID);
		assertEquals(OrderStatus.PAID, updated.getStatus());
		verify(orderRepositoryPort).updateOrder(any());
	}
}
