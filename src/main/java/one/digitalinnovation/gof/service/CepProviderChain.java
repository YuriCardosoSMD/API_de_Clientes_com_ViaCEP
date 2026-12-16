package one.digitalinnovation.gof.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import one.digitalinnovation.gof.exception.CepNotFoundException;
import one.digitalinnovation.gof.exception.CepProviderException;
import one.digitalinnovation.gof.model.Endereco;

@Component
public class CepProviderChain {

	private static final Logger log = LoggerFactory.getLogger(CepProviderChain.class);

	private final Map<String, CepProvider> providersPorNome;
	private final List<String> ordemProvedores;

	public CepProviderChain(
			List<CepProvider> providers,
			@Value("${cep.providers:viacep,brasilapi}") List<String> ordemProvedores) {
		this.providersPorNome = providers.stream()
				.collect(Collectors.toMap(
						p -> p.nome().toLowerCase(),
						Function.identity()
				));
		this.ordemProvedores = ordemProvedores;
	}

	public Endereco buscar(String cep) {
		CepProviderException ultimaExcecao = null;
		boolean algumRespondeuSemErro = false;

		for (String nomeProvedor : ordemProvedores) {
			CepProvider provider = providersPorNome.get(nomeProvedor.trim().toLowerCase());
			if (provider == null) {
				log.warn("Provedor de CEP configurado não encontrado: {}", nomeProvedor);
				continue;
			}

			try {
				Optional<Endereco> resultado = provider.buscar(cep);
				algumRespondeuSemErro = true;
				if (resultado.isPresent()) {
					return resultado.get();
				}
			} catch (CepProviderException ex) {
				log.warn("Provedor '{}' falhou ao consultar o CEP {}: {}", provider.nome(), cep, ex.getMessage());
				ultimaExcecao = ex;
			}
		}

		if (algumRespondeuSemErro) {
			throw new CepNotFoundException(cep);
		}

		if (ultimaExcecao != null) {
			throw ultimaExcecao;
		}

		throw new CepProviderException("Nenhum provedor de CEP válido está configurado.");
	}
}
