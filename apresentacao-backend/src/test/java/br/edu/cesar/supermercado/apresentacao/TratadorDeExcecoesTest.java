package br.edu.cesar.supermercado.apresentacao;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

class TratadorDeExcecoesTest {

	@RestController
	static class ControladorDeTeste {
		@GetMapping("/argumento")
		void argumento() {
			throw new IllegalArgumentException("mensagem de argumento");
		}

		@GetMapping("/estado")
		void estado() {
			throw new IllegalStateException("mensagem de estado");
		}

		@GetMapping("/nulo")
		void nulo() {
			throw new NullPointerException("mensagem de nulo");
		}
	}

	private MockMvc mvc;

	@BeforeEach
	void configurar() {
		mvc = MockMvcBuilders.standaloneSetup(new ControladorDeTeste())
				.setControllerAdvice(new TratadorDeExcecoes()).build();
	}

	@Test
	void illegalArgumentViraHttp400ComMensagem() throws Exception {
		mvc.perform(get("/argumento")).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.mensagem").value("mensagem de argumento"));
	}

	@Test
	void illegalStateViraHttp400ComMensagem() throws Exception {
		mvc.perform(get("/estado")).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.mensagem").value("mensagem de estado"));
	}

	@Test
	void nullPointerViraHttp400ComMensagem() throws Exception {
		mvc.perform(get("/nulo")).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.mensagem").value("mensagem de nulo"));
	}
}
