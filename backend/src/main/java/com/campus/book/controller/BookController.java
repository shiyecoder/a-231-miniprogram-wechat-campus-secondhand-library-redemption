package com.campus.book.controller;

import com.campus.book.entity.Book;
import com.campus.book.service.BookService;
import com.campus.book.mapper.BookTrailMapper;
import com.campus.book.entity.BookTrail;
import com.campus.book.util.Result;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 图书管理控制器
 */
@RestController
@RequestMapping("/api/book")
public class BookController {

    @Autowired
    private BookService bookService;
    @Autowired
    private BookTrailMapper bookTrailMapper;

    /** 分页查询图书列表 */
    @GetMapping("/list")
    public Result<PageInfo<Book>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long publisherId,
            @RequestParam(required = false) String isbn,
            @RequestParam(required = false) String college,
            @RequestParam(required = false) String school) {
        return Result.success(bookService.findList(pageNum, pageSize, title, author, categoryId, status, publisherId, isbn, college, school));
    }

    /** 获取图书详情 */
    @GetMapping("/{id}")
    public Result<Book> detail(@PathVariable Long id) {
        return Result.success(bookService.findById(id));
    }

    /** 发布图书（小程序用户） */
    @PostMapping("/publish")
    public Result<?> publish(@RequestAttribute("userId") Long userId, @RequestBody Book book) {
        book.setPublisherId(userId);
        return bookService.publish(book);
    }

    /** 审核图书 */
    @PostMapping("/review")
    public Result<?> review(@RequestAttribute("userId") Long reviewerId, @RequestBody Map<String, Object> params) {
        Long bookId = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        String rejectReason = params.get("rejectReason") != null ? params.get("rejectReason").toString() : null;
        return bookService.review(bookId, status, rejectReason, reviewerId);
    }

    /** 审核图书（PUT别名） */
    @PutMapping("/review")
    public Result<?> reviewPut(@RequestAttribute("userId") Long reviewerId, @RequestBody Map<String, Object> params) {
        Long bookId = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        String rejectReason = params.get("rejectReason") != null ? params.get("rejectReason").toString() : null;
        return bookService.review(bookId, status, rejectReason, reviewerId);
    }

    /** 下架图书 */
    @PutMapping("/takeDown/{id}")
    public Result<?> takeDown(@PathVariable Long id) {
        return bookService.takeDown(id);
    }

    /** 上架图书 */
    @PutMapping("/putOnShelf/{id}")
    public Result<?> putOnShelf(@PathVariable Long id) {
        return bookService.putOnShelf(id);
    }

    /** 更新图书 */
    @PutMapping("/update")
    public Result<?> update(@RequestBody Book book) {
        return bookService.update(book);
    }

    /** 获取漂流轨迹（含漂流续传链路） */
    @GetMapping("/trail/{bookId}")
    public Result<List<BookTrail>> getTrail(@PathVariable Long bookId) {
        // 向前追溯原始图书的漂流轨迹
        java.util.List<BookTrail> allTrails = new java.util.ArrayList<>();
        Long currentBookId = bookId;
        java.util.Set<Long> visited = new java.util.HashSet<>();
        while (currentBookId != null && !visited.contains(currentBookId)) {
            visited.add(currentBookId);
            Book currentBook = bookService.findById(currentBookId);
            if (currentBook == null) break;
            List<BookTrail> trails = bookTrailMapper.findByBookId(currentBookId);
            if (trails != null && !trails.isEmpty()) {
                allTrails.addAll(0, trails);
            }
            currentBookId = currentBook.getOriginalBookId();
        }
        // 如果没有追溯到更多，返回当前图书的轨迹
        if (allTrails.isEmpty()) {
            return Result.success(bookTrailMapper.findByBookId(bookId));
        }
        return Result.success(allTrails);
    }

    /** 获取当前用户收到的图书（用于漂流续传选择） */
    @GetMapping("/trail/received")
    public Result<List<BookTrail>> receivedBooks(@RequestAttribute("userId") Long userId) {
        return Result.success(bookTrailMapper.findReceivedByUserId(userId));
    }

    /** 获取当前用户参与的漂流轨迹（含漂流续传完整链路） */
    @GetMapping("/trail/my")
    public Result<List<BookTrail>> myTrail(@RequestAttribute("userId") Long userId) {
        List<BookTrail> directTrails = bookTrailMapper.findByUserId(userId);
        java.util.Set<Long> bookIds = new java.util.LinkedHashSet<>();
        for (BookTrail t : directTrails) {
            bookIds.add(t.getBookId());
        }
        java.util.List<BookTrail> result = new java.util.ArrayList<>();
        java.util.Set<Long> processedBooks = new java.util.HashSet<>();
        for (Long bookId : bookIds) {
            if (processedBooks.contains(bookId)) continue;
            java.util.List<BookTrail> chainTrails = new java.util.ArrayList<>();
            Long currentBookId = bookId;
            java.util.Set<Long> visited = new java.util.HashSet<>();
            while (currentBookId != null && !visited.contains(currentBookId)) {
                visited.add(currentBookId);
                processedBooks.add(currentBookId);
                Book currentBook = bookService.findById(currentBookId);
                if (currentBook == null) break;
                List<BookTrail> trails = bookTrailMapper.findByBookId(currentBookId);
                if (trails != null && !trails.isEmpty()) {
                    chainTrails.addAll(0, trails);
                }
                currentBookId = currentBook.getOriginalBookId();
            }
            Book userBook = bookService.findById(bookId);
            for (BookTrail t : chainTrails) {
                t.setBookId(bookId);
                if (userBook != null) {
                    t.setBookTitle(userBook.getTitle());
                    t.setBookImages(userBook.getImages());
                }
            }
            result.addAll(chainTrails);
        }
        return Result.success(result);
    }
}
