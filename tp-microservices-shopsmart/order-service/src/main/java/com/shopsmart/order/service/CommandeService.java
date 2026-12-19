package com.shopsmart.order.service;

import com.shopsmart.order.client.ReservationRequest;
import com.shopsmart.order.client.ReservationResponse;
import com.shopsmart.order.domain.Commande;
import com.shopsmart.order.exception.*;
import com.shopsmart.order.repository.CommandeRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CommandeService {

    private final CommandeRepository repository;
    private final RestClient produitClient;

    public CommandeService(CommandeRepository repository, RestClient produitClient) {
        this.repository = repository;
        this.produitClient = produitClient;
    }

    public Commande creer(Long produitId, int quantite) {
        if (quantite <= 0) {
            throw new QuantiteInvalideException();
        }
        if (produitId == null || produitId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Identifiant produit invalide");
        }
        ReservationResponse reservation;
        try {
            reservation = produitClient.post()
                    .uri("/api/produits/{id}/reserver", produitId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new ReservationRequest(quantite))
                    .retrieve()
                    .body(ReservationResponse.class);
        } catch (HttpClientErrorException.Conflict e) {
            throw new StockInsuffisantException(produitId);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ProduitIntrouvableException(produitId);
        } catch (HttpClientErrorException.BadRequest e) {
            throw new QuantiteInvalideException();
        } catch (ResourceAccessException | HttpServerErrorException e) {
            throw new CatalogueIndisponibleException();
        }
        if (reservation == null || reservation.prixUnitaire() == null) {
            throw new CatalogueIndisponibleException();
        }
        // Deux transactions indépendantes : le TP observe le cas où cette sauvegarde échoue.
        return repository.save(new Commande(produitId, quantite, reservation.prixUnitaire()));
    }

    public List<Commande> lister() {
        return repository.findAll();
    }

    public Commande trouver(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new CommandeIntrouvableException(id));
    }
}
