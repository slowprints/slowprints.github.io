package com.spring.store.gallery;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class GalleryLinksResourceTests {

	@Autowired
	MockMvc mvc;

	@Test
	void instagramAndYoutubeStartEmptyAndGuestsCanRead() throws Exception {
		mvc.perform(get("/instagram").with(httpBasic("guest", "guest")))
			.andExpect(status().isOk())
			.andExpect(content().json("[]"));
		mvc.perform(get("/youtube").with(httpBasic("guest", "guest")))
			.andExpect(status().isOk())
			.andExpect(content().json("[]"));
	}

	@Test
	void itemJsonHasTheNewOptions() throws Exception {
		mvc.perform(get("/item/1").with(httpBasic("guest", "guest")))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.hasSet").value(false))
			.andExpect(jsonPath("$.dualColour").value(false))
			.andExpect(jsonPath("$.noColour").value(false));
	}

}
