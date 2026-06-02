CREATE TABLE Torneo (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nombre         VARCHAR(255) NOT NULL,
    deporte          VARCHAR(50)  NOT NULL,
    fecha_inicio     DATE    NOT NULL DEFAULT NOW(),
    fecha_fin        DATE    NOT NULL DEFAULT NOW(),
    ciudad           VARCHAR(255) NOT NULL,
    created_at     TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE Equipo (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nombre         VARCHAR(255) NOT NULL,
    categoria          VARCHAR(50)  NOT NULL,
    entrenador     VARCHAR(255),
    created_at     TIMESTAMP    NOT NULL DEFAULT NOW(),
    torneo_id      UUID NOT NULL,
    FOREIGN KEY (torneo_id) REFERENCES Torneo(id)
);

