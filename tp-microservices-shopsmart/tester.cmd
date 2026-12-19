@echo off
setlocal
echo =========================================
echo ShopSmart - Tests via la gateway :8083
echo =========================================
echo 1. Produits - attendu 200
curl.exe -sS -i http://localhost:8083/api/produits
echo.
echo 2. Produit inexistant - attendu 404
curl.exe -sS -i http://localhost:8083/api/produits/999
echo.
echo 3. Quantite 0 - attendu 400
curl.exe -sS -i -X POST "http://localhost:8083/api/produits/1/reserver" -H "Content-Type: application/json" -d "{\"quantite\":0}"
echo.
echo 4. Commande de 3 cahiers - attendu 201
curl.exe -sS -i -X POST "http://localhost:8083/api/commandes" -H "Content-Type: application/json" -d "{\"produitId\":2,\"quantite\":3}"
echo.
echo 5. Liste commandes - attendu 200
curl.exe -sS -i http://localhost:8083/api/commandes
echo.
echo 6. Stock insuffisant - attendu 409
curl.exe -sS -i -X POST "http://localhost:8083/api/commandes" -H "Content-Type: application/json" -d "{\"produitId\":5,\"quantite\":100}"
echo.
echo 7. Produit commande inexistant - attendu 404
curl.exe -sS -i -X POST "http://localhost:8083/api/commandes" -H "Content-Type: application/json" -d "{\"produitId\":999,\"quantite\":1}"
echo.
echo 8. Cahier - stock attendu 47 si premier passage sur une base neuve
curl.exe -sS -i http://localhost:8083/api/produits/2
echo.
pause

