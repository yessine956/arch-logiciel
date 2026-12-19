<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">

<head>
    <meta charset="UTF-8">
    <title>UniShop - Confirmation</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/style.css">
</head>

<body>

    <header>
        <a class="brand"
           href="${pageContext.request.contextPath}/produits">
            UniShop
        </a>
    </header>

    <main>
        <section class="detail">

            <h1>Commande enregistrée</h1>

            <p>
                Merci <strong><c:out value="${nomClient}"/></strong>,
                votre commande a été enregistrée.
            </p>

            <p>
                Numéro de commande :
                <strong>#<c:out value="${commandeId}"/></strong>
            </p>

            <p>Le stock a été mis à jour.</p>

            <c:choose>

                <c:when test="${emailEnvoye}">
                    <p style="color: green;">
                        Un e-mail de confirmation a été envoyé.
                    </p>
                </c:when>

                <c:otherwise>
                    <p style="color: orange;">
                        Votre commande est enregistrée,
                        mais l'envoi de l'e-mail a échoué.
                    </p>
                </c:otherwise>

            </c:choose>

            <a class="button"
               href="${pageContext.request.contextPath}/produits">
                Retour au catalogue
            </a>

        </section>
    </main>

</body>

</html>