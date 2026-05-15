package com.order.tbrm.restaurante.order.controller;

import com.order.tbrm.restaurante.order.dto.OrderRequestDto;
import com.order.tbrm.restaurante.order.dto.OrderResponseDto;
import com.order.tbrm.restaurante.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService service;

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponseDto> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping
    public ResponseEntity<List<OrderResponseDto>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/by-diner/{dinerId}")
    public ResponseEntity<List<OrderResponseDto>> findByDinerId(@PathVariable Long dinerId) {
        return ResponseEntity.ok(service.findByDinerId(dinerId));
    }

    @GetMapping("/by-table/{tableId}")
    public ResponseEntity<List<OrderResponseDto>> findByTableId(@PathVariable Long tableId) {
        return ResponseEntity.ok(service.findByTableId(tableId));
    }

    @GetMapping("/by-waiter/{waiterId}")
    public ResponseEntity<List<OrderResponseDto>> findByWaiterId(@PathVariable Long waiterId) {
        return ResponseEntity.ok(service.findByWaiterId(waiterId));
    }

    @GetMapping("/by-status/{status}")
    public ResponseEntity<List<OrderResponseDto>> findByStatus(@PathVariable String status) {
        return ResponseEntity.ok(service.findByStatus(status));
    }

    @GetMapping("/by-date/{date}")
    public ResponseEntity<List<OrderResponseDto>> findByDate(@PathVariable String date) {
        return ResponseEntity.ok(service.findByDate(date));
    }

    @PostMapping
    public ResponseEntity<OrderResponseDto> create(@Valid @RequestBody OrderRequestDto dto) {
        OrderResponseDto response = service.create(dto);

        if (response == null) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.created(null).body(response);
    }

    @PatchMapping("/{id}/status/{status}")
    public ResponseEntity<OrderResponseDto> updateStatus(
            @PathVariable Long id,
            @PathVariable String status
    ) {
        OrderResponseDto response = service.updateStatus(id, status);

        if (response == null) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Boolean> delete(@PathVariable Long id) {
        return ResponseEntity.ok(service.delete(id));
    }
}