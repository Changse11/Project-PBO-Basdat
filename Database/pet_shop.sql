-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 06, 2025 at 07:56 AM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `pet_shop`
--

-- --------------------------------------------------------

--
-- Table structure for table `hewan`
--

CREATE TABLE `hewan` (
  `id_hewan` varchar(10) NOT NULL,
  `id_pelanggan` varchar(10) NOT NULL,
  `nama_hewan` varchar(50) NOT NULL,
  `jenis_hewan` varchar(30) DEFAULT NULL,
  `umur` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `hewan`
--

INSERT INTO `hewan` (`id_hewan`, `id_pelanggan`, `nama_hewan`, `jenis_hewan`, `umur`) VALUES
('H0001', 'P0001', 'Paci', 'Kucing', 3),
('H0002', 'P0002', 'Loco', 'Anjing', 5),
('H0003', 'P0003', 'Milo', 'Kucing', 2),
('H0004', 'P0004', 'Buddy', 'Anjing', 4);

-- --------------------------------------------------------

--
-- Table structure for table `layanan`
--

CREATE TABLE `layanan` (
  `id_layanan` varchar(10) NOT NULL,
  `jenis_layanan` varchar(50) NOT NULL,
  `keterangan` varchar(100) DEFAULT NULL,
  `biaya` decimal(12,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `layanan`
--

INSERT INTO `layanan` (`id_layanan`, `jenis_layanan`, `keterangan`, `biaya`) VALUES
('L0001', 'Grooming', 'Memandikan Dan Menyisir', 40000.00),
('L0002', 'Vaksin', 'vaksin vitamin', 60000.00),
('L0003', 'Medical Checkup', 'Pemeriksaan Kesehatan', 60000.00),
('L0004', 'Potong Kuku', 'Memotong kuku hewan', 15000.00);

-- --------------------------------------------------------

--
-- Table structure for table `pelanggan`
--

CREATE TABLE `pelanggan` (
  `id_pelanggan` varchar(10) NOT NULL,
  `nama_pelanggan` varchar(50) NOT NULL,
  `alamat` varchar(100) DEFAULT NULL,
  `no_telepon` varchar(15) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `pelanggan`
--

INSERT INTO `pelanggan` (`id_pelanggan`, `nama_pelanggan`, `alamat`, `no_telepon`) VALUES
('P0001', 'dede', 'Jakarta Selatan', '081928389131'),
('P0002', 'CakraM', 'Cikarang', '083213213123'),
('P0003', 'Razan', 'Karawang', '081234567890'),
('P0004', 'Sakha', 'Jakarta Barat', '085678901234');

-- --------------------------------------------------------

--
-- Table structure for table `produk`
--

CREATE TABLE `produk` (
  `id_produk` varchar(10) NOT NULL,
  `nama_produk` varchar(50) NOT NULL,
  `jenis_produk` varchar(30) DEFAULT NULL,
  `harga` decimal(12,2) NOT NULL,
  `stok` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `produk`
--

INSERT INTO `produk` (`id_produk`, `nama_produk`, `jenis_produk`, `harga`, `stok`) VALUES
('P0001', 'Whiskas', 'Makanan Kucing', 40000.00, 90),
('P0002', 'Royal Canin', 'Makanan Anjing', 40000.00, 80),
('P0003', 'Vitac Nutriplus Gel', 'Vitamin Anjing', 40000.00, 40),
('P0004', 'Pedigree', 'Makanan Anjing', 38000.00, 100);

-- --------------------------------------------------------

--
-- Table structure for table `transaksi`
--

CREATE TABLE `transaksi` (
  `id_transaksi` varchar(10) NOT NULL,
  `id_pelanggan` varchar(10) NOT NULL,
  `tanggal_transaksi` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `total_biaya` decimal(12,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `transaksi`
--

INSERT INTO `transaksi` (`id_transaksi`, `id_pelanggan`, `tanggal_transaksi`, `total_biaya`) VALUES
('T0001', 'P0001', '2025-11-17 10:40:00', 220000.00),
('T0002', 'P0002', '2025-11-18 08:30:00', 180000.00),
('T0003', 'P0003', '2025-11-25 03:00:00', 76000.00),
('T0004', 'P0004', '2025-11-25 04:00:00', 60000.00);

-- --------------------------------------------------------

--
-- Table structure for table `transaksi_layanan`
--

CREATE TABLE `transaksi_layanan` (
  `id_Tlayanan` varchar(10) NOT NULL,
  `id_transaksi` varchar(10) NOT NULL,
  `id_layanan` varchar(10) NOT NULL,
  `id_hewan` varchar(10) NOT NULL,
  `tanggal_masuk` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `tanggal_keluar` timestamp NULL DEFAULT NULL,
  `subtotal` decimal(12,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `transaksi_layanan`
--

INSERT INTO `transaksi_layanan` (`id_Tlayanan`, `id_transaksi`, `id_layanan`, `id_hewan`, `tanggal_masuk`, `tanggal_keluar`, `subtotal`) VALUES
('TL0001', 'T0001', 'L0001', 'H0001', '2025-11-17 10:40:00', '2025-11-17 12:40:00', 40000.00),
('TL0002', 'T0001', 'L0002', 'H0001', '2025-11-17 10:40:00', '2025-11-17 14:00:00', 60000.00),
('TL0003', 'T0002', 'L0001', 'H0002', '2025-11-18 08:30:00', '2025-11-18 10:30:00', 40000.00),
('TL0004', 'T0002', 'L0003', 'H0002', '2025-11-18 08:30:00', '2025-11-18 11:30:00', 60000.00),
('TL0005', 'T0004', 'L0003', 'H0004', '2025-11-25 04:00:00', NULL, 60000.00);

-- --------------------------------------------------------

--
-- Table structure for table `transaksi_produk`
--

CREATE TABLE `transaksi_produk` (
  `id_Tproduk` varchar(10) NOT NULL,
  `id_transaksi` varchar(10) NOT NULL,
  `id_produk` varchar(10) NOT NULL,
  `jumlah` int(11) NOT NULL,
  `subtotal` decimal(12,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `transaksi_produk`
--

INSERT INTO `transaksi_produk` (`id_Tproduk`, `id_transaksi`, `id_produk`, `jumlah`, `subtotal`) VALUES
('TP0001', 'T0001', 'P0001', 1, 40000.00),
('TP0002', 'T0001', 'P0002', 2, 80000.00),
('TP0003', 'T0002', 'P0003', 1, 40000.00),
('TP0004', 'T0002', 'P0001', 1, 40000.00),
('TP0005', 'T0003', 'P0004', 2, 76000.00);

--
-- Indexes for dumped tables
--

--
-- Indexes for table `hewan`
--
ALTER TABLE `hewan`
  ADD PRIMARY KEY (`id_hewan`),
  ADD KEY `id_pelanggan` (`id_pelanggan`);

--
-- Indexes for table `layanan`
--
ALTER TABLE `layanan`
  ADD PRIMARY KEY (`id_layanan`);

--
-- Indexes for table `pelanggan`
--
ALTER TABLE `pelanggan`
  ADD PRIMARY KEY (`id_pelanggan`);

--
-- Indexes for table `produk`
--
ALTER TABLE `produk`
  ADD PRIMARY KEY (`id_produk`);

--
-- Indexes for table `transaksi`
--
ALTER TABLE `transaksi`
  ADD PRIMARY KEY (`id_transaksi`),
  ADD KEY `id_pelanggan` (`id_pelanggan`);

--
-- Indexes for table `transaksi_layanan`
--
ALTER TABLE `transaksi_layanan`
  ADD PRIMARY KEY (`id_Tlayanan`),
  ADD KEY `id_transaksi` (`id_transaksi`),
  ADD KEY `id_layanan` (`id_layanan`),
  ADD KEY `id_hewan` (`id_hewan`);

--
-- Indexes for table `transaksi_produk`
--
ALTER TABLE `transaksi_produk`
  ADD PRIMARY KEY (`id_Tproduk`),
  ADD KEY `id_transaksi` (`id_transaksi`),
  ADD KEY `id_produk` (`id_produk`);

--
-- Constraints for dumped tables
--

--
-- Constraints for table `hewan`
--
ALTER TABLE `hewan`
  ADD CONSTRAINT `hewan_ibfk_1` FOREIGN KEY (`id_pelanggan`) REFERENCES `pelanggan` (`id_pelanggan`);

--
-- Constraints for table `transaksi`
--
ALTER TABLE `transaksi`
  ADD CONSTRAINT `transaksi_ibfk_1` FOREIGN KEY (`id_pelanggan`) REFERENCES `pelanggan` (`id_pelanggan`);

--
-- Constraints for table `transaksi_layanan`
--
ALTER TABLE `transaksi_layanan`
  ADD CONSTRAINT `transaksi_layanan_ibfk_1` FOREIGN KEY (`id_transaksi`) REFERENCES `transaksi` (`id_transaksi`),
  ADD CONSTRAINT `transaksi_layanan_ibfk_2` FOREIGN KEY (`id_layanan`) REFERENCES `layanan` (`id_layanan`),
  ADD CONSTRAINT `transaksi_layanan_ibfk_3` FOREIGN KEY (`id_hewan`) REFERENCES `hewan` (`id_hewan`);

--
-- Constraints for table `transaksi_produk`
--
ALTER TABLE `transaksi_produk`
  ADD CONSTRAINT `transaksi_produk_ibfk_1` FOREIGN KEY (`id_transaksi`) REFERENCES `transaksi` (`id_transaksi`),
  ADD CONSTRAINT `transaksi_produk_ibfk_2` FOREIGN KEY (`id_produk`) REFERENCES `produk` (`id_produk`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
