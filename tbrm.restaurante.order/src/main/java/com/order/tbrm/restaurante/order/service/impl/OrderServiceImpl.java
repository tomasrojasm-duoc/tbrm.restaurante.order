package com.order.tbrm.restaurante.order.service.impl;

import com.order.tbrm.restaurante.order.dto.*;
import com.order.tbrm.restaurante.order.model.OrderDetail;
import com.order.tbrm.restaurante.order.model.Order;
import com.order.tbrm.restaurante.order.repository.RestaurantOrderRepository;
import com.order.tbrm.restaurante.order.service.OrderService;
import com.order.tbrm.restaurante.order.service.apis.DinerClient;
import com.order.tbrm.restaurante.order.service.apis.MenuClient;
import com.order.tbrm.restaurante.order.service.apis.TableClient;
import com.order.tbrm.restaurante.order.service.apis.WaiterClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Log4j2
public class OrderServiceImpl implements OrderService {

    private final RestaurantOrderRepository repository;
    private final DinerClient dinerClient;
    private final TableClient tableClient;
    private final WaiterClient waiterClient;
    private final MenuClient menuClient;

    private OrderDetailResponseDto detailToDto(OrderDetail detail) {
        return new OrderDetailResponseDto(
                detail.getId(),
                detail.getMenuItemId(),
                detail.getQuantity(),
                detail.getUnitPrice(),
                detail.getSubtotal()
        );
    }

    private OrderResponseDto toDto(Order entity) {
        List<OrderDetailResponseDto> detailDtos = entity.getDetails()
                .stream()
                .map(this::detailToDto)
                .toList();

        return new OrderResponseDto(
                entity.getId(),
                entity.getDinerId(),
                entity.getTableId(),
                entity.getWaiterId(),
                entity.getDate(),
                entity.getStatus(),
                entity.getTotal(),
                detailDtos
        );
    }

    @Override
    public List<OrderResponseDto> findAll() {
        return repository.findAll().stream().map(this::toDto).toList();
    }

    @Override
    public OrderResponseDto findById(Long id) {
        return repository.findById(id).map(this::toDto).orElse(null);
    }

    @Override
    public List<OrderResponseDto> findByDinerId(Long dinerId) {
        if (dinerClient.findById(dinerId) == null) {
            log.warn("Diner not found with id {}", dinerId);
            return null;
        }

        return repository.findByDinerId(dinerId).stream().map(this::toDto).toList();
    }

    @Override
    public List<OrderResponseDto> findByTableId(Long tableId) {
        if (tableClient.findById(tableId) == null) {
            log.warn("Table not found with id {}", tableId);
            return null;
        }

        return repository.findByTableId(tableId).stream().map(this::toDto).toList();
    }

    @Override
    public List<OrderResponseDto> findByWaiterId(Long waiterId) {
        if (waiterClient.findById(waiterId) == null) {
            log.warn("Waiter not found with id {}", waiterId);
            return null;
        }

        return repository.findByWaiterId(waiterId).stream().map(this::toDto).toList();
    }

    @Override
    public List<OrderResponseDto> findByStatus(String status) {
        return repository.findByStatus(status).stream().map(this::toDto).toList();
    }

    @Override
    public List<OrderResponseDto> findByDate(String date) {
        return repository.findByDate(date).stream().map(this::toDto).toList();
    }

    @Override
    public OrderResponseDto create(OrderRequestDto dto) {
        if (dinerClient.findById(dto.getDinerId()) == null) {
            log.warn("Diner not found with id {}", dto.getDinerId());
            return null;
        }

        if (tableClient.findById(dto.getTableId()) == null) {
            log.warn("Table not found with id {}", dto.getTableId());
            return null;
        }

        if (waiterClient.findById(dto.getWaiterId()) == null) {
            log.warn("Waiter not found with id {}", dto.getWaiterId());
            return null;
        }

        Order order = new Order();
        order.setId(dto.getId());
        order.setDinerId(dto.getDinerId());
        order.setTableId(dto.getTableId());
        order.setWaiterId(dto.getWaiterId());
        order.setDate(dto.getDate());
        order.setStatus(dto.getStatus() == null ? "CREATED" : dto.getStatus());

        List<OrderDetail> details = new ArrayList<>();
        Integer total = 0;

        for (OrderDetailRequestDto detailDto : dto.getDetails()) {
            MenuItemResponseDto menuItem = menuClient.findById(detailDto.getMenuItemId());

            if (menuItem == null) {
                log.warn("Menu item not found with id {}", detailDto.getMenuItemId());
                return null;
            }

            if (!"AVAILABLE".equalsIgnoreCase(menuItem.getStatus())) {
                log.warn("Menu item not available with id {}", detailDto.getMenuItemId());
                return null;
            }

            Integer unitPrice = menuItem.getPrice();
            Integer subtotal = unitPrice * detailDto.getQuantity();

            OrderDetail detail = new OrderDetail();
            detail.setMenuItemId(detailDto.getMenuItemId());
            detail.setQuantity(detailDto.getQuantity());
            detail.setUnitPrice(unitPrice);
            detail.setSubtotal(subtotal);
            detail.setOrder(order);

            details.add(detail);
            total += subtotal;
        }

        order.setDetails(details);
        order.setTotal(total);

        return toDto(repository.save(order));
    }

    @Override
    public OrderResponseDto updateStatus(Long id, String status) {
        Order order = repository.findById(id).orElse(null);

        if (order == null) {
            return null;
        }

        order.setStatus(status);

        return toDto(repository.save(order));
    }

    @Override
    public boolean delete(Long id) {
        if (findById(id) == null) {
            return false;
        }

        repository.deleteById(id);
        return true;
    }
}