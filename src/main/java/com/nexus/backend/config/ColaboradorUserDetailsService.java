package com.nexus.backend.config;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.nexus.backend.entity.Colaborador;
import com.nexus.backend.repository.ColaboradorRepository;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class ColaboradorUserDetailsService implements UserDetailsService {

    private final ColaboradorRepository colaboradorRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        Colaborador colaborador = colaboradorRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("Colaborador com username informado: " + username + " não existe"));

        return User.withUsername(colaborador.getUsername())
            .password(colaborador.getPassword())
            .roles(colaborador.getTipoColaborador().name())
            .build();
    }
}
