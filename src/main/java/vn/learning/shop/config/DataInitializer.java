package vn.learning.shop.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import vn.learning.shop.entity.*;
import vn.learning.shop.repository.AppUserRepository;
import vn.learning.shop.repository.CategoryRepository;
import vn.learning.shop.repository.ProductRepository;

/**
 * Tao du lieu mau lan dau chay (khi DB con trong).
 * Tai khoan mau CHI dung de hoc tren may ca nhan - xem README.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final CategoryRepository categoryRepo;
    private final ProductRepository productRepo;
    private final AppUserRepository userRepo;
    private final PasswordEncoder encoder;

    /** Tren server that phai dat bien ADMIN_PASSWORD; mac dinh admin123 chi dung tren may ca nhan. */
    @Value("${ADMIN_PASSWORD:admin123}")
    private String adminPassword;

    public DataInitializer(CategoryRepository categoryRepo, ProductRepository productRepo,
                           AppUserRepository userRepo, PasswordEncoder encoder) {
        this.categoryRepo = categoryRepo;
        this.productRepo = productRepo;
        this.userRepo = userRepo;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!userRepo.existsByUsername("admin")) {
            userRepo.save(new AppUser("admin", encoder.encode(adminPassword), "Quản trị viên", "admin@shop.local", Role.ADMIN));
            userRepo.save(new AppUser("khach", encoder.encode("khach123"), "Khách hàng mẫu", "khach@shop.local", Role.CUSTOMER));
            log.info("Da tao tai khoan mau: admin / khach (xem README)");
        }
        if (categoryRepo.count() > 0) {
            return;
        }
        Category phone = categoryRepo.save(new Category("Điện thoại", "📱"));
        Category laptop = categoryRepo.save(new Category("Laptop", "💻"));
        Category audio = categoryRepo.save(new Category("Âm thanh", "🎧"));
        Category watch = categoryRepo.save(new Category("Đồng hồ", "⌚"));
        Category acc = categoryRepo.save(new Category("Phụ kiện", "🔌"));

        productRepo.save(new Product("Điện thoại Nova X 128GB", "Màn hình 6.5\" AMOLED, pin 5000mAh, camera 50MP.", 6_990_000, 25, phone));
        productRepo.save(new Product("Điện thoại Nova X Pro 256GB", "Chip mạnh, sạc nhanh 67W, camera tele 3x.", 11_490_000, 12, phone));
        productRepo.save(new Product("Điện thoại Lite A2", "Gọn nhẹ, pin bền, phù hợp người lớn tuổi.", 2_790_000, 40, phone));
        productRepo.save(new Product("Laptop Air 14 i5/16GB/512GB", "Mỏng nhẹ 1.2kg, màn 2.8K, pin 12 giờ.", 18_990_000, 8, laptop));
        productRepo.save(new Product("Laptop Gaming G15 RTX", "RTX 4060, màn 165Hz, tản nhiệt kép.", 27_490_000, 5, laptop));
        productRepo.save(new Product("Laptop Văn phòng B14", "Core i3, 8GB RAM, SSD 256GB.", 10_990_000, 15, laptop));
        productRepo.save(new Product("Tai nghe không dây Buds S", "Chống ồn chủ động, pin 30 giờ kèm hộp.", 1_290_000, 60, audio));
        productRepo.save(new Product("Loa bluetooth Mini Boom", "Chống nước IPX7, bass mạnh.", 890_000, 35, audio));
        productRepo.save(new Product("Tai nghe chụp tai Studio H1", "Âm thanh Hi-Res, đệm tai êm.", 2_490_000, 0, audio));
        productRepo.save(new Product("Đồng hồ thông minh Fit 5", "Đo nhịp tim, SpO2, GPS, pin 10 ngày.", 1_990_000, 20, watch));
        productRepo.save(new Product("Đồng hồ thông minh Classic", "Mặt kính sapphire, dây da.", 4_590_000, 7, watch));
        productRepo.save(new Product("Sạc nhanh GaN 65W", "3 cổng, sạc được cả laptop.", 590_000, 100, acc));
        productRepo.save(new Product("Cáp USB-C 2m bọc dù", "Hỗ trợ sạc 100W, truyền dữ liệu 10Gbps.", 190_000, 150, acc));
        productRepo.save(new Product("Pin dự phòng 20.000mAh", "Sạc nhanh PD 22.5W, có màn hình hiển thị.", 690_000, 45, acc));
        log.info("Da tao du lieu mau: {} danh muc, {} san pham", categoryRepo.count(), productRepo.count());
    }
}