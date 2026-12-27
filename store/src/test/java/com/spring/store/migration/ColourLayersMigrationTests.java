package com.spring.store.migration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

// V9 must carry existing data over: b_dual_colour/b_no_colour -> colour_layers, color/top_color -> colors
class ColourLayersMigrationTests {

	@Test
	void v9CopiesOldColourSettingsAndOrderLineColours() {
		DriverManagerDataSource ds = new DriverManagerDataSource("jdbc:h2:mem:v9migration;DB_CLOSE_DELAY=-1", "sa", "");
		Flyway.configure().dataSource(ds).target("8").load().migrate();
		JdbcTemplate jdbc = new JdbcTemplate(ds);

		jdbc.update("UPDATE item SET b_dual_colour = TRUE WHERE id = 1");
		jdbc.update("UPDATE item SET b_no_colour = TRUE, b_dual_colour = TRUE WHERE id = 3"); // no colour wins
		int lineId = jdbc.queryForObject("SELECT MIN(item_line_id) FROM item_line", Integer.class);
		List<Object[]> lines = new ArrayList<>();
		lines.add(new Object[] { "BLACK", null });
		lines.add(new Object[] { "BLACK", "GREEN" });
		lines.add(new Object[] { null, null });
		for (Object[] l : lines) {
			jdbc.update("INSERT INTO order_items_line (order_id, item_line_id, quantity, color, top_color, b_set) "
				+ "VALUES (1, ?, 1, ?, ?, FALSE)", lineId, l[0], l[1]);
		}

		Flyway.configure().dataSource(ds).load().migrate();

		Map<Integer, Integer> layers = new java.util.HashMap<>();
		jdbc.query("SELECT id, colour_layers FROM item", rs -> {
			layers.put(rs.getInt(1), rs.getInt(2));
		});
		assertEquals(2, layers.get(1));
		assertEquals(0, layers.get(3));
		assertEquals(1, layers.get(2));

		List<String> colors = jdbc.queryForList("SELECT colors FROM order_items_line ORDER BY id", String.class);
		assertEquals("BLACK", colors.get(0));
		assertEquals("BLACK,GREEN", colors.get(1));
		assertNull(colors.get(2));
	}

}
