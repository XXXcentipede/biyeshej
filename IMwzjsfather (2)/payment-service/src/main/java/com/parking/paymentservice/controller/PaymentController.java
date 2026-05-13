package com.parking.paymentservice.controller;

import com.parking.common.entity.ICCard;
import com.parking.common.response.Result;
import com.parking.paymentservice.service.ICCardService;
import com.parking.paymentservice.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private ICCardService icCardService;

    private static final List<Map<String, Object>> PAYMENT_RECORDS = new CopyOnWriteArrayList<>();
    private static final List<Map<String, Object>> IC_CARDS = new CopyOnWriteArrayList<>();
    private static final String PAYMENT_METHOD_IC_CARD = "IC_CARD";
    private static final String PAYMENT_METHOD_CASH = "CASH";
    private static final String STATUS_PAID = "PAID";
    private static final String STATUS_REFUNDED = "REFUNDED";
    private static final int IC_CARD_STATUS_NORMAL = 1;
    private static final int IC_CARD_STATUS_FROZEN = 2;
    private static final int IC_CARD_STATUS_CANCELLED = 3;
    private static final int DEFAULT_PAGE_SIZE = 10;

    static {
        Random random = new Random();
        String[] cardNos = {"IC202403080001", "IC202403080002", "IC202403080003", "IC202403080004", "IC202403080005",
                            "IC202403080006", "IC202403080007", "IC202403080008", "IC202403080009", "IC202403080010",
                            "IC202403080011", "IC202403080012", "IC202403080013", "IC202403080014", "IC202403080015"};
        
        for (int i = 1; i <= 15; i++) {
            Map<String, Object> card = new HashMap<>();
            card.put("id", (long) i);
            card.put("cardNo", cardNos[i - 1]);
            card.put("userId", (long) (1 + random.nextInt(10)));
            card.put("balance", Math.round((100 + random.nextDouble() * 900) * 100.0) / 100.0);
            
            int status = random.nextInt(10);
            if (status < 7) {
                card.put("status", IC_CARD_STATUS_NORMAL);
            } else if (status < 9) {
                card.put("status", IC_CARD_STATUS_FROZEN);
            } else {
                card.put("status", IC_CARD_STATUS_CANCELLED);
            }
            
            Calendar createCal = Calendar.getInstance();
            createCal.add(Calendar.DAY_OF_MONTH, -random.nextInt(60));
            Date createTime = createCal.getTime();
            card.put("createTime", createTime);
            card.put("updateTime", new Date());
            card.put("remark", "");
            
            IC_CARDS.add(card);
        }
    }

    static {
        Random random = new Random();
        String[] transactionIds = {"IC20240308001", "IC20240308002", "IC20240308003", "IC20240308004", 
                                    "IC20240308005", "IC20240308006", "IC20240308007", "IC20240308008", 
                                    "IC20240308009", "IC20240308010", "IC20240308011", "IC20240308012", 
                                    "IC20240308013", "IC20240308014", "IC20240308015", "IC20240308016",
                                    "IC20240308017", "IC20240308018", "IC20240308019", "IC20240308020"};
        
        for (int i = 1; i <= 20; i++) {
            Map<String, Object> record = new HashMap<>();
            record.put("id", (long) i);
            record.put("recordId", (long) i);
            record.put("orderNo", transactionIds[i - 1]);
            record.put("transactionId", transactionIds[i - 1]);
            record.put("paymentMethod", PAYMENT_METHOD_IC_CARD);
            record.put("amount", BigDecimal.valueOf(10 + random.nextDouble() * 50).setScale(2, BigDecimal.ROUND_HALF_UP));
            
            Calendar paymentCal = Calendar.getInstance();
            paymentCal.add(Calendar.HOUR, -random.nextInt(72));
            Date paymentTime = paymentCal.getTime();
            record.put("paymentTime", paymentTime);
            
            record.put("status", STATUS_PAID);
            record.put("createTime", paymentTime);
            record.put("updateTime", new Date());
            
            PAYMENT_RECORDS.add(record);
        }
    }

    @PostMapping("/create-order")
    public Result<Map<String, Object>> createPaymentOrder(@RequestBody Map<String, Object> paymentRecord) {
        long newId = PAYMENT_RECORDS.size() + 1;
        paymentRecord.put("id", newId);
        paymentRecord.put("createTime", new Date());
        paymentRecord.put("updateTime", new Date());
        PAYMENT_RECORDS.add(paymentRecord);
        return Result.success(paymentRecord);
    }

    @GetMapping("/order/{id}")
    public Result<Map<String, Object>> getPaymentOrderDetail(@PathVariable Long id) {
        Optional<Map<String, Object>> record = PAYMENT_RECORDS.stream()
                .filter(r -> id.equals(r.get("id")))
                .findFirst();
        return Result.success(record.orElse(null));
    }

    @GetMapping("/record/list")
    public Result<Map<String, Object>> getPaymentRecordList(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) String paymentMethod,
            @RequestParam(required = false) String status) {
        
        List<Map<String, Object>> filteredList = new ArrayList<>(PAYMENT_RECORDS);

        if (orderNo != null && !orderNo.trim().isEmpty()) {
            filteredList.removeIf(r -> {
                String no = (String) r.get("orderNo");
                return no == null || !no.contains(orderNo);
            });
        }

        if (paymentMethod != null && !paymentMethod.trim().isEmpty()) {
            filteredList.removeIf(r -> !paymentMethod.equals(r.get("paymentMethod")));
        }

        if (status != null && !status.trim().isEmpty()) {
            filteredList.removeIf(r -> !status.equals(r.get("status")));
        }

        int currentPage = page != null ? page : 1;
        int size = pageSize != null ? pageSize : DEFAULT_PAGE_SIZE;
        int fromIndex = (currentPage - 1) * size;
        int toIndex = Math.min(fromIndex + size, filteredList.size());

        List<Map<String, Object>> pageList = fromIndex < filteredList.size() 
            ? filteredList.subList(fromIndex, toIndex) 
            : Collections.emptyList();

        Map<String, Object> response = new HashMap<>();
        response.put("list", pageList);
        response.put("total", filteredList.size());
        return Result.success(response);
    }

    @GetMapping("/statistics")
    public Result<Map<String, Object>> getPaymentStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", PAYMENT_RECORDS.size());
        long successCount = PAYMENT_RECORDS.stream()
                .filter(r -> STATUS_PAID.equals(r.get("status")))
                .count();
        stats.put("success", successCount);
        stats.put("pending", 0);
        return Result.success(stats);
    }

    @PutMapping("/order/{id}/cancel")
    public Result<Map<String, Object>> cancelPaymentOrder(@PathVariable Long id) {
        Optional<Map<String, Object>> recordOpt = PAYMENT_RECORDS.stream()
                .filter(r -> id.equals(r.get("id")))
                .findFirst();
        
        if (recordOpt.isPresent()) {
            Map<String, Object> record = recordOpt.get();
            record.put("status", STATUS_REFUNDED);
            record.put("updateTime", new Date());
        }
        return Result.success(recordOpt.orElse(null));
    }

    @PostMapping("/ic-card/generate")
    public Result<Map<String, Object>> generateICCard(@RequestBody Map<String, Object> data) {
        Long userId = Long.valueOf(data.get("userId").toString());
        long newId = IC_CARDS.size() + 1;
        Map<String, Object> card = new HashMap<>();
        card.put("id", newId);
        card.put("cardNo", "IC" + System.currentTimeMillis());
        card.put("userId", userId);
        card.put("balance", 0.0);
        card.put("status", IC_CARD_STATUS_NORMAL);
        card.put("createTime", new Date());
        card.put("updateTime", new Date());
        card.put("remark", "");
        IC_CARDS.add(card);
        return Result.success(card);
    }

    @GetMapping("/ic-card/{id}")
    public Result<Map<String, Object>> getICCardById(@PathVariable Long id) {
        Optional<Map<String, Object>> card = IC_CARDS.stream()
                .filter(c -> id.equals(c.get("id")))
                .findFirst();
        return Result.success(card.orElse(null));
    }

    @GetMapping("/ic-card/card-no/{cardNo}")
    public Result<Map<String, Object>> getICCardByCardNo(@PathVariable String cardNo) {
        Optional<Map<String, Object>> card = IC_CARDS.stream()
                .filter(c -> cardNo.equals(c.get("cardNo")))
                .findFirst();
        return Result.success(card.orElse(null));
    }

    @GetMapping("/ic-card/user/{userId}")
    public Result<List<Map<String, Object>>> getICCardsByUserId(@PathVariable Long userId) {
        List<Map<String, Object>> cards = IC_CARDS.stream()
                .filter(c -> userId.equals(c.get("userId")))
                .collect(Collectors.toList());
        return Result.success(cards);
    }

    @GetMapping("/ic-card/list")
    public Result<List<Map<String, Object>>> getAllICCards() {
        return Result.success(new ArrayList<>(IC_CARDS));
    }

    @PostMapping("/ic-card/recharge")
    public Result<Map<String, Object>> rechargeICCard(@RequestBody Map<String, Object> data) {
        String cardNo = data.get("cardNo").toString();
        Double amount = Double.valueOf(data.get("amount").toString());
        Optional<Map<String, Object>> cardOpt = IC_CARDS.stream()
                .filter(c -> cardNo.equals(c.get("cardNo")))
                .findFirst();
        if (cardOpt.isPresent()) {
            Map<String, Object> card = cardOpt.get();
            double currentBalance = ((Number) card.get("balance")).doubleValue();
            card.put("balance", currentBalance + amount);
            card.put("updateTime", new Date());
            return Result.success(card);
        }
        return Result.fail(500, "IC卡不存在");
    }

    @PostMapping("/ic-card/consume")
    public Result<Map<String, Object>> consumeICCard(@RequestBody Map<String, Object> data) {
        String cardNo = data.get("cardNo").toString();
        Double amount = Double.valueOf(data.get("amount").toString());
        Optional<Map<String, Object>> cardOpt = IC_CARDS.stream()
                .filter(c -> cardNo.equals(c.get("cardNo")))
                .findFirst();
        if (cardOpt.isPresent()) {
            Map<String, Object> card = cardOpt.get();
            double currentBalance = ((Number) card.get("balance")).doubleValue();
            if (currentBalance >= amount) {
                card.put("balance", currentBalance - amount);
                card.put("updateTime", new Date());
                return Result.success(card);
            }
            return Result.fail(500, "余额不足");
        }
        return Result.fail(500, "IC卡不存在");
    }

    @PutMapping("/ic-card/{cardNo}/freeze")
    public Result<Map<String, Object>> freezeICCard(@PathVariable String cardNo) {
        Optional<Map<String, Object>> cardOpt = IC_CARDS.stream()
                .filter(c -> cardNo.equals(c.get("cardNo")))
                .findFirst();
        if (cardOpt.isPresent()) {
            Map<String, Object> card = cardOpt.get();
            card.put("status", IC_CARD_STATUS_FROZEN);
            card.put("updateTime", new Date());
            return Result.success(card);
        }
        return Result.fail(500, "IC卡不存在");
    }

    @PutMapping("/ic-card/{cardNo}/unfreeze")
    public Result<Map<String, Object>> unfreezeICCard(@PathVariable String cardNo) {
        Optional<Map<String, Object>> cardOpt = IC_CARDS.stream()
                .filter(c -> cardNo.equals(c.get("cardNo")))
                .findFirst();
        if (cardOpt.isPresent()) {
            Map<String, Object> card = cardOpt.get();
            card.put("status", IC_CARD_STATUS_NORMAL);
            card.put("updateTime", new Date());
            return Result.success(card);
        }
        return Result.fail(500, "IC卡不存在");
    }

    @PutMapping("/ic-card/{cardNo}/cancel")
    public Result<Map<String, Object>> cancelICCard(@PathVariable String cardNo) {
        Optional<Map<String, Object>> cardOpt = IC_CARDS.stream()
                .filter(c -> cardNo.equals(c.get("cardNo")))
                .findFirst();
        if (cardOpt.isPresent()) {
            Map<String, Object> card = cardOpt.get();
            card.put("status", IC_CARD_STATUS_CANCELLED);
            card.put("updateTime", new Date());
            return Result.success(card);
        }
        return Result.fail(500, "IC卡不存在");
    }
}
