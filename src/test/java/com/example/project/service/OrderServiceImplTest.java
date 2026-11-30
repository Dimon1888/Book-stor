package com.example.project.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import com.example.project.dto.order.CreateOrderRequestDto;
import com.example.project.dto.order.OrderItemResponseDto;
import com.example.project.dto.order.OrderResponseDto;
import com.example.project.dto.order.UpdateOrderStatusRequestDto;
import com.example.project.exception.EntityNotFoundException;
import com.example.project.mapper.OrderItemMapper;
import com.example.project.mapper.OrderMapper;
import com.example.project.model.Book;
import com.example.project.model.CartItem;
import com.example.project.model.Order;
import com.example.project.model.OrderItem;
import com.example.project.model.ShoppingCart;
import com.example.project.model.Status;
import com.example.project.model.User;
import com.example.project.repository.OrderItemRepository;
import com.example.project.repository.OrderRepository;
import com.example.project.repository.ShoppingCartRepository;
import com.example.project.repository.user.UserRepository;
import com.example.project.service.impl.OrderServiceImpl;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private OrderItemRepository orderItemRepository;
    @Mock
    private ShoppingCartRepository shoppingCartRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private OrderMapper orderMapper;
    @Mock
    private OrderItemMapper orderItemMapper;

    @InjectMocks
    private OrderServiceImpl orderService;

    @Test
    @DisplayName("Place order with valid data - Returns OrderResponseDto")
    void placeOrder_ValidData_ReturnsOrderResponseDto() {

        Long userId = 1L;
        CreateOrderRequestDto requestDto = new CreateOrderRequestDto();
        requestDto.setShippingAddress("Kyiv, Main st. 1");

        User user = new User();
        user.setId(userId);

        Book book = new Book();
        book.setId(1L);
        book.setTitle("Clean Code");
        book.setPrice(BigDecimal.valueOf(30.00));

        ShoppingCart shoppingCart = new ShoppingCart();
        shoppingCart.setId(1L);
        shoppingCart.setUser(user);

        CartItem cartItem = new CartItem();
        cartItem.setId(1L);
        cartItem.setBook(book);
        cartItem.setQuantity(2);
        cartItem.setShoppingCart(shoppingCart);

        Set<CartItem> cartItems = new HashSet<>();
        cartItems.add(cartItem);
        shoppingCart.setCartItems(cartItems);

        Order savedOrder = new Order();
        savedOrder.setId(10L);
        savedOrder.setUser(user);
        savedOrder.setStatus(Status.PENDING);
        savedOrder.setTotal(BigDecimal.valueOf(60.00));
        savedOrder.setShippingAddress(requestDto.getShippingAddress());

        OrderResponseDto expectedDto = new OrderResponseDto();
        expectedDto.setId(10L);
        expectedDto.setUserId(userId);
        expectedDto.setStatus(Status.PENDING);
        expectedDto.setTotal(BigDecimal.valueOf(60.00));

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(shoppingCartRepository.findByUserId(userId)).thenReturn(Optional.of(shoppingCart));
        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);
        when(orderMapper.toDto(savedOrder)).thenReturn(expectedDto);

        OrderResponseDto actualDto = orderService.placeOrder(userId, requestDto);

        assertNotNull(actualDto);
        assertEquals(expectedDto, actualDto);
        assertTrue(shoppingCart.getCartItems().isEmpty());

        verify(userRepository).findById(userId);
        verify(shoppingCartRepository).findByUserId(userId);
        verify(orderRepository).save(any(Order.class));
        verify(shoppingCartRepository).save(shoppingCart);
        verify(orderMapper).toDto(savedOrder);
        verifyNoMoreInteractions(orderRepository, shoppingCartRepository, userRepository, orderMapper);
    }

    @Test
    @DisplayName("Place order when user not found - Throws EntityNotFoundException")
    void placeOrder_UserNotFound_ThrowsEntityNotFoundException() {
        // Given
        Long nonExistentUserId = 999L;
        CreateOrderRequestDto requestDto = new CreateOrderRequestDto();
        requestDto.setShippingAddress("Kyiv, Main st. 1");

        when(userRepository.findById(nonExistentUserId)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> orderService.placeOrder(nonExistentUserId, requestDto)
        );
        assertEquals("Can't find user with id: " + nonExistentUserId, exception.getMessage());

        verify(userRepository).findById(nonExistentUserId);
        verify(shoppingCartRepository, never()).findByUserId(any());
        verify(orderRepository, never()).save(any());
    }

    @Test
    @DisplayName("Place order when shopping cart not found - Throws EntityNotFoundException")
    void placeOrder_ShoppingCartNotFound_ThrowsEntityNotFoundException() {
        // Given
        Long userId = 1L;
        CreateOrderRequestDto requestDto = new CreateOrderRequestDto();
        requestDto.setShippingAddress("Kyiv, Main st. 1");

        User user = new User();
        user.setId(userId);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(shoppingCartRepository.findByUserId(userId)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> orderService.placeOrder(userId, requestDto)
        );
        assertEquals("Can't find shopping cart for user with id: " + userId, exception.getMessage());

        verify(userRepository).findById(userId);
        verify(shoppingCartRepository).findByUserId(userId);
        verify(orderRepository, never()).save(any());
    }

    @Test
    @DisplayName("Place order when shopping cart is empty - Throws IllegalStateException")
    void placeOrder_EmptyShoppingCart_ThrowsIllegalStateException() {
        // Given
        Long userId = 1L;
        CreateOrderRequestDto requestDto = new CreateOrderRequestDto();
        requestDto.setShippingAddress("Kyiv, Main st. 1");

        User user = new User();
        user.setId(userId);

        ShoppingCart emptyCart = new ShoppingCart();
        emptyCart.setId(1L);
        emptyCart.setUser(user);
        emptyCart.setCartItems(new HashSet<>());

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(shoppingCartRepository.findByUserId(userId)).thenReturn(Optional.of(emptyCart));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> orderService.placeOrder(userId, requestDto)
        );
        assertEquals("Shopping cart is empty", exception.getMessage());

        verify(orderRepository, never()).save(any());
        verify(shoppingCartRepository, never()).save(any());
    }

    @Test
    @DisplayName("Get order history - Returns list of OrderResponseDto")
    void getOrderHistory_ValidUserId_ReturnsOrderResponseDtoList() {
        // Given
        Long userId = 1L;
        Pageable pageable = PageRequest.of(0, 10);

        Order order = new Order(); // <--- Оце оголошення часто забувають додати
        order.setId(1L);

        List<Order> orders = List.of(order);

        OrderResponseDto orderDto = new OrderResponseDto();
        orderDto.setId(1L);

        when(orderRepository.findAllByUserId(userId, pageable)).thenReturn(orders);
        when(orderMapper.toDto(order)).thenReturn(orderDto);

        List<OrderResponseDto> result = orderService.getOrderHistory(userId, pageable);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(orderDto, result.get(0));

        verify(orderRepository).findAllByUserId(userId, pageable);
        verify(orderMapper).toDto(order);
    }

    @Test
    @DisplayName("Get order items by order ID - Returns list of OrderItemResponseDto")
    void getOrderItemsByOrderId_ValidIds_ReturnsOrderItemResponseDtoList() {
        Long userId = 1L;
        Long orderId = 10L;

        OrderItem orderItem = new OrderItem();
        orderItem.setId(100L);

        Order order = new Order();
        order.setId(orderId);
        order.setOrderItems(Set.of(orderItem));

        OrderItemResponseDto itemDto = new OrderItemResponseDto();
        itemDto.setId(100L);

        when(orderRepository.findByIdAndUserId(orderId, userId)).thenReturn(Optional.of(order));
        when(orderItemMapper.toDto(orderItem)).thenReturn(itemDto);

        List<OrderItemResponseDto> result = orderService.getOrderItemsByOrderId(userId, orderId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(itemDto, result.get(0));

        verify(orderRepository).findByIdAndUserId(orderId, userId);
        verify(orderItemMapper).toDto(orderItem);
    }

    @Test
    @DisplayName("Get order items when order not found - Throws EntityNotFoundException")
    void getOrderItemsByOrderId_OrderNotFound_ThrowsEntityNotFoundException() {
        // Given
        Long userId = 1L;
        Long invalidOrderId = 999L;

        when(orderRepository.findByIdAndUserId(invalidOrderId, userId)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> orderService.getOrderItemsByOrderId(userId, invalidOrderId)
        );
        assertEquals(
                "Can't find order with id: " + invalidOrderId + " for user: " + userId,
                exception.getMessage()
        );

        verify(orderRepository).findByIdAndUserId(invalidOrderId, userId);
        verifyNoMoreInteractions(orderItemMapper);
    }

    @Test
    @DisplayName("Get specific order item by IDs - Returns OrderItemResponseDto")
    void getOrderItemByOrderIdAndItemId_ValidIds_ReturnsOrderItemResponseDto() {
        // Given
        Long userId = 1L;
        Long orderId = 10L;
        Long itemId = 100L;

        OrderItem orderItem = new OrderItem();
        orderItem.setId(itemId);

        OrderItemResponseDto expectedDto = new OrderItemResponseDto();
        expectedDto.setId(itemId);

        when(orderItemRepository.findByIdAndOrderIdAndOrderUserId(itemId, orderId, userId))
                .thenReturn(Optional.of(orderItem));
        when(orderItemMapper.toDto(orderItem)).thenReturn(expectedDto);

        OrderItemResponseDto actualDto =
                orderService.getOrderItemByOrderIdAndItemId(userId, orderId, itemId);

        assertNotNull(actualDto);
        assertEquals(expectedDto, actualDto);

        verify(orderItemRepository).findByIdAndOrderIdAndOrderUserId(itemId, orderId, userId);
        verify(orderItemMapper).toDto(orderItem);
    }

    @Test
    @DisplayName("Get specific order item when item not found - Throws EntityNotFoundException")
    void getOrderItemByOrderIdAndItemId_ItemNotFound_ThrowsEntityNotFoundException() {
        // Given
        Long userId = 1L;
        Long orderId = 10L;
        Long invalidItemId = 999L;

        when(orderItemRepository.findByIdAndOrderIdAndOrderUserId(invalidItemId, orderId, userId))
                .thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> orderService.getOrderItemByOrderIdAndItemId(userId, orderId, invalidItemId)
        );
        assertEquals(
                "Can't find order item with id: " + invalidItemId
                        + " for order: " + orderId + " and user: " + userId,
                exception.getMessage()
        );

        verify(orderItemRepository).findByIdAndOrderIdAndOrderUserId(invalidItemId, orderId, userId);
        verifyNoMoreInteractions(orderItemMapper);
    }

    @Test
    @DisplayName("Update order status with valid order ID - Returns updated OrderResponseDto")
    void updateOrderStatus_ValidOrderId_ReturnsUpdatedOrderResponseDto() {
        Long orderId = 10L;
        UpdateOrderStatusRequestDto requestDto = new UpdateOrderStatusRequestDto();
        requestDto.setStatus(Status.DELIVERED);

        Order order = new Order();
        order.setId(orderId);
        order.setStatus(Status.PENDING);

        Order updatedOrder = new Order();
        updatedOrder.setId(orderId);
        updatedOrder.setStatus(Status.DELIVERED);

        OrderResponseDto expectedDto = new OrderResponseDto();
        expectedDto.setId(orderId);
        expectedDto.setStatus(Status.DELIVERED);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(orderRepository.save(order)).thenReturn(updatedOrder);
        when(orderMapper.toDto(updatedOrder)).thenReturn(expectedDto);

        OrderResponseDto actualDto = orderService.updateOrderStatus(orderId, requestDto);

        assertNotNull(actualDto);
        assertEquals(Status.DELIVERED, order.getStatus());
        assertEquals(expectedDto, actualDto);

        verify(orderRepository).findById(orderId);
        verify(orderRepository).save(order);
        verify(orderMapper).toDto(updatedOrder);
    }

    @Test
    @DisplayName("Update order status when order not found - Throws EntityNotFoundException")
    void updateOrderStatus_OrderNotFound_ThrowsEntityNotFoundException() {
        // Given
        Long invalidOrderId = 999L;
        UpdateOrderStatusRequestDto requestDto = new UpdateOrderStatusRequestDto();
        requestDto.setStatus(Status.DELIVERED);

        when(orderRepository.findById(invalidOrderId)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> orderService.updateOrderStatus(invalidOrderId, requestDto)
        );
        assertEquals("Can't find order with id: " + invalidOrderId, exception.getMessage());

        verify(orderRepository).findById(invalidOrderId);
        verify(orderRepository, never()).save(any());
        verifyNoMoreInteractions(orderMapper);
    }
}
