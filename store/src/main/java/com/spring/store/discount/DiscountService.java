package com.spring.store.discount;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.spring.store.itemline.ItemLine;
import com.spring.store.itemline.ItemLineRepository;
import com.spring.store.order.Order;
import com.spring.store.order.OrderRepository;
import com.spring.store.orderitemsline.OrderItemsLine;
import com.spring.store.orderitemsline.OrderItemsLineRepository;

@Service
public class DiscountService {

	private static final int SCALE = 2;
	private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;
	private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

	private final OrderRepository orderRepository;
	private final OrderItemsLineRepository orderItemsLineRepository;
	private final ItemLineRepository itemLineRepository;
	private final DiscountRuleRepository discountRuleRepository;
	private final DiscountSettings settings;

	public DiscountService(OrderRepository orderRepository,
			OrderItemsLineRepository orderItemsLineRepository,
			ItemLineRepository itemLineRepository,
			DiscountRuleRepository discountRuleRepository,
			DiscountSettings settings) {
		this.settings = settings;
		this.orderRepository = orderRepository;
		this.orderItemsLineRepository = orderItemsLineRepository;
		this.itemLineRepository = itemLineRepository;
		this.discountRuleRepository = discountRuleRepository;
	}

	public OrderDiscountBreakdown calculate(int orderId) {
		Order order = orderRepository.findById(orderId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order " + orderId + " not found"));

		List<OrderItemsLine> lines = orderItemsLineRepository.findByOrderIdOrderByIdAsc(orderId);

		// bulk-resolve unit prices in one query (no N+1)
		Set<Integer> itemLineIds = lines.stream()
			.map(OrderItemsLine::getItemLineId)
			.collect(Collectors.toSet());
		Map<Integer, ItemLine> itemLinesById = itemLineRepository.findAllById(itemLineIds).stream()
			.collect(Collectors.toMap(ItemLine::getItemLineId, il -> il));

		// a mixture of colors: the same item line (one size of one design) ordered in more than one colour
		// combination. Printing one design in one colour costs less, so these lines get a smaller discount
		Set<Integer> mixedItemLineIds = mixedItemLineIds(lines);

		// per-line working data + combined quantity per price bucket
		List<Working> working = new ArrayList<>();
		Map<String, Integer> qtyByPriceKey = new HashMap<>();
		for (OrderItemsLine line : lines) {
			ItemLine itemLine = itemLinesById.get(line.getItemLineId());
			// soft FK: if the item line was deleted, default unit price to 0 but keep the line
			BigDecimal unitPrice = itemLine != null ? normalize(itemLine.getPrice()) : normalize(0.0);
			BigDecimal lineSubtotal = unitPrice.multiply(BigDecimal.valueOf(line.getQuantity()))
				.setScale(SCALE, ROUNDING);

			// which item the line belongs to (all its sizes); a deleted item line counts on its own
			String itemKey = itemLine != null ? "item:" + itemLine.getItemId() : "line:" + line.getItemLineId();
			working.add(new Working(line.getItemLineId(), itemKey, line.getQuantity(), unitPrice, lineSubtotal,
				mixedItemLineIds.contains(line.getItemLineId())));
			qtyByPriceKey.merge(priceKey(unitPrice), line.getQuantity(), Integer::sum);
		}

		// active, usable rules split by kind
		List<DiscountRule> universalRules = new ArrayList<>();
		List<DiscountRule> priceRules = new ArrayList<>();
		for (DiscountRule rule : discountRuleRepository.findByActiveTrue()) {
			if (!isUsable(rule)) {
				continue;
			}
			if (rule.isBApplyAll()) {
				universalRules.add(rule);
			} else if (rule.getPrice() != null) {
				priceRules.add(rule);
			}
		}

		// discount percent for each line, in the same order as working
		List<Double> percents = new ArrayList<>();
		if (!universalRules.isEmpty()) {
			// universal mode (price rules are switched off): the rules apply to every item, but each item counts
			// on its own: its quantity (all sizes and colours together) picks the best qualifying percent for its lines
			Map<String, Integer> qtyByItem = new HashMap<>();
			for (Working w : working) {
				qtyByItem.merge(w.itemKey, w.quantity, Integer::sum);
			}
			for (Working w : working) {
				int itemQty = qtyByItem.get(w.itemKey);
				double best = 0;
				for (DiscountRule rule : universalRules) {
					if (itemQty >= rule.getMinQuantity()) {
						best = Math.max(best, clampPercent(rule.getDiscountPercent()));
					}
				}
				percents.add(best);
			}
		} else {
			// price mode: which price buckets qualify, and at what discount (best percent wins if multiple rules)
			Map<String, Double> qualifyingPriceDiscount = new HashMap<>();
			for (DiscountRule rule : priceRules) {
				String key = priceKey(normalize(rule.getPrice()));
				int bucketQty = qtyByPriceKey.getOrDefault(key, 0);
				if (bucketQty >= rule.getMinQuantity()) {
					qualifyingPriceDiscount.merge(key, clampPercent(rule.getDiscountPercent()), Math::max);
				}
			}
			for (Working w : working) {
				percents.add(qualifyingPriceDiscount.getOrDefault(priceKey(w.unitPrice), 0.0));
			}
		}

		// build the breakdown
		List<LineBreakdown> lineBreakdowns = new ArrayList<>();
		BigDecimal orderSubtotal = BigDecimal.ZERO;
		BigDecimal totalDiscount = BigDecimal.ZERO;

		for (int i = 0; i < working.size(); i++) {
			Working w = working.get(i);
			double percent = percents.get(i);
			if (w.mixed) {
				percent = percent * settings.mixedColorsFactor();
			}

			BigDecimal discountAmount = w.lineSubtotal
				.multiply(BigDecimal.valueOf(percent))
				.divide(HUNDRED, SCALE, ROUNDING);
			BigDecimal lineTotal = w.lineSubtotal.subtract(discountAmount).setScale(SCALE, ROUNDING);

			lineBreakdowns.add(new LineBreakdown(w.itemLineId, w.quantity, w.unitPrice,
				w.lineSubtotal, percent, discountAmount, lineTotal));

			orderSubtotal = orderSubtotal.add(w.lineSubtotal);
			totalDiscount = totalDiscount.add(discountAmount);
		}

		orderSubtotal = orderSubtotal.setScale(SCALE, ROUNDING);
		totalDiscount = totalDiscount.setScale(SCALE, ROUNDING);
		BigDecimal deliveryFee = (order.getDeliveryFee() == null ? BigDecimal.ZERO : order.getDeliveryFee()).setScale(SCALE, ROUNDING);
		BigDecimal grandTotal = orderSubtotal.subtract(totalDiscount).add(deliveryFee).setScale(SCALE, ROUNDING);

		return new OrderDiscountBreakdown(orderId, lineBreakdowns, orderSubtotal, totalDiscount, deliveryFee,
			grandTotal);
	}

	// item lines that appear with more than one colour combination (lines without a colour never count)
	static Set<Integer> mixedItemLineIds(List<OrderItemsLine> lines) {
		Map<Integer, Set<List<?>>> combinations = new HashMap<>();
		for (OrderItemsLine line : lines) {
			if (line.getColors() == null || line.getColors().isEmpty()) {
				continue;
			}
			combinations.computeIfAbsent(line.getItemLineId(), id -> new HashSet<>()).add(List.copyOf(line.getColors()));
		}
		Set<Integer> mixed = new HashSet<>();
		combinations.forEach((id, combos) -> {
			if (combos.size() > 1) {
				mixed.add(id);
			}
		});
		return mixed;
	}

	// a rule with no real threshold or no real discount is ignored
	private boolean isUsable(DiscountRule rule) {
		return rule.getMinQuantity() >= 1 && rule.getDiscountPercent() > 0;
	}

	private double clampPercent(double percent) {
		if (percent <= 0) {
			return 0;
		}
		return Math.min(percent, 100);
	}

	// money normalized to 2dp HALF_UP via Double.toString-based valueOf (avoids binary noise)
	private BigDecimal normalize(double value) {
		return BigDecimal.valueOf(value).setScale(SCALE, ROUNDING);
	}

	// stable key for price-bucket grouping; never compares raw doubles
	private String priceKey(BigDecimal normalizedPrice) {
		return normalizedPrice.toPlainString();
	}

	// internal per-line scratch record
	private record Working(int itemLineId, String itemKey, int quantity, BigDecimal unitPrice, BigDecimal lineSubtotal, boolean mixed) {
	}

}
