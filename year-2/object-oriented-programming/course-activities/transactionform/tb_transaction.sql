-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Nov 18, 2026 at 08:05 AM
-- Server version: 10.11.16-MariaDB
-- PHP Version: 8.3.36
CREATE DATABASE IF NOT EXISTS `aquadel_transaction_db`;
USE `aquadel_transaction_db`;
SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `aquadel_transaction_db`
--

-- --------------------------------------------------------

--
-- Table structure for table `tb_transaction`
--

CREATE TABLE `tb_transaction` (
  `id` int(11) NOT NULL,
  `tran_date` date NOT NULL,
  `last_name` varchar(100) NOT NULL,
  `first_name` varchar(100) NOT NULL,
  `item` varchar(50) NOT NULL,
  `total` decimal(8,2) NOT NULL,
  `tran_status` varchar(20) NOT NULL,
  `con_number` varchar(11) NOT NULL,
  `del_address` varchar(255) NOT NULL,
  `pay_method` varchar(20) NOT NULL,
  `item_quantity` int(11) NOT NULL,
  `item_price` decimal(8,2) NOT NULL,
  `del_fee` decimal(4,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `tb_transaction`
--

INSERT INTO `tb_transaction` (`id`, `tran_date`, `last_name`, `first_name`, `item`, `total`, `tran_status`, `con_number`, `del_address`, `pay_method`, `item_quantity`, `item_price`, `del_fee`) VALUES
(4, '2026-11-18', 'Florin', 'Ace Fitzgerard', 'Gallon Slim', 34.00, 'Settled', '09606095836', 'Naga City', 'Cash', 2, 12.00, 10.00),
(9, '2026-11-18', 'Elano', 'Jethro', 'Gallon Slim', 60.00, 'Settled', '09606094836', 'Caroyroyan, Pili, Camarines Sur', 'GCash', 2, 25.00, 10.00),
(11, '2026-11-18', 'Hyposelenia', 'Columbina', 'Gallon Slim', 60.00, 'Settled', '09222555100', 'Frostmoon Scions', 'GCash', 2, 25.00, 10.00),
(13, '2026-11-18', 'Elano', 'Jethro', 'Gallon Round', 60.00, 'Pending', '09222555100', 'Caroyroyan', 'GCash', 2, 25.00, 10.00);

--
-- Indexes for dumped tables
--

--
-- Indexes for table `tb_transaction`
--
ALTER TABLE `tb_transaction`
  ADD PRIMARY KEY (`id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `tb_transaction`
--
ALTER TABLE `tb_transaction`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=16;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
