# TechShop — Website bán hàng học Spring Boot

Project học tập: cửa hàng đồ công nghệ có giỏ hàng, đặt hàng, đăng ký/đăng nhập và trang quản trị.

**Công nghệ:** Java 21 · Spring Boot 4.2 · Spring MVC · Thymeleaf · Spring Security · Spring Data JPA (Hibernate 7) · MySQL (MariaDB của XAMPP) / H2 · Bean Validation · Maven.

## Chạy project

Không cần cài Maven: Maven Wrapper tự tải. Mặc định dùng **MySQL**.

**1. Bật MySQL:** mở *XAMPP Control Panel* → bấm **Start** ở dòng MySQL.

**2. Tạo database** (chỉ làm 1 lần — trên máy này đã tạo sẵn):

```sql
CREATE DATABASE techshop CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'techshop'@'localhost' IDENTIFIED BY 'techshop';
CREATE USER 'techshop'@'127.0.0.1' IDENTIFIED BY 'techshop';
GRANT ALL PRIVILEGES ON techshop.* TO 'techshop'@'localhost';
GRANT ALL PRIVILEGES ON techshop.* TO 'techshop'@'127.0.0.1';
```

Chạy bằng: `C:\xampp\mysql\bin\mysql.exe -u root` rồi dán vào, hoặc dùng phpMyAdmin.
User `techshop` chỉ đăng nhập được từ chính máy này.

**3. Chạy ứng dụng:**

```powershell
cd D:\10_Dev\03_Learning\shop-spring-boot
.\mvnw.cmd spring-boot:run
```

Hibernate tự tạo bảng, `DataInitializer` tự thêm dữ liệu mẫu ở lần chạy đầu.

**Không có MySQL?** Chạy với H2 (lưu ra file `data/`):

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=h2"
```

**Đổi thông tin kết nối** không cần sửa code — đặt biến môi trường trước khi chạy:

```powershell
$env:DB_URL = 'jdbc:mysql://localhost:3306/techshop'; $env:DB_USERNAME = 'techshop'; $env:DB_PASSWORD = '...'
```

Mở http://localhost:8085. Dừng bằng `Ctrl + C`.

Trong VS Code: cài *Extension Pack for Java* + *Spring Boot Extension Pack*, mở thư mục này, chạy `ShopApplication.java`.

## Tài khoản mẫu

Được tạo tự động lần chạy đầu (`config/DataInitializer.java`). **Chỉ dùng để học trên máy cá nhân.**

| Vai trò | Tên đăng nhập | Mật khẩu |
|---|---|---|
| Quản trị | `admin` | `admin123` |
| Khách hàng | `khach` | `khach123` |

Muốn làm lại từ đầu: tắt ứng dụng, xóa các bảng trong database `techshop` (hoặc thư mục `data/` nếu dùng H2) và thư mục `uploads/`, rồi chạy lại.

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
- Xem database: MySQL dùng phpMyAdmin (http://localhost/phpmyadmin, cần Start cả Apache trong XAMPP) hoặc `mysql.exe -u techshop -p techshop`. Với profile H2: http://localhost:8085/h2-console — JDBC URL `jdbc:h2:file:./data/shopdb`, user `sa`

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
├── application.properties      Cấu hình chung + kết nối MySQL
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

## Thanh toán VNPAY

Tích hợp Cổng thanh toán VNPAY (`vnp_Command=pay`) theo tài liệu đặc tả **VNPAY Payment Gateway Techspec 2.1.1**.

### Cấu hình (bắt buộc để bật VNPAY)

Thông tin merchant là **bí mật**: chỉ đặt qua biến môi trường, không ghi vào file và không commit.

```powershell
$env:VNPAY_TMN_CODE    = "<TMN Code sandbox VNPAY cấp>"
$env:VNPAY_HASH_SECRET = "<Hash Secret sandbox VNPAY cấp>"
.\mvnw.cmd spring-boot:run
```

| Biến môi trường | Mặc định |
|---|---|
| `VNPAY_TMN_CODE`, `VNPAY_HASH_SECRET` | trống → lựa chọn VNPAY bị khóa ở trang đặt hàng |
| `VNPAY_PAY_URL` | `https://sandbox.vnpayment.vn/paymentv2/vpcpay.html` |
| `VNPAY_RETURN_URL` | `http://localhost:8085/payment/vnpay/return` |

**IPN URL** cần đăng ký với VNPAY: `https://<domain-public>/payment/vnpay/ipn`. Chạy ở localhost thì VNPAY không gọi IPN vào được; lúc đó kết quả vẫn được ghi nhận qua Return URL (đã kiểm chữ ký). Muốn thử IPN thật, dùng một tunnel như ngrok hoặc cloudflared.

### Luồng xử lý

1. Khách chọn **Thanh toán online qua VNPAY** (tùy chọn chọn trước QR / ATM / thẻ quốc tế qua `vnp_BankCode`), bấm Đặt hàng. Đơn được tạo với trạng thái thanh toán *Chờ thanh toán*, rồi khách được chuyển sang VNPAY.
2. Mỗi lần thanh toán là một bản ghi `vnpay_transactions` với `vnp_TxnRef` riêng (dạng `<mãĐơn>T<giờ><số ngẫu nhiên>`), nên khách **thanh toán lại** được khi lần trước lỗi hoặc hủy.
3. Khi VNPAY gọi `/payment/vnpay/ipn` hoặc chuyển khách về `/payment/vnpay/return`, cả hai đi qua `VnpayService.handleCallback()`, kiểm tra theo đúng thứ tự VNPAY yêu cầu: **chữ ký → mã giao dịch → số tiền → đã xử lý chưa → cập nhật**. Kết quả trả cho VNPAY theo bảng mã ở mục 2.5.7.1 của tài liệu: `00` thành công, `01` không có đơn, `02` đã xử lý, `04` sai số tiền, `97` sai chữ ký, `99` lỗi.
4. Thành công khi `vnp_ResponseCode = 00` **và** `vnp_TransactionStatus = 00`.

### Điểm cần nhớ khi đọc tài liệu

- Chữ ký: sắp xếp tham số theo alphabet, bỏ tham số rỗng, ghép `key=value` (value đã **URL-encode**) bằng `&`, rồi **HMAC-SHA512** với Hash Secret. Đoạn code Java mẫu cuối file PDF (MD5, value chưa encode) là bản cũ, đừng dùng.
- `vnp_Amount` = số tiền VND × 100.
- Ngày giờ theo **GMT+7** (`Asia/Ho_Chi_Minh`). Code demo cũ dùng `Etc/GMT+7`, thực ra là UTC**−**7, sai 14 tiếng.
- `vnp_OrderInfo` viết tiếng Việt không dấu.
- Chữ ký được so sánh bằng `MessageDigest.isEqual` (thời gian hằng số), và bản ghi giao dịch có `@Version` để IPN và Return đến cùng lúc không ghi 2 lần.

### Code

| File | Vai trò |
|---|---|
| `payment/VnpaySigner` | Tạo và kiểm tra `vnp_SecureHash` |
| `payment/VnpayService` | Tạo URL thanh toán, xử lý kết quả (idempotent) |
| `payment/VnpayController` | `/payment/vnpay/pay/{id}`, `/return`, `/ipn` |
| `payment/VnpayProperties` | Cấu hình `vnpay.*` |
| `entity/VnpayTransaction` | Lịch sử từng lần thanh toán |
| `test/.../VnpaySignerTest`, `VnpayFlowTest` | Test chữ ký (đối chiếu .NET) và toàn luồng pay → IPN → Return |

Chưa làm (bài tập): tra cứu giao dịch `querydr` và hoàn tiền `refund` (POST JSON, checksum ghép bằng dấu `|`), xem mục 2.5.5 và 2.5.6 của tài liệu.
## Deploy lên Render

Project có sẵn `Dockerfile` và `render.yaml` (Blueprint). Trên dashboard.render.com chọn **New → Blueprint**, trỏ tới repo này. Render tự tạo:

- **techshop-db**: PostgreSQL gói Free. App dùng profile `prod` (`application-prod.properties`), các biến `DB_*` được Render điền tự động.
- **techshop**: web service chạy Docker, region Singapore.

Khi tạo Blueprint, Render hỏi `VNPAY_TMN_CODE` và `VNPAY_HASH_SECRET`. `ADMIN_PASSWORD` do Render sinh ngẫu nhiên; xem trong tab *Environment* của service. Return URL của VNPAY tự lấy từ `RENDER_EXTERNAL_URL`. Trên trang merchant VNPAY, khai báo IPN URL là `https://<app>.onrender.com/payment/vnpay/ipn`.

Lưu ý gói Free:
- App ngủ sau khoảng 15 phút không có truy cập.
- Ảnh upload mất mỗi lần deploy lại, vì ổ đĩa không lưu lâu dài.
- Database Free có hạn dùng.
## Ghi chú MySQL

- MySQL của XAMPP thực chất là **MariaDB 10.4** (tương thích MySQL). Driver dùng `mysql-connector-j` nên chuyển sang MySQL 8 thật chỉ cần đổi `DB_URL`.
- Khi khởi động sẽ thấy cảnh báo `HHH000511: The 5.5.5 version ... is no longer supported`: MariaDB tự báo phiên bản là "5.5.5-10.4", còn Hibernate 7 hỗ trợ chính thức từ MySQL 8. Toàn bộ chức năng đã được kiểm tra chạy đúng; muốn hết cảnh báo thì cài MySQL 8.x hoặc MariaDB ≥ 10.6.
- Database dùng `utf8mb4` để lưu đúng tiếng Việt và emoji.
- Test tự động (`mvnw test`) vẫn dùng H2 trong RAM nên không cần bật MySQL.
- Nếu XAMPP báo lỗi kiểu `Got error 176 "Read page with wrong checksum" from storage engine Aria`: bảng hệ thống bị hỏng do tắt đột ngột → chạy `REPAIR TABLE mysql.db;` bằng tài khoản root. Nên tắt MySQL bằng nút **Stop** trong XAMPP thay vì tắt máy ngang.

## Bẫy Thymeleaf đã gặp khi viết project này

- `th:replace` chạy **trước** `th:each` trên cùng thẻ → phải bọc vòng lặp bằng `<th:block th:each>`.
- Tên fragment trùng tên thẻ HTML (vd `header`) sẽ khớp cả mọi thẻ `<header>` → đặt tên riêng như `siteHeader`.

## Gợi ý bài tập mở rộng

1. Thêm mã giảm giá (bảng `coupons`, áp dụng ở trang thanh toán).
2. Đánh giá sản phẩm (1–5 sao + bình luận, chỉ người đã mua mới được đánh giá).
3. ~~Chuyển sang MySQL~~ (đã làm, xem mục "Ghi chú MySQL"). Thử tiếp với PostgreSQL.
4. Dùng Flyway để quản lý schema thay cho `ddl-auto=update`.
5. Viết REST API `/api/products` trả JSON (`@RestController`).
6. Viết test cho `OrderService` (trừ kho, hết hàng, hủy đơn) với `@DataJpaTest`.
7. ~~Tích hợp cổng thanh toán~~ (đã làm VNPAY). Làm tiếp: trang admin tra cứu (`querydr`) và hoàn tiền (`refund`).
8. Gửi email xác nhận đơn hàng (`spring-boot-starter-mail`).
9. Đóng gói chạy bằng Docker.

## Lệnh hay dùng

```powershell
.\mvnw.cmd spring-boot:run        # chạy (DevTools tự restart khi build lại)
.\mvnw.cmd test                   # chạy test (dùng DB trong RAM)
.\mvnw.cmd package                # đóng gói ra target\shop-0.0.1-SNAPSHOT.jar
java -jar target\shop-0.0.1-SNAPSHOT.jar
```
