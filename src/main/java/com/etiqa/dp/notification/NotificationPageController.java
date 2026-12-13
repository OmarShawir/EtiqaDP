package com.etiqa.dp.notification;

import com.etiqa.dp.common.exception.NotFoundException;
import com.etiqa.dp.common.security.CurrentUser;
import com.etiqa.dp.user.model.Role;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** PG-87 Notifications and PG-88 Notification log. Phase 1: sample data. */
@Controller
public class NotificationPageController {

    public record Item(Long id, String recipient, NotificationType type, String title, String message,
                       LocalDate date, String link, boolean read) {
        public String typeText() {
            String text = type.name().replace('_', ' ').toLowerCase(Locale.ENGLISH);
            return Character.toUpperCase(text.charAt(0)) + text.substring(1);
        }
        public String dateText() {
            return date.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH));
        }
        public String icon() {
            return switch (type) {
                case PAYOUT_CREDITED -> "bi-cash-coin";
                case PAYOUT_REJECTED, WITHDRAWAL_FAILED -> "bi-x-circle";
                case WITHDRAWAL_COMPLETED -> "bi-bank";
                case REINVESTMENT_COMPLETED -> "bi-arrow-repeat";
                case DONATION_MADE -> "bi-heart";
                case WALLET_STATUS_CHANGED -> "bi-wallet2";
                case RENEWAL_REMINDER -> "bi-calendar-event";
            };
        }
    }

    public record TypeCount(String label, long count) { }

    private final List<Item> items = new ArrayList<>(List.of(
            new Item(1L, "Aisha Rahman", NotificationType.RENEWAL_REMINDER, "Policy due soon",
                    "POL-1001 Family Takaful Plan is due on 28 Dec 2026.", LocalDate.of(2026, 12, 12),
                    "/customer/reinvest/new?policyId=1", false),
            new Item(2L, "Aisha Rahman", NotificationType.PAYOUT_CREDITED, "Payout credited",
                    "RM 200.00 cashback was added to your wallet.", LocalDate.of(2026, 12, 9),
                    "/customer/payouts", false),
            new Item(3L, "Aisha Rahman", NotificationType.DONATION_MADE, "Donation received",
                    "You donated RM 10.00 to Children's Education Fund.", LocalDate.of(2026, 12, 5),
                    "/customer/donations/3", true),
            new Item(4L, "Daniel Tan", NotificationType.WITHDRAWAL_FAILED, "Withdrawal failed",
                    "RM 50.00 was returned to your wallet.", LocalDate.of(2026, 12, 2),
                    "/customer/withdrawals", true)));

    private final CurrentUser currentUser;

    public NotificationPageController(CurrentUser currentUser) {
        this.currentUser = currentUser;
    }

    // ---- PG-87 ----
    @GetMapping("/notifications")
    public String list(@RequestParam(defaultValue = "all") String filter, Model model) {
        List<Item> rows = mine().stream()
                .filter(n -> !"unread".equals(filter) || !n.read())
                .toList();
        model.addAttribute("rows", rows);
        model.addAttribute("filter", filter);
        model.addAttribute("page", new PageImpl<>(rows, PageRequest.of(0, 20), rows.size()));
        return "notification/list";
    }

    @GetMapping("/notifications/{id}/open")
    public String open(@PathVariable Long id) {
        Item item = own(id);
        setRead(item, true);
        // Links point to customer pages, so other roles stay on the list.
        return currentUser.is(Role.CUSTOMER) ? "redirect:" + item.link() : "redirect:/notifications";
    }

    @PostMapping("/notifications/{id}/toggle")
    public String toggle(@PathVariable Long id) {
        Item item = own(id);
        setRead(item, !item.read());
        return "redirect:/notifications";
    }

    @PostMapping("/notifications/read-all")
    public String readAll() {
        mine().forEach(n -> setRead(n, true));
        return "redirect:/notifications";
    }

    // ---- PG-88 ----
    @GetMapping("/admin/notifications")
    public String log(@RequestParam(required = false) String type,
                      @RequestParam(required = false) String recipient,
                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                      Model model) {
        List<Item> rows = items.stream()
                .filter(n -> type == null || type.isBlank() || n.type().name().equals(type))
                .filter(n -> recipient == null || n.recipient().toLowerCase(Locale.ENGLISH)
                        .contains(recipient.trim().toLowerCase(Locale.ENGLISH)))
                .filter(n -> from == null || !n.date().isBefore(from))
                .filter(n -> to == null || !n.date().isAfter(to))
                .toList();
        List<TypeCount> counts = Arrays.stream(NotificationType.values())
                .map(t -> new TypeCount(t.name().replace('_', ' '),
                        rows.stream().filter(n -> n.type() == t).count()))
                .filter(c -> c.count() > 0)
                .toList();
        model.addAttribute("rows", rows);
        model.addAttribute("counts", counts);
        model.addAttribute("types", NotificationType.values());
        model.addAttribute("type", type);
        model.addAttribute("recipient", recipient);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        model.addAttribute("page", new PageImpl<>(rows, PageRequest.of(0, 20), rows.size()));
        return "notification/log";
    }

    private List<Item> mine() {
        String me = currentUser.get().getName();
        return items.stream().filter(n -> n.recipient().equals(me)).toList();
    }

    private Item own(Long id) {
        return mine().stream().filter(n -> n.id().equals(id)).findFirst()
                .orElseThrow(() -> new NotFoundException("Notification not found"));
    }

    private void setRead(Item n, boolean read) {
        int i = items.indexOf(n);
        if (i >= 0) {
            items.set(i, new Item(n.id(), n.recipient(), n.type(), n.title(), n.message(), n.date(), n.link(), read));
        }
    }
}
