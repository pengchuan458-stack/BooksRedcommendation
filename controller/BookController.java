package springdemo1.lessiondesign.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springdemo1.lessiondesign.entity.Book;
import springdemo1.lessiondesign.repository.BookRepository;
import java.util.*;

@RestController
@RequestMapping("/api/books")
@CrossOrigin(origins = "*")
public class BookController {

    @Autowired
    private BookRepository bookRepository;

    // 获取所有图书：GET /api/books
    @GetMapping
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    // 根据ISBN查询（扫码后调用）：GET /api/books/isbn/{isbn}
    @GetMapping("/isbn/{isbn}")
    public ResponseEntity<Map<String, Object>> getByIsbn(@PathVariable String isbn) {
        Map<String, Object> result = new HashMap<>();
        Optional<Book> book = bookRepository.findByIsbn(isbn);
        if (book.isPresent()) {
            result.put("success", true);
            result.put("book", book.get());
        } else {
            result.put("success", false);
            result.put("message", "本地未找到，请手动填写信息");
        }
        return ResponseEntity.ok(result);
    }

    // 新增图书：POST /api/books
    @PostMapping
    public ResponseEntity<Map<String, Object>> addBook(@RequestBody Book book) {
        Map<String, Object> result = new HashMap<>();
        if (book.getIsbn() != null && bookRepository.existsByIsbn(book.getIsbn())) {
            // ISBN已存在则直接返回已有图书
            result.put("success", true);
            result.put("book", bookRepository.findByIsbn(book.getIsbn()).get());
            result.put("message", "图书已存在");
        } else {
            Book saved = bookRepository.save(book);
            result.put("success", true);
            result.put("book", saved);
            result.put("message", "图书添加成功");
        }
        return ResponseEntity.ok(result);
    }
}