package com.parking.recordservice.controller;

import com.parking.common.response.Result;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

@RestController
@RequestMapping("/parking-record")
public class RecordController {

    private static final List<Map<String, Object>> PARKING_RECORDS = new CopyOnWriteArrayList<>();
    private static final String[] PLATE_NUMBERS = {"京A12345", "沪B67890", "粤C24680", "苏D13579", "浙E97531", "川F86420", "鲁G24680", "豫H13579", "鄂J97531", "湘K86420"};
    private static final String[] SPACE_NUMBERS = {"A-001", "A-002", "B-001", "B-002", "C-001", "C-002", "D-001", "D-002"};
    private static final String STATUS_IN_PROGRESS = "IN_PROGRESS";
    private static final String STATUS_COMPLETED = "COMPLETED";
    private static final String PAYMENT_UNPAID = "UNPAID";
    private static final String PAYMENT_PAID = "PAID";
    private static final int DEFAULT_PAGE_SIZE = 10;

    static {
        Random random = new Random();
        for (int i = 1; i <= 25; i++) {
            Map<String, Object> record = new HashMap<>();
            record.put("id", (long) i);
            record.put("licensePlate", PLATE_NUMBERS[random.nextInt(PLATE_NUMBERS.length)]);
            record.put("spaceNumber", SPACE_NUMBERS[random.nextInt(SPACE_NUMBERS.length)]);

            Calendar entryCal = Calendar.getInstance();
            entryCal.add(Calendar.HOUR, -random.nextInt(72));
            Date entryTime = entryCal.getTime();
            record.put("enterTime", entryTime);

            boolean isCompleted = random.nextBoolean();
            if (isCompleted) {
                Calendar exitCal = Calendar.getInstance();
                exitCal.setTime(entryTime);
                int durationMinutes = 30 + random.nextInt(480);
                exitCal.add(Calendar.MINUTE, durationMinutes);
                record.put("exitTime", exitCal.getTime());
                record.put("duration", durationMinutes * 60);
                BigDecimal totalFee = BigDecimal.valueOf((durationMinutes / 60.0) * 5).setScale(2, BigDecimal.ROUND_HALF_UP);
                record.put("totalFee", totalFee);
                record.put("paymentStatus", PAYMENT_PAID);
                record.put("status", STATUS_COMPLETED);
            } else {
                record.put("exitTime", null);
                record.put("duration", null);
                record.put("totalFee", BigDecimal.ZERO);
                record.put("paymentStatus", PAYMENT_UNPAID);
                record.put("status", STATUS_IN_PROGRESS);
            }

            record.put("createTime", entryTime);
            record.put("updateTime", new Date());
            PARKING_RECORDS.add(record);
        }
    }

    @GetMapping("/list")
    public Result<Map<String, Object>> getParkingRecordList(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) String licensePlate,
            @RequestParam(required = false) String status) {

        List<Map<String, Object>> filteredList = new ArrayList<>(PARKING_RECORDS);

        if (licensePlate != null && !licensePlate.trim().isEmpty()) {
            filteredList.removeIf(r -> {
                String plate = (String) r.get("licensePlate");
                return plate == null || !plate.contains(licensePlate);
            });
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

    @GetMapping("/{id}")
    public Result<Map<String, Object>> getParkingRecordById(@PathVariable Long id) {
        Optional<Map<String, Object>> record = PARKING_RECORDS.stream()
                .filter(r -> id.equals(r.get("id")))
                .findFirst();
        return Result.success(record.orElse(null));
    }

    @PostMapping("/create")
    public Result<Map<String, Object>> createParkingRecord(@RequestBody Map<String, Object> parkingRecord) {
        long newId = PARKING_RECORDS.size() + 1;
        parkingRecord.put("id", newId);
        parkingRecord.put("createTime", new Date());
        parkingRecord.put("updateTime", new Date());
        PARKING_RECORDS.add(parkingRecord);
        return Result.success(parkingRecord);
    }

    @PutMapping("/{id}")
    public Result<Map<String, Object>> updateParkingRecord(@PathVariable Long id, @RequestBody Map<String, Object> parkingRecord) {
        for (int i = 0; i < PARKING_RECORDS.size(); i++) {
            if (id.equals(PARKING_RECORDS.get(i).get("id"))) {
                parkingRecord.put("id", id);
                parkingRecord.put("updateTime", new Date());
                PARKING_RECORDS.set(i, parkingRecord);
                break;
            }
        }
        return Result.success(parkingRecord);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteParkingRecord(@PathVariable Long id) {
        PARKING_RECORDS.removeIf(r -> id.equals(r.get("id")));
        return Result.success();
    }

    @GetMapping("/my-records")
    public Result<Map<String, Object>> getMyParkingRecords(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer pageSize) {
        return getParkingRecordList(page, pageSize, null, null);
    }

    @PutMapping("/{id}/end")
    public Result<Map<String, Object>> endParking(@PathVariable Long id) {
        Optional<Map<String, Object>> recordOpt = PARKING_RECORDS.stream()
                .filter(r -> id.equals(r.get("id")))
                .findFirst();
        
        if (recordOpt.isPresent()) {
            Map<String, Object> record = recordOpt.get();
            Date now = new Date();
            record.put("exitTime", now);
            record.put("status", STATUS_COMPLETED);
            record.put("updateTime", now);
        }
        return Result.success(recordOpt.orElse(null));
    }

    @GetMapping("/calculate-fee")
    public Result<Double> calculateParkingFee() {
        return Result.success(0.0);
    }
}
