# TechShop — Website bán hàng học Spring Boot

Project học tập: cửa hàng đồ công nghệ có giỏ hàng, đặt hàng, đăng ký/đăng nhập và trang quản trị.

**Công nghệ:** Java 21 · Spring Boot 4.2 · Spring MVC · Thymeleaf · Spring Security · Spring Data JPA (Hibernate 7) · H2 Database · Bean Validation · Maven.

## Chạy project

Không cần cài Maven hay database: Maven Wrapper tự tải Maven, H2 lưu dữ liệu ra file.

```powershell
cd D:\10_Dev\03_Learning\shop-spring-boot
.\mvnw.cmd spring-boot:run
```

Mở http://localhost:8080. Dừng bằng `Ctrl + C`.

Trong VS Code: cài *Extension Pack for Java* + *Spring Boot Extension Pack*, mở thư mục này, chạy `ShopApplication.java`.

## Tài khoản mẫu

Được tạo tự động lần chạy đầu (`config/DataInitializer.java`). **Chỉ dùng để học trên máy cá nhân.**

| Vai trò | Tên đăng nhập | Mật khẩu |
|---|---|---|
| Quản trị | `admin` | `admin123` |
| Khách hàng | `khach` | `khach123` |

Muốn làm lại từ đầu: tắt ứng dụng, xóa thư mục `data/` và `uploads/`, chạy lại.

## Chức năng

**Khách hàng**
- Trang chủ, danh sách sản phẩm: tìm kiếm, lọc theo danh mục, sắp xếp, phân trang
- Chi tiết sản phẩm, sản phẩm cùng loại
- Giỏ hàng (lưu trong session — chưa đăng nhập vẫn dùng được)
- Đăng ký / đăng nhập; đặt hàng (COD) có kiểm tra dữ liệu, kiểm tra tồn kho
- Xem đơn của mình, hủy đơn khi còn "Chờ xác nhận" (hàng tự trả về kho)

**Quản trị** (`/admin`)
- Tổng quan: doanh thu, số đơn, đơn chờ, sản phẩm hết hàng
- Đơn hàng: lọc theo trạng thái, đổi trạng thái (hủy → trả hàng về kho)
- Sản phẩm: thêm / sửa / ẩn / xóa, upload ảnh
- Danh mục: thêm / sửa / xóa (chặn xóa khi còn sản phẩm)
- Xem database: http://localhost:8080/h2-console — JDBC URL `jdbc:h2:file:./data/shopdb`, user `sa`, mật khẩu để trống

## Cấu trúc code

```
src/main/java/vn/learning/shop/
├── ShopApplication.java        Điểm khởi chạy
├── entity/                     Lớp ánh xạ bảng DB (@Entity)
│   ├── Category, Product       Danh mục, sản phẩm
│   ├── AppUser, Role           Tài khoản, vai trò
│   └── ShopOrder, OrderItem, OrderStatus   Đơn hàng
├── repository/                 Truy vấn DB (Spring Data JPA — chỉ cần khai báo interface)
├── service/                    Nghiệp vụ
│   ├── CartService             Giỏ hàng (@SessionScope)
│   ├── OrderService            Đặt hàng, trừ kho, hủy đơn (@Transactional)
│   ├── UserService             Đăng ký (mã hóa mật khẩu BCrypt)
│   ├── ShopUserDetailsService  Cho Spring Security đọc tài khoản từ DB
│   └── FileStorageService      Lưu ảnh upload
├── dto/                        Dữ liệu form + validation (@NotBlank, @Pattern...)
├── config/
│   ├── SecurityConfig          Phân quyền URL, trang login/logout
│   ├── WebConfig               Phục vụ ảnh /uploads/**
│   └── DataInitializer         Dữ liệu mẫu
└── web/                        Controller (nhận request → gọi service → trả về view)
    ├── ShopController, CartController, OrderController, AuthController
    ├── GlobalModelAdvice       Dữ liệu chung cho mọi trang (menu, số món trong giỏ)
    └── admin/                  Controller trang quản trị

src/main/resources/
├── application.properties      Cấu hình (port, DB, upload...)
├── templates/                  Giao diện Thymeleaf
│   ├── fragments/layout.html   Header, footer, thẻ sản phẩm... dùng chung
│   ├── shop/  auth/  admin/    Các trang
│   └── error.html              Trang lỗi 403/404/500
└── static/css/style.css        CSS
```

Luồng một request, ví dụ thêm vào giỏ:
`form POST /cart/add` → `CartController.add()` → `CartService.add()` → `redirect:/cart` → `CartController.view()` → `templates/shop/cart.html`

## Điểm đáng học trong code

| Chủ đề | Xem ở |
|---|---|
| Phân quyền theo URL, form login, CSRF | `SecurityConfig` |
| Mã hóa mật khẩu BCrypt | `UserService`, `DataInitializer` |
| Transaction: lỗi giữa chừng thì hoàn tác hết | `OrderService.placeOrder()` |
| Tránh `LazyInitializationException` bằng `@EntityGraph` | `OrderRepository` |
| Truy vấn JPQL có tham số tùy chọn + phân trang | `ProductRepository.search()` |
| Validation + hiển thị lỗi trên form | `RegisterForm`, `auth/register.html` |
| Post/Redirect/Get + flash message | `CartController` |
| Bean theo phiên (session scope) | `CartService` |
| Chặn open-redirect, chặn xem đơn của người khác | `CartController.add()`, `OrderController.orderDetail()` |
| Chụp lại giá lúc mua (đổi giá không ảnh hưởng đơn cũ) | `OrderItem` |
| Upload file an toàn (kiểm tra loại, đổi tên ngẫu nhiên) | `FileStorageService` |

## Bẫy Thymeleaf đã gặp khi viết project này

- `th:replace` chạy **trước** `th:each` trên cùng thẻ → phải bọc vòng lặp bằng `<th:block th:each>`.
- Tên fragment trùng tên thẻ HTML (vd `header`) sẽ khớp cả mọi thẻ `<header>` → đặt tên riêng như `siteHeader`.

## Gợi ý bài tập mở rộng

1. Thêm mã giảm giá (bảng `coupons`, áp dụng ở trang thanh toán).
2. Đánh giá sản phẩm (1–5 sao + bình luận, chỉ người đã mua mới được đánh giá).
3. Chuyển sang MySQL/PostgreSQL: thêm driver vào `pom.xml`, đổi `spring.datasource.*`.
4. Dùng Flyway để quản lý schema thay cho `ddl-auto=update`.
5. Viết REST API `/api/products` trả JSON (`@RestController`).
6. Viết test cho `OrderService` (trừ kho, hết hàng, hủy đơn) với `@DataJpaTest`.
7. Tích hợp cổng thanh toán (môi trường sandbox) ở bước đặt hàng.
8. Gửi email xác nhận đơn hàng (`spring-boot-starter-mail`).
9. Đóng gói chạy bằng Docker.

## Lệnh hay dùng

```powershell
.\mvnw.cmd spring-boot:run        # chạy (DevTools tự restart khi build lại)
.\mvnw.cmd test                   # chạy test (dùng DB trong RAM)
.\mvnw.cmd package                # đóng gói ra target\shop-0.0.1-SNAPSHOT.jar
java -jar target\shop-0.0.1-SNAPSHOT.jar
```
