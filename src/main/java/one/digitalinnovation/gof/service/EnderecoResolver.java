package one.digitalinnovation.gof.service;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import one.digitalinnovation.gof.model.Endereco;
import one.digitalinnovation.gof.repository.EnderecoRepository;

@Component
public class EnderecoResolver {

	private final EnderecoRepository enderecoRepository;
	private final CepProviderChain cepProviderChain;

	public EnderecoResolver(EnderecoRepository enderecoRepository, CepProviderChain cepProviderChain) {
		this.enderecoRepository = enderecoRepository;
		this.cepProviderChain = cepProviderChain;
	}

	public Endereco resolver(String cepBruto) {
		String cepNormalizado = cepBruto.replaceAll("\\D", "");
		return enderecoRepository.findById(cepNormalizado)
				.orElseGet(() -> consultarESalvar(cepNormalizado));
	}

	private Endereco consultarESalvar(String cepNormalizado) {
		Endereco novoEndereco = cepProviderChain.buscar(cepNormalizado);
		try {
			return enderecoRepository.saveAndFlush(novoEndereco);
		} catch (DataIntegrityViolationException ex) {
			return enderecoRepository.findById(cepNormalizado)
					.orElseThrow(() -> ex);
		}
	}
}
