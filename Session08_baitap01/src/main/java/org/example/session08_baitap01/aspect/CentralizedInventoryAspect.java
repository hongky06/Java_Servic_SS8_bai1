package org.example.session08_baitap01.aspect;

import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.example.session08_baitap01.model.entity.InventoryLog;
import org.example.session08_baitap01.respository.InventoryLogRepository;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Aspect
@Component
@RequiredArgsConstructor
public class CentralizedInventoryAspect {

    private final InventoryLogRepository logRepository;

    @Before("execution(* org.example.session08_baitap01.service.InventoryService.deleteProduct(..)) && args(id, username, role)")
    public void checkSecurity(Long id, String username, String role) {
        System.out.println("[AOP SECURITY] Kiểm tra quyền hạn của người dùng: " + username);
        if (!"ADMIN".equals(role)) {
            System.err.println("[AOP SECURITY CHẶN] User " + username + " cố tình xóa hàng nhưng từ chối vì chỉ có quyền: " + role);
            throw new SecurityException("Truy cập bị từ chối: Chỉ tài khoản ADMIN mới có quyền xóa sản phẩm!");
        }
        System.out.println("[AOP SECURITY] Hợp lệ! Cho phép thực hiện thao tác xóa sản phẩm.");
    }

    @AfterReturning("execution(* org.example.session08_baitap01.service.InventoryService.stockIn(..)) && args(sku, quantity, username, role)")
    public void logStockInSuccess(String sku, Integer quantity, String username, String role) {
        saveLog(username, "STOCK_IN", "[SKU: " + sku + "] Nhập kho thành công. Quantity changed: +" + quantity);
    }

    @AfterReturning("execution(* org.example.session08_baitap01.service.InventoryService.stockOut(..)) && args(sku, quantity, username, role)")
    public void logStockOutSuccess(String sku, Integer quantity, String username, String role) {
        saveLog(username, "STOCK_OUT", "[SKU: " + sku + "] Xuất kho thành công. Quantity changed: -" + quantity);
    }

    @Around("execution(* org.example.session08_baitap01.service.InventoryService.inspectInventory(..))")
    public Object trackPerformance(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        try {
            return joinPoint.proceed();
        } finally {
            long duration = System.currentTimeMillis() - startTime;
            System.out.println("LOG HIỆU NĂNG: Phương thức [" + joinPoint.getSignature().getName() + "] hoàn thành thực thi trong " + duration + "ms");
        }
    }
    private void saveLog(String username, String action, String detail) {
        InventoryLog invLog = new InventoryLog();
        invLog.setTimestamp(LocalDateTime.now());
        invLog.setUsername(username);
        invLog.setAction(action);
        invLog.setDetail("[" + invLog.getTimestamp() + "] - User: " + username + " performed " + action + " successfully. " + detail);

        logRepository.save(invLog);
        System.out.println("[AOP LOG SAVED TO DB]: " + invLog.getDetail());
    }
}