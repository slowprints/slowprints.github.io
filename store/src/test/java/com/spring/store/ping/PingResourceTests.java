package com.spring.store.ping;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "app.database.env-files=none")
@AutoConfigureMockMvc
class PingResourceTests {

	@Autowired
	MockMvc mvc;

	@Test
	void pingWorksWithoutLoginAndStartsNoSession() throws Exception {
		mvc.perform(get("/ping"))
			.andExpect(status().isOk())
			.andExpect(content().string("ok"))
			.andExpect(header().doesNotExist("Set-Cookie"));
	}

}
