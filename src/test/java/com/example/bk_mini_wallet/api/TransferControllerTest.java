package com.example.bk_mini_wallet.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.example.bk_mini_wallet.domain.Account;
import com.example.bk_mini_wallet.repository.AccountRepository;
import com.example.bk_mini_wallet.repository.InMemoryAccountRepository;
import com.example.bk_mini_wallet.service.FeePolicy;
import com.example.bk_mini_wallet.service.TransferService;

// Web slice with the real service and an empty in-memory repository.
// The startup batch is not part of the slice, so each test sets its own balances.
@WebMvcTest(TransferController.class)
@Import({ TransferService.class, FeePolicy.class, InMemoryAccountRepository.class })
class TransferControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private AccountRepository accountRepository;

	@BeforeEach
	void setUp() {
		accountRepository.save(new Account("1000000001", "Aline", 50_000));
		accountRepository.save(new Account("1000000002", "Jean", 20_000));
	}

	@Test
	void acceptedTransferReturns201WithFeeAndNewBalances() throws Exception {
		String body = """
				{"fromAccount": "1000000001", "toAccount": "1000000002", "amount": 20000}
				""";

		mockMvc.perform(post("/transfers").contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.transferId").isNotEmpty())
				.andExpect(jsonPath("$.status").value("ACCEPTED"))
				.andExpect(jsonPath("$.fee").value(200))
				.andExpect(jsonPath("$.fromBalance").value(29_800))
				.andExpect(jsonPath("$.toBalance").value(40_000));
	}

	@Test
	void rejectedTransferReturns422WithReasonAndMessage() throws Exception {
		String body = """
				{"fromAccount": "1000000001", "toAccount": "1000000002", "amount": -500}
				""";

		mockMvc.perform(post("/transfers").contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.transferId").isNotEmpty())
				.andExpect(jsonPath("$.status").value("REJECTED"))
				.andExpect(jsonPath("$.reason").value("INVALID_AMOUNT"))
				.andExpect(jsonPath("$.message").value("Amount must be greater than zero"));
	}

	@Test
	void malformedJsonReturns400WithAnErrorMessage() throws Exception {
		String body = "{\"fromAccount\": \"1000000001\", \"toAccount\": ";

		mockMvc.perform(post("/transfers").contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("Request body is missing or is not valid JSON"));
	}

	@Test
	void missingFieldReturns400NamingTheField() throws Exception {
		String body = """
				{"fromAccount": "1000000001", "toAccount": "1000000002"}
				""";

		mockMvc.perform(post("/transfers").contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("amount is required"));
	}

}
