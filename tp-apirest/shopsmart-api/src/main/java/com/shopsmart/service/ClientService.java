package com.shopsmart.service;

import com.shopsmart.dto.ClientRequestDTO;
import com.shopsmart.dto.ClientResponseDTO;
import com.shopsmart.entity.Client;
import com.shopsmart.exception.BusinessException;
import com.shopsmart.exception.ResourceNotFoundException;
import com.shopsmart.mapper.ClientMapper;
import com.shopsmart.repository.ClientRepository;
import com.shopsmart.repository.CommandeRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClientService {

    private final ClientRepository clientRepository;
    private final ClientMapper mapper;
    private final CommandeRepository commandeRepository;

    public ClientService(ClientRepository clientRepository,
                        CommandeRepository commandeRepository,
                        ClientMapper mapper) {
        this.clientRepository = clientRepository;
        this.commandeRepository = commandeRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<ClientResponseDTO> findAll() {
        return clientRepository.findAll().stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClientResponseDTO findById(Long id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client introuvable avec l'id " + id));
        return mapper.toResponse(client);
    }

    @Transactional
    public ClientResponseDTO create(ClientRequestDTO dto) {
        if (clientRepository.existsByEmailIgnoreCase(dto.email())) {
            throw new BusinessException("Un client avec cet email existe déjà");
        }
        Client client = mapper.toEntity(dto);
        return mapper.toResponse(clientRepository.save(client));
    }

    @Transactional
    public ClientResponseDTO update(Long id, ClientRequestDTO dto) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client introuvable avec l'id " + id));
        if (clientRepository.existsByEmailIgnoreCaseAndIdNot(dto.email(), id)) {
            throw new BusinessException("Un autre client utilise déjà cet email");
        }
        mapper.copy(dto, client);
        return mapper.toResponse(clientRepository.save(client));
    }

    @Transactional
    public void delete(Long id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client introuvable avec l'id " + id));
        if (commandeRepository.existsByClientId(id)) {
            throw new BusinessException("Suppression impossible : ce client a des commandes");
        }
        clientRepository.delete(client);
    }
}