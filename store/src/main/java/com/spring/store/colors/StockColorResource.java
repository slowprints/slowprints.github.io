package com.spring.store.colors;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.spring.store.items.Color;

@RestController
public class StockColorResource {

	private final ColorSettings colorSettings;
	private final StockColorRepository stockColorRepository;

	public StockColorResource(ColorSettings colorSettings, StockColorRepository stockColorRepository) {
		this.colorSettings = colorSettings;
		this.stockColorRepository = stockColorRepository;
	}

	// how the site offers colors: perItem=false -> these in-stock colors for every item;
	// perItem=true -> each item's own colors (Item.colors) and this list is not used
	public record ColorOptions(boolean perItem, List<Color> available) {
	}

	@GetMapping("/colors")
	public ColorOptions getColors() {
		List<Color> available = stockColorRepository.findByAvailableTrue().stream()
			.map(StockColor::getColor)
			.sorted() // enum order: the site's display order
			.toList();
		return new ColorOptions(colorSettings.perItem(), available);
	}

}
