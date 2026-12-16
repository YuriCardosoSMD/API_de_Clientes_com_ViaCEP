package one.digitalinnovation.gof.service;

import java.util.Optional;

import one.digitalinnovation.gof.model.Endereco;

public interface CepProvider {

	String nome();

	Optional<Endereco> buscar(String cep);
}
