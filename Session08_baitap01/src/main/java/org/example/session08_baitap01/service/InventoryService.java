package org.example.session08_baitap01.service;

import lombok.RequiredArgsConstructor;
import org.example.session08_baitap01.model.entity.Product;
import org.example.session08_baitap01.respository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryService {
    private final ProductRepository productRepository;

    @Transactional
    public void stockIn(String sku, Integer quantity, String username, String role) {
        productRepository.findBySku(sku)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với mã SKU: " + sku));

        productRepository.updateStockIn(sku, quantity);
    }
    @Transactional
    public void stockOut(String sku, Integer quantity, String username, String role) {
        Product product = productRepository.findBySku(sku)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với mã SKU: " + sku));
        if (product.getQuantity() < quantity) {
            throw new RuntimeException("Lỗi: Số lượng xuất kho vượt quá lượng tồn hiện tại (" + product.getQuantity() + ")");
        }

        productRepository.updateStockOut(sku, quantity);
    }

    @Transactional(readOnly = true)
    public String inspectInventory(String username, String role) {
        try {
            Thread.sleep(200);
        } catch (InterruptedException e) {

        }

        List<Product> products = productRepository.findAll();
        int totalQty = products.stream().mapToInt(Product::getQuantity).sum();
        double totalValue = products.stream().mapToDouble(p -> p.getQuantity() * p.getPrice()).sum();

        return "Tổng số lượng sản phẩm: " + totalQty + " | Tổng giá trị kho: $" + totalValue;
    }

    @Transactional
    public void deleteProduct(Long id, String username, String role) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy sản phẩm để xóa có ID: " + id);
        }
        productRepository.deleteById(id);
    }
}