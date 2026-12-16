package one.digitalinnovation.gof.service;

import java.util.List;

import one.digitalinnovation.gof.dto.ClienteRequest;
import one.digitalinnovation.gof.dto.ClienteResponse;

public interface ClienteService {

	List<ClienteResponse> buscarTodos();

	ClienteResponse buscarPorId(Long id);

	ClienteResponse inserir(ClienteRequest request);

	ClienteResponse atualizar(Long id, ClienteRequest request);

	void deletar(Long id);
}
