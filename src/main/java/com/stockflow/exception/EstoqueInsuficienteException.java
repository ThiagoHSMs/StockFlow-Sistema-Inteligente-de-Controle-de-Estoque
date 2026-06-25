package com.stockflow.exception;

/**
 * Lançada quando uma saída de estoque é solicitada com quantidade maior
 * do que a quantidade atualmente disponível do produto.
 */
public class EstoqueInsuficienteException extends RuntimeException {
    public EstoqueInsuficienteException(String produtoNome, Integer quantidadeAtual, Integer quantidadeSolicitada) {
        super("Estoque insuficiente para o produto '" + produtoNome + "'. Disponível: "
                + quantidadeAtual + ", solicitado: " + quantidadeSolicitada);
    }
}
