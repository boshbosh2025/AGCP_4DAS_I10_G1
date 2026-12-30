# AGCP Nova — Frontend Angular

Application Angular standalone (v21) conçue pour le projet universitaire AGCP. Thème campus futuriste, sidebar, statistiques réelles, projets et groupes connectés aux endpoints testés du projet.

## Démarrage

1. Installer Node.js compatible avec Angular 21, puis exécuter `npm install`.
2. Démarrer Eureka, API Gateway (8080), MS3 Group (8083) et MS6 Analytics (8095). MongoDB est nécessaire pour MS3.
3. Lancer `npm start` depuis ce dossier.
4. Ouvrir `http://localhost:4200`.

**Important :** le fichier `proxy.conf.json` redirige `/api-backend/analytics/**` et `/api-backend/group/**` vers l'API Gateway sur `localhost:8080`. L'application Angular passe donc par la Gateway, pas directement par les microservices. Le proxy est une configuration de développement. Pour la production, configurer le reverse proxy / les URL selon votre déploiement.

## Intégrations vérifiées / à finaliser

| Module | État | API |
|---|---|---|
| Analytics MS6 | Connecté par code, à tester sur votre PC | `GET /analytics/api/analytics/statistics` |
| Group MS3 | Connecté par code, à tester sur votre PC | GET/POST `/group/api/groups`, GET/POST `/group/api/projects`, PUT `/group/api/groups/{id}/validate` |
| Clustering (commun) | Interface de navigation, endpoints à confirmer | À connecter |
| Profiling MS2 | Interface de navigation, endpoints métier à confirmer | À connecter |
| Gamification | Interface de navigation, endpoints à confirmer | À connecter |
| Notifications | Interface de navigation, endpoints à confirmer | À connecter |
| Auth / Keycloak | Interface de navigation, authentification JWT non implémentée | À intégrer avec le realm de l'équipe |

Ne pas interpréter les écrans « À connecter » comme des microservices opérationnels. Ne pas exposer de données réelles sans authentification lorsque Keycloak sera intégré.

## Installation dans le dépôt commun

Placez ce dossier sous `Frontend/agcp-nova-frontend` après vérification de l'absence de frontend déjà développé. Ne pas écraser les fichiers des autres membres.

## Détails

- UI responsive sans bibliothèque externe d'icônes ou de charts.
- Donut calculé en CSS, sans données inventées : il utilise les résultats MS6.
- Formulaires projets/groupes : appels réels à MS3, erreurs métier affichées.
- Statistiques dynamiques recalculées sur actualisation.
- Aucune donnée de production fictive injectée.
