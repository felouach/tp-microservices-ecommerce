# TP Microservices E-commerce

Cette application Spring Boot sépare les clients, le catalogue et la facturation. Eureka permet aux services de se retrouver par nom, Spring Cloud Config distribue la configuration, et Spring Cloud Gateway fournit un point d'entrée HTTP.

| Service | Port | Point d'entrée |
| --- | ---: | --- |
| `discovery-service` | 8761 | Tableau de bord Eureka |
| `config-service` | 9999 | `/customer-service/default` |
| `customer-service` | 8081 | `/api/customers` |
| `inventory-service` | 8082 | `/api/products` |
| `billing-service` | 8083 | `POST /bills`, `GET /bills/{id}` |
| `gateway-service` | 8888 | Routes clients, produits et factures |

Les clients, produits et factures utilisent chacun une base H2 en mémoire. La configuration du serveur Config se trouve dans `config-service/src/main/resources/config-repo`. Le profil `demo` charge deux clients et deux produits.

## Compiler

Prérequis : Java 21 et un accès à Maven Central pour le premier build.

```powershell
Set-Location tp-microservices-ecommerce
.\mvnw.cmd verify
```

Sous Linux ou macOS, utilise `./mvnw verify`.

## Démarrer les services

Depuis le dossier Maven `tp-microservices-ecommerce`, exécute une ligne par terminal, dans l'ordre indiqué.

```powershell
java -jar discovery-service/target/discovery-service-0.0.1-SNAPSHOT.jar
java -jar config-service/target/config-service-0.0.1-SNAPSHOT.jar
java -jar customer-service/target/customer-service-0.0.1-SNAPSHOT.jar --spring.profiles.active=demo
java -jar inventory-service/target/inventory-service-0.0.1-SNAPSHOT.jar --spring.profiles.active=demo
java -jar billing-service/target/billing-service-0.0.1-SNAPSHOT.jar
java -jar gateway-service/target/gateway-service-0.0.1-SNAPSHOT.jar
```

Attends que les trois services métier apparaissent dans le [registre Eureka](http://localhost:8761) avant de passer par la passerelle.

## Créer et consulter une facture

```powershell
$base = 'http://localhost:8888'
Invoke-RestMethod "$base/api/customers"
Invoke-RestMethod "$base/api/products"

$body = @{
    customerId = 1
    lines = @(
        @{ productId = 1; quantity = 2 }
        @{ productId = 2; quantity = 3 }
    )
} | ConvertTo-Json -Depth 4

$bill = Invoke-RestMethod "$base/bills" -Method Post -ContentType 'application/json' -Body $body
Invoke-RestMethod "$base/bills/$($bill.id)" | ConvertTo-Json -Depth 6
```

Le service de facturation obtient le client et les produits via OpenFeign. Il conserve le prix unitaire au moment de la création et réutilise ce prix pour calculer le total à la lecture. Avec les données de démonstration, l'exemple donne un total de 649,70.
