package br.com.fiap.laudoapi.infra.handler;

import br.com.fiap.laudoapi.core.exceptions.AcessoNegadoException;
import br.com.fiap.laudoapi.core.exceptions.LaudoJaRecebidoException;
import br.com.fiap.laudoapi.core.exceptions.LaudoNaoEncontradoException;
import br.com.fiap.laudoapi.core.exceptions.VersaoFuturaJaExisteException;
import br.com.fiap.laudoapi.infra.handler.dto.ErrorResponseDTO;
import br.com.fiap.laudoapi.infra.handler.dto.MethodArgumentNotValidResponseDTO;
import ca.uhn.fhir.parser.DataFormatException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final JsonMapper jsonMapper;

    @Override
    public void commence(HttpServletRequest pHttpServletRequest, HttpServletResponse pHttpServletResponse, AuthenticationException ex) throws IOException {

        var response = new ErrorResponseDTO(
                HttpStatus.UNAUTHORIZED.value(),
                "Não Autenticado!",
                pHttpServletRequest.getRequestURI(),
                "/LaudoAPI/problems/nao-autenticado",
                "Envie um token JWT válido no cabeçalho Authorization!");

        escrever(pHttpServletResponse, HttpStatus.UNAUTHORIZED, response);
    }

    @Override
    public void handle(HttpServletRequest pHttpServletRequest, HttpServletResponse pHttpServletResponse, AccessDeniedException ex) throws IOException {

        var response = new ErrorResponseDTO(
                HttpStatus.FORBIDDEN.value(),
                "Acesso Negado!",
                pHttpServletRequest.getRequestURI(),
                "/LaudoAPI/problems/acesso-negado",
                "O seu papel não tem permissão para esta operação!");

        escrever(pHttpServletResponse, HttpStatus.FORBIDDEN, response);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDTO> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex, HttpServletRequest pHttpServletRequest) {

        var errors = ex.getFieldErrors()
                .stream()
                .map(fieldError -> new MethodArgumentNotValidResponseDTO(fieldError.getField(), fieldError.isBindingFailure() ? "O valor informado para " + fieldError.getField() + " é inválido!" : fieldError.getDefaultMessage()))
                .toList();

        var response = new ErrorResponseDTO(
                HttpStatus.BAD_REQUEST.value(),
                "Erro de Validação!",
                pHttpServletRequest.getRequestURI(),
                "/LaudoAPI/problems/erro-de-validacao",
                "A requisição contém dados inválidos!",
                errors);

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponseDTO> handleConstraintViolationException(ConstraintViolationException ex, HttpServletRequest pHttpServletRequest) {

        var errors = ex.getConstraintViolations()
                .stream()
                .map(violacao -> new MethodArgumentNotValidResponseDTO(violacao.getPropertyPath().toString(), violacao.getMessage()))
                .sorted(Comparator.comparing(MethodArgumentNotValidResponseDTO::campo))
                .toList();

        var response = new ErrorResponseDTO(
                HttpStatus.BAD_REQUEST.value(),
                "Erro de Validação!",
                pHttpServletRequest.getRequestURI(),
                "/LaudoAPI/problems/erro-de-validacao",
                "A requisição contém dados inválidos!",
                errors);

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponseDTO> handleHttpMessageNotReadableException(HttpMessageNotReadableException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponseDTO(
                HttpStatus.BAD_REQUEST.value(),
                "Requisição Inválida!",
                pHttpServletRequest.getRequestURI(),
                "/LaudoAPI/problems/requisicao-ilegivel",
                "O corpo da requisição está ausente ou mal formatado!",
                ex.getMostSpecificCause().getMessage());

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(DataFormatException.class)
    public ResponseEntity<ErrorResponseDTO> handleDataFormatException(DataFormatException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponseDTO(
                HttpStatus.BAD_REQUEST.value(),
                "Recurso FHIR Inválido!",
                pHttpServletRequest.getRequestURI(),
                "/LaudoAPI/problems/recurso-fhir-invalido",
                "O corpo da requisição não é um DiagnosticReport FHIR R4 válido!",
                ex.getMessage());

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponseDTO> handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponseDTO(
                HttpStatus.BAD_REQUEST.value(),
                "Parâmetro Inválido!",
                pHttpServletRequest.getRequestURI(),
                "/LaudoAPI/problems/parametro-invalido",
                "O parâmetro " + ex.getName() + " tem um valor inválido!");

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponseDTO> handleIllegalArgumentException(IllegalArgumentException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponseDTO(
                HttpStatus.BAD_REQUEST.value(),
                "Requisição Inválida!",
                pHttpServletRequest.getRequestURI(),
                "/LaudoAPI/problems/argumento-invalido",
                ex.getMessage());

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(AcessoNegadoException.class)
    public ResponseEntity<ErrorResponseDTO> handleAcessoNegadoException(AcessoNegadoException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponseDTO(
                HttpStatus.FORBIDDEN.value(),
                "Acesso Negado!",
                pHttpServletRequest.getRequestURI(),
                "/LaudoAPI/problems/acesso-negado",
                ex.getMessage());

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleEntityNotFoundException(EntityNotFoundException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponseDTO(
                HttpStatus.NOT_FOUND.value(),
                "Registro Não Encontrado!",
                pHttpServletRequest.getRequestURI(),
                "/LaudoAPI/problems/registro-nao-encontrado",
                "Não foi possível localizar um registro com o ID informado!");

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleNoResourceFoundException(NoResourceFoundException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponseDTO(
                HttpStatus.NOT_FOUND.value(),
                "Recurso Não Encontrado!",
                pHttpServletRequest.getRequestURI(),
                "/LaudoAPI/problems/recurso-nao-encontrado",
                "O endpoint informado não existe!");

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(LaudoNaoEncontradoException.class)
    public ResponseEntity<ErrorResponseDTO> handleLaudoNaoEncontradoException(LaudoNaoEncontradoException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponseDTO(
                HttpStatus.NOT_FOUND.value(),
                "Laudo Não Encontrado!",
                pHttpServletRequest.getRequestURI(),
                "/LaudoAPI/problems/laudo-nao-encontrado",
                ex.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(LaudoJaRecebidoException.class)
    public ResponseEntity<ErrorResponseDTO> handleLaudoJaRecebidoException(LaudoJaRecebidoException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponseDTO(
                HttpStatus.CONFLICT.value(),
                "Laudo Já Recebido!",
                pHttpServletRequest.getRequestURI(),
                "/LaudoAPI/problems/laudo-ja-recebido",
                ex.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(VersaoFuturaJaExisteException.class)
    public ResponseEntity<ErrorResponseDTO> handleVersaoFuturaJaExisteException(VersaoFuturaJaExisteException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponseDTO(
                HttpStatus.CONFLICT.value(),
                "Versão Futura Já Existe!",
                pHttpServletRequest.getRequestURI(),
                "/LaudoAPI/problems/versao-futura-ja-existe",
                ex.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponseDTO> handleDataIntegrityViolationException(DataIntegrityViolationException ex, HttpServletRequest pHttpServletRequest) {

        log.warn("Violação de integridade: {}", ex.getMostSpecificCause().getMessage());

        var response = new ErrorResponseDTO(
                HttpStatus.CONFLICT.value(),
                "Conflito de Dados!",
                pHttpServletRequest.getRequestURI(),
                "/LaudoAPI/problems/conflito-de-dados",
                "A operação viola uma restrição dos dados já gravados!");

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> handleException(Exception ex, HttpServletRequest pHttpServletRequest) {

        log.error("Erro inesperado em {}", pHttpServletRequest.getRequestURI(), ex);

        var response = new ErrorResponseDTO(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Erro Interno no Servidor!",
                pHttpServletRequest.getRequestURI(),
                "/LaudoAPI/problems/erro-interno",
                "Ocorreu um erro inesperado. Tente novamente mais tarde!");

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    private void escrever(HttpServletResponse pHttpServletResponse, HttpStatus status, ErrorResponseDTO response) throws IOException {
        pHttpServletResponse.setStatus(status.value());
        pHttpServletResponse.setCharacterEncoding(StandardCharsets.UTF_8.name());
        pHttpServletResponse.setContentType(MediaType.APPLICATION_JSON_VALUE);
        pHttpServletResponse.getWriter().write(jsonMapper.writeValueAsString(response));
    }
}