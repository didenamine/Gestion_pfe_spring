# Plateforme de gestion des PFE

Projet de Développement Web Avancé (3INLOG) : application web de gestion du cycle complet des projets de fin d'études (dépôt des sujets par les étudiants, choix des encadrants, planification des soutenances et saisie des résultats).

## Technologies

- Java 17, Spring Boot 4.1
- Spring Data JPA (Hibernate) avec une base H2 stockée dans un fichier
- Spring Security (BCrypt, rôles, `@PreAuthorize`, CSRF)
- Thymeleaf et Thymeleaf Extras Spring Security
- Bean Validation (`@Valid`)
- Spring Mail (notifications)
- Chart.js (intégré statiquement)

## Lancement

Aucune installation de base de données n'est nécessaire : l'application utilise H2, une base embarquée.

1. Lancer l'application :

```
./mvnw spring-boot:run
```

2. Ouvrir http://localhost:8080

Les données sont enregistrées dans le dossier `data/` du projet et sont conservées entre deux lancements. Pour repartir de zéro, arrêter l'application et supprimer ce dossier.

Les tests utilisent une base H2 en mémoire : `./mvnw test`

## Comptes de démonstration

Des données de démonstration sont créées au premier démarrage (base vide).

| Rôle | Email | Mot de passe |
|---|---|---|
| Administrateur | admin@isamm.tn | admin123 |
| Enseignant | sami.trabelsi@isamm.tn | 123456 |
| Enseignant | nizar.haddad@isamm.tn | 123456 |
| Étudiant ingénieur | yassine@isamm.tn | 123456 |
| Étudiant licence | salma@isamm.tn | 123456 |
| Étudiant licence (invitation en attente) | khalil@isamm.tn | 123456 |

## Fonctionnalités

- Inscription des étudiants (filière, niveau, matricule) et création des enseignants et administrateurs par l'administrateur avec un quota d'encadrement.
- Dépôt du sujet par l'étudiant : monôme en cycle ingénieur, binôme en licence avec confirmation du coéquipier, un seul PFE par étudiant.
- Choix des sujets validés par les enseignants dans la limite de leur quota, un seul encadrant par sujet, désistement possible avant la date limite.
- Workflow du PFE : Déposé, Validé, Encadré, Soutenance planifiée, Soutenu.
- Planification des soutenances avec jury (encadrant, président, rapporteur, membre facultatif) et détection des conflits de salle et d'enseignant sur un même créneau.
- Saisie et validation des résultats, accès strictement limité à l'administrateur, aux membres du jury et aux étudiants concernés.
- Tableaux de bord administrateur, enseignant et étudiant.
- Recherche et filtrage des PFE avec pagination et tri dynamiques.
- Bonus : notifications par email, statistiques Chart.js, export CSV et calendrier hebdomadaire des soutenances.

## Notifications par email

Désactivées par défaut. Pour les activer, renseigner `spring.mail.username`, `spring.mail.password` et passer `app.mail.actif=true` dans `application.properties`.

## Structure

```
tn.uma.isamm
├── entities        entités JPA et énumérations
├── repositories    interfaces Spring Data JPA
├── dto             objets de formulaire validés
├── services        logique métier et règles de gestion
├── security        configuration Spring Security
└── web             contrôleurs Spring MVC
```
