package project.session02_b2;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
/*
Phần 1:
    - Giải thích sự khác biệt cơ bản giữa HTTP POST và HTTP PUT về mục đích và tính chất 'idempotent'.
    trả lời:
    Mục đích: post dùng để tạo mới, put dùng để cập nhật tài nguyên đã tồn tại
    Idempotent: PUT có tính idempotent, nghĩa là thực hiện nhiều lần sẽ có cùng một kết quả, trong khi POST không có tính idempotent, thực hiện nhiều lần sẽ tạo ra nhiều tài nguyên mới.
    - Tại sao việc sử dụng POST cho cả tạo mới và cập nhật trong trường hợp được cung cấp ở trên lại dễ dẫn đến lỗi dữ liệu trùng lặp?
    Trả lời: Vì post không có tính idempotent, nếu sử dụng post cho cả tạo mới và cập nhật, khi có yêu cầu cập nhật mà không tìm thấy tài nguyên sẽ tạo mới tài nguyên đó, dẫn đến dữ liệu trùng lặp.
    Ví dụ: trường hợp người dùng bấm nhanh 5 lần thì post sẽ cho ra 5 bản trùng nhau
    còn khi dùng Put khi nhận lần đầu tieen sẽ không nhận lệnh sau nữa
 */
@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    private List<Customer> customers = new ArrayList<>();
    private AtomicLong nextId = new AtomicLong(1);

    static class Customer {
        private Long id; private String name; private String email;
        public Customer() {}
        public Customer(Long id, String name, String email) { this.id = id; this.name = name; this.email = email; }
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
    }
    @GetMapping
    public List<Customer> findAll(){
        return customers;
    }

    @PostMapping // Dùng POST cho cả tạo mới và cập nhật
    public ResponseEntity<Customer> createCustomer(@RequestBody Customer customer) {
        customer.setId(nextId.getAndIncrement());
        customers.add(customer);
        return new ResponseEntity<>(customer, HttpStatus.CREATED);
    }
    @PutMapping("/{id}")
    public ResponseEntity<Customer> updateCustomer(@PathVariable Long id, @RequestBody Customer customer){
        Optional<Customer> existingCustomer = customers.stream().filter(c->c.getId().equals(id)).findFirst();
        if(existingCustomer.isPresent()){
            Customer currentCustomer = existingCustomer.get();
            // cập nhật
            currentCustomer.setName(customer.getName());
            currentCustomer.setEmail(customer.getEmail());
            return new ResponseEntity<>(currentCustomer, HttpStatus.OK);
        }else{
            // không tìm thấy
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
    @GetMapping("/{id}")
    public ResponseEntity<Customer> getCustomerById(@PathVariable Long id) {
        return customers.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .map(c -> new ResponseEntity<>(c, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }
}