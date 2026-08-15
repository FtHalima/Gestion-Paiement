-- Sample configuration for the application
INSERT INTO configuration_app (exercice, code_cgnc, article, par, lig, ville_signature, texte_decret, nom_direction, logo)
VALUES (
    2025,                         -- exercice
    'CGNC123',                    -- code_cgnc
    'ART045',                     -- article
    'PAR02',                      -- par
    'LIG07',                      -- lig
    'Oujda',                      -- ville_signature
    'Décret n° 2-20-123 du 15 janvier 2020 portant regulation des paiements de vacation.', -- texte_decret
    'Direction Provinciale de l''Education Nationale d''Oujda', -- nom_direction
    NULL                          -- logo (you can update later with a BLOB or place logo.png in resources)
);

INSERT INTO utilisateur (nom_utilisateur, mot_de_passe) VALUES ('admin', '$2a$10$8BARvObX3vOh0iM7w6VP8.jUtmVeHBgKN8bAN2QV3eGOJbrbp5fT2');