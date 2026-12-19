@echo off
cd /d "%~dp0"
echo Assurez-vous que MySQL tourne et que les deux bases ShopSmart sont creees.
echo Assurez-vous que les ports 8080, 8081 et 8082 sont libres.
echo Les trois consoles doivent rester ouvertes. Le premier lancement telecharge les dependances Maven.
pause
start "ShopSmart product-service :8081" /D "%~dp0product-service" cmd /k "mvnw.cmd spring-boot:run"
start "ShopSmart order-service :8082" /D "%~dp0order-service" cmd /k "mvnw.cmd spring-boot:run"
start "ShopSmart gateway-service :8080" /D "%~dp0gateway-service" cmd /k "mvnw.cmd spring-boot:run"
echo Attendez que chaque console affiche Started ...Application, puis lancez tester.cmd.
pause
