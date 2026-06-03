import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
public class Main {
    static List<Event> events = new ArrayList<>();
    static Scanner     sc     = new Scanner(System.in);

    public static void main(String[] args) {
        // Dữ liệu mẫu
        initSampleData();

        int choice;
        do {
            printMenu();
            choice = readInt("Nhập lựa chọn: ");
            System.out.println();
            switch (choice) {
                case 1 -> addEvent();
                case 2 -> showAllEvents();
                case 3 -> checkEventStatus();
                case 0 -> System.out.println("Thoát chương trình. Tạm biệt!");
                default -> System.out.println("⚠ Lựa chọn không hợp lệ.");
            }
        } while (choice != 0);

        sc.close();
    }

    // ── DỮ LIỆU MẪU ───────────────────────────
    static void initSampleData() {
        LocalDateTime now = LocalDateTime.now();
        events.add(new Event("Hội thảo Java 8",
                now.minusDays(5),
                now.minusDays(4)));   // đã kết thúc

        events.add(new Event("Workshop Spring Boot",
                now.minusHours(2),
                now.plusHours(3)));   // đang diễn ra

        events.add(new Event("Tech Conference 2024",
                now.plusDays(7),
                now.plusDays(9)));    // sắp diễn ra
    }

    // ── MENU ──────────────────────────────────
    static void printMenu() {
        System.out.println("\n╔══════════════════════════════════════════╗");
        System.out.println("║      📅  QUẢN LÝ SỰ KIỆN  📅              ║");
        System.out.println("╠══════════════════════════════════════════╣");
        System.out.println("║  1. Thêm sự kiện mới                     ║");
        System.out.println("║  2. Hiển thị danh sách sự kiện           ║");
        System.out.println("║  3. Kiểm tra trạng thái sự kiện          ║");
        System.out.println("║  0. Thoát                                ║");
        System.out.println("╚══════════════════════════════════════════╝");
    }

    // ── 1. THÊM SỰ KIỆN ──────────────────────
    static void addEvent() {
        System.out.println("=== THÊM SỰ KIỆN MỚI ===");
        System.out.print("Tên sự kiện: ");
        String name = sc.nextLine().trim();

        // Nhập startDate với try/catch
        LocalDateTime startDate = readDateTime("Thời gian bắt đầu (dd/MM/yyyy HH:mm): ");
        if (startDate == null) return;

        // Nhập endDate với try/catch
        LocalDateTime endDate = readDateTime("Thời gian kết thúc (dd/MM/yyyy HH:mm): ");
        if (endDate == null) return;

        // Kiểm tra logic: endDate phải sau startDate
        if (!endDate.isAfter(startDate)) {
            System.out.println("✘ Lỗi: Thời gian kết thúc phải sau thời gian bắt đầu!");
            return;
        }

        Event e = new Event(name, startDate, endDate);
        events.add(e);
        System.out.println("✔ Đã thêm sự kiện thành công!");
        System.out.println(e);
    }

    // ── 2. HIỂN THỊ DANH SÁCH ────────────────
    static void showAllEvents() {
        System.out.println("=== DANH SÁCH SỰ KIỆN ===");
        if (events.isEmpty()) {
            System.out.println("Chưa có sự kiện nào.");
            return;
        }

        System.out.printf("Tổng cộng: %d sự kiện | Thời điểm hiện tại: %s%n%n",
                events.size(),
                LocalDateTime.now().format(Event.FMT));

        for (int i = 0; i < events.size(); i++) {
            System.out.printf("[ Sự kiện #%d ]%n", i + 1);
            System.out.println(events.get(i));
            System.out.println();
        }

        // Thống kê nhanh
        long upcoming = events.stream()
                .filter(e -> e.getStatus().contains("Sắp")).count();
        long ongoing  = events.stream()
                .filter(e -> e.getStatus().contains("Đang")).count();
        long done     = events.stream()
                .filter(e -> e.getStatus().contains("Đã")).count();

        System.out.printf("📊 Thống kê: 🕐 Sắp diễn ra: %d | 🔴 Đang diễn ra: %d | ✅ Đã kết thúc: %d%n",
                upcoming, ongoing, done);
    }

    // ── 3. KIỂM TRA TRẠNG THÁI ───────────────
    static void checkEventStatus() {
        System.out.println("=== KIỂM TRA TRẠNG THÁI SỰ KIỆN ===");
        if (events.isEmpty()) {
            System.out.println("Chưa có sự kiện nào.");
            return;
        }

        // Hiển thị danh sách để chọn
        for (int i = 0; i < events.size(); i++) {
            System.out.printf("%2d. %-30s | %s%n",
                    i + 1,
                    events.get(i).getName(),
                    events.get(i).getStatus());
        }

        int idx = readInt("Chọn số thứ tự sự kiện (0 = quay lại): ");
        if (idx == 0) return;

        if (idx < 1 || idx > events.size()) {
            System.out.println("✘ Số thứ tự không hợp lệ.");
            return;
        }

        Event e = events.get(idx - 1);
        System.out.println("\n" + e);

        // Tính thời gian còn lại hoặc đã qua
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(e.getStartDate())) {
            long days  = java.time.Duration.between(now, e.getStartDate()).toDays();
            long hours = java.time.Duration.between(now, e.getStartDate()).toHoursPart();
            System.out.printf("⏳ Còn %d ngày %d giờ nữa sự kiện bắt đầu.%n", days, hours);
        } else if (now.isAfter(e.getEndDate())) {
            long days = java.time.Duration.between(e.getEndDate(), now).toDays();
            System.out.printf("⌛ Sự kiện đã kết thúc cách đây %d ngày.%n", days);
        } else {
            long hours = java.time.Duration.between(now, e.getEndDate()).toHours();
            long mins  = java.time.Duration.between(now, e.getEndDate()).toMinutesPart();
            System.out.printf("⚡ Sự kiện đang diễn ra, còn %d giờ %d phút nữa kết thúc.%n",
                    hours, mins);
        }
    }

    // ── UTILITIES ─────────────────────────────

    /**
     * Đọc LocalDateTime với try/catch DateTimeParseException
     * Cho phép thử lại hoặc bỏ qua
     */
    static LocalDateTime readDateTime(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            try {
                return LocalDateTime.parse(input, Event.FMT);
            } catch (DateTimeParseException e) {
                System.out.println("✘ Lỗi: Sai định dạng ngày giờ!");
                System.out.println("  Định dạng đúng: dd/MM/yyyy HH:mm (VD: 25/12/2024 09:00)");
                System.out.print("  Thử lại (r) hay bỏ qua (q)? ");
                String opt = sc.nextLine().trim();
                if (opt.equalsIgnoreCase("q")) return null;
            }
        }
    }

    static int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("⚠ Vui lòng nhập số nguyên.");
            }
        }
    }
}