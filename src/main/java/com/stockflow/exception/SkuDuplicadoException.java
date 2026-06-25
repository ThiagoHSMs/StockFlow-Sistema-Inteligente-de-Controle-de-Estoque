package com.stockflow.exception;

/** Lançada ao tentar cadastrar ou atualizar um produto com SKU já existente. */
public class SkuDuplicadoException extends RuntimeException {
    public SkuDuplicadoException(String sku) {
        super("Já existe um produto cadastrado com o código SKU '" + sku + "'");
    }
}
