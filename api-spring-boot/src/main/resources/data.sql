INSERT INTO departement (id, nom) VALUES (1, 'Informatique') ON CONFLICT (id) DO NOTHING;
INSERT INTO departement (id, nom) VALUES (2, 'Mathématiques') ON CONFLICT (id) DO NOTHING;
INSERT INTO departement (id, nom) VALUES (3, 'Gestion') ON CONFLICT (id) DO NOTHING;

INSERT INTO etudiant (cin, nom, date_naissance, email, annee_premiere_inscription, departement_id) VALUES ('CIN12345', 'Ahmed Ben Ali', '2000-03-12', 'ahmed.benali@example.com', 2019, 1) ON CONFLICT (cin) DO NOTHING;
INSERT INTO etudiant (cin, nom, date_naissance, email, annee_premiere_inscription, departement_id) VALUES ('CIN67890', 'Sara El Yousfi', '1999-11-24', 'sara.yousfi@example.com', 2018, 2) ON CONFLICT (cin) DO NOTHING;
INSERT INTO etudiant (cin, nom, date_naissance, email, annee_premiere_inscription, departement_id) VALUES ('CIN24680', 'Mounir Haddad', '2001-07-15', 'mounir.haddad@example.com', 2020, 1) ON CONFLICT (cin) DO NOTHING;
INSERT INTO etudiant (cin, nom, date_naissance, email, annee_premiere_inscription, departement_id) VALUES ('CIN11223', 'Lina Marzouk', '2000-05-09', 'lina.marzouk@example.com', 2019, 3) ON CONFLICT (cin) DO NOTHING;
INSERT INTO etudiant (cin, nom, date_naissance, email, annee_premiere_inscription, departement_id) VALUES ('CIN99887', 'Karim Ouali', '1998-12-02', 'karim.ouali@example.com', 2017, 2) ON CONFLICT (cin) DO NOTHING;
