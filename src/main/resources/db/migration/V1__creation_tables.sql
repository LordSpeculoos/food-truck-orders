-- Schéma initial (SQL simple, compatible H2 et MySQL)

CREATE TABLE users (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    username     VARCHAR(50)  NOT NULL,
    mot_de_passe VARCHAR(100),
    role         VARCHAR(20)  NOT NULL,
    CONSTRAINT uk_users_username UNIQUE (username)
);

CREATE TABLE plats (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom         VARCHAR(100)  NOT NULL,
    description VARCHAR(500),
    prix        DECIMAL(8, 2) NOT NULL,
    disponible  BOOLEAN       NOT NULL DEFAULT TRUE
);

CREATE TABLE commandes (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    heure_de_passation TIMESTAMP(6) NOT NULL,
    statut             VARCHAR(20) NOT NULL,
    user_id            BIGINT      NOT NULL,
    CONSTRAINT fk_commandes_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE INDEX idx_commandes_user_id ON commandes (user_id);
CREATE INDEX idx_commandes_statut ON commandes (statut);

-- Clé primaire composée : un plat n'apparaît qu'une fois par commande (quantités fusionnées)
CREATE TABLE ligne_commande (
    commande_id   BIGINT        NOT NULL,
    plat_id       BIGINT        NOT NULL,
    quantite      INT           NOT NULL,
    prix_unitaire DECIMAL(8, 2) NOT NULL,
    PRIMARY KEY (commande_id, plat_id),
    CONSTRAINT fk_ligne_commande_commande FOREIGN KEY (commande_id) REFERENCES commandes (id),
    CONSTRAINT fk_ligne_commande_plat FOREIGN KEY (plat_id) REFERENCES plats (id),
    CONSTRAINT ck_ligne_commande_quantite CHECK (quantite > 0)
);
