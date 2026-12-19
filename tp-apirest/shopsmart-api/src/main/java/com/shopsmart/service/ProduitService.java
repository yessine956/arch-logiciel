package com.shopsmart.service;

import com.shopsmart.dto.ProduitRequestDTO;
import com.shopsmart.dto.ProduitResponseDTO;
import com.shopsmart.entity.Produit;
import com.shopsmart.exception.BusinessException;
import com.shopsmart.exception.ResourceNotFoundException;
import com.shopsmart.mapper.ProduitMapper;
import com.shopsmart.repository.LigneCommandeRepository;
import com.shopsmart.repository.ProduitRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProduitService {

    private final ProduitRepository produitRepository;
    private final ProduitMapper mapper;
    private final LigneCommandeRepository ligneCommandeRepository;

    public ProduitService(ProduitRepository produitRepository,
                      LigneCommandeRepository ligneCommandeRepository,
                      ProduitMapper mapper) {
    this.produitRepository = produitRepository;
    this.ligneCommandeRepository = ligneCommandeRepository;
    this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<ProduitResponseDTO> findAll(String categorie) {
        Sort sort = Sort.by("nom");
        List<Produit> produits = (categorie == null || categorie.isBlank())
                ? produitRepository.findAll(sort)
                : produitRepository.findByCategorieIgnoreCase(categorie, sort);
        return produits.stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProduitResponseDTO findById(Long id) {
        return mapper.toResponse(getOrThrow(id));
    }

    @Transactional
    public ProduitResponseDTO create(ProduitRequestDTO dto) {
        verifierRegles(dto);
        if (produitRepository.existsByReferenceIgnoreCase(dto.reference())) {
            throw new BusinessException("Un produit avec cette référence existe déjà");
        }
        Produit produit = mapper.toEntity(dto);
        return mapper.toResponse(produitRepository.save(produit));
    }

    @Transactional
    public ProduitResponseDTO update(Long id, ProduitRequestDTO dto) {
        Produit produit = getOrThrow(id);
        verifierRegles(dto);
        if (produitRepository.existsByReferenceIgnoreCaseAndIdNot(dto.reference(), id)) {
            throw new BusinessException("Un autre produit utilise déjà cette référence");
        }
        mapper.copy(dto, produit);
        return mapper.toResponse(produitRepository.save(produit));
    }

    @Transactional
    public void delete(Long id) {
        Produit produit = getOrThrow(id);
        if (ligneCommandeRepository.existsByProduitId(id)) {
            throw new BusinessException("Suppression impossible : ce produit figure dans des commandes");
        }
        produitRepository.delete(produit);
    }

    private Produit getOrThrow(Long id) {
        return produitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produit introuvable avec l'id " + id));
    }

    private void verifierRegles(ProduitRequestDTO dto) {
        if (dto.prix() == null || dto.prix().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Le prix doit être strictement supérieur à 0");
        }
        if (dto.stock() == null || dto.stock() < 0) {
            throw new BusinessException("Le stock doit être supérieur ou égal à 0");
        }
    }
}