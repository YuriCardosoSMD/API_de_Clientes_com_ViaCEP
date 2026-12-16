package one.digitalinnovation.gof.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.support.TransactionOperations;

import one.digitalinnovation.gof.dto.ClienteRequest;
import one.digitalinnovation.gof.dto.ClienteResponse;
import one.digitalinnovation.gof.exception.ClienteNotFoundException;
import one.digitalinnovation.gof.model.Cliente;
import one.digitalinnovation.gof.model.Endereco;
import one.digitalinnovation.gof.repository.ClienteRepository;
import one.digitalinnovation.gof.service.EnderecoResolver;

@ExtendWith(MockitoExtension.class)
class ClienteServiceImplTest {

	@Mock
	private ClienteRepository clienteRepository;

	@Mock
	private EnderecoResolver enderecoResolver;

	private ClienteServiceImpl clienteService;

	@BeforeEach
	void setUp() {
		clienteService = new ClienteServiceImpl(
				clienteRepository,
				enderecoResolver,
				TransactionOperations.withoutTransaction()
		);
	}

	@Test
	void deveInserirClienteComTrimNoNome() {
		Endereco endereco = criarEndereco("60440900");
		Cliente clienteSalvo = criarCliente(1L, "Yuri Cardoso", endereco);

		when(enderecoResolver.resolver("60440-900")).thenReturn(endereco);
		when(clienteRepository.save(any(Cliente.class))).thenReturn(clienteSalvo);

		ClienteResponse response = clienteService.inserir(new ClienteRequest("  Yuri Cardoso  ", "60440-900"));

		assertNotNull(response);
		assertEquals(1L, response.id());
		assertEquals("Yuri Cardoso", response.nome());
		assertEquals("60440900", response.endereco().cep());
		verify(enderecoResolver).resolver("60440-900");
		verify(clienteRepository).save(any(Cliente.class));
	}

	@Test
	void deveBuscarTodosClientes() {
		Endereco endereco = criarEndereco("60440900");
		when(clienteRepository.findAll()).thenReturn(List.of(criarCliente(1L, "Ana", endereco)));

		List<ClienteResponse> clientes = clienteService.buscarTodos();

		assertEquals(1, clientes.size());
		assertEquals("Ana", clientes.get(0).nome());
	}

	@Test
	void deveBuscarClientePorIdExistente() {
		Endereco endereco = criarEndereco("60440900");
		when(clienteRepository.findById(1L)).thenReturn(Optional.of(criarCliente(1L, "Ana", endereco)));

		ClienteResponse response = clienteService.buscarPorId(1L);

		assertEquals(1L, response.id());
		assertEquals("Ana", response.nome());
	}

	@Test
	void deveLancarClienteNotFoundExceptionAoBuscarIdInexistente() {
		when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

		assertThrows(ClienteNotFoundException.class, () -> clienteService.buscarPorId(99L));
	}

	@Test
	void deveAtualizarClienteExistente() {
		Endereco endereco = criarEndereco("60440900");
		Cliente existente = criarCliente(1L, "Nome Antigo", endereco);
		Cliente atualizado = criarCliente(1L, "Nome Novo", endereco);

		when(clienteRepository.existsById(1L)).thenReturn(true);
		when(enderecoResolver.resolver("60440900")).thenReturn(endereco);
		when(clienteRepository.findById(1L)).thenReturn(Optional.of(existente));
		when(clienteRepository.save(any(Cliente.class))).thenReturn(atualizado);

		ClienteResponse response = clienteService.atualizar(1L, new ClienteRequest("Nome Novo", "60440900"));

		assertEquals("Nome Novo", response.nome());
	}

	@Test
	void deveLancarClienteNotFoundExceptionAoAtualizarIdInexistente() {
		when(clienteRepository.existsById(99L)).thenReturn(false);

		assertThrows(ClienteNotFoundException.class,
				() -> clienteService.atualizar(99L, new ClienteRequest("Nome", "60440900")));
		verify(enderecoResolver, never()).resolver(any());
	}

	@Test
	void deveDeletarClienteExistente() {
		when(clienteRepository.existsById(1L)).thenReturn(true);

		clienteService.deletar(1L);

		verify(clienteRepository).deleteById(1L);
	}

	@Test
	void deveLancarClienteNotFoundExceptionAoDeletarIdInexistente() {
		when(clienteRepository.existsById(99L)).thenReturn(false);

		assertThrows(ClienteNotFoundException.class, () -> clienteService.deletar(99L));
		verify(clienteRepository, never()).deleteById(any());
	}

	private Endereco criarEndereco(String cep) {
		Endereco endereco = new Endereco();
		endereco.setCep(cep);
		endereco.setLogradouro("Av. da Universidade");
		endereco.setBairro("Benfica");
		endereco.setLocalidade("Fortaleza");
		endereco.setUf("CE");
		return endereco;
	}

	private Cliente criarCliente(Long id, String nome, Endereco endereco) {
		Cliente cliente = new Cliente();
		cliente.setId(id);
		cliente.setNome(nome);
		cliente.setEndereco(endereco);
		return cliente;
	}
}
