package com.example.bk_mini_wallet.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

// Starts the whole application, because the documentation is generated from the real controllers.
@SpringBootTest
@AutoConfigureMockMvc
class ApiDocumentationTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void generatedDocumentationListsEveryEndpoint() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.info.title").value("Mini Wallet API"))
				.andExpect(jsonPath("$.paths['/accounts'].get").exists())
				.andExpect(jsonPath("$.paths['/accounts/{id}'].get").exists())
				.andExpect(jsonPath("$.paths['/transfers'].post").exists());
	}

	@Test
	void transferDocumentationNamesItsThreeStatusCodesAndNoOthers() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.paths['/transfers'].post.responses['201']").exists())
				.andExpect(jsonPath("$.paths['/transfers'].post.responses['422']").exists())
				.andExpect(jsonPath("$.paths['/transfers'].post.responses['400']").exists())
				.andExpect(jsonPath("$.paths['/transfers'].post.responses['404']").doesNotExist());
	}

	@Test
	void listingAccountsIsDocumentedWithOnlyA200() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.paths['/accounts'].get.responses['200']").exists())
				.andExpect(jsonPath("$.paths['/accounts'].get.responses['400']").doesNotExist())
				.andExpect(jsonPath("$.paths['/accounts'].get.responses['404']").doesNotExist());
	}

}
