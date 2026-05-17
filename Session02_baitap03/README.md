# Tài Liệu Phân Tích Logic: Thiết Kế Khả Năng Xử Lý Lỗi Và Định Dạng Dữ Liệu Trong RESTful API

## 1. Vai trò của HTTP Status Codes trong việc xây dựng API vững chắc (Robust API)
HTTP Status Codes đóng vai trò là ngôn ngữ giao tiếp tiêu chuẩn giữa Server và Client ở tầng giao thức. Một API vững chắc bắt buộc phải sử dụng chính xác các mã trạng thái này vì các lý do sau:
* Phân tách rõ ràng giữa tầng vận chuyển và tầng nghiệp vụ: Client có thể biết ngay kết quả của Request (Thành công, Lỗi phía Client, hay Lỗi phía Server) chỉ bằng việc kiểm tra Header của HTTP Response mà chưa cần tốn tài nguyên hệ thống để đọc và giải mã (parse) phần Body.
* Tận dụng hạ tầng mạng có sẵn: Các thiết bị trung gian như Caching Proxy, Load Balancer, API Gateway hoặc các thư viện HTTP Client phía Frontend/Mobile đều dựa vào HTTP Status Code để đưa ra quyết định xử lý tự động (ví dụ: tự động thử lại nếu gặp lỗi 503, lưu bộ nhớ đệm nếu gặp 200, hoặc hủy bỏ luồng nếu gặp 4xx).

## 2. Hệ quả của việc trả về null hoặc "{}" thay vì ResponseEntity với HttpStatus.NOT_FOUND
Khi một tài nguyên (ví dụ: Item với ID chỉ định) không tồn tại, nếu Server vẫn trả về mã trạng thái 200 OK kèm theo dữ liệu rỗng (null hoặc `{}`), hệ thống sẽ gặp các vấn đề nghiêm trọng:
* Đánh lừa Client: Mã 200 OK khẳng định rằng "Yêu cầu đã xử lý thành công và tài nguyên tồn tại". Client sẽ tiếp tục luồng xử lý bình thường và cố gắng truy cập vào các thuộc tính của đối tượng (như item.getName(), item.getPrice()). Do dữ liệu thực tế là null, ứng dụng phía Client sẽ lập tức bị văng lỗi crash hệ thống (ví dụ: NullPointerException trong Java/Android, hoặc TypeError: Cannot read properties of null trong JavaScript).
* Tăng độ phức tạp của mã nguồn Client: Client không thể dùng cơ chế bắt lỗi tập trung (Global Exception Handling) dựa trên HTTP Status Code. Thay vào đó, họ phải viết thêm các câu lệnh kiểm tra điều kiện (if-else) ở mọi nơi để check xem body nhận về có rỗng hay không, làm code trở nên cồng kềnh và khó bảo trì.

## 3. Sự cần thiết của Jackson Dataformat XML cho Content Negotiation
Mặc định, Spring Boot sử dụng thư viện Jackson Core được tối ưu hóa riêng cho định dạng JSON. Khi Client gửi một Request kèm theo Header `Accept: application/xml`, Spring Boot sẽ duyệt qua danh sách các HttpMessageConverter hiện có để tìm bộ chuyển đổi phù hợp.
* Nếu không có thư viện Jackson Dataformat XML: Spring Boot sẽ không tìm thấy cấu hình chuyển đổi cấu trúc đối tượng Java sang cấu trúc cây XML. Kết quả là hệ thống sẽ trả về mã lỗi 406 Not Acceptable cho Client.
* Khi tích hợp Jackson Dataformat XML: Thư viện này cung cấp thêm một `MappingJackson2XmlHttpMessageConverter`. Bộ chuyển đổi này sẽ tự động đọc cấu trúc các Annotation trên Model (như @JacksonXmlRootElement) để biên dịch tự động mảng hoặc đối tượng Java thành định dạng XML hợp lệ mà lập trình viên không cần viết code parse thủ công.