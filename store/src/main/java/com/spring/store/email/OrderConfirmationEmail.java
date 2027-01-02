package com.spring.store.email;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import org.springframework.web.util.HtmlUtils;

import com.spring.store.info.InfoSettings;
import com.spring.store.items.Color;
import com.spring.store.orderview.OrderDetails;

// the order confirmation email: a plain-text version and an HTML version of the same content.
// The "Next Steps" texts come from app.info.* (InfoSettings), shared with the website's Info page.
public record OrderConfirmationEmail(String to, String subject, String text, String html) {

	public static OrderConfirmationEmail from(OrderDetails order, EmailSettings settings, InfoSettings info) {
		String firstName = order.customer().firstName() != null ? order.customer().firstName() : "there";
		String subject = "Your Slow Prints order #" + order.orderId();
		return new OrderConfirmationEmail(order.customer().email(), subject,
			text(order, firstName, settings, info), html(order, firstName, settings, info));
	}

	/* ---------- plain text ---------- */

	private static String text(OrderDetails order, String firstName, EmailSettings settings, InfoSettings info) {
		StringBuilder b = new StringBuilder();
		b.append("Hello ").append(firstName).append(",\n\n");
		b.append("Thank you for shopping at Slow Prints. Here is your order summary.\n\n");
		b.append("Order #").append(order.orderId()).append("\n");
		for (OrderDetails.Line line : order.lines()) {
			b.append("  ").append(line.quantity()).append(" x ").append(describe(line))
				.append("  ").append(money(line.lineTotal()));
			if (line.discountAmount().signum() > 0) {
				b.append(" (").append(percent(line.discountPercent())).append(" off)");
			}
			b.append("\n");
		}
		if (order.totalDiscount().signum() > 0 || hasDeliveryFee(order)) {
			b.append("\nSubtotal: ").append(money(order.orderSubtotal())).append("\n");
		}
		if (order.totalDiscount().signum() > 0) {
			b.append("Quantity discount: -").append(money(order.totalDiscount())).append("\n");
		}
		if (hasDeliveryFee(order)) {
			b.append("Delivery fee: ").append(money(order.deliveryFee())).append("\n");
		}
		b.append("Total: ").append(money(order.grandTotal())).append("\n\n");
		if (order.streetAddress() != null) {
			b.append("Delivery address: ").append(order.streetAddress()).append("\n\n");
		}
		if (order.description() != null) {
			b.append("Your note: ").append(order.description()).append("\n\n");
		}
		b.append("Next Steps\n");
		b.append(info.nextSteps()).append("\n");
		b.append(info.payment()).append(" ").append(settings.paymentEmail()).append("\n\n");
		b.append("Cheers,\nKeith\n");
		return b.toString();
	}

	/* ---------- HTML (every value from the order is escaped) ---------- */

	private static String html(OrderDetails order, String firstName, EmailSettings settings, InfoSettings info) {
		StringBuilder rows = new StringBuilder();
		for (OrderDetails.Line line : order.lines()) {
			String discount = line.discountAmount().signum() > 0
				? "<br><span style=\"color:#146c43;font-size:12px\">" + percent(line.discountPercent()) + " quantity discount</span>"
				: "";
			rows.append("<tr>")
				.append(td(esc(describe(line)), "left"))
				.append(td(String.valueOf(line.quantity()), "center"))
				.append(td(money(line.lineTotal()) + discount, "right"))
				.append("</tr>");
		}
		StringBuilder totals = new StringBuilder();
		if (order.totalDiscount().signum() > 0 || hasDeliveryFee(order)) {
			totals.append(totalRow("Subtotal", money(order.orderSubtotal()), false));
		}
		if (order.totalDiscount().signum() > 0) {
			totals.append(totalRow("Quantity discount", "-" + money(order.totalDiscount()), false));
		}
		if (hasDeliveryFee(order)) {
			totals.append(totalRow("Delivery fee", money(order.deliveryFee()), false));
		}
		totals.append(totalRow("Total", money(order.grandTotal()), true));

		String address = order.streetAddress() == null ? ""
			: "<p style=\"margin:16px 0\"><strong>Delivery address:</strong> " + esc(order.streetAddress()) + "</p>";
		String note = order.description() == null ? ""
			: "<p style=\"margin:16px 0;white-space:pre-line\"><strong>Your note:</strong> " + esc(order.description()) + "</p>";

		return """
			<!doctype html>
			<html><body style="margin:0;padding:24px;background:#f6f6f6;font-family:Arial,Helvetica,sans-serif;color:#222">
			<div style="max-width:560px;margin:0 auto;background:#fff;border-radius:8px;padding:24px">
			<p style="margin:0 0 12px">Hello %s,</p>
			<p style="margin:0 0 16px">Thank you for shopping at Slow Prints. Here is your order summary.</p>
			<h2 style="font-size:18px;margin:0 0 8px">Order #%d</h2>
			<table style="width:100%%;border-collapse:collapse;font-size:14px">
			<thead><tr>%s%s%s</tr></thead>
			<tbody>%s</tbody>
			<tfoot>%s</tfoot>
			</table>
			%s%s
			<h3 style="font-size:16px;margin:20px 0 6px">Next Steps</h3>
			<p style="margin:0 0 6px">%s</p>
			<p style="margin:0 0 16px">%s <strong>%s</strong></p>
			<p style="margin:0">Cheers,<br>Keith</p>
			</div>
			</body></html>
			""".formatted(esc(firstName), order.orderId(),
				th("Item", "left"), th("Qty", "center"), th("Price", "right"),
				rows, totals, address, note, esc(info.nextSteps()), esc(info.payment()), esc(settings.paymentEmail()));
	}

	private static String th(String label, String align) {
		return "<th style=\"text-align:" + align + ";border-bottom:2px solid #ddd;padding:6px 4px\">" + label + "</th>";
	}

	private static String td(String content, String align) {
		return "<td style=\"text-align:" + align + ";border-bottom:1px solid #eee;padding:6px 4px;vertical-align:top\">"
			+ content + "</td>";
	}

	private static String totalRow(String label, String amount, boolean bold) {
		String weight = bold ? "font-weight:bold;" : "";
		return "<tr><td colspan=\"2\" style=\"" + weight + "padding:6px 4px\">" + label + "</td>"
			+ "<td style=\"" + weight + "text-align:right;padding:6px 4px\">" + amount + "</td></tr>";
	}

	/* ---------- formatting ---------- */

	// "Black"; "Black base, white top"; "Black bottom, white, green top"; null for no colours
	static String coloursText(List<Color> colors) {
		if (colors == null || colors.isEmpty()) return null;
		List<String> names = colors.stream().map(c -> label(c.name())).toList();
		if (names.size() == 1) return names.get(0);
		StringBuilder t = new StringBuilder(names.get(0)).append(names.size() == 2 ? " base" : " bottom");
		for (int k = 1; k < names.size(); k++) {
			t.append(", ").append(names.get(k).toLowerCase(Locale.ROOT));
		}
		return t.append(" top").toString();
	}

	// "Cup Holder (Size 2, Black) - description: "Luffy" (script)";
	// layers: "Bookmark (Black base, white top)", "Bookmark (Black bottom, white, green top)"; sets: "... - as a set: "one of each colour""
	public static String describe(OrderDetails.Line line) {
		StringBuilder d = new StringBuilder(titleCase(line.itemName()));
		StringBuilder details = new StringBuilder();
		if (line.multipleSizes() && line.size() != null) {
			details.append("Size ").append(line.size());
		}
		String colours = coloursText(line.colors());
		if (colours != null) {
			if (details.length() > 0) details.append(", ");
			details.append(colours);
		}
		if (details.length() > 0) d.append(" (").append(details).append(")");
		if (line.customText() != null && !line.customText().isBlank()) {
			d.append(" - description: \"").append(line.customText()).append("\"");
			if (line.customFont() != null) d.append(" (").append(label(line.customFont().name()).toLowerCase(Locale.ROOT)).append(")");
		}
		if (line.set()) {
			d.append(" - as a set");
			if (line.setText() != null && !line.setText().isBlank()) d.append(": \"").append(line.setText()).append("\"");
		}
		return d.toString();
	}

	private static String titleCase(String s) {
		return Arrays.stream(s.split(" "))
			.map(w -> w.isEmpty() ? w : Character.toUpperCase(w.charAt(0)) + w.substring(1))
			.collect(Collectors.joining(" "));
	}

	// BLUE_GREY -> Blue grey
	private static String label(String enumName) {
		String s = enumName.toLowerCase(Locale.ROOT).replace('_', ' ');
		return Character.toUpperCase(s.charAt(0)) + s.substring(1);
	}

	private static String money(BigDecimal amount) {
		return "$" + amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
	}

	private static String percent(double p) {
		return BigDecimal.valueOf(p).stripTrailingZeros().toPlainString() + "%";
	}

	private static String esc(String s) {
		return HtmlUtils.htmlEscape(s);
	}

	private static boolean hasDeliveryFee(OrderDetails order) {
		return order.deliveryFee() != null && order.deliveryFee().signum() > 0;
	}

}
