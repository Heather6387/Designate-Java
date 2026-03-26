package com.example.seckill.controller;

import com.example.seckill.service.AuthService;
import com.example.seckill.service.SeckillMetricsService;
import com.example.seckill.service.SeckillService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/seckill")
public class SeckillController {

    private final AuthService authService;
    private final SeckillService seckillService;
    private final SeckillMetricsService metricsService;

    public SeckillController(AuthService authService, SeckillService seckillService,
                             SeckillMetricsService metricsService) {
        this.authService = authService;
        this.seckillService = seckillService;
        this.metricsService = metricsService;
    }

    @PostMapping("/do")
    public ResponseEntity<?> doSeckill(@RequestHeader(value = "Authorization", required = false) String authorization,
                                        @RequestBody Map<String, Object> body) {
        Long userId = authService.getUserIdByToken(ControllerUtil.parseBearerToken(authorization)).orElse(null);
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "请先登录"));
        }
        Object pid = body != null ? body.get("productId") : null;
        Object qty = body != null ? body.get("quantity") : null;
        Long productId = pid instanceof Number ? ((Number) pid).longValue() : null;
        Integer quantity = qty instanceof Number ? ((Number) qty).intValue() : 1;
        if (productId == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "商品ID不能为空"));
        }
        if (quantity == null || quantity < 1) quantity = 1;

        metricsService.recordSeckillRequest();
        SeckillService.SeckillResult result = seckillService.trySeckill(userId, productId, quantity);
        if (result.success) metricsService.recordSeckillSuccess();
        return ResponseEntity.ok(Map.of("success", result.success, "message", result.message));
    }
}
