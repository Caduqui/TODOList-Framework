package org.example.controller;

import org.example.dto.ErroResposta;
import org.example.exception.ConsultaInvalidaException;
import org.example.exception.DadosInvalidosException;
import org.example.exception.TarefaInvalidaException;
import org.example.exception.TarefaNaoEncontradaException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.List;
import java.util.Locale;

/**
 * @author Guilherme Lima Conte
 */

@RestControllerAdvice
public class TratadorErros extends ResponseEntityExceptionHandler {
    private static final Logger LOG = LoggerFactory.getLogger(TratadorErros.class);

    private final MessageSource mensagens;

    public TratadorErros(MessageSource mensagens) {
        this.mensagens = mensagens;
    }

    @ExceptionHandler
    public ResponseEntity<ErroResposta> tratar(ConsultaInvalidaException excecao, Locale idioma) {
        return ResponseEntity.badRequest().body(detalhar("consulta", excecao, idioma));
    }

    @ExceptionHandler
    public ResponseEntity<ErroResposta> tratar(TarefaInvalidaException excecao, Locale idioma) {
        return ResponseEntity.unprocessableContent().body(detalhar("tarefa", excecao, idioma));
    }

    @ExceptionHandler
    public ResponseEntity<ErroResposta> tratar(TarefaNaoEncontradaException excecao) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ErroResposta.semCampos(excecao.getMessage()));
    }

    @ExceptionHandler
    public ResponseEntity<ErroResposta> tratar(Exception excecao) {
        LOG.error("Erro não previsto", excecao);
        return ResponseEntity.internalServerError().body(ErroResposta.semCampos("Erro interno do servidor"));
    }

    // Só o id da rota é convertido pelo Spring: um id que não é número não corresponde a nenhum recurso.
    @Override
    protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException excecao, HttpHeaders cabecalhos,
                                                        HttpStatusCode codigo, WebRequest requisicao) {
        return handleExceptionInternal(excecao, null, cabecalhos, HttpStatus.NOT_FOUND, requisicao);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception excecao, Object corpo, HttpHeaders cabecalhos,
                                                             HttpStatusCode codigo, WebRequest requisicao) {
        ErroResposta erro = ErroResposta.semCampos(mensagemDe(excecao, codigo));
        return super.handleExceptionInternal(excecao, erro, cabecalhos, codigo, requisicao);
    }

    private static String mensagemDe(Exception excecao, HttpStatusCode codigo) {
        if (excecao instanceof HttpMessageNotReadableException) {
            return "O corpo da requisição deve ser um objeto JSON válido";
        }
        return switch (codigo.value()) {
            case 404 -> "Recurso não encontrado";
            case 405 -> "Método não permitido para este recurso";
            case 415 -> "O corpo da requisição deve ser enviado como application/json";
            default -> codigo.is5xxServerError() ? "Erro interno do servidor" : "Requisição inválida";
        };
    }

    private ErroResposta detalhar(String prefixo, DadosInvalidosException excecao, Locale idioma) {
        List<ErroResposta.ErroCampo> erros = excecao.getErros().entrySet().stream()
                .map(erro -> new ErroResposta.ErroCampo(erro.getKey(),
                        mensagens.getMessage(prefixo + "." + erro.getKey() + "." + erro.getValue(), null, idioma)))
                .toList();
        return new ErroResposta(excecao.getMessage(), erros);
    }
}
