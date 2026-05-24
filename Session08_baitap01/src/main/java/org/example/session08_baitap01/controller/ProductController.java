package org.example.session08_baitap01.controller;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;
import org.example.session08_baitap01.model.dto.StockRequestDTO;
import org.example.session08_baitap01.service.InventoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final InventoryService inventoryService;

    @PostMapping("/stock-in")
    public ResponseEntity<String> stockIn(
            @RequestHeader("X-User") String username,
            @RequestHeader("X-Role") String role,
            @Valid @RequestBody StockRequestDTO requestDTO) {

        inventoryService.stockIn(requestDTO.getSku(), requestDTO.getQuantity(), username, role);
        return ResponseEntity.ok("Nhập hàng vào kho thành công");
    }

    @PostMapping("/stock-out")
    public ResponseEntity<String> stockOut(
            @RequestHeader("X-User") String username,
            @RequestHeader("X-Role") String role,
            @Valid @RequestBody StockRequestDTO requestDTO) {

        inventoryService.stockOut(requestDTO.getSku(), requestDTO.getQuantity(), username, role);
        return ResponseEntity.ok("Xuất kho thành công");
    }

    @GetMapping("/inspect")
    public ResponseEntity<String> inspectInventory(
            @RequestHeader("X-User") String username,
            @RequestHeader("X-Role") String role) {

        String report = inventoryService.inspectInventory(username, role);
        return ResponseEntity.ok(report);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProduct(
            @PathVariable("id") Long id,
            @RequestHeader("X-User") String username,
            @RequestHeader("X-Role") String role) {

        inventoryService.deleteProduct(id, username, role);
        return ResponseEntity.ok("Xóa sản phẩm thành công khỏi kho hệ thống");
    }
}