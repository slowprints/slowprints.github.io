package com.spring.store.checkout;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.spring.store.colors.ColorSettings;
import com.spring.store.colors.StockColor;
import com.spring.store.colors.StockColorRepository;
import com.spring.store.discount.DiscountService;
import com.spring.store.email.EmailSettings;
import com.spring.store.email.OrderPlacedEvent;
import com.spring.store.discount.OrderDiscountBreakdown;
import com.spring.store.itemline.ItemLine;
import com.spring.store.itemline.ItemLineRepository;
import com.spring.store.items.Color;
import com.spring.store.items.Item;
import com.spring.store.items.ItemRepository;
import com.spring.store.order.Order;
import com.spring.store.order.OrderRepository;
import com.spring.store.orderitemsline.OrderItemsLine;
import com.spring.store.orderitemsline.OrderItemsLineRepository;
import com.spring.store.customer.Customer;
import com.spring.store.customer.CustomerRepository;

@Service
public class CheckoutService {

	private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
	private static final int MAX_NAME = 100;
	private static final int MAX_EMAIL = 255;
	private static final int MAX_ADDRESS = 255;
	private static final int MAX_QUANTITY = 999;
	private static final int MAX_DESCRIPTION = 1000;
	private static final int MAX_CUSTOM_TEXT = 500;
	private static final int MAX_SET_TEXT = 500;

	private final CustomerRepository customerRepository;
	private final OrderRepository orderRepository;
	private final OrderItemsLineRepository orderItemsLineRepository;
	private final ItemLineRepository itemLineRepository;
	private final ItemRepository itemRepository;
	private final DiscountService discountService;
	private final ApplicationEventPublisher events;
	private final EmailSettings emailSettings;
	private final ColorSettings colorSettings;
	private final StockColorRepository stockColorRepository;

	public CheckoutService(CustomerRepository customerRepository, OrderRepository orderRepository,
			OrderItemsLineRepository orderItemsLineRepository, ItemLineRepository itemLineRepository,
			ItemRepository itemRepository, DiscountService discountService,
			ApplicationEventPublisher events, EmailSettings emailSettings,
			ColorSettings colorSettings, StockColorRepository stockColorRepository) {
		this.customerRepository = customerRepository;
		this.orderRepository = orderRepository;
		this.orderItemsLineRepository = orderItemsLineRepository;
		this.itemLineRepository = itemLineRepository;
		this.itemRepository = itemRepository;
		this.discountService = discountService;
		this.events = events;
		this.emailSettings = emailSettings;
		this.colorSettings = colorSettings;
		this.stockColorRepository = stockColorRepository;
	}

	// customer + order + order lines are saved together: if anything fails, nothing is saved
	@Transactional
	public CheckoutResponse checkout(CheckoutRequest request) {
		String firstName = requireText(request.firstName(), "First name", MAX_NAME);
		String lastName = requireText(request.lastName(), "Last name", MAX_NAME);
		String streetAddress = requireText(request.streetAddress(), "Street address", MAX_ADDRESS);
		String email = requireText(request.email(), "Email", MAX_EMAIL);
		if (!EMAIL.matcher(email).matches()) {
			throw badRequest("Email is not valid");
		}
		String description = optionalText(request.description(), "Description", MAX_DESCRIPTION);
		List<CheckoutRequest.Line> lines = request.lines();
		if (lines == null || lines.isEmpty()) {
			throw badRequest("Cart is empty");
		}
		List<OrderLineValues> values = validateLines(lines);

		// returning customer (same email) -> reuse their row and refresh their name
		Customer customer = customerRepository.findByEmailIgnoreCase(email)
			.orElseGet(() -> new Customer(firstName, lastName, email));
		customer.setFirstName(firstName);
		customer.setLastName(lastName);
		customer = customerRepository.save(customer);

		Order newOrder = new Order(customer.getCustomerId(), streetAddress, false);
		newOrder.setDescription(description);
		Order order = orderRepository.save(newOrder);

		for (OrderLineValues v : values) {
			orderItemsLineRepository.save(new OrderItemsLine(order.getId(), v.line().itemLineId(),
				v.line().quantity(), v.color(), v.topColor(), v.customText(), null, v.set(), v.setText()));
		}

		// the confirmation email goes out only after this transaction commits (see OrderConfirmationListener)
		events.publishEvent(new OrderPlacedEvent(order.getId()));

		OrderDiscountBreakdown totals = discountService.calculate(order.getId());
		return new CheckoutResponse(order.getId(), customer.getCustomerId(),
			totals.orderSubtotal(), totals.totalDiscount(), totals.grandTotal(), emailSettings.enabled());
	}

	// a cart line after validation, with the optional fields cleaned up (blank -> null, ignored when not allowed)
	private record OrderLineValues(CheckoutRequest.Line line, Color color, Color topColor, String customText, boolean set,
			String setText) {
	}

	// every line must reference a real item line, a sane quantity, and a color that's offered:
	// an in-stock color from the colors table, or (with app.colors.per-item=true) one of the item's own colors.
	// Dual-colour items need a top colour too; no-colour items get none; custom items need the customer's description.
	private List<OrderLineValues> validateLines(List<CheckoutRequest.Line> lines) {
		Set<Integer> itemLineIds = lines.stream()
			.map(CheckoutRequest.Line::itemLineId)
			.collect(Collectors.toSet());
		Map<Integer, ItemLine> itemLines = itemLineRepository.findAllById(itemLineIds).stream()
			.collect(Collectors.toMap(ItemLine::getItemLineId, Function.identity()));
		Set<Integer> itemIds = itemLines.values().stream()
			.map(ItemLine::getItemId)
			.collect(Collectors.toSet());
		Map<Integer, Item> items = itemRepository.findAllById(itemIds).stream()
			.collect(Collectors.toMap(Item::getId, Function.identity()));
		Set<Color> inStock = colorSettings.perItem() ? Set.of()
			: stockColorRepository.findByAvailableTrue().stream().map(StockColor::getColor).collect(Collectors.toSet());

		List<OrderLineValues> values = new ArrayList<>();
		for (CheckoutRequest.Line line : lines) {
			ItemLine itemLine = itemLines.get(line.itemLineId());
			if (itemLine == null) {
				throw badRequest("Item line " + line.itemLineId() + " does not exist");
			}
			if (line.quantity() < 1 || line.quantity() > MAX_QUANTITY) {
				throw badRequest("Quantity must be between 1 and " + MAX_QUANTITY);
			}
			Item item = items.get(itemLine.getItemId());
			if (item == null) {
				throw badRequest("Item for item line " + line.itemLineId() + " does not exist");
			}
			// colour: none for no-colour items (anything sent is ignored), otherwise required and offered;
			// dual-colour items need a top colour too
			Color color = null;
			Color topColor = null;
			if (!item.isBNoColour()) {
				if (line.color() == null) {
					throw badRequest("Pick a color for " + item.getName());
				}
				Set<Color> offered = colorSettings.perItem() ? item.getColors() : inStock;
				if (!offered.contains(line.color())) {
					throw badRequest(item.getName() + " is not available in " + line.color());
				}
				color = line.color();
				if (item.isBDualColour()) {
					if (line.topColor() == null) {
						throw badRequest("Pick a top colour for " + item.getName());
					}
					if (!offered.contains(line.topColor())) {
						throw badRequest(item.getName() + " is not available in " + line.topColor());
					}
					topColor = line.topColor();
				}
			}

			String customText = null;
			if (item.isCustom()) {
				customText = requireText(line.customText(), "A description of your " + item.getName(), MAX_CUSTOM_TEXT);
			}

			boolean set = item.isBHasSet() && line.set();
			String setText = set ? optionalText(line.setText(), "Set details", MAX_SET_TEXT) : null;

			values.add(new OrderLineValues(line, color, topColor, customText, set, setText));
		}
		return values;
	}

	private String requireText(String value, String field, int maxLength) {
		if (value == null || value.isBlank()) {
			throw badRequest(field + " is required");
		}
		String trimmed = value.trim();
		if (trimmed.length() > maxLength) {
			throw badRequest(field + " must be at most " + maxLength + " characters");
		}
		return trimmed;
	}

	// blank -> null; otherwise trimmed and length-checked
	private String optionalText(String value, String field, int maxLength) {
		if (value == null || value.isBlank()) {
			return null;
		}
		String trimmed = value.trim();
		if (trimmed.length() > maxLength) {
			throw badRequest(field + " must be at most " + maxLength + " characters");
		}
		return trimmed;
	}

	private ResponseStatusException badRequest(String message) {
		return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
	}

}
