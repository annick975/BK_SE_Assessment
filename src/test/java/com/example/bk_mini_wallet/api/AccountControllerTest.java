package com.example.bk_mini_wallet.api;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.bk_mini_wallet.domain.Account;
import com.example.bk_mini_wallet.repository.AccountRepository;

// Web slice: only the controller is started. The repository is a mock, so the startup batch plays no part.
@WebMvcTest(AccountController.class)
class AccountControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private AccountRepository accountRepository;

	@Test
	void allAccountsAreReturnedInRepositoryOrder() throws Exception {
		when(accountRepository.findAll()).thenReturn(List.of(
				new Account("1000000002", "Jean", 20_000),
				new Account("1000000001", "Aline", 5_000)));

		mockMvc.perform(get("/accounts"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2))
				.andExpect(jsonPath("$[0].accountNumber").value("1000000002"))
				.andExpect(jsonPath("$[0].name").value("Jean"))
				.andExpect(jsonPath("$[0].balance").value(20_000))
				.andExpect(jsonPath("$[1].accountNumber").value("1000000001"))
				.andExpect(jsonPath("$[1].name").value("Aline"))
				.andExpect(jsonPath("$[1].balance").value(5_000));
	}

	@Test
	void noAccountsReturnsAnEmptyList() throws Exception {
		when(accountRepository.findAll()).thenReturn(List.of());

		mockMvc.perform(get("/accounts"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(0));
	}

	@Test
	void knownAccountReturns200WithItsDetails() throws Exception {
		when(accountRepository.findByAccountNumber("1000000001"))
				.thenReturn(Optional.of(new Account("1000000001", "Aline", 5_000)));

		mockMvc.perform(get("/accounts/1000000001"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.accountNumber").value("1000000001"))
				.andExpect(jsonPath("$.name").value("Aline"))
				.andExpect(jsonPath("$.balance").value(5_000));
	}

	@Test
	void unknownAccountReturns404WithAnErrorMessage() throws Exception {
		when(accountRepository.findByAccountNumber("9999999999")).thenReturn(Optional.empty());

		mockMvc.perform(get("/accounts/9999999999"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.error").value("Account 9999999999 does not exist"));
	}

}
