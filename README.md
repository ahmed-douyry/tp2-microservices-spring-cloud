# Atlas — TP2 Microservices Spring Cloud

Application pédagogique de gestion des clients, produits et factures. Java 21, Maven, Spring Boot 3.3.5, Spring Cloud 2023.0.3 et Angular 19.

## Origine et historique

Adaptation explicite du projet de [Mohamed Youssfi](https://github.com/mohamedYoussfi/micro-services-app), référence `483a1e76a14ea66921ec84d3f42a4f1e540959aa`. Les entités, repositories, projections et clients Feign reprennent sa structure pédagogique. Les noms et données sont personnalisés ; cela ne constitue pas une revendication de création entièrement originale.

Les dates des commits entre le 21 septembre et le 1er novembre 2026 sont **reconstituées à la demande de l'auteur pour organiser les étapes pédagogiques**. Elles ne représentent pas les dates réelles de réalisation. Adaptation préparée les 2 et 4 décembre 2026 avec assistance IA.

Ressources du cours : [partie 1](https://www.youtube.com/watch?v=kOVHzN8I8e8), [partie 2](https://www.youtube.com/watch?v=-iM3J_mgqlM), [configuration](https://www.youtube.com/watch?v=-G2rcLMO1gQ). Le code du dépôt a été examiné ; les vidéos ne sont pas une source de validation exécutée.

## Architecture et exigences

| Élément           | Port | Fonction                                                 |
| ----------------- | ---: | -------------------------------------------------------- |
| customer-service  | 8081 | CRUD clients, projections all/email                      |
| inventory-service | 8082 | CRUD produits                                            |
| gateway-service   | 8888 | Routage statique ou découverte dynamique                 |
| discovery-service | 8761 | Annuaire Eureka                                          |
| billing-service   | 8083 | Factures et enrichissement OpenFeign                     |
| config-service    | 9999 | Configuration centralisée native                         |
| angular-client    | 4200 | CRUD, création multiligne, détail et filtre des factures |

```mermaid
flowchart LR
 UI[Angular] --> GW[Gateway]
 GW --> C[Customer]
 GW --> P[Inventory]
 GW --> B[Billing]
 B -->|Feign| C
 B -->|Feign| P
 GW -.-> E[Eureka]
 C -.-> E
 P -.-> E
 B -.-> E
 CFG[Config server] --> R[config-repo]
 C -.-> CFG
 P -.-> CFG
 B -.-> CFG
```

## Lancement

Prérequis : JDK 21, Maven 3.8+, Node 22 et npm. Depuis la racine :

```bash
mvn clean verify
./scripts/start.sh
cd angular-client
npm ci
npm start
```

Ouvrir http://localhost:4200. Le proxy Angular transmet `/api` et `/bills` à la gateway, sans configuration CORS supplémentaire. Arrêt backend : `./scripts/stop.sh`. Les journaux et PID sont dans `.run/`.

Le profil `native` fonctionne sans réseau. Après publication du dépôt, on peut aussi démarrer Config Server avec `--spring.profiles.active=git` : il lit alors `config-repo` sur la branche `main` du présent dépôt GitHub.

La configuration native lit `config-repo` depuis la racine (ou le dossier du service). Exemple : `curl http://localhost:9999/customer-service/dev`. Les profils dev/prod illustrent la sélection de propriétés ; ce ne sont pas des déploiements sécurisés de production. `/testConfig1`, `/testConfig2` et POST `/actuator/refresh` illustrent la configuration et son rafraîchissement.

Par défaut la gateway utilise `dynamic` : routes stables `/api/customers/**`, `/api/products/**`, `/bills/**` en `lb://`, plus découverte automatique `/{service-id}/**`. Pour tester les routes HTTP fixes : `GATEWAY_PROFILE=static ./scripts/start.sh` après arrêt. Attendre la propagation Eureka avant les premiers appels.

## Parcours

1. Consulter ou modifier les clients et produits préchargés.
2. Dans Factures, choisir le client et une ou plusieurs lignes.
3. Créer : le serveur récupère les prix via Feign et conserve le prix de facturation.
4. Consulter une facture : le serveur enrichit client et produits via Feign.

```bash
curl http://localhost:8888/api/customers
curl http://localhost:8888/api/products
curl -X POST http://localhost:8888/bills -H 'Content-Type: application/json' \
  -d '{"customerId":1,"lines":[{"productId":"ID_RETOURNE_PAR_INVENTORY","quantity":2}]}'
curl http://localhost:8888/bills/1
curl 'http://localhost:8888/bills?customerId=1'
```

## Choix et limites

- Parent Maven commun ; six exécutables indépendants.
- H2 en mémoire : les données sont perdues au redémarrage. Pas d'authentification, usage local pédagogique.
- Factures créées explicitement ; pas d'appel réseau fragile au démarrage.
- Montants des lignes en BigDecimal ; prix du catalogue conservé comme dans le cours.
- La facturation ne réserve ni ne décrémente le stock. Les services ne partagent pas de clés étrangères ; supprimer un client/produit référencé peut rendre l'enrichissement d'une facture indisponible.
- Interface limitée aux 1 000 premières références par liste pour ce jeu pédagogique.
- Versions alignées sur le cours, sans prétention d'être les dernières versions maintenues.

## Vérification

`mvn verify` exécute les tests Java et construit les JAR. `npm run build` compile les templates Angular en mode strict. `python3 scripts/smoke.py` vérifie le parcours réel via la gateway lorsque la pile est démarrée.

### Résultats observés

- 2 décembre 2026 : `mvn verify` réussi, neuf tests Java sans échec ; `npm run build` réussi.
- 4 décembre 2026 : six services démarrés, scénario `scripts/smoke.py` réussi via la gateway dynamique (création, détail enrichi Feign, filtre, erreurs 400/404).
- Interface contrôlée à 1440 et 390 pixels ; consultation réelle de la facture validée, aucune erreur de console après disponibilité des services.
- Les profils de routage statique et de configuration Git sont fournis, mais n'ont pas fait l'objet du test intégré local ci-dessus.
