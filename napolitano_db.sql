-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Servidor: 127.0.0.1
-- Tiempo de generación: 16-02-2026 a las 00:55:35
-- Versión del servidor: 10.4.32-MariaDB
-- Versión de PHP: 8.0.30

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de datos: `napolitano_pos`
--

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `categorias`
--

CREATE TABLE `categorias` (
  `id` int(11) NOT NULL,
  `nombre` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `categorias`
--

INSERT INTO `categorias` (`id`, `nombre`) VALUES
(3, 'Bebidas'),
(5, 'Entradas'),
(2, 'Pastas'),
(1, 'Pizzas'),
(4, 'Postres');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `cierres_caja`
--

CREATE TABLE `cierres_caja` (
  `id` int(11) NOT NULL,
  `usuario_id` int(11) NOT NULL,
  `monto_apertura` decimal(10,2) NOT NULL DEFAULT 0.00,
  `fecha_cierre` timestamp NOT NULL DEFAULT current_timestamp(),
  `total_ventas` decimal(10,2) NOT NULL,
  `monto_real` decimal(10,2) NOT NULL,
  `diferencia` decimal(10,2) NOT NULL,
  `cantidad_cuentas` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `cierres_caja`
--

INSERT INTO `cierres_caja` (`id`, `usuario_id`, `monto_apertura`, `fecha_cierre`, `total_ventas`, `monto_real`, `diferencia`, `cantidad_cuentas`) VALUES
(1, 3, 0.00, '2026-02-13 20:57:51', 60095.00, 0.00, 0.00, 1),
(2, 3, 100.00, '2026-02-13 21:14:58', 60095.00, 60.00, -60135.00, 1),
(3, 3, 10.00, '2026-02-15 23:12:36', 135660.00, 10.00, -135660.00, 1),
(4, 3, 10.00, '2026-02-15 23:15:27', 135660.00, 10.00, -135660.00, 1),
(5, 3, 100.00, '2026-02-15 23:18:09', 135660.00, 100.00, -135660.00, 1),
(6, 3, 100.00, '2026-02-15 23:23:43', 135660.00, 100.00, -135660.00, 1),
(7, 3, 100.00, '2026-02-15 23:30:14', 135660.00, 100.00, -135660.00, 1),
(8, 3, 100.00, '2026-02-15 23:39:00', 135660.00, 100.00, -135660.00, 1);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `cuentas`
--

CREATE TABLE `cuentas` (
  `id` int(11) NOT NULL,
  `mesa_id` int(11) NOT NULL,
  `usuario_id` int(11) NOT NULL,
  `fecha_apertura` timestamp NOT NULL DEFAULT current_timestamp(),
  `fecha_cierre` timestamp NULL DEFAULT NULL,
  `cerrada` tinyint(1) NOT NULL DEFAULT 0,
  `subtotal` decimal(10,2) NOT NULL DEFAULT 0.00,
  `impuesto` decimal(10,2) NOT NULL DEFAULT 0.00,
  `total` decimal(10,2) NOT NULL DEFAULT 0.00
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `cuentas`
--

INSERT INTO `cuentas` (`id`, `mesa_id`, `usuario_id`, `fecha_apertura`, `fecha_cierre`, `cerrada`, `subtotal`, `impuesto`, `total`) VALUES
(1, 8, 3, '2026-02-13 20:56:29', '2026-02-13 20:56:51', 1, 50500.00, 9595.00, 60095.00),
(2, 1, 3, '2026-02-15 23:11:02', '2026-02-15 23:12:03', 1, 114000.00, 21660.00, 135660.00),
(3, 3, 3, '2026-02-15 23:11:17', NULL, 0, 0.00, 0.00, 0.00);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `items_cuenta`
--

CREATE TABLE `items_cuenta` (
  `id` int(11) NOT NULL,
  `cuenta_id` int(11) NOT NULL,
  `producto_id` int(11) NOT NULL,
  `cantidad` int(11) NOT NULL DEFAULT 1,
  `precio_unit` decimal(10,2) NOT NULL,
  `subtotal` decimal(10,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `items_cuenta`
--

INSERT INTO `items_cuenta` (`id`, `cuenta_id`, `producto_id`, `cantidad`, `precio_unit`, `subtotal`) VALUES
(1, 1, 9, 2, 5000.00, 10000.00),
(2, 1, 12, 1, 6500.00, 6500.00),
(3, 1, 16, 1, 11000.00, 11000.00),
(4, 1, 8, 1, 23000.00, 23000.00),
(5, 2, 11, 38, 3000.00, 114000.00);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `mesas`
--

CREATE TABLE `mesas` (
  `id` int(11) NOT NULL,
  `capacidad` int(11) NOT NULL DEFAULT 4,
  `estado` enum('Disponible','Ocupada','Reservada') NOT NULL DEFAULT 'Disponible'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `mesas`
--

INSERT INTO `mesas` (`id`, `capacidad`, `estado`) VALUES
(1, 4, 'Disponible'),
(2, 2, 'Disponible'),
(3, 6, 'Ocupada'),
(4, 4, 'Disponible'),
(5, 8, 'Disponible'),
(6, 2, 'Disponible'),
(7, 4, 'Disponible'),
(8, 6, 'Disponible');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `productos`
--

CREATE TABLE `productos` (
  `id` int(11) NOT NULL,
  `nombre` varchar(150) NOT NULL,
  `precio` decimal(10,2) NOT NULL,
  `categoria_id` int(11) DEFAULT NULL,
  `disponible` tinyint(1) NOT NULL DEFAULT 1,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `productos`
--

INSERT INTO `productos` (`id`, `nombre`, `precio`, `categoria_id`, `disponible`, `created_at`) VALUES
(1, 'Pizza Napolitana', 25000.00, 1, 1, '2026-02-13 19:59:36'),
(2, 'Pizza Margherita', 22000.00, 1, 1, '2026-02-13 19:59:36'),
(3, 'Pizza Pepperoni', 27000.00, 1, 1, '2026-02-13 19:59:36'),
(4, 'Pizza Quattro Formaggi', 28000.00, 1, 1, '2026-02-13 19:59:36'),
(5, 'Calzone', 18000.00, 1, 1, '2026-02-13 19:59:36'),
(6, 'Spaghetti Bolognese', 20000.00, 2, 1, '2026-02-13 19:59:36'),
(7, 'Fettuccine Alfredo', 21000.00, 2, 1, '2026-02-13 19:59:36'),
(8, 'Lasagna', 23000.00, 2, 1, '2026-02-13 19:59:36'),
(9, 'Coca Cola', 5000.00, 3, 1, '2026-02-13 19:59:36'),
(10, 'Limonada Natural', 6000.00, 3, 1, '2026-02-13 19:59:36'),
(11, 'Agua Mineral', 3000.00, 3, 1, '2026-02-13 19:59:36'),
(12, 'Jugo de Naranja', 6500.00, 3, 1, '2026-02-13 19:59:36'),
(13, 'Tiramisú', 12000.00, 4, 1, '2026-02-13 19:59:36'),
(14, 'Panna Cotta', 10000.00, 4, 1, '2026-02-13 19:59:36'),
(15, 'Bruschetta', 9000.00, 5, 1, '2026-02-13 19:59:36'),
(16, 'Ensalada Caprese', 11000.00, 5, 1, '2026-02-13 19:59:36');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `usuarios`
--

CREATE TABLE `usuarios` (
  `id` int(11) NOT NULL,
  `username` varchar(50) NOT NULL,
  `password` varchar(255) NOT NULL,
  `rol` enum('admin','mesero','cajero') NOT NULL DEFAULT 'mesero',
  `activo` tinyint(1) NOT NULL DEFAULT 1,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `usuarios`
--

INSERT INTO `usuarios` (`id`, `username`, `password`, `rol`, `activo`, `created_at`) VALUES
(1, 'admin', '1234', 'admin', 1, '2026-02-13 19:59:36'),
(2, 'mesero', '1111', 'mesero', 1, '2026-02-13 19:59:36'),
(3, 'cajero', '2222', 'cajero', 1, '2026-02-13 19:59:36');

--
-- Índices para tablas volcadas
--

--
-- Indices de la tabla `categorias`
--
ALTER TABLE `categorias`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `nombre` (`nombre`);

--
-- Indices de la tabla `cierres_caja`
--
ALTER TABLE `cierres_caja`
  ADD PRIMARY KEY (`id`),
  ADD KEY `usuario_id` (`usuario_id`);

--
-- Indices de la tabla `cuentas`
--
ALTER TABLE `cuentas`
  ADD PRIMARY KEY (`id`),
  ADD KEY `mesa_id` (`mesa_id`),
  ADD KEY `usuario_id` (`usuario_id`);

--
-- Indices de la tabla `items_cuenta`
--
ALTER TABLE `items_cuenta`
  ADD PRIMARY KEY (`id`),
  ADD KEY `cuenta_id` (`cuenta_id`),
  ADD KEY `producto_id` (`producto_id`);

--
-- Indices de la tabla `mesas`
--
ALTER TABLE `mesas`
  ADD PRIMARY KEY (`id`);

--
-- Indices de la tabla `productos`
--
ALTER TABLE `productos`
  ADD PRIMARY KEY (`id`),
  ADD KEY `categoria_id` (`categoria_id`);

--
-- Indices de la tabla `usuarios`
--
ALTER TABLE `usuarios`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `username` (`username`);

--
-- AUTO_INCREMENT de las tablas volcadas
--

--
-- AUTO_INCREMENT de la tabla `categorias`
--
ALTER TABLE `categorias`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT de la tabla `cierres_caja`
--
ALTER TABLE `cierres_caja`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT de la tabla `cuentas`
--
ALTER TABLE `cuentas`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT de la tabla `items_cuenta`
--
ALTER TABLE `items_cuenta`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT de la tabla `mesas`
--
ALTER TABLE `mesas`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT de la tabla `productos`
--
ALTER TABLE `productos`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=17;

--
-- AUTO_INCREMENT de la tabla `usuarios`
--
ALTER TABLE `usuarios`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- Restricciones para tablas volcadas
--

--
-- Filtros para la tabla `cierres_caja`
--
ALTER TABLE `cierres_caja`
  ADD CONSTRAINT `cierres_caja_ibfk_1` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`);

--
-- Filtros para la tabla `cuentas`
--
ALTER TABLE `cuentas`
  ADD CONSTRAINT `cuentas_ibfk_1` FOREIGN KEY (`mesa_id`) REFERENCES `mesas` (`id`),
  ADD CONSTRAINT `cuentas_ibfk_2` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`);

--
-- Filtros para la tabla `items_cuenta`
--
ALTER TABLE `items_cuenta`
  ADD CONSTRAINT `items_cuenta_ibfk_1` FOREIGN KEY (`cuenta_id`) REFERENCES `cuentas` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `items_cuenta_ibfk_2` FOREIGN KEY (`producto_id`) REFERENCES `productos` (`id`);

--
-- Filtros para la tabla `productos`
--
ALTER TABLE `productos`
  ADD CONSTRAINT `productos_ibfk_1` FOREIGN KEY (`categoria_id`) REFERENCES `categorias` (`id`) ON DELETE SET NULL;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
