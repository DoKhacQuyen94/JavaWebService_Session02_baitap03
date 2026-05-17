package org.example.session02_baitap03.controller;

import org.example.session02_baitap03.model.Item;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/items")
public class ItemController {

    // Sử dụng CopyOnWriteArrayList để an toàn (thread-safe) khi có nhiều request đồng thời
    private final List<Item> items = new CopyOnWriteArrayList<>();
    private final AtomicLong nextId = new AtomicLong(1);

    // Dữ liệu giả lập ban đầu
    public ItemController() {
        items.add(new Item(nextId.getAndIncrement(), "Máy quét mã vạch", 10, 1500000));
        items.add(new Item(nextId.getAndIncrement(), "Giấy in hóa đơn", 100, 15000));
    }

    // 1. API GET theo ID
    @GetMapping("/{id}")
    public ResponseEntity<Item> getItemById(@PathVariable Long id) {
        return items.stream()
                .filter(item -> item.getId().equals(id))
                .findFirst()
                .map(item -> new ResponseEntity<>(item, HttpStatus.OK)) // Trả về 200 OK nếu tìm thấy
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));    // Trả về 404 Not Found nếu không tìm thấy
    }

    // 2. API POST tạo mới
    @PostMapping
    public ResponseEntity<Item> createItem(@RequestBody Item item) {
        item.setId(nextId.getAndIncrement());
        items.add(item);
        // Trả về 201 Created và đối tượng vừa tạo
        return new ResponseEntity<>(item, HttpStatus.CREATED);
    }

    // 3. API PUT cập nhật
    @PutMapping("/{id}")
    public ResponseEntity<Item> updateItem(@PathVariable Long id, @RequestBody Item updatedItem) {
        Optional<Item> existingItemOpt = items.stream()
                .filter(item -> item.getId().equals(id))
                .findFirst();

        if (existingItemOpt.isPresent()) {
            Item item = existingItemOpt.get();
            item.setName(updatedItem.getName());
            item.setQuantity(updatedItem.getQuantity());
            item.setPrice(updatedItem.getPrice());
            // Trả về 200 OK sau khi cập nhật thành công
            return new ResponseEntity<>(item, HttpStatus.OK);
        } else {
            // Trả về 404 Not Found nếu không tìm thấy ID cần cập nhật
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // 4. API DELETE xóa
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable Long id) {
        Optional<Item> existingItemOpt = items.stream()
                .filter(item -> item.getId().equals(id))
                .findFirst();

        if (existingItemOpt.isPresent()) {
            items.remove(existingItemOpt.get());
            // Trả về 204 No Content báo hiệu xóa thành công và không cần trả về body
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } else {
            // Trả về 404 Not Found nếu không tìm thấy ID cần xóa
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
}