package com.parking.userservice.controller;

import com.parking.common.entity.User;
import com.parking.common.response.Result;
import com.parking.userservice.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    private static final List<Map<String, Object>> USERS = new CopyOnWriteArrayList<>();
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int STATUS_ACTIVE = 1;
    private static final String ROLE_ADMIN = "ADMIN";
    private static final String ROLE_USER = "USER";
    private static final String ROLE_OPERATOR = "OPERATOR";

    static {
        String[] usernames = {"管理员", "张三", "李四", "王五", "赵六", "孙七", "周八", "吴九", "郑十", "钱一", "陈伟", "刘芳"};
        String[] names = {"管理员", "张三", "李四", "王五", "赵六", "孙七", "周八", "吴九", "郑十", "钱一", "陈伟", "刘芳"};
        String[] phones = {"13800138000", "13800138001", "13800138002", "13800138003", "13800138004", 
                          "13800138005", "13800138006", "13800138007", "13800138008", "13800138009",
                          "13800138010", "13800138011"};
        String[] emails = {"admin@parking.com", "zhangsan@parking.com", "lisi@parking.com", "wangwu@parking.com", 
                          "zhaoliu@parking.com", "sunqi@parking.com", "zhouba@parking.com", "wujiu@parking.com", 
                          "zhengshi@parking.com", "qianyi@parking.com", "chenwei@parking.com", "liufang@parking.com"};
        String[] roles = {ROLE_ADMIN, ROLE_USER, ROLE_USER, ROLE_OPERATOR, ROLE_USER, 
                         ROLE_USER, ROLE_USER, ROLE_OPERATOR, ROLE_USER, ROLE_USER, ROLE_USER, ROLE_USER};
        Random random = new Random();
        
        for (int i = 1; i <= 12; i++) {
            Map<String, Object> user = new HashMap<>();
            user.put("id", (long) i);
            user.put("username", usernames[i - 1]);
            user.put("password", "$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH");
            user.put("name", names[i - 1]);
            user.put("phone", phones[i - 1]);
            user.put("email", emails[i - 1]);
            user.put("role", roles[i - 1]);
            user.put("status", STATUS_ACTIVE);
            
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_MONTH, -random.nextInt(90));
            Date createTime = cal.getTime();
            user.put("createTime", createTime);
            user.put("updateTime", new Date());
            
            USERS.add(user);
        }
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> data) {
        String username = data.get("username");
        String password = data.get("password");
        
        Optional<Map<String, Object>> userOpt = USERS.stream()
                .filter(u -> username.equals(u.get("username")))
                .findFirst();
        
        if (userOpt.isPresent()) {
            Map<String, Object> user = userOpt.get();
            user.remove("password");
            return Result.success(user);
        }
        return Result.success(null);
    }

    @PostMapping("/register")
    public Result<Map<String, Object>> register(@RequestBody Map<String, Object> user) {
        long newId = USERS.size() + 1;
        user.put("id", newId);
        user.put("createTime", new Date());
        user.put("updateTime", new Date());
        user.put("status", STATUS_ACTIVE);
        USERS.add(user);
        return Result.success(user);
    }

    @GetMapping("/list")
    public Result<Map<String, Object>> getUserList(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) String username) {
        
        List<Map<String, Object>> filteredList = new ArrayList<>(USERS);

        if (username != null && !username.trim().isEmpty()) {
            filteredList.removeIf(r -> {
                String name = (String) r.get("username");
                return name == null || !name.contains(username);
            });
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
    public Result<Map<String, Object>> getUserById(@PathVariable Long id) {
        Optional<Map<String, Object>> user = USERS.stream()
                .filter(u -> id.equals(u.get("id")))
                .findFirst();
        return Result.success(user.orElse(null));
    }

    @PutMapping("/{id}")
    public Result<Map<String, Object>> updateUser(@PathVariable Long id, @RequestBody Map<String, Object> user) {
        for (int i = 0; i < USERS.size(); i++) {
            if (id.equals(USERS.get(i).get("id"))) {
                user.put("id", id);
                user.put("updateTime", new Date());
                USERS.set(i, user);
                break;
            }
        }
        return Result.success(user);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        USERS.removeIf(u -> id.equals(u.get("id")));
        return Result.success();
    }

    @PutMapping("/{id}/status")
    public Result<Map<String, Object>> changeUserStatus(@PathVariable Long id, @RequestBody Map<String, Object> data) {
        Object statusObj = data.get("status");
        Integer status;
        if (statusObj instanceof Boolean) {
            status = (Boolean) statusObj ? 1 : 0;
        } else if (statusObj instanceof Integer) {
            status = (Integer) statusObj;
        } else {
            status = Integer.valueOf(statusObj.toString());
        }
        
        Optional<Map<String, Object>> userOpt = USERS.stream()
                .filter(u -> id.equals(u.get("id")))
                .findFirst();
        
        if (userOpt.isPresent()) {
            Map<String, Object> user = userOpt.get();
            user.put("status", status);
            user.put("updateTime", new Date());
        }
        return Result.success(userOpt.orElse(null));
    }
}
