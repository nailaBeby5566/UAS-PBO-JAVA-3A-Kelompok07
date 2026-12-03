-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 03, 2026 at 01:21 PM
-- Server version: 10.11.19-MariaDB
-- PHP Version: 8.5.13

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `kafe_db`
--

-- --------------------------------------------------------

--
-- Table structure for table `bahan_baku`
--

CREATE TABLE `bahan_baku` (
  `id` int(11) NOT NULL,
  `nama` varchar(100) NOT NULL,
  `stok` decimal(10,2) NOT NULL CHECK (`stok` >= 0),
  `satuan` varchar(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `bahan_baku`
--

INSERT INTO `bahan_baku` (`id`, `nama`, `stok`, `satuan`) VALUES
(1, 'Biji kopi', 5.00, 'kg'),
(2, 'Susu UHT', 15.00, 'liter'),
(3, 'Gula pasir', 8.00, 'kg'),
(4, 'Boba', 3.00, 'kg'),
(5, 'Cup plastik', 400.00, 'pcs'),
(9, 'Sedotan', 350.00, 'pcs'),
(12, 'Biscoff', 30.00, 'pcs');

-- --------------------------------------------------------

--
-- Table structure for table `detail_transaksi`
--

CREATE TABLE `detail_transaksi` (
  `id` int(11) NOT NULL,
  `transaksi_id` int(11) NOT NULL,
  `menu_id` varchar(10) DEFAULT NULL,
  `detail` varchar(255) NOT NULL,
  `ukuran` varchar(5) DEFAULT NULL,
  `topping` varchar(255) DEFAULT NULL,
  `level_gula` int(11) DEFAULT NULL,
  `varian` varchar(10) DEFAULT NULL,
  `saus` varchar(20) DEFAULT NULL,
  `sambal` varchar(20) DEFAULT NULL,
  `subtotal` decimal(10,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `detail_transaksi`
--

INSERT INTO `detail_transaksi` (`id`, `transaksi_id`, `menu_id`, `detail`, `ukuran`, `topping`, `level_gula`, `varian`, `saus`, `sambal`, `subtotal`) VALUES
(1, 1, 'F01', 'Croissant, dipanaskan', NULL, NULL, NULL, NULL, NULL, NULL, 20000.00),
(2, 1, 'M01', 'Es Kopi Susu (L), gula 0%, topping: Cream', 'L', 'Cream', 0, NULL, NULL, NULL, 26000.00),
(3, 2, 'M04', 'Thai Tea (L), gula 0%, topping: Extra Shot', 'L', 'Extra Shot', 0, NULL, NULL, NULL, 24000.00),
(4, 2, 'M03', 'Cappuccino (L), gula 0%, topping: Boba, Extra Shot', 'L', 'Boba, Extra Shot', 0, NULL, NULL, NULL, 31000.00),
(5, 2, 'F02', 'Chicken Rice Bowl, saus Black Pepper', NULL, NULL, NULL, NULL, 'BLACK_PEPPER', NULL, 28000.00),
(6, 3, 'M01', 'Es Kopi Susu (M), gula 50%, topping: Boba', 'M', 'Boba', 50, NULL, NULL, NULL, 24000.00),
(7, 3, 'F03', 'French Fries, saus Black Pepper, dipanaskan', NULL, NULL, NULL, NULL, 'BLACK_PEPPER', NULL, 18000.00),
(8, 4, 'F04', '1x Nasi Ayam Sambal Bawang, sambal Bawang', NULL, NULL, NULL, NULL, NULL, NULL, 27000.00),
(9, 5, 'M12', '1x Jasmine Tea [Hot]  (S), gula 100%', 'S', '', 100, NULL, NULL, NULL, 16000.00),
(10, 6, 'M12', '1x Jasmine Tea [Hot]  (S), gula 100%', 'S', '', 100, NULL, NULL, NULL, 16000.00),
(11, 7, 'M01', '1x Es Kopi Susu [Hot]  (S), gula 100%', 'S', '', 100, NULL, NULL, NULL, 18000.00),
(12, 8, 'M04', '1x Thai Tea [Hot]  (S), gula 100%', 'S', '', 100, NULL, NULL, NULL, 16000.00),
(13, 9, 'M02', '1x Americano [Ice]  (S), gula 100%', 'S', '', 100, NULL, NULL, NULL, 17000.00),
(14, 10, 'M05', '1x Lychee Tea [Ice]  (S), gula 100%', 'S', '', 100, NULL, NULL, NULL, 18000.00),
(15, 11, 'M09', '1x Matcha Latte [Ice]  (S), gula 100%', 'S', '', 100, NULL, NULL, NULL, 25000.00),
(16, 12, 'M03', '1x Cappuccino [Ice]  (S), gula 100%', 'S', '', 100, NULL, NULL, NULL, 22000.00),
(17, 13, 'M07', '1x Caramel Latte [Ice]  (S), gula 100%', 'S', '', 100, NULL, NULL, NULL, 25000.00),
(18, 14, 'M03', '1x Cappuccino [Ice]  (S), gula 100%', 'S', '', 100, NULL, NULL, NULL, 22000.00),
(19, 14, 'M03', '1x Cappuccino [Ice]  (S), gula 100%, topping: Boba, Jelly', 'S', 'Boba, Jelly', 100, NULL, NULL, NULL, 28000.00),
(20, 14, 'M03', '1x Cappuccino [Ice]  (M), gula 100%, topping: Boba, Jelly', 'M', 'Boba, Jelly', 100, NULL, NULL, NULL, 31000.00),
(21, 14, 'M03', '1x Cappuccino [Hot]  (S), gula 100%', 'S', '', 100, NULL, NULL, NULL, 20000.00),
(22, 15, NULL, '1x Matcha Latte [Ice]  (L), gula 100%', 'L', '', 100, NULL, NULL, NULL, 29000.00),
(23, 15, 'F03', '1x Nasi Ayam Bakar', NULL, NULL, NULL, NULL, NULL, NULL, 27000.00),
(24, 16, 'M07', '1x Caramel Latte [Ice]  (S), gula 100%', 'S', '', 100, NULL, NULL, NULL, 25000.00),
(25, 17, 'M10', '1x Pink Lava [Ice]  (S), gula 100%', 'S', '', 100, NULL, NULL, NULL, 25000.00),
(26, 18, 'M13', '1x Lemon Tea [Ice]  (S), gula 100%', 'S', '', 100, NULL, NULL, NULL, 18000.00),
(27, 19, 'M05', '1x Lychee Tea [Ice]  (S), gula 100%', 'S', '', 100, NULL, NULL, NULL, 18000.00),
(28, 20, 'M03', '1x Cappuccino [Ice]  (M), gula 50%', 'M', '', 50, NULL, NULL, NULL, 25000.00),
(29, 21, 'M03', '1x Cappuccino [Ice]  (S), gula 100%', 'S', '', 100, NULL, NULL, NULL, 22000.00);

-- --------------------------------------------------------

--
-- Table structure for table `menu`
--

CREATE TABLE `menu` (
  `id` varchar(10) NOT NULL,
  `nama` varchar(100) NOT NULL,
  `harga_dasar` decimal(10,2) NOT NULL CHECK (`harga_dasar` > 0),
  `tipe` enum('MAKANAN','MINUMAN') NOT NULL,
  `kategori` enum('COFFEE','NON_COFFEE','PASTRY','NASI','SNACK','DESSERT') DEFAULT NULL,
  `saus` enum('BLACK_PEPPER','BBQ','GOCHUJANG','MENTAI','CURRY') DEFAULT NULL,
  `sambal` enum('IJO','MATAH','MERAH','BAWANG') DEFAULT NULL,
  `dipanaskan` tinyint(1) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `menu`
--

INSERT INTO `menu` (`id`, `nama`, `harga_dasar`, `tipe`, `kategori`, `saus`, `sambal`, `dipanaskan`) VALUES
('F01', 'Croissant', 20000.00, 'MAKANAN', 'PASTRY', NULL, NULL, 1),
('F02', 'Chicken Rice Bowl', 28000.00, 'MAKANAN', 'NASI', 'BLACK_PEPPER', NULL, 0),
('F03', 'Nasi Ayam Bakar', 27000.00, 'MAKANAN', 'NASI', NULL, NULL, 0),
('F04', 'Nasi Ayam Goreng', 27000.00, 'MAKANAN', 'NASI', NULL, NULL, 0),
('F05', 'Nasi Ayam Kukus', 27000.00, 'MAKANAN', 'NASI', NULL, NULL, 0),
('F06', 'French Fries', 18000.00, 'MAKANAN', 'SNACK', NULL, NULL, 0),
('F07', 'Dimsum Mini', 16000.00, 'MAKANAN', 'SNACK', NULL, NULL, 0),
('F08', 'Onion Ring', 20000.00, 'MAKANAN', 'SNACK', NULL, NULL, 0),
('F09', 'Cireng Sambal Rujak', 19000.00, 'MAKANAN', 'SNACK', NULL, NULL, 0),
('F10', 'Tempe Mendoan', 14000.00, 'MAKANAN', 'SNACK', NULL, NULL, 0),
('F11', 'Ice Cream Neopolitana', 22000.00, 'MAKANAN', 'DESSERT', NULL, NULL, 0),
('F12', 'Cheesecake', 25000.00, 'MAKANAN', 'DESSERT', NULL, NULL, 0),
('F13', 'Croffle', 21000.00, 'MAKANAN', 'PASTRY', NULL, NULL, 1),
('F14', 'Donat Salju', 17000.00, 'MAKANAN', 'DESSERT', NULL, NULL, 0),
('F15', 'Cinnamon Roll', 23000.00, 'MAKANAN', 'PASTRY', NULL, NULL, 1),
('F16', 'Danish', 24000.00, 'MAKANAN', 'PASTRY', NULL, NULL, 1),
('F17', 'Caramel Pudding', 20000.00, 'MAKANAN', 'DESSERT', NULL, NULL, 0),
('F18', 'Tiramisu Cake', 28000.00, 'MAKANAN', 'DESSERT', NULL, NULL, 0),
('F19', 'Nasi Ayam Bawang putih', 35000.00, 'MAKANAN', 'NASI', NULL, NULL, 0),
('F20', 'Katsu Curry', 30000.00, 'MAKANAN', 'NASI', NULL, NULL, 0),
('M01', 'Es Kopi Susu', 18000.00, 'MINUMAN', 'COFFEE', NULL, NULL, 0),
('M02', 'Americano', 15000.00, 'MINUMAN', 'COFFEE', NULL, NULL, 0),
('M03', 'Cappuccino', 20000.00, 'MINUMAN', 'COFFEE', NULL, NULL, 0),
('M04', 'Matcha Latte', 16000.00, 'MINUMAN', 'NON_COFFEE', NULL, NULL, 0),
('M05', 'Thai Tea', 16000.00, 'MINUMAN', 'NON_COFFEE', NULL, NULL, 0),
('M06', 'Hazelnut Latte', 23000.00, 'MINUMAN', 'COFFEE', NULL, NULL, 0),
('M07', 'Caramel Latte', 23000.00, 'MINUMAN', 'COFFEE', NULL, NULL, 0),
('M08', 'Biscoff Latte', 23000.00, 'MINUMAN', 'COFFEE', NULL, NULL, 0),
('M09', 'Pink Lava', 23000.00, 'MINUMAN', 'NON_COFFEE', NULL, NULL, 0),
('M10', 'Green Tea', 23000.00, 'MINUMAN', 'NON_COFFEE', NULL, NULL, 0),
('M11', 'Jasmine Tea', 20000.00, 'MINUMAN', 'NON_COFFEE', NULL, NULL, 0),
('M12', 'Lychee Tea', 16000.00, 'MINUMAN', 'NON_COFFEE', NULL, NULL, 0),
('M13', 'Lemon Tea', 16000.00, 'MINUMAN', 'NON_COFFEE', NULL, NULL, 0);

-- --------------------------------------------------------

--
-- Table structure for table `transaksi`
--

CREATE TABLE `transaksi` (
  `id` int(11) NOT NULL,
  `tanggal` datetime NOT NULL DEFAULT current_timestamp(),
  `kasir` varchar(50) NOT NULL,
  `total` decimal(12,2) NOT NULL,
  `bayar` decimal(12,2) NOT NULL,
  `tipe_pesanan` enum('Dine In','Dine Out') NOT NULL DEFAULT 'Dine In',
  `metode_bayar` enum('Tunai','QRIS','Debit / Kredit') NOT NULL DEFAULT 'Tunai',
  `pajak` double NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `transaksi`
--

INSERT INTO `transaksi` (`id`, `tanggal`, `kasir`, `total`, `bayar`, `tipe_pesanan`, `metode_bayar`, `pajak`) VALUES
(1, '2026-11-10 14:54:43', 'Kasir', 46000.00, 110000.00, 'Dine In', 'Tunai', 0),
(2, '2026-11-10 14:55:11', 'Kasir', 83000.00, 100000.00, 'Dine In', 'Tunai', 0),
(3, '2026-11-10 14:58:16', 'Kasir', 42000.00, 100000.00, 'Dine In', 'Tunai', 0),
(4, '2026-11-17 21:53:51', 'Kasir', 27000.00, 30000.00, 'Dine In', 'Tunai', 0),
(5, '2026-11-17 22:23:53', 'Kasir', 16000.00, 20000.00, 'Dine In', 'Tunai', 0),
(6, '2026-11-17 22:24:06', 'Kasir', 16000.00, 20000.00, 'Dine In', 'Tunai', 0),
(7, '2026-11-17 22:27:00', 'Kasir', 18000.00, 20000.00, 'Dine In', 'Tunai', 0),
(8, '2026-11-17 22:28:28', 'Kasir', 16000.00, 50000.00, 'Dine In', 'Tunai', 0),
(9, '2026-11-17 22:35:55', 'Kasir', 17000.00, 20000.00, 'Dine In', 'Tunai', 0),
(10, '2026-11-17 22:37:40', 'Kasir KDD', 18000.00, 20000.00, 'Dine In', 'Tunai', 0),
(11, '2026-11-18 11:22:48', 'Kasir KDD', 25000.00, 50000.00, 'Dine In', 'Tunai', 0),
(12, '2026-11-18 12:41:04', 'Kasir KDD', 22000.00, 30000.00, 'Dine In', 'Tunai', 0),
(13, '2026-11-18 12:41:22', 'Kasir KDD', 25000.00, 50000.00, 'Dine In', 'Tunai', 0),
(14, '2026-11-18 15:36:16', 'Kasir KDD', 101000.00, 200000.00, 'Dine In', 'Tunai', 0),
(15, '2026-11-18 15:54:36', 'Kasir KDD', 56000.00, 60000.00, 'Dine In', 'Tunai', 0),
(16, '2026-11-23 16:46:42', 'Kasir KDD', 27500.00, 50000.00, 'Dine In', 'Tunai', 2500),
(17, '2026-11-23 16:47:06', 'Kasir KDD', 27500.00, 30000.00, 'Dine In', 'Tunai', 2500),
(18, '2026-11-23 17:06:18', 'Kasir KDD', 19800.00, 20000.00, 'Dine In', 'Tunai', 1800),
(19, '2026-11-23 17:36:45', 'Kasir KDD', 19800.00, 19800.00, 'Dine In', 'QRIS', 1800),
(20, '2026-11-24 12:26:05', 'Marsya', 25000.00, 30000.00, 'Dine In', 'Tunai', 0),
(21, '2026-11-24 13:43:11', 'Marsya', 22000.00, 30000.00, 'Dine In', 'Tunai', 0);

--
-- Indexes for dumped tables
--

--
-- Indexes for table `bahan_baku`
--
ALTER TABLE `bahan_baku`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `detail_transaksi`
--
ALTER TABLE `detail_transaksi`
  ADD PRIMARY KEY (`id`),
  ADD KEY `transaksi_id` (`transaksi_id`),
  ADD KEY `menu_id` (`menu_id`);

--
-- Indexes for table `menu`
--
ALTER TABLE `menu`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `transaksi`
--
ALTER TABLE `transaksi`
  ADD PRIMARY KEY (`id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `bahan_baku`
--
ALTER TABLE `bahan_baku`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=13;

--
-- AUTO_INCREMENT for table `detail_transaksi`
--
ALTER TABLE `detail_transaksi`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=30;

--
-- AUTO_INCREMENT for table `transaksi`
--
ALTER TABLE `transaksi`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=22;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `detail_transaksi`
--
ALTER TABLE `detail_transaksi`
  ADD CONSTRAINT `detail_transaksi_ibfk_1` FOREIGN KEY (`transaksi_id`) REFERENCES `transaksi` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `detail_transaksi_ibfk_2` FOREIGN KEY (`menu_id`) REFERENCES `menu` (`id`) ON DELETE SET NULL;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
