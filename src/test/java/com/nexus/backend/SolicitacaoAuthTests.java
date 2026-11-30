package com.nexus.backend;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import com.nexus.backend.entity.Cliente;
import com.nexus.backend.entity.Colaborador;
import com.nexus.backend.entity.Pedido;
import com.nexus.backend.enums.ModalidadePagamento;
import com.nexus.backend.enums.StatusAprovacaoCredito;
import com.nexus.backend.enums.StatusAprovacaoDesconto;
import com.nexus.backend.enums.StatusPedido;
import com.nexus.backend.enums.TipoColaborador;
import com.nexus.backend.repository.ClienteRepository;
import com.nexus.backend.repository.ColaboradorRepository;
import com.nexus.backend.repository.PedidoRepository;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:nexus-auth-tests;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect"
})
@AutoConfigureMockMvc
public class SolicitacaoAuthTests {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ColaboradorRepository colaboradorRepository;

    @Autowired
    ClienteRepository clienteRepository;

    @Autowired
    PedidoRepository pedidoRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    private Colaborador gerente;
    private Colaborador financeiro;
    private Cliente cliente;

    @BeforeEach
    void prepararDados() {

        gerente = colaboradorRepository.findByUsername("gerente.auth")
            .orElseGet(() -> colaboradorRepository.save(Colaborador.builder()
                .name("Gerente Auth").cpf("11144477735").email("gerente.auth@nexus.com")
                .username("gerente.auth").password(passwordEncoder.encode("senha123"))
                .tipoColaborador(TipoColaborador.GERENTE).build()));

        financeiro = colaboradorRepository.findByUsername("financeiro.auth")
            .orElseGet(() -> colaboradorRepository.save(Colaborador.builder()
                .name("Financeiro Auth").cpf("52998224725").email("financeiro.auth@nexus.com")
                .username("financeiro.auth").password(passwordEncoder.encode("senha123"))
                .tipoColaborador(TipoColaborador.FINANCEIRO).build()));

        cliente = clienteRepository.findByCnpj("84697880000197")
            .orElseGet(() -> clienteRepository.save(Cliente.builder()
                .name("Cliente Auth").cnpj("84697880000197")
                .limiteDeCredito(new BigDecimal("1500.00")).build()));
    }

    @Test
    void resolverCreditoMustReturn401WhenNoCredentialsAreGiven() throws Exception {

        Pedido pedido = pedidoRepository.save(pedidoComCreditoPendente());

        mockMvc.perform(put("/pedidos/{id}/credito", pedido.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"statusAprovacaoCredito\":\"APROVADO\"}"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void resolverCreditoMustReturn401WhenPasswordIsWrong() throws Exception {

        Pedido pedido = pedidoRepository.save(pedidoComCreditoPendente());

        mockMvc.perform(put("/pedidos/{id}/credito", pedido.getId())
                .header(HttpHeaders.AUTHORIZATION, credenciaisBasicas("financeiro.auth", "senhaErrada"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"statusAprovacaoCredito\":\"APROVADO\"}"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void resolverCreditoMustReturn403WhenColaboradorIsGerente() throws Exception {

        Pedido pedido = pedidoRepository.save(pedidoComCreditoPendente());

        mockMvc.perform(put("/pedidos/{id}/credito", pedido.getId())
                .header(HttpHeaders.AUTHORIZATION, credenciaisBasicas("gerente.auth", "senha123"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"statusAprovacaoCredito\":\"APROVADO\"}"))
            .andExpect(status().isForbidden());
    }

    @Test
    void resolverCreditoMustApproveWhenColaboradorIsFinanceiro() throws Exception {

        Pedido pedido = pedidoRepository.save(pedidoComCreditoPendente());

        mockMvc.perform(put("/pedidos/{id}/credito", pedido.getId())
                .header(HttpHeaders.AUTHORIZATION, credenciaisBasicas("financeiro.auth", "senha123"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"statusAprovacaoCredito\":\"APROVADO\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.statusAprovacaoCredito").value("APROVADO"))
            .andExpect(jsonPath("$.nomeColaborador").value("Financeiro Auth"));
    }

    @Test
    void resolverDescontoMustReturn401WhenNoCredentialsAreGiven() throws Exception {

        Pedido pedido = pedidoRepository.save(pedidoComDescontoPendente());

        mockMvc.perform(put("/pedidos/{id}/desconto", pedido.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"statusAprovacaoDesconto\":\"APROVADO\"}"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void resolverDescontoMustReturn403WhenColaboradorIsFinanceiro() throws Exception {

        Pedido pedido = pedidoRepository.save(pedidoComDescontoPendente());

        mockMvc.perform(put("/pedidos/{id}/desconto", pedido.getId())
                .header(HttpHeaders.AUTHORIZATION, credenciaisBasicas("financeiro.auth", "senha123"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"statusAprovacaoDesconto\":\"APROVADO\"}"))
            .andExpect(status().isForbidden());
    }

    @Test
    void resolverDescontoMustApproveWhenColaboradorIsGerente() throws Exception {

        Pedido pedido = pedidoRepository.save(pedidoComDescontoPendente());

        mockMvc.perform(put("/pedidos/{id}/desconto", pedido.getId())
                .header(HttpHeaders.AUTHORIZATION, credenciaisBasicas("gerente.auth", "senha123"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"statusAprovacaoDesconto\":\"APROVADO\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.statusAprovacaoDesconto").value("APROVADO"))
            .andExpect(jsonPath("$.nomeColaborador").value("Gerente Auth"));
    }

    @Test
    void colaboradorCriadoPelaApiMustAuthenticate() throws Exception {

        mockMvc.perform(post("/colaboradores")
                .header(HttpHeaders.AUTHORIZATION, credenciaisBasicas("gerente.auth", "senha123"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Novo Financeiro\",\"cpf\":\"39876543253\","
                    + "\"email\":\"novo.financeiro@nexus.com\",\"username\":\"novo.financeiro\","
                    + "\"password\":\"senha123\",\"tipoColaborador\":\"FINANCEIRO\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.username").value("novo.financeiro"))
            .andExpect(jsonPath("$.password").doesNotExist());

        Pedido pedido = pedidoRepository.save(pedidoComCreditoPendente());

        mockMvc.perform(put("/pedidos/{id}/credito", pedido.getId())
                .header(HttpHeaders.AUTHORIZATION, credenciaisBasicas("novo.financeiro", "senha123"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"statusAprovacaoCredito\":\"APROVADO\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.statusAprovacaoCredito").value("APROVADO"))
            .andExpect(jsonPath("$.nomeColaborador").value("Novo Financeiro"));
    }

    private Pedido pedidoComCreditoPendente() {

        Pedido pedido = new Pedido();

        pedido.setCliente(cliente);
        pedido.setItemsPedido(new ArrayList<>());
        pedido.setModalidadePagamento(ModalidadePagamento.A_PRAZO);
        pedido.setDataVencimento(LocalDate.now().plusDays(30));
        pedido.setStatusPedido(StatusPedido.PENDENTE);
        pedido.setStatusAprovacaoDesconto(StatusAprovacaoDesconto.NAO_SOLICITADO);
        pedido.setStatusAprovacaoCredito(StatusAprovacaoCredito.PENDENTE);
        pedido.setDescontoSolicitado(BigDecimal.ZERO);
        pedido.setDescontoAutorizado(BigDecimal.ZERO);
        pedido.setValorTotal(new BigDecimal("1949.50"));
        pedido.setValorCreditoSolicitado(new BigDecimal("449.50"));

        return pedido;
    }

    private Pedido pedidoComDescontoPendente() {

        Pedido pedido = new Pedido();

        pedido.setCliente(cliente);
        pedido.setItemsPedido(new ArrayList<>());
        pedido.setModalidadePagamento(ModalidadePagamento.A_VISTA);
        pedido.setStatusPedido(StatusPedido.PENDENTE);
        pedido.setStatusAprovacaoDesconto(StatusAprovacaoDesconto.PENDENTE);
        pedido.setStatusAprovacaoCredito(StatusAprovacaoCredito.NAO_SOLICITADO);
        pedido.setDescontoSolicitado(new BigDecimal("0.10"));
        pedido.setDescontoAutorizado(BigDecimal.ZERO);
        pedido.setValorTotal(new BigDecimal("389.90"));

        return pedido;
    }

    private String credenciaisBasicas(String username, String password) {
        return "Basic " + Base64.getEncoder()
            .encodeToString((username + ":" + password).getBytes(StandardCharsets.UTF_8));
    }
}
