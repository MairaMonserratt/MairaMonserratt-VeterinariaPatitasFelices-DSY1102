-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Servidor: 127.0.0.1
-- Tiempo de generación: 13-12-2026 a las 18:07:22
-- Versión del servidor: 10.11.19-MariaDB
-- Versión de PHP: 8.3.37

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de datos: `veterinaria_db`
--

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `atenciones`
--

CREATE TABLE `atenciones` (
  `codigo` varchar(10) NOT NULL,
  `tipo_atencion` varchar(15) NOT NULL,
  `motivo` varchar(200) NOT NULL,
  `peso_kg` double NOT NULL,
  `estado` varchar(20) NOT NULL,
  `rut_tutor` varchar(12) NOT NULL,
  `tamano_perro` varchar(15) DEFAULT NULL,
  `requiere_antirrabica` tinyint(1) DEFAULT NULL,
  `tipo_pelaje` varchar(15) DEFAULT NULL,
  `es_indoor` tinyint(1) DEFAULT NULL,
  `costo_total` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `atenciones`
--

INSERT INTO `atenciones` (`codigo`, `tipo_atencion`, `motivo`, `peso_kg`, `estado`, `rut_tutor`, `tamano_perro`, `requiere_antirrabica`, `tipo_pelaje`, `es_indoor`, `costo_total`) VALUES
('AT-1002', 'GATO', 'Revisión dermatológica', 4.2, 'ATENDIDO', '18234567-8', NULL, NULL, 'LARGO', 1, 20000);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `tutores`
--

CREATE TABLE `tutores` (
  `rut` varchar(12) NOT NULL,
  `nombre_completo` varchar(100) NOT NULL,
  `telefono` varchar(15) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `tutores`
--

INSERT INTO `tutores` (`rut`, `nombre_completo`, `telefono`) VALUES
('15432876-5', 'Camila Valdés Rojas', '987654321'),
('18234567-8', 'Matías Soto Muñoz', '912345678');

--
-- Índices para tablas volcadas
--

--
-- Indices de la tabla `atenciones`
--
ALTER TABLE `atenciones`
  ADD PRIMARY KEY (`codigo`),
  ADD KEY `fk_atencion_tutor` (`rut_tutor`);

--
-- Indices de la tabla `tutores`
--
ALTER TABLE `tutores`
  ADD PRIMARY KEY (`rut`);

--
-- Restricciones para tablas volcadas
--

--
-- Filtros para la tabla `atenciones`
--
ALTER TABLE `atenciones`
  ADD CONSTRAINT `fk_atencion_tutor` FOREIGN KEY (`rut_tutor`) REFERENCES `tutores` (`rut`) ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
