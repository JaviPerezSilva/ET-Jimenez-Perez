-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Servidor: 127.0.0.1
-- Tiempo de generación: 17-12-2026 a las 06:07:35
-- Versión del servidor: 10.4.32-MariaDB
-- Versión de PHP: 8.2.12

SET FOREIGN_KEY_CHECKS=0;
SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de datos: `pedidos_porcelana`
--
CREATE DATABASE IF NOT EXISTS `pedidos_porcelana` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `pedidos_porcelana`;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `cliente`
--

CREATE TABLE IF NOT EXISTS `cliente` (
  `rut` varchar(12) NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `telefono` varchar(15) NOT NULL,
  PRIMARY KEY (`rut`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `cliente`
--

INSERT INTO `cliente` (`rut`, `nombre`, `telefono`) VALUES
('11111111-1', 'Tu Cliente', '+56911111111'),
('111111111', 'Juanito', '958738192'),
('111111112', 'Juan', '9876654321'),
('114535439', 'Javi', '9876531314'),
('12345678-9', 'Ana Perez', '+56912345678'),
('9876543-2', 'Camila Rojas', '+56987654321');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `pedidoporcelana`
--

CREATE TABLE IF NOT EXISTS `pedidoporcelana` (
  `codigo` varchar(10) NOT NULL,
  `fechaReserva` date NOT NULL,
  `cantFiguras` int(11) NOT NULL,
  `estado` varchar(20) NOT NULL,
  `rutCliente` varchar(12) NOT NULL,
  `id_tipo` int(11) NOT NULL,
  `genero` varchar(15) DEFAULT NULL,
  `edad` int(11) DEFAULT NULL,
  `conAccesorio` tinyint(1) DEFAULT NULL,
  `tipoMascota` varchar(10) DEFAULT NULL,
  `razaMascota` varchar(30) DEFAULT NULL,
  `conCaja` tinyint(1) DEFAULT NULL,
  PRIMARY KEY (`codigo`),
  KEY `fk_pedido_cliente` (`rutCliente`),
  KEY `fk_pedido_tipo` (`id_tipo`),
  CONSTRAINT `chk_cantFiguras` CHECK (`cantFiguras` BETWEEN 1 AND 10),
  CONSTRAINT `chk_estado` CHECK (`estado` IN ('Agendado','En Proceso','Listo para Entrega','Entregado'))
  ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `pedidoporcelana`
--

INSERT INTO `pedidoporcelana` (`codigo`, `fechaReserva`, `cantFiguras`, `estado`, `rutCliente`, `id_tipo`, `genero`, `edad`, `conAccesorio`, `tipoMascota`, `razaMascota`, `conCaja`) VALUES
('P001', '2026-12-20', 2, 'Agendado', '12345678-9', 1, 'Femenino', 30, 1, NULL, NULL, 0),
('P002', '2026-12-22', 1, 'En Proceso', '12345678-9', 2, NULL, NULL, NULL, 'Gato', 'Siames', 1),
('P003', '2026-12-28', 3, 'Listo para Entrega', '9876543-2', 1, 'Masculino', 8, 0, NULL, NULL, 1),
('P004', '2027-01-05', 1, 'Entregado', '9876543-2', 2, NULL, NULL, NULL, 'Perro', 'Labrador', 0),
('P005', '2026-12-12', 2, 'Agendado', '111111112', 1, 'Femenino', 13, 1, NULL, NULL, 1),
('P007', '2026-12-11', 4, 'Agendado', '114535439', 2, NULL, NULL, NULL, 'Gato', 'Chiguagua', 1),
('P008', '2026-12-10', 4, 'Agendado', '111111111', 2, NULL, NULL, NULL, 'Gato', 'siames', 1);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `tipo`
--

CREATE TABLE IF NOT EXISTS `tipo` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `nombre` varchar(20) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `tipo`
--

INSERT INTO `tipo` (`id`, `nombre`) VALUES
(1, 'FUNKO HUMANO'),
(2, 'FUNKO MASCOTA');

--
-- Restricciones para tablas volcadas
--

--
-- Filtros para la tabla `pedidoporcelana`
--
ALTER TABLE `pedidoporcelana`
  ADD CONSTRAINT `fk_pedido_cliente` FOREIGN KEY (`rutCliente`) REFERENCES `cliente` (`rut`),
  ADD CONSTRAINT `fk_pedido_tipo` FOREIGN KEY (`id_tipo`) REFERENCES `tipo` (`id`);
SET FOREIGN_KEY_CHECKS=1;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
