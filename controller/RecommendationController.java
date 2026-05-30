package springdemo1.lessiondesign.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springdemo1.lessiondesign.entity.*;
import springdemo1.lessiondesign.repository.*;
import java.util.*;

@RestController
@RequestMapping("/api/recommendations")
@CrossOrigin(origins = "*")
public class RecommendationController {

    @Autowired
    private RecommendationRepository recommendationRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private BookRepository bookRepository;

    // 提交推荐：POST /api/recommendations
    @PostMapping
    public ResponseEntity<Map<String, Object>> addRecommendation(@RequestBody Map<String, Object> body) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long userId = Long.valueOf(body.get("userId").toString());
            Long bookId = Long.valueOf(body.get("bookId").toString());
            String reason = body.getOrDefault("reason", "").toString();

            User user = userRepository.findById(userId).orElseThrow();
            Book book = bookRepository.findById(bookId).orElseThrow();

            Recommendation rec = new Recommendation();
            rec.setUser(user);
            rec.setBook(book);
            rec.setReason(reason);
            rec.setStatus(0);
            recommendationRepository.save(rec);

            // 统计该书被推荐次数
            long count = recommendationRepository.countByBookId(bookId);

            result.put("success", true);
            result.put("message", "推荐成功！该书已被推荐 " + count + " 次");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "推荐失败：" + e.getMessage());
        }
        return ResponseEntity.ok(result);
    }

    // 获取所有推荐（图书馆端）：GET /api/recommendations
    @GetMapping
    public List<Recommendation> getAllRecommendations() {
        return recommendationRepository.findAll();
    }

    // 按推荐次数排序统计：GET /api/recommendations/stats
    @GetMapping("/stats")
    public ResponseEntity<List<Map<String, Object>>> getStats() {
        List<Object[]> raw = recommendationRepository.countByBook();
        List<Map<String, Object>> stats = new ArrayList<>();
        for (Object[] row : raw) {
            Long bookId = (Long) row[0];
            Long count  = (Long) row[1];
            bookRepository.findById(bookId).ifPresent(book -> {
                Map<String, Object> item = new HashMap<>();
                item.put("book", book);
                item.put("count", count);
                stats.add(item);
            });
        }
        return ResponseEntity.ok(stats);
    }

    // 更新推荐状态（管理员操作）：PUT /api/recommendations/{id}/status
    @PutMapping("/{id}/status")
    public ResponseEntity<Map<String, Object>> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> body) {
        Map<String, Object> result = new HashMap<>();
        recommendationRepository.findById(id).ifPresentOrElse(rec -> {
            rec.setStatus(body.get("status"));
            recommendationRepository.save(rec);
            result.put("success", true);
            result.put("message", "状态更新成功");
        }, () -> {
            result.put("success", false);
            result.put("message", "记录不存在");
        });
        return ResponseEntity.ok(result);
    }

    // 我的推荐记录：GET /api/recommendations/user/{userId}
    @GetMapping("/user/{userId}")
    public List<Recommendation> getUserRecommendations(@PathVariable Long userId) {
        return recommendationRepository.findByUserId(userId);
    }
}