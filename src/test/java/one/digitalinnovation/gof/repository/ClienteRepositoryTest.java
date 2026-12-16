package one.digitalinnovation.gof.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import one.digitalinnovation.gof.model.Cliente;
import one.digitalinnovation.gof.model.Endereco;

@DataJpaTest
class ClienteRepositoryTest {

	@Autowired
	private ClienteRepository clienteRepository;

	@Autowired
	private EnderecoRepository enderecoRepository;

	@Test
	void devePersistirClienteComIdentityECarregarEnderecoNoFindAll() {
		Endereco endereco = new Endereco();
		endereco.setCep("60440900");
		endereco.setLogradouro("Av. da Universidade");
		endereco.setBairro("Benfica");
		endereco.setLocalidade("Fortaleza");
		endereco.setUf("CE");
		enderecoRepository.saveAndFlush(endereco);

		Cliente cliente = new Cliente();
		cliente.setNome("Yuri Cardoso");
		cliente.setEndereco(endereco);
		Cliente salvo = clienteRepository.saveAndFlush(cliente);

		assertNotNull(salvo.getId());

		List<Cliente> todos = clienteRepository.findAll();
		assertEquals(1, todos.size());
		assertEquals("60440900", todos.get(0).getEndereco().getCep());
		assertEquals("Fortaleza", todos.get(0).getEndereco().getLocalidade());
	}

	@Test
	void deveLancarExcecaoQuandoSalvarClienteSemEndereco() {
		Cliente cliente = new Cliente();
		cliente.setNome("Sem Endereço");

		assertThrows(DataIntegrityViolationException.class,
				() -> clienteRepository.saveAndFlush(cliente));
	}
}
