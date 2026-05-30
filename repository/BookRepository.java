package springdemo1.lessiondesign.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import springdemo1.lessiondesign.entity.Book;
import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {
    Optional<Book> findByIsbn(String isbn);
    List<Book> findByTitleContaining(String keyword);
    boolean existsByIsbn(String isbn);
}