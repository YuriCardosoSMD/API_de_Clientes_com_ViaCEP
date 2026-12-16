package one.digitalinnovation.gof.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionOperations;

import one.digitalinnovation.gof.dto.ClienteRequest;
import one.digitalinnovation.gof.dto.ClienteResponse;
import one.digitalinnovation.gof.exception.ClienteNotFoundException;
import one.digitalinnovation.gof.model.Cliente;
import one.digitalinnovation.gof.model.Endereco;
import one.digitalinnovation.gof.repository.ClienteRepository;
import one.digitalinnovation.gof.service.ClienteService;
import one.digitalinnovation.gof.service.EnderecoResolver;

@Service
public class ClienteServiceImpl implements ClienteService {

	private final ClienteRepository clienteRepository;
	private final EnderecoResolver enderecoResolver;
	private final TransactionOperations transactionOperations;

	public ClienteServiceImpl(
			ClienteRepository clienteRepository,
			EnderecoResolver enderecoResolver,
			TransactionOperations transactionOperations) {
		this.clienteRepository = clienteRepository;
		this.enderecoResolver = enderecoResolver;
		this.transactionOperations = transactionOperations;
	}

	@Override
	@Transactional(readOnly = true)
	public List<ClienteResponse> buscarTodos() {
		return clienteRepository.findAll().stream()
				.map(ClienteResponse::from)
				.toList();
	}

	@Override
	@Transactional(readOnly = true)
	public ClienteResponse buscarPorId(Long id) {
		Cliente cliente = clienteRepository.findById(id)
				.orElseThrow(() -> new ClienteNotFoundException(id));
		return ClienteResponse.from(cliente);
	}

	@Override
	public ClienteResponse inserir(ClienteRequest request) {
		Endereco endereco = enderecoResolver.resolver(request.cep());
		return transactionOperations.execute(status -> {
			Cliente cliente = new Cliente();
			cliente.setNome(request.nome().trim());
			cliente.setEndereco(endereco);
			return ClienteResponse.from(clienteRepository.save(cliente));
		});
	}

	@Override
	public ClienteResponse atualizar(Long id, ClienteRequest request) {
		if (!clienteRepository.existsById(id)) {
			throw new ClienteNotFoundException(id);
		}
		Endereco endereco = enderecoResolver.resolver(request.cep());
		return transactionOperations.execute(status -> {
			Cliente cliente = clienteRepository.findById(id)
					.orElseThrow(() -> new ClienteNotFoundException(id));
			cliente.setNome(request.nome().trim());
			cliente.setEndereco(endereco);
			return ClienteResponse.from(clienteRepository.save(cliente));
		});
	}

	@Override
	@Transactional
	public void deletar(Long id) {
		if (!clienteRepository.existsById(id)) {
			throw new ClienteNotFoundException(id);
		}
		clienteRepository.deleteById(id);
	}
}
