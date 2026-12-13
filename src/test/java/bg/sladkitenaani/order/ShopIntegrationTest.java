package bg.sladkitenaani.order;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
		"app.offices.sync-on-startup=false",
		"app.admin.email=qwe@qwe.com",
		"app.admin.password=asd123"
})
@AutoConfigureMockMvc
@Testcontainers
class ShopIntegrationTest {

	@Container
	@ServiceConnection
	static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:16-alpine");

	@Autowired
	private MockMvc mockMvc;

	@Test
	void guestOrderWithTheSamePhoneJoinsTheRegisteredHistory() throws Exception {
		mockMvc.perform(get("/api/products"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(6));

		MvcResult registered = mockMvc.perform(post("/api/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"firstName":"Мария","lastName":"Петрова","email":"maria@example.com","password":"secret12","city":"Пловдив","phone":"0898123456"}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.profile.phone").value("+359898123456"))
				.andReturn();
		String token = token(registered.getResponse().getContentAsString());
		String readyOn = LocalDate.now().plusDays(3).toString();

		mockMvc.perform(post("/api/orders")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(order("0898123456", "11111111-1111-4111-8111-111111111111", 4, readyOn)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.placedAsGuest").value(false))
				.andExpect(jsonPath("$.itemCount").value(4))
				.andExpect(jsonPath("$.total").value(34.0))
				.andExpect(jsonPath("$.deliveryFee").value(0));

		mockMvc.perform(post("/api/orders")
						.contentType(MediaType.APPLICATION_JSON)
						.content(order("+359898123456", "22222222-2222-4222-8222-222222222222", 3, readyOn)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.placedAsGuest").value(true))
				.andExpect(jsonPath("$.customerCookieCount").value(7));

		mockMvc.perform(get("/api/orders/mine").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalCookies").value(7))
				.andExpect(jsonPath("$.orders.length()").value(2));

		mockMvc.perform(get("/api/orders/mine"))
				.andExpect(status().isUnauthorized());

		MvcResult adminLogin = mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email":"qwe@qwe.com","password":"asd123"}
								"""))
				.andExpect(status().isOk())
				.andReturn();
		String admin = token(adminLogin.getResponse().getContentAsString());

		MvcResult orders = mockMvc.perform(get("/api/admin/orders").header("Authorization", "Bearer " + admin))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2))
				.andReturn();
		String orderId = orders.getResponse().getContentAsString().split("\"id\":\"")[1].split("\"")[0];

		mockMvc.perform(patch("/api/admin/orders/" + orderId + "/status")
						.header("Authorization", "Bearer " + admin)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"status\":\"CONFIRMED\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("CONFIRMED"));

		mockMvc.perform(get("/api/admin/orders").header("Authorization", "Bearer " + token))
				.andExpect(status().isForbidden());

		mockMvc.perform(post("/api/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"firstName":"Друг","lastName":"Човек","email":"other@example.com","password":"secret12","city":"София","phone":"+359898123456"}
								"""))
				.andExpect(status().isConflict());
	}

	private static String order(String phone, String productId, int quantity, String readyOn) {
		return """
				{
				  "firstName":"Мария",
				  "lastName":"Петрова",
				  "phone":"%s",
				  "city":"Ямбол",
				  "address":"ул. Марица 1",
				  "deliveryMethod":"ADDRESS",
				  "readyOn":"%s",
				  "saveToProfile":false,
				  "items":[{"productId":"%s","quantity":%d}]
				}
				""".formatted(phone, readyOn, productId, quantity);
	}

	private static String token(String json) {
		return json.split("\"token\":\"")[1].split("\"")[0];
	}
}
