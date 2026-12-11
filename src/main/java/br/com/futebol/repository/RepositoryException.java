package br.com.futebol.repository;

/** Envolve os erros de SQL para o menu mostrar uma mensagem amigável. */
public class RepositoryException extends RuntimeException {

    public RepositoryException(String mensagem, Throwable causa) {
        super(mensagem + ": " + causa.getMessage(), causa);
    }
}
