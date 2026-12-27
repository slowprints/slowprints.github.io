package com.spring.store.info;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class InfoResourceTests {

	@Autowired
	MockMvc mvc;

	@Test
	void infoIsPublicAndUsesTheSharedTexts() throws Exception {
		mvc.perform(get("/info"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.nextSteps").value("Keith will process the order and email you on expected delivery date."))
			.andExpect(jsonPath("$.payment").value("You can pay upon delivery either through cash or e-transfer:"))
			.andExpect(jsonPath("$.paymentEmail").value("keith.dang11@gmail.com"))
			.andExpect(jsonPath("$.mixedColorsReductionPercent").value(50.0))
			.andExpect(jsonPath("$.mixedColors").value("Choosing a mixture of colors reduces the quantity discount by 50%. "
				+ "For example, if the quantity discount for 5 items is 10%, it is reduced to 5%."));
	}

}
