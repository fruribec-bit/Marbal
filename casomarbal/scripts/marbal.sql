DROP DATABASE IF EXISTS marbal_db;
CREATE DATABASE marbal_db CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE marbal_db;

CREATE TABLE area_desempeno (
                                codigo_area VARCHAR(10) PRIMARY KEY,
                                nombre_area VARCHAR(60) NOT NULL UNIQUE,
                                jefe_a_cargo VARCHAR(100) NOT NULL,
                                presupuesto_mensual INT NOT NULL
);

CREATE TABLE empleado (
                          id INT AUTO_INCREMENT PRIMARY KEY,
                          rut VARCHAR(12) NOT NULL UNIQUE,
                          nombre_completo VARCHAR(120) NOT NULL,
                          especialidad VARCHAR(40) NOT NULL,
                          rol VARCHAR(40) NOT NULL,
                          titulo VARCHAR(100) NOT NULL,
                          anio_egreso INT NOT NULL,
                          en_practica BOOLEAN NOT NULL,
                          sueldo_base INT NOT NULL,
                          estado VARCHAR(30) NOT NULL,
                          tipo VARCHAR(20) NOT NULL,
                          codigo_area VARCHAR(10) NOT NULL,
                          CONSTRAINT fk_empleado_area FOREIGN KEY (codigo_area) REFERENCES area_desempeno(codigo_area)
);


CREATE TABLE tecnico (
                         id INT PRIMARY KEY,
                         institucion_estudio VARCHAR(100) NOT NULL,
                         nivel_tecnico VARCHAR(30) NOT NULL,
                         CONSTRAINT fk_tecnico_empleado FOREIGN KEY (id) REFERENCES empleado(id) ON DELETE CASCADE
);


CREATE TABLE profesional (
                             id INT PRIMARY KEY,
                             grado_profesional VARCHAR(30) NOT NULL,
                             anios_experiencia INT NOT NULL,
                             CONSTRAINT fk_profesional_empleado FOREIGN KEY (id) REFERENCES empleado(id) ON DELETE CASCADE
);


INSERT INTO area_desempeno (codigo_area, nombre_area, jefe_a_cargo, presupuesto_mensual) VALUES
                                                                                             ('PV-01', 'Proyectos viales', 'Carlos Mendoza', 15000000),
                                                                                             ('MS-02', 'Mantención semafórica', 'Andrea Rojas', 12000000),
                                                                                             ('OT-03', 'Operaciones y terreno', 'Roberto Silva', 18000000),
                                                                                             ('ID-04', 'Ingeniería y desarrollo', 'Daniela Soto', 20000000);

