package com.shopsmart.service;

import com.shopsmart.dto.CommandeRequestDTO;
import com.shopsmart.dto.CommandeResponseDTO;
import com.shopsmart.dto.LigneCommandeRequestDTO;
import com.shopsmart.entity.*;
import com.shopsmart.exception.BusinessException;
import com.shopsmart.exception.ResourceNotFoundException;
import com.shopsmart.exception.StockInsuffisantException;
import com.shopsmart.mapper.CommandeMapper;
import com.shopsmart.repository.ClientRepository;
import com.shopsmart.repository.CommandeRepository;
import com.shopsmart.repository.ProduitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CommandeService {

    private final CommandeRepository commandeRepository;
    private final ClientRepository clientRepository;
    private final ProduitRepository produitRepository;
    private final CommandeMapper mapper;

    public CommandeService(CommandeRepository commandeRepository,
                           ClientRepository clientRepository,
                           ProduitRepository produitRepository,
                           CommandeMapper mapper) {
        this.commandeRepository = commandeRepository;
        this.clientRepository = clientRepository;
        this.produitRepository = produitRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<CommandeResponseDTO> findAll() {
        return commandeRepository.findAll().stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CommandeResponseDTO findById(Long id) {
        return mapper.toResponse(getOrThrow(id));
    }

    @Transactional
    public CommandeResponseDTO create(CommandeRequestDTO dto) {
        Client client = clientRepository.findById(dto.clientId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Client introuvable avec l'id " + dto.clientId()));

        Commande commande = new Commande();
        commande.setClient(client);
        commande.setStatut(StatutCommande.EN_ATTENTE);
        commande.setDateCommande(LocalDateTime.now());

        for (LigneCommandeRequestDTO l : dto.lignes()) {
            Produit produit = produitRepository.findById(l.produitId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Produit introuvable avec l'id " + l.produitId()));

            if (produit.getStock() < l.quantite()) {
                throw new StockInsuffisantException("Stock insuffisant pour « " + produit.getNom()
                        + " » : demandé " + l.quantite() + ", disponible " + produit.getStock());
            }
            produit.setStock(produit.getStock() - l.quantite());

            LigneCommande ligne = new LigneCommande();
            ligne.setProduit(produit);
            ligne.setQuantite(l.quantite());
            ligne.setPrixUnitaire(produit.getPrix());
            commande.addLigne(ligne);
        }

        return mapper.toResponse(commandeRepository.save(commande));
    }

    @Transactional
    public CommandeResponseDTO changerStatut(Long id, StatutCommande cible) {
        Commande commande = getOrThrow(id);
        StatutCommande actuel = commande.getStatut();

        if (!actuel.peutPasserA(cible)) {
            throw new BusinessException("Transition interdite : " + actuel + " -> " + cible);
        }

        if (cible == StatutCommande.ANNULEE) {
            for (LigneCommande ligne : commande.getLignes()) {
                Produit produit = ligne.getProduit();
                produit.setStock(produit.getStock() + ligne.getQuantite());
            }
        }

        commande.setStatut(cible);
        return mapper.toResponse(commande);
    }

    private Commande getOrThrow(Long id) {
        return commandeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Commande introuvable avec l'id " + id));
    }
}