CREATE TABLE cliente (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    telefono VARCHAR(20),
    documento VARCHAR(30)
);

CREATE TABLE moto (
    id BIGSERIAL PRIMARY KEY,
    placa VARCHAR(10) NOT NULL UNIQUE,
    cliente_id BIGINT NOT NULL REFERENCES cliente(id),
    estado VARCHAR(15) NOT NULL DEFAULT 'ACTIVA'
);

CREATE TABLE suscripcion (
    id BIGSERIAL PRIMARY KEY,
    moto_id BIGINT NOT NULL REFERENCES moto(id),
    tipo VARCHAR(10) NOT NULL,
    fecha_ingreso DATE NOT NULL,
    fecha_vencimiento DATE NOT NULL,
    valor NUMERIC(12,2) NOT NULL
);

CREATE TABLE pago (
    id BIGSERIAL PRIMARY KEY,
    suscripcion_id BIGINT NOT NULL REFERENCES suscripcion(id),
    monto NUMERIC(12,2) NOT NULL,
    fecha DATE NOT NULL,
    metodo VARCHAR(15) NOT NULL,
    referencia VARCHAR(60),
    estado VARCHAR(15) NOT NULL DEFAULT 'CONFIRMADO',
    periodo_desde DATE NOT NULL,
    periodo_hasta DATE NOT NULL
);