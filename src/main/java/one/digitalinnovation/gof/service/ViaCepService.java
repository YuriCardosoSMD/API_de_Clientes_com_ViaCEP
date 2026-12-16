package one.digitalinnovation.gof.service;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import one.digitalinnovation.gof.dto.ViaCepResponse;

@FeignClient(name = "viacep", url = "${viacep.url:https://viacep.com.br/ws}")
public interface ViaCepService {

	@GetMapping("/{cep}/json/")
	ViaCepResponse consultarCep(@PathVariable("cep") String cep);
}
