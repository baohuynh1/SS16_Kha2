
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
class Event {
    private String        name;
    private LocalDateTime startDate;
    private LocalDateTime endDate;

    static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public Event(String name, LocalDateTime startDate, LocalDateTime endDate) {
        this.name      = name;
        this.startDate = startDate;
        this.endDate   = endDate;
    }

    public String        getName()      { return name; }
    public LocalDateTime getStartDate() { return startDate; }
    public LocalDateTime getEndDate()   { return endDate; }

    // Kiểm tra trạng thái sự kiện so với thời điểm hiện tại
    public String getStatus() {
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(startDate))       return "🕐 Sắp diễn ra";
        else if (now.isAfter(endDate))     return "✅ Đã kết thúc";
        else                               return "🔴 Đang diễn ra";
    }

    @Override
    public String toString() {
        return String.format(
                "┌─────────────────────────────────────────────┐%n" +
                        "│ Sự kiện  : %-33s│%n" +
                        "│ Bắt đầu  : %-33s│%n" +
                        "│ Kết thúc : %-33s│%n" +
                        "│ Trạng thái: %-32s│%n" +
                        "└─────────────────────────────────────────────┘",
                name,
                startDate.format(FMT),
                endDate.format(FMT),
                getStatus());
    }
}
