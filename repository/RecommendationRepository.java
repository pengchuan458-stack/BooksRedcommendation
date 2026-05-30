package springdemo1.lessiondesign.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import springdemo1.lessiondesign.entity.Recommendation;
import java.util.List;

public interface RecommendationRepository extends JpaRepository<Recommendation, Long> {

    // 按推荐次数统计（图书馆端用）
    @Query("SELECT r.book.id, COUNT(r) as cnt FROM Recommendation r GROUP BY r.book.id ORDER BY cnt DESC")
    List<Object[]> countByBook();

    // 按状态查询
    List<Recommendation> findByStatus(Integer status);

    // 某用户的推荐记录
    List<Recommendation> findByUserId(Long userId);

    // 某书被推荐次数
    long countByBookId(Long bookId);
}