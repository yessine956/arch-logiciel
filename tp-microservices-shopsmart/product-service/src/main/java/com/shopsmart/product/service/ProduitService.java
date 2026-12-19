package com.shopsmart.product.service;

import com.shopsmart.product.domain.Produit;
import com.shopsmart.product.dto.ReservationResponse;
import com.shopsmart.product.exception.*;
import com.shopsmart.product.repository.ProduitRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProduitService {

    private final ProduitRepository repository;

    public ProduitService(ProduitRepository repository) {
        this.repository = repository;
    }

    public List<Produit> lister() {
        return repository.findAll();
    }

    public Produit trouver(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ProduitIntrouvableException(id));
    }

    @Transactional
    public ReservationResponse reserver(Long id, int quantite) {
        if (quantite <= 0) {
            throw new QuantiteInvalideException();
        }
        // Verrouillage de la ligne pour éviter deux réservations concurrentes.
        Produit produit = repository.trouverPourReservation(id)
                .orElseThrow(() -> new ProduitIntrouvableException(id));
        if (produit.getStock() < quantite) {
            throw new StockInsuffisantException(id, produit.getStock());
        }
        produit.setStock(produit.getStock() - quantite);
        return new ReservationResponse(produit.getId(), quantite,
                produit.getPrix(), produit.getStock());
    }
}
