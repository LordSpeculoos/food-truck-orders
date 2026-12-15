-- Jeu de données de départ.
-- ATTENTION : les trois comptes partagent un mot de passe de démonstration CONNU : motdepasse123
-- (hash BCrypt ci-dessous). À changer ou supprimer avant tout usage hors développement.

INSERT INTO users (username, mot_de_passe, role) VALUES
    ('admin',          '$2a$10$mUAGXZ4is09/pa5IberdKuLPcgFpVzYSBOt3oGH7qTBemQ2tMCKPS', 'ADMIN'),
    ('cuisinier_test', '$2a$10$mUAGXZ4is09/pa5IberdKuLPcgFpVzYSBOt3oGH7qTBemQ2tMCKPS', 'COOK'),
    ('client_test',    '$2a$10$mUAGXZ4is09/pa5IberdKuLPcgFpVzYSBOt3oGH7qTBemQ2tMCKPS', 'CLIENT');

INSERT INTO plats (nom, description, prix, disponible) VALUES
    ('Burger',           'Boeuf, cheddar',                                      9.50,  TRUE),
    ('Pizza 4 fromages', 'Bleu d''Auvergne, cheddar, St Nectaire, Mont d''Or', 19.15, TRUE),
    ('Couca Coula',      'Sucre',                                               2.00,  FALSE);
