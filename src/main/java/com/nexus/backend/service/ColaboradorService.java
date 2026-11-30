package com.nexus.backend.service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

import org.springframework.stereotype.Service;

import com.nexus.backend.dtos.ColaboradorCriarRequest;
import com.nexus.backend.dtos.ColaboradorCriarResponse;
import com.nexus.backend.dtos.ColaboradorDeletarResponse;
import com.nexus.backend.dtos.ColaboradorEditarRequest;
import com.nexus.backend.dtos.ColaboradorEditarResponse;
import com.nexus.backend.dtos.ColaboradorListarResponse;
import com.nexus.backend.dtos.ColaboradorReativarResponse;
import com.nexus.backend.entity.Colaborador;
import com.nexus.backend.enums.TipoColaborador;
import com.nexus.backend.exceptions.ColaboradorAlreadyCadastradoException;
import com.nexus.backend.exceptions.ColaboradorDesativadoException;
import com.nexus.backend.exceptions.ColaboradorNaoPodeDesativarASiMesmoException;
import com.nexus.backend.exceptions.ColaboradorNotFoundException;
import com.nexus.backend.exceptions.CpfJaCadastradoOutroColaboradorException;
import com.nexus.backend.exceptions.EmailJaCadastradoOutroColaboradorException;
import com.nexus.backend.exceptions.UltimoGerenteException;
import com.nexus.backend.exceptions.UsernameJaCadastradoException;
import com.nexus.backend.mappers.ColaboradorMapper;
import com.nexus.backend.repository.ColaboradorRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;

@RequiredArgsConstructor 
@Service
public class ColaboradorService {
    private final ColaboradorRepository colaboradorRepository;
    private final ColaboradorMapper colaboradorMapper;
    private final PasswordEncoder passwordEncoder;

    public ColaboradorCriarResponse criar(ColaboradorCriarRequest novoColaborador) {

        Optional<Colaborador> colaboradorDesativadoPorNome = colaboradorRepository.findDesativadoByName(novoColaborador.name());
        if (colaboradorDesativadoPorNome.isPresent())
            throw new ColaboradorDesativadoException(colaboradorDesativadoPorNome.get().getId());

        Optional<Colaborador> colaboradorDesativadoPorEmail = colaboradorRepository.findDesativadoByEmail(novoColaborador.email());
        if (colaboradorDesativadoPorEmail.isPresent())
            throw new ColaboradorDesativadoException(colaboradorDesativadoPorEmail.get().getId());

        Optional<Colaborador> colaboradorDesativadoPorCpf = colaboradorRepository.findDesativadoByCpf(novoColaborador.cpf());
        if (colaboradorDesativadoPorCpf.isPresent())
            throw new ColaboradorDesativadoException(colaboradorDesativadoPorCpf.get().getId());

        if (colaboradorRepository.existsByName(novoColaborador.name()))
            throw new ColaboradorAlreadyCadastradoException(novoColaborador.name());

        if (colaboradorRepository.existsByCpf(novoColaborador.cpf()))
            throw new CpfJaCadastradoOutroColaboradorException(novoColaborador.cpf());

        if (colaboradorRepository.existsByEmail(novoColaborador.email()))
            throw new EmailJaCadastradoOutroColaboradorException(novoColaborador.email());

        Optional<Colaborador> colaboradorDesativadoPorUsername = colaboradorRepository.findDesativadoByUsername(novoColaborador.username());
        if (colaboradorDesativadoPorUsername.isPresent())
            throw new ColaboradorDesativadoException(colaboradorDesativadoPorUsername.get().getId());

        if (colaboradorRepository.existsByUsername(novoColaborador.username()))
            throw new UsernameJaCadastradoException(novoColaborador.username());

        Colaborador colaborador = colaboradorMapper.toEntity(novoColaborador);
        colaborador.setPassword(passwordEncoder.encode(novoColaborador.password()));
        Colaborador persistedColaborador = colaboradorRepository.save(colaborador);
        return colaboradorMapper.toDTO(persistedColaborador);
        
    }

    public List<ColaboradorListarResponse> listarDesativados() {
        return colaboradorMapper.toDTO(colaboradorRepository.findDesativados());
    }

    public List<ColaboradorListarResponse> listar(){
        List<Colaborador> colaboradores = colaboradorRepository.findAll();
        return colaboradorMapper.toDTO(colaboradores);
    }

    public ColaboradorEditarResponse editar(Long idColaborador, ColaboradorEditarRequest dto) {
        Colaborador colaborador = colaboradorRepository.findById(idColaborador).orElseThrow(() -> new ColaboradorNotFoundException(idColaborador));

        if (colaborador.getTipoColaborador() == TipoColaborador.GERENTE
                && dto.tipoColaborador() != null
                && dto.tipoColaborador() != TipoColaborador.GERENTE
                && ehUltimoGerenteAtivo())
            throw new UltimoGerenteException();

        validarCampoUnicoNaoPertenceADesativado(dto.name(), colaborador.getName(), colaboradorRepository::findDesativadoByName);
        validarCampoUnicoNaoPertenceADesativado(dto.email(), colaborador.getEmail(), colaboradorRepository::findDesativadoByEmail);
        validarCampoUnicoNaoPertenceADesativado(dto.username(), colaborador.getUsername(), colaboradorRepository::findDesativadoByUsername);

        if (dto.name() != null && !Objects.equals(colaborador.getName(), dto.name()) && colaboradorRepository.existsByName(dto.name()))
            throw new ColaboradorAlreadyCadastradoException(dto.name());

        if (dto.cpf() != null && !Objects.equals(colaborador.getCpf(), dto.cpf()) && colaboradorRepository.existsByCpf(dto.cpf()))
            throw new CpfJaCadastradoOutroColaboradorException(dto.cpf());

        if (dto.email() != null && !Objects.equals(colaborador.getEmail(), dto.email()) && colaboradorRepository.existsByEmail(dto.email()))
            throw new EmailJaCadastradoOutroColaboradorException(dto.email());

        if (dto.username() != null && !Objects.equals(colaborador.getUsername(), dto.username()) && colaboradorRepository.existsByUsername(dto.username()))
            throw new UsernameJaCadastradoException(dto.username());

        colaboradorMapper.editarEntity(dto, colaborador);

        if (dto.password() != null)
            colaborador.setPassword(passwordEncoder.encode(dto.password()));

        colaboradorRepository.save(colaborador);
        
        return colaboradorMapper.toEditarDTO(colaborador);
    }

    @Transactional 
    public ColaboradorDeletarResponse deletar(Long idColaborador, String usernameLogado) {
        Colaborador colaborador = colaboradorRepository.findById(idColaborador).orElseThrow(() -> new ColaboradorNotFoundException(idColaborador));

        if (colaborador.getUsername().equals(usernameLogado))
            throw new ColaboradorNaoPodeDesativarASiMesmoException();

        if (colaborador.getTipoColaborador() == TipoColaborador.GERENTE && ehUltimoGerenteAtivo())
            throw new UltimoGerenteException();

        colaboradorRepository.delete(colaborador);
        
        return colaboradorMapper.toDeletarDTO(colaborador);
    }

    @Transactional
    public ColaboradorReativarResponse reativar(Long idColaborador) {
        Colaborador colaborador = colaboradorRepository.findByIdIncludingDeleted(idColaborador).orElseThrow(() -> new ColaboradorNotFoundException(idColaborador));

        colaboradorRepository.reativar(idColaborador);

        return colaboradorMapper.toReativarDTO(colaborador);
    }

    private boolean ehUltimoGerenteAtivo() {
        return colaboradorRepository.countByTipoColaborador(TipoColaborador.GERENTE) <= 1;
    }

    private void validarCampoUnicoNaoPertenceADesativado(String valorNovo, String valorAtual, Function<String, Optional<Colaborador>> buscarDesativado) {
        if (valorNovo == null || Objects.equals(valorNovo, valorAtual))
            return;

        Optional<Colaborador> desativado = buscarDesativado.apply(valorNovo);
        if (desativado.isPresent())
            throw new ColaboradorDesativadoException(desativado.get().getId());
    }
  
}
