CREATE TABLE vehicule (
  id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  code_parc varchar(20) NOT NULL UNIQUE,
  type_vehicule varchar(2) NOT NULL CHECK (type_vehicule IN ('VT','VE','UT','TE')),
  km_revision integer NOT NULL CHECK (km_revision >= 0)
);

CREATE TABLE releve (
  id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  vehicule_id bigint NOT NULL REFERENCES vehicule(id),
  jour date NOT NULL,
  km integer NOT NULL CHECK (km >= 0),
  UNIQUE (vehicule_id, jour)
);

CREATE TABLE employe (
  id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  matricule varchar(20) NOT NULL UNIQUE,
  nom varchar(100) NOT NULL
);

CREATE TABLE emprunt (
  id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  employe_id bigint NOT NULL REFERENCES employe(id),
  vehicule_id bigint NOT NULL REFERENCES vehicule(id),
  jour date NOT NULL,
  UNIQUE (vehicule_id, jour)
);
