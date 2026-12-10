-- phpMyAdmin SQL Dump
-- version 5.2.0
-- https://www.phpmyadmin.net/
--
-- Host: localhost
-- Waktu pembuatan: 10 Des 2026 pada 19.37
-- Versi server: 8.0.30
-- Versi PHP: 8.3.8

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `copera_db`
--

-- --------------------------------------------------------

--
-- Struktur dari tabel `batches`
--

CREATE TABLE `batches` (
  `id` bigint UNSIGNED NOT NULL,
  `stock_in_detail_id` bigint UNSIGNED NOT NULL,
  `product_id` bigint UNSIGNED NOT NULL,
  `batch_number` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `received_date` date NOT NULL,
  `expired_date` date DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `batches`
--

INSERT INTO `batches` (`id`, `stock_in_detail_id`, `product_id`, `batch_number`, `received_date`, `expired_date`, `created_at`, `updated_at`) VALUES
(10, 10, 7, 'BATCH-20261209-TLGS5E', '2026-12-10', NULL, '2026-12-09 10:29:45', '2026-12-09 10:29:45'),
(11, 11, 9, 'BATCH-20261209-Q9UZZM', '2026-12-10', NULL, '2026-12-09 12:28:02', '2026-12-09 12:28:02'),
(12, 12, 9, 'BATCH-20261210-WAEXJT', '2026-12-10', NULL, '2026-12-09 21:14:12', '2026-12-09 21:14:12'),
(13, 13, 10, 'BATCH-20261210-GKGMDD', '2026-12-10', NULL, '2026-12-09 21:31:34', '2026-12-09 21:31:34');

-- --------------------------------------------------------

--
-- Struktur dari tabel `cache`
--

CREATE TABLE `cache` (
  `key` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `value` mediumtext COLLATE utf8mb4_unicode_ci NOT NULL,
  `expiration` bigint NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Struktur dari tabel `cache_locks`
--

CREATE TABLE `cache_locks` (
  `key` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `owner` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `expiration` bigint NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Struktur dari tabel `failed_jobs`
--

CREATE TABLE `failed_jobs` (
  `id` bigint UNSIGNED NOT NULL,
  `uuid` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `connection` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `queue` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `payload` longtext COLLATE utf8mb4_unicode_ci NOT NULL,
  `exception` longtext COLLATE utf8mb4_unicode_ci NOT NULL,
  `failed_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Struktur dari tabel `jobs`
--

CREATE TABLE `jobs` (
  `id` bigint UNSIGNED NOT NULL,
  `queue` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `payload` longtext COLLATE utf8mb4_unicode_ci NOT NULL,
  `attempts` smallint UNSIGNED NOT NULL,
  `reserved_at` int UNSIGNED DEFAULT NULL,
  `available_at` int UNSIGNED NOT NULL,
  `created_at` int UNSIGNED NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Struktur dari tabel `job_batches`
--

CREATE TABLE `job_batches` (
  `id` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `name` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `total_jobs` int NOT NULL,
  `pending_jobs` int NOT NULL,
  `failed_jobs` int NOT NULL,
  `failed_job_ids` longtext COLLATE utf8mb4_unicode_ci NOT NULL,
  `options` mediumtext COLLATE utf8mb4_unicode_ci,
  `cancelled_at` int DEFAULT NULL,
  `created_at` int NOT NULL,
  `finished_at` int DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Struktur dari tabel `migrations`
--

CREATE TABLE `migrations` (
  `id` int UNSIGNED NOT NULL,
  `migration` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `batch` int NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `migrations`
--

INSERT INTO `migrations` (`id`, `migration`, `batch`) VALUES
(1, '0001_01_01_000000_create_users_table', 1),
(2, '0001_01_01_000001_create_cache_table', 1),
(3, '0001_01_01_000002_create_jobs_table', 1),
(4, '2026_11_20_085823_create_roles_table', 1),
(5, '2026_11_20_091313_add_role_id_to_users_table', 1),
(6, '2026_11_20_091554_create_product_categories_table', 1),
(7, '2026_11_20_092558_create_units_table', 1),
(8, '2026_11_20_092719_create_products_table', 1),
(9, '2026_11_20_092812_create_warehouses_table', 1),
(10, '2026_11_20_092836_create_stock_ins_table', 1),
(11, '2026_11_20_092907_create_stock_in_details_table', 1),
(12, '2026_11_20_092943_create_batches_table', 1),
(13, '2026_11_20_093015_create_qc_inspections_table', 1),
(14, '2026_11_20_093050_create_stock_outs_table', 1),
(15, '2026_11_20_093122_create_stock_out_details_table', 1),
(16, '2026_11_20_093157_create_stock_movements_table', 1),
(17, '2026_11_20_093328_create_stock_balances_table', 1),
(18, '2026_11_21_102313_create_personal_access_tokens_table', 2),
(19, '2026_11_24_085221_add_image_to_products_table', 3),
(20, '2026_11_27_083150_create_product_unit_conversions_table', 4),
(21, '2026_12_01_152506_create_stock_adjustments_table', 5),
(22, '2026_12_01_152526_create_stock_adjustment_details_table', 5),
(23, '2026_12_01_152536_add_stock_adjustment_to_stock_movements_enum', 5),
(24, '2026_12_01_160953_add_stock_adjustment_detail_id_to_stock_movements_table', 5),
(25, '2026_12_07_141430_add_is_current_to_stock_adjustment_details_table', 6),
(26, '2026_12_09_111236_add_product_attributes_to_products_table', 7);

-- --------------------------------------------------------

--
-- Struktur dari tabel `password_reset_tokens`
--

CREATE TABLE `password_reset_tokens` (
  `email` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `token` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `created_at` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Struktur dari tabel `personal_access_tokens`
--

CREATE TABLE `personal_access_tokens` (
  `id` bigint UNSIGNED NOT NULL,
  `tokenable_type` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `tokenable_id` bigint UNSIGNED NOT NULL,
  `name` text COLLATE utf8mb4_unicode_ci NOT NULL,
  `token` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `abilities` text COLLATE utf8mb4_unicode_ci,
  `last_used_at` timestamp NULL DEFAULT NULL,
  `expires_at` timestamp NULL DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `personal_access_tokens`
--




-- --------------------------------------------------------

--
-- Struktur dari tabel `products`
--

CREATE TABLE `products` (
  `id` bigint UNSIGNED NOT NULL,
  `category_id` bigint UNSIGNED NOT NULL,
  `unit_id` bigint UNSIGNED NOT NULL,
  `sku` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `name` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  `brand` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `model` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `type` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `color` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `size` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `specifications` text COLLATE utf8mb4_unicode_ci,
  `description` text COLLATE utf8mb4_unicode_ci,
  `image` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` timestamp NULL DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `products`
--

INSERT INTO `products` (`id`, `category_id`, `unit_id`, `sku`, `name`, `brand`, `model`, `type`, `color`, `size`, `specifications`, `description`, `image`, `is_active`, `created_at`, `updated_at`) VALUES
(7, 4, 10, 'COP-AGA-001', 'Aki GS Astra MF 12V 35', 'GS Battery', '-', '-', 'Hitam', '-', 'Aki tipe MF- kapasitas 2000mAh', 'Foto produk aki tipe MF dengan latar belakang putih bersih, cocok untuk katalog produk kategori Aki', 'products/GUKfvDfSW0tfgVggb1oVf4HVeX02g7lgnYplaDUo.jpg', 1, '2026-12-09 09:48:57', '2026-12-09 09:51:59'),
(8, 4, 10, 'COP-RM4-001', 'Rantai Motor 428H', 'yamah', '-', '-', 'silver', 'L', 'gatau males', 'ssjdsbskds', 'products/Z75xkmH8FomOoiEHFbktCt0BkU4KrrtTWpaeuaDq.jpg', 1, '2026-12-09 11:52:53', '2026-12-09 11:52:53'),
(9, 4, 10, 'COP-BNC-001', 'Busi NGK CPR6EA-9', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'products/ULYwHbckRyp7y2GrvArG5BxDvBFgH2zIvoBZkh6Y.jpg', 1, '2026-12-09 12:28:02', '2026-12-09 12:28:02'),
(10, 4, 14, 'COP-FOY-001', 'Filter Oli Yamaha NMAX', NULL, NULL, NULL, NULL, NULL, 'bahan', NULL, 'products/y2tEaVU4Sa7WkfINOS7lGM2ktxechR6Bg9MmLhDd.jpg', 1, '2026-12-09 21:31:34', '2026-12-09 21:31:34');

-- --------------------------------------------------------

--
-- Struktur dari tabel `product_categories`
--

CREATE TABLE `product_categories` (
  `id` bigint UNSIGNED NOT NULL,
  `name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `description` text COLLATE utf8mb4_unicode_ci,
  `created_at` timestamp NULL DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `product_categories`
--

INSERT INTO `product_categories` (`id`, `name`, `description`, `created_at`, `updated_at`) VALUES
(4, 'Komponen', 'Bagian atau komponen penyusun suatu produk.', '2026-12-09 09:24:51', '2026-12-09 09:24:51'),
(5, 'Material', 'Bahan baku atau material untuk proses produksi.', '2026-12-09 09:24:51', '2026-12-09 09:24:51'),
(6, 'Peralatan', 'Alat yang digunakan untuk pekerjaan atau operasional.', '2026-12-09 09:24:51', '2026-12-09 09:24:51'),
(7, 'Perlengkapan', 'Barang pendukung kegiatan operasional.', '2026-12-09 09:24:51', '2026-12-09 09:24:51'),
(8, 'Aksesori', 'Barang tambahan atau pelengkap produk.', '2026-12-09 09:24:51', '2026-12-09 09:24:51'),
(9, 'Pelumas & Cairan', 'Pelumas, cairan, dan bahan pendukung sejenis.', '2026-12-09 09:24:51', '2026-12-09 09:24:51'),
(10, 'Produk Jadi', 'Produk yang telah selesai diproduksi dan siap digunakan atau dijual.', '2026-12-09 09:24:51', '2026-12-09 09:24:51'),
(11, 'Lainnya', 'Kategori untuk barang yang belum termasuk kategori lainnya.', '2026-12-09 09:24:51', '2026-12-09 09:24:51');

-- --------------------------------------------------------

--
-- Struktur dari tabel `product_unit_conversions`
--

CREATE TABLE `product_unit_conversions` (
  `id` bigint UNSIGNED NOT NULL,
  `product_id` bigint UNSIGNED NOT NULL,
  `unit_id` bigint UNSIGNED NOT NULL,
  `conversion_factor` decimal(15,6) NOT NULL,
  `created_at` timestamp NULL DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `product_unit_conversions`
--

INSERT INTO `product_unit_conversions` (`id`, `product_id`, `unit_id`, `conversion_factor`, `created_at`, `updated_at`) VALUES
(2, 7, 14, '20.000000', '2026-12-09 09:48:57', '2026-12-09 09:48:57'),
(3, 8, 14, '50.000000', '2026-12-09 11:52:53', '2026-12-09 11:52:53'),
(4, 9, 14, '50.000000', '2026-12-09 12:28:02', '2026-12-09 12:28:02'),
(5, 10, 10, '5.000000', '2026-12-09 21:31:34', '2026-12-09 21:31:34');

-- --------------------------------------------------------

--
-- Struktur dari tabel `qc_inspections`
--

CREATE TABLE `qc_inspections` (
  `id` bigint UNSIGNED NOT NULL,
  `batch_id` bigint UNSIGNED NOT NULL,
  `user_id` bigint UNSIGNED NOT NULL,
  `inspection_date` datetime NOT NULL,
  `inspection_stage` enum('initial','reinspection') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'initial',
  `inspected_quantity` decimal(15,3) NOT NULL,
  `passed_quantity` decimal(15,3) NOT NULL DEFAULT '0.000',
  `failed_quantity` decimal(15,3) NOT NULL DEFAULT '0.000',
  `reinspection_quantity` decimal(15,3) NOT NULL DEFAULT '0.000',
  `notes` text COLLATE utf8mb4_unicode_ci,
  `created_at` timestamp NULL DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `qc_inspections`
--

INSERT INTO `qc_inspections` (`id`, `batch_id`, `user_id`, `inspection_date`, `inspection_stage`, `inspected_quantity`, `passed_quantity`, `failed_quantity`, `reinspection_quantity`, `notes`, `created_at`, `updated_at`) VALUES
(11, 10, 1, '2026-12-10 00:00:00', 'initial', '20.000', '15.000', '3.000', '2.000', 'cacat 3', '2026-12-09 10:33:12', '2026-12-09 10:33:12'),
(12, 12, 1, '2026-12-10 00:00:00', 'initial', '250.000', '200.000', '5.000', '45.000', NULL, '2026-12-09 21:16:55', '2026-12-09 21:16:55'),
(13, 10, 1, '2026-12-10 00:00:00', 'reinspection', '2.000', '2.000', '0.000', '0.000', NULL, '2026-12-09 22:28:47', '2026-12-09 22:28:47');

-- --------------------------------------------------------

--
-- Struktur dari tabel `roles`
--

CREATE TABLE `roles` (
  `id` bigint UNSIGNED NOT NULL,
  `name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `description` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `roles`
--

INSERT INTO `roles` (`id`, `name`, `description`, `created_at`, `updated_at`) VALUES
(1, 'Admin', 'Mengelola data dan pengguna COPERA.', '2026-11-21 01:14:31', '2026-11-21 01:14:31'),
(2, 'Staff Gudang', 'Mengelola transaksi barang masuk dan keluar.', '2026-11-21 01:14:31', '2026-11-21 01:14:31'),
(3, 'QC', 'Melakukan pemeriksaan kualitas barang.', '2026-11-21 01:14:31', '2026-11-21 01:14:31');

-- --------------------------------------------------------

--
-- Struktur dari tabel `sessions`
--

CREATE TABLE `sessions` (
  `id` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `user_id` bigint UNSIGNED DEFAULT NULL,
  `ip_address` varchar(45) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `user_agent` text COLLATE utf8mb4_unicode_ci,
  `payload` longtext COLLATE utf8mb4_unicode_ci NOT NULL,
  `last_activity` int NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Struktur dari tabel `stock_adjustments`
--

CREATE TABLE `stock_adjustments` (
  `id` bigint UNSIGNED NOT NULL,
  `transaction_number` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `transaction_date` datetime NOT NULL,
  `user_id` bigint UNSIGNED NOT NULL,
  `reason` text COLLATE utf8mb4_unicode_ci NOT NULL,
  `description` text COLLATE utf8mb4_unicode_ci,
  `created_at` timestamp NULL DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `stock_adjustments`
--

INSERT INTO `stock_adjustments` (`id`, `transaction_number`, `transaction_date`, `user_id`, `reason`, `description`, `created_at`, `updated_at`) VALUES
(2, 'STADJ-20261209-ZSD68L', '2026-12-10 00:00:00', 1, '-', NULL, '2026-12-09 10:50:53', '2026-12-09 10:50:53');

-- --------------------------------------------------------

--
-- Struktur dari tabel `stock_adjustment_details`
--

CREATE TABLE `stock_adjustment_details` (
  `id` bigint UNSIGNED NOT NULL,
  `stock_adjustment_id` bigint UNSIGNED NOT NULL,
  `product_id` bigint UNSIGNED NOT NULL,
  `warehouse_id` bigint UNSIGNED NOT NULL,
  `batch_id` bigint UNSIGNED NOT NULL,
  `unit_id` bigint UNSIGNED NOT NULL,
  `system_quantity` decimal(15,3) NOT NULL,
  `physical_quantity` decimal(15,3) NOT NULL,
  `difference_quantity` decimal(15,3) NOT NULL,
  `conversion_factor` decimal(15,6) NOT NULL DEFAULT '1.000000',
  `base_system_quantity` decimal(15,3) NOT NULL,
  `base_physical_quantity` decimal(15,3) NOT NULL,
  `base_difference_quantity` decimal(15,3) NOT NULL,
  `is_current` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` timestamp NULL DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `stock_adjustment_details`
--

INSERT INTO `stock_adjustment_details` (`id`, `stock_adjustment_id`, `product_id`, `warehouse_id`, `batch_id`, `unit_id`, `system_quantity`, `physical_quantity`, `difference_quantity`, `conversion_factor`, `base_system_quantity`, `base_physical_quantity`, `base_difference_quantity`, `is_current`, `created_at`, `updated_at`) VALUES
(2, 2, 7, 5, 10, 10, '5.000', '20.000', '15.000', '1.000000', '5.000', '20.000', '15.000', 1, '2026-12-09 10:50:53', '2026-12-09 10:50:53');

-- --------------------------------------------------------

--
-- Struktur dari tabel `stock_balances`
--

CREATE TABLE `stock_balances` (
  `id` bigint UNSIGNED NOT NULL,
  `product_id` bigint UNSIGNED NOT NULL,
  `warehouse_id` bigint UNSIGNED NOT NULL,
  `batch_id` bigint UNSIGNED NOT NULL,
  `stock_status` enum('awaiting_qc','available','failed','reinspection') COLLATE utf8mb4_unicode_ci NOT NULL,
  `quantity` decimal(15,3) NOT NULL DEFAULT '0.000',
  `created_at` timestamp NULL DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `stock_balances`
--

INSERT INTO `stock_balances` (`id`, `product_id`, `warehouse_id`, `batch_id`, `stock_status`, `quantity`, `created_at`, `updated_at`) VALUES
(3, 7, 5, 10, 'awaiting_qc', '0.000', '2026-12-09 10:29:45', '2026-12-09 10:33:12'),
(4, 7, 5, 10, 'available', '22.000', '2026-12-09 10:33:12', '2026-12-09 22:28:47'),
(5, 7, 5, 10, 'failed', '3.000', '2026-12-09 10:33:12', '2026-12-09 10:33:12'),
(6, 7, 5, 10, 'reinspection', '0.000', '2026-12-09 10:33:12', '2026-12-09 22:28:47'),
(7, 9, 6, 11, 'awaiting_qc', '250.000', '2026-12-09 12:28:02', '2026-12-09 12:28:02'),
(8, 9, 5, 12, 'awaiting_qc', '0.000', '2026-12-09 21:14:12', '2026-12-09 21:16:55'),
(9, 9, 5, 12, 'available', '100.000', '2026-12-09 21:16:55', '2026-12-09 22:26:26'),
(10, 9, 5, 12, 'failed', '5.000', '2026-12-09 21:16:55', '2026-12-09 21:16:55'),
(11, 9, 5, 12, 'reinspection', '45.000', '2026-12-09 21:16:55', '2026-12-09 21:16:55'),
(12, 10, 6, 13, 'awaiting_qc', '250.000', '2026-12-09 21:31:34', '2026-12-09 21:31:34');

-- --------------------------------------------------------

--
-- Struktur dari tabel `stock_ins`
--

CREATE TABLE `stock_ins` (
  `id` bigint UNSIGNED NOT NULL,
  `transaction_number` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `supplier_name` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `transaction_date` datetime NOT NULL,
  `user_id` bigint UNSIGNED NOT NULL,
  `description` text COLLATE utf8mb4_unicode_ci,
  `created_at` timestamp NULL DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `stock_ins`
--

INSERT INTO `stock_ins` (`id`, `transaction_number`, `supplier_name`, `transaction_date`, `user_id`, `description`, `created_at`, `updated_at`) VALUES
(10, 'STIN-20261209-UBNHRE', '-', '2026-12-10 00:00:00', 1, 'kebutuhan perusahaan', '2026-12-09 10:29:45', '2026-12-09 10:29:45'),
(11, 'STIN-20261209-NBM79E', NULL, '2026-12-10 00:00:00', 1, 'Stok awal saat penambahan produk', '2026-12-09 12:28:02', '2026-12-09 12:28:02'),
(12, 'STIN-20261210-THAFKX', NULL, '2026-12-10 00:00:00', 1, 'stok hapis penmbahan stok', '2026-12-09 21:14:12', '2026-12-09 21:14:12'),
(13, 'STIN-20261210-YFDE9F', 'Yamaha', '2026-12-10 00:00:00', 1, 'Stok awal saat penambahan produk', '2026-12-09 21:31:34', '2026-12-09 21:31:34');

-- --------------------------------------------------------

--
-- Struktur dari tabel `stock_in_details`
--

CREATE TABLE `stock_in_details` (
  `id` bigint UNSIGNED NOT NULL,
  `stock_in_id` bigint UNSIGNED NOT NULL,
  `product_id` bigint UNSIGNED NOT NULL,
  `warehouse_id` bigint UNSIGNED NOT NULL,
  `unit_id` bigint UNSIGNED NOT NULL,
  `quantity` decimal(15,3) NOT NULL,
  `conversion_factor` decimal(15,6) NOT NULL DEFAULT '1.000000',
  `base_quantity` decimal(15,3) NOT NULL,
  `created_at` timestamp NULL DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `stock_in_details`
--

INSERT INTO `stock_in_details` (`id`, `stock_in_id`, `product_id`, `warehouse_id`, `unit_id`, `quantity`, `conversion_factor`, `base_quantity`, `created_at`, `updated_at`) VALUES
(10, 10, 7, 5, 10, '20.000', '1.000000', '20.000', '2026-12-09 10:29:45', '2026-12-09 10:29:45'),
(11, 11, 9, 6, 14, '5.000', '50.000000', '250.000', '2026-12-09 12:28:02', '2026-12-09 12:28:02'),
(12, 12, 9, 5, 14, '5.000', '50.000000', '250.000', '2026-12-09 21:14:12', '2026-12-09 21:14:12'),
(13, 13, 10, 6, 10, '50.000', '5.000000', '250.000', '2026-12-09 21:31:34', '2026-12-09 21:31:34');

-- --------------------------------------------------------

--
-- Struktur dari tabel `stock_movements`
--

CREATE TABLE `stock_movements` (
  `id` bigint UNSIGNED NOT NULL,
  `product_id` bigint UNSIGNED NOT NULL,
  `warehouse_id` bigint UNSIGNED NOT NULL,
  `batch_id` bigint UNSIGNED NOT NULL,
  `stock_in_detail_id` bigint UNSIGNED DEFAULT NULL,
  `qc_inspection_id` bigint UNSIGNED DEFAULT NULL,
  `stock_out_detail_id` bigint UNSIGNED DEFAULT NULL,
  `stock_adjustment_detail_id` bigint UNSIGNED DEFAULT NULL,
  `movement_type` enum('stock_in','qc_pass','qc_fail','qc_reinspection','stock_out','stock_adjustment') COLLATE utf8mb4_unicode_ci NOT NULL,
  `status_from` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `status_to` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `quantity` decimal(15,3) NOT NULL,
  `notes` text COLLATE utf8mb4_unicode_ci,
  `created_at` timestamp NULL DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `stock_movements`
--

INSERT INTO `stock_movements` (`id`, `product_id`, `warehouse_id`, `batch_id`, `stock_in_detail_id`, `qc_inspection_id`, `stock_out_detail_id`, `stock_adjustment_detail_id`, `movement_type`, `status_from`, `status_to`, `quantity`, `notes`, `created_at`, `updated_at`) VALUES
(3, 7, 5, 10, 10, NULL, NULL, NULL, 'stock_in', NULL, 'awaiting_qc', '20.000', 'Barang masuk dan menunggu pemeriksaan QC.', '2026-12-09 10:29:45', '2026-12-09 10:29:45'),
(4, 7, 5, 10, NULL, 11, NULL, NULL, 'qc_pass', 'awaiting_qc', 'available', '15.000', 'cacat 3', '2026-12-09 10:33:12', '2026-12-09 10:33:12'),
(5, 7, 5, 10, NULL, 11, NULL, NULL, 'qc_fail', 'awaiting_qc', 'failed', '3.000', 'cacat 3', '2026-12-09 10:33:12', '2026-12-09 10:33:12'),
(6, 7, 5, 10, NULL, 11, NULL, NULL, 'qc_reinspection', 'awaiting_qc', 'reinspection', '2.000', 'cacat 3', '2026-12-09 10:33:12', '2026-12-09 10:33:12'),
(7, 7, 5, 10, NULL, NULL, 7, NULL, 'stock_out', 'available', NULL, '10.000', '-', '2026-12-09 10:46:00', '2026-12-09 10:46:00'),
(8, 7, 5, 10, NULL, NULL, NULL, 2, 'stock_adjustment', 'available', 'available', '15.000', '-', '2026-12-09 10:50:53', '2026-12-09 10:50:53'),
(9, 9, 6, 11, 11, NULL, NULL, NULL, 'stock_in', NULL, 'awaiting_qc', '250.000', 'Stok awal produk menunggu pemeriksaan QC.', '2026-12-09 12:28:02', '2026-12-09 12:28:02'),
(10, 9, 5, 12, 12, NULL, NULL, NULL, 'stock_in', NULL, 'awaiting_qc', '250.000', 'Barang masuk dan menunggu pemeriksaan QC.', '2026-12-09 21:14:12', '2026-12-09 21:14:12'),
(11, 9, 5, 12, NULL, 12, NULL, NULL, 'qc_pass', 'awaiting_qc', 'available', '200.000', 'Perubahan stok berdasarkan hasil pemeriksaan QC.', '2026-12-09 21:16:55', '2026-12-09 21:16:55'),
(12, 9, 5, 12, NULL, 12, NULL, NULL, 'qc_fail', 'awaiting_qc', 'failed', '5.000', 'Perubahan stok berdasarkan hasil pemeriksaan QC.', '2026-12-09 21:16:55', '2026-12-09 21:16:55'),
(13, 9, 5, 12, NULL, 12, NULL, NULL, 'qc_reinspection', 'awaiting_qc', 'reinspection', '45.000', 'Perubahan stok berdasarkan hasil pemeriksaan QC.', '2026-12-09 21:16:55', '2026-12-09 21:16:55'),
(14, 10, 6, 13, 13, NULL, NULL, NULL, 'stock_in', NULL, 'awaiting_qc', '250.000', 'Stok awal produk menunggu pemeriksaan QC.', '2026-12-09 21:31:34', '2026-12-09 21:31:34'),
(15, 9, 5, 12, NULL, NULL, 8, NULL, 'stock_out', 'available', NULL, '100.000', '-', '2026-12-09 22:26:26', '2026-12-09 22:26:26'),
(16, 7, 5, 10, NULL, 13, NULL, NULL, 'qc_pass', 'reinspection', 'available', '2.000', 'Perubahan stok berdasarkan hasil pemeriksaan QC.', '2026-12-09 22:28:47', '2026-12-09 22:28:47');

-- --------------------------------------------------------

--
-- Struktur dari tabel `stock_outs`
--

CREATE TABLE `stock_outs` (
  `id` bigint UNSIGNED NOT NULL,
  `transaction_number` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `transaction_date` datetime NOT NULL,
  `type` enum('sale','internal_use','supplier_return','adjustment') COLLATE utf8mb4_unicode_ci NOT NULL,
  `user_id` bigint UNSIGNED NOT NULL,
  `reason` text COLLATE utf8mb4_unicode_ci,
  `description` text COLLATE utf8mb4_unicode_ci,
  `created_at` timestamp NULL DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `stock_outs`
--

INSERT INTO `stock_outs` (`id`, `transaction_number`, `transaction_date`, `type`, `user_id`, `reason`, `description`, `created_at`, `updated_at`) VALUES
(8, 'STOUT-20261209-BTEZ9J', '2026-12-10 00:00:00', 'adjustment', 1, '-', '-', '2026-12-09 10:45:59', '2026-12-09 10:45:59'),
(9, 'STOUT-20261210-RAVRSO', '2026-12-10 00:00:00', 'sale', 1, '-', NULL, '2026-12-09 22:26:26', '2026-12-09 22:26:26');

-- --------------------------------------------------------

--
-- Struktur dari tabel `stock_out_details`
--

CREATE TABLE `stock_out_details` (
  `id` bigint UNSIGNED NOT NULL,
  `stock_out_id` bigint UNSIGNED NOT NULL,
  `product_id` bigint UNSIGNED NOT NULL,
  `warehouse_id` bigint UNSIGNED NOT NULL,
  `batch_id` bigint UNSIGNED NOT NULL,
  `unit_id` bigint UNSIGNED NOT NULL,
  `quantity` decimal(15,3) NOT NULL,
  `conversion_factor` decimal(15,6) NOT NULL DEFAULT '1.000000',
  `base_quantity` decimal(15,3) NOT NULL,
  `created_at` timestamp NULL DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `stock_out_details`
--

INSERT INTO `stock_out_details` (`id`, `stock_out_id`, `product_id`, `warehouse_id`, `batch_id`, `unit_id`, `quantity`, `conversion_factor`, `base_quantity`, `created_at`, `updated_at`) VALUES
(7, 8, 7, 5, 10, 10, '10.000', '1.000000', '10.000', '2026-12-09 10:46:00', '2026-12-09 10:46:00'),
(8, 9, 9, 5, 12, 10, '100.000', '1.000000', '100.000', '2026-12-09 22:26:26', '2026-12-09 22:26:26');

-- --------------------------------------------------------

--
-- Struktur dari tabel `units`
--

CREATE TABLE `units` (
  `id` bigint UNSIGNED NOT NULL,
  `name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `symbol` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `description` text COLLATE utf8mb4_unicode_ci,
  `created_at` timestamp NULL DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `units`
--

INSERT INTO `units` (`id`, `name`, `symbol`, `description`, `created_at`, `updated_at`) VALUES
(10, 'Pcs', 'pcs', 'Satuan jumlah barang berdasarkan potongan atau buah.', '2026-12-09 09:28:47', '2026-12-09 09:28:47'),
(11, 'Unit', 'unit', 'Satuan untuk menghitung barang atau peralatan.', '2026-12-09 09:28:47', '2026-12-09 09:28:47'),
(12, 'Set', 'set', 'Satuan untuk kumpulan barang yang digunakan sebagai satu kesatuan.', '2026-12-09 09:28:47', '2026-12-09 09:28:47'),
(13, 'Pasang', 'pasang', 'Satuan untuk barang yang terdiri dari dua bagian berpasangan.', '2026-12-09 09:28:47', '2026-12-09 09:28:47'),
(14, 'Box', 'box', 'Satuan barang dalam kemasan kotak.', '2026-12-09 09:28:47', '2026-12-09 09:28:47'),
(15, 'Pack', 'pack', 'Satuan barang dalam kemasan paket.', '2026-12-09 09:28:47', '2026-12-09 09:28:47'),
(16, 'Meter', 'm', 'Satuan panjang.', '2026-12-09 09:28:47', '2026-12-09 09:28:47'),
(17, 'Kilogram', 'kg', 'Satuan berat.', '2026-12-09 09:28:47', '2026-12-09 09:28:47'),
(18, 'Liter', 'L', 'Satuan volume cairan.', '2026-12-09 09:28:47', '2026-12-09 09:28:47'),
(19, 'Roll', 'roll', 'Satuan barang berbentuk gulungan.', '2026-12-09 09:28:47', '2026-12-09 09:28:47');

-- --------------------------------------------------------

--
-- Struktur dari tabel `users`
--

CREATE TABLE `users` (
  `id` bigint UNSIGNED NOT NULL,
  `name` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `email` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `email_verified_at` timestamp NULL DEFAULT NULL,
  `password` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `remember_token` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL,
  `role_id` bigint UNSIGNED NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `users`
--

INSERT INTO `users` (`id`, `name`, `email`, `email_verified_at`, `password`, `remember_token`, `created_at`, `updated_at`, `role_id`) VALUES
(1, 'Admin COPERA', 'admin@copera.local', NULL, '$2y$12$e3RGuwFaq1p2zdcTlyLAG.XzlrByPO4iE/vWcQJDKlsdS0EXjyfIa', NULL, '2026-11-21 03:38:10', '2026-11-21 03:38:10', 1);

-- --------------------------------------------------------

--
-- Struktur dari tabel `warehouses`
--

CREATE TABLE `warehouses` (
  `id` bigint UNSIGNED NOT NULL,
  `code` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `name` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  `address` text COLLATE utf8mb4_unicode_ci,
  `description` text COLLATE utf8mb4_unicode_ci,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` timestamp NULL DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `warehouses`
--

INSERT INTO `warehouses` (`id`, `code`, `name`, `address`, `description`, `is_active`, `created_at`, `updated_at`) VALUES
(5, 'GDG-005', 'Gudang Utama', 'karawang barat', NULL, 1, '2026-12-09 10:26:24', '2026-12-09 10:26:24'),
(6, 'GDG-006', 'Gudang kedua', 'Klari', NULL, 1, '2026-12-09 10:27:19', '2026-12-09 10:27:19');

--
-- Indexes for dumped tables
--

--
-- Indeks untuk tabel `batches`
--
ALTER TABLE `batches`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `batches_stock_in_detail_id_unique` (`stock_in_detail_id`),
  ADD UNIQUE KEY `batches_batch_number_unique` (`batch_number`),
  ADD KEY `batches_product_id_foreign` (`product_id`);

--
-- Indeks untuk tabel `cache`
--
ALTER TABLE `cache`
  ADD PRIMARY KEY (`key`),
  ADD KEY `cache_expiration_index` (`expiration`);

--
-- Indeks untuk tabel `cache_locks`
--
ALTER TABLE `cache_locks`
  ADD PRIMARY KEY (`key`),
  ADD KEY `cache_locks_expiration_index` (`expiration`);

--
-- Indeks untuk tabel `failed_jobs`
--
ALTER TABLE `failed_jobs`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `failed_jobs_uuid_unique` (`uuid`),
  ADD KEY `failed_jobs_connection_queue_failed_at_index` (`connection`,`queue`,`failed_at`);

--
-- Indeks untuk tabel `jobs`
--
ALTER TABLE `jobs`
  ADD PRIMARY KEY (`id`),
  ADD KEY `jobs_queue_index` (`queue`);

--
-- Indeks untuk tabel `job_batches`
--
ALTER TABLE `job_batches`
  ADD PRIMARY KEY (`id`);

--
-- Indeks untuk tabel `migrations`
--
ALTER TABLE `migrations`
  ADD PRIMARY KEY (`id`);

--
-- Indeks untuk tabel `password_reset_tokens`
--
ALTER TABLE `password_reset_tokens`
  ADD PRIMARY KEY (`email`);

--
-- Indeks untuk tabel `personal_access_tokens`
--
ALTER TABLE `personal_access_tokens`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `personal_access_tokens_token_unique` (`token`),
  ADD KEY `personal_access_tokens_tokenable_type_tokenable_id_index` (`tokenable_type`,`tokenable_id`),
  ADD KEY `personal_access_tokens_expires_at_index` (`expires_at`);

--
-- Indeks untuk tabel `products`
--
ALTER TABLE `products`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `products_sku_unique` (`sku`),
  ADD KEY `products_category_id_foreign` (`category_id`),
  ADD KEY `products_unit_id_foreign` (`unit_id`);

--
-- Indeks untuk tabel `product_categories`
--
ALTER TABLE `product_categories`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `product_categories_name_unique` (`name`);

--
-- Indeks untuk tabel `product_unit_conversions`
--
ALTER TABLE `product_unit_conversions`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `product_unit_conversions_unique` (`product_id`,`unit_id`),
  ADD KEY `product_unit_conversions_unit_id_foreign` (`unit_id`);

--
-- Indeks untuk tabel `qc_inspections`
--
ALTER TABLE `qc_inspections`
  ADD PRIMARY KEY (`id`),
  ADD KEY `qc_inspections_batch_id_foreign` (`batch_id`),
  ADD KEY `qc_inspections_user_id_foreign` (`user_id`);

--
-- Indeks untuk tabel `roles`
--
ALTER TABLE `roles`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `roles_name_unique` (`name`);

--
-- Indeks untuk tabel `sessions`
--
ALTER TABLE `sessions`
  ADD PRIMARY KEY (`id`),
  ADD KEY `sessions_user_id_index` (`user_id`),
  ADD KEY `sessions_last_activity_index` (`last_activity`);

--
-- Indeks untuk tabel `stock_adjustments`
--
ALTER TABLE `stock_adjustments`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `stock_adjustments_transaction_number_unique` (`transaction_number`),
  ADD KEY `stock_adjustments_user_id_foreign` (`user_id`);

--
-- Indeks untuk tabel `stock_adjustment_details`
--
ALTER TABLE `stock_adjustment_details`
  ADD PRIMARY KEY (`id`),
  ADD KEY `stock_adjustment_details_stock_adjustment_id_foreign` (`stock_adjustment_id`),
  ADD KEY `stock_adjustment_details_warehouse_id_foreign` (`warehouse_id`),
  ADD KEY `stock_adjustment_details_batch_id_foreign` (`batch_id`),
  ADD KEY `stock_adjustment_details_unit_id_foreign` (`unit_id`),
  ADD KEY `stock_adjustment_details_product_id_warehouse_id_batch_id_index` (`product_id`,`warehouse_id`,`batch_id`);

--
-- Indeks untuk tabel `stock_balances`
--
ALTER TABLE `stock_balances`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `stock_balances_unique` (`product_id`,`warehouse_id`,`batch_id`,`stock_status`),
  ADD KEY `stock_balances_warehouse_id_foreign` (`warehouse_id`),
  ADD KEY `stock_balances_batch_id_foreign` (`batch_id`);

--
-- Indeks untuk tabel `stock_ins`
--
ALTER TABLE `stock_ins`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `stock_ins_transaction_number_unique` (`transaction_number`),
  ADD KEY `stock_ins_user_id_foreign` (`user_id`);

--
-- Indeks untuk tabel `stock_in_details`
--
ALTER TABLE `stock_in_details`
  ADD PRIMARY KEY (`id`),
  ADD KEY `stock_in_details_stock_in_id_foreign` (`stock_in_id`),
  ADD KEY `stock_in_details_product_id_foreign` (`product_id`),
  ADD KEY `stock_in_details_warehouse_id_foreign` (`warehouse_id`),
  ADD KEY `stock_in_details_unit_id_foreign` (`unit_id`);

--
-- Indeks untuk tabel `stock_movements`
--
ALTER TABLE `stock_movements`
  ADD PRIMARY KEY (`id`),
  ADD KEY `stock_movements_warehouse_id_foreign` (`warehouse_id`),
  ADD KEY `stock_movements_batch_id_foreign` (`batch_id`),
  ADD KEY `stock_movements_stock_in_detail_id_foreign` (`stock_in_detail_id`),
  ADD KEY `stock_movements_qc_inspection_id_foreign` (`qc_inspection_id`),
  ADD KEY `stock_movements_stock_out_detail_id_foreign` (`stock_out_detail_id`),
  ADD KEY `stock_movements_product_id_warehouse_id_batch_id_index` (`product_id`,`warehouse_id`,`batch_id`),
  ADD KEY `stock_movements_stock_adjustment_detail_id_foreign` (`stock_adjustment_detail_id`);

--
-- Indeks untuk tabel `stock_outs`
--
ALTER TABLE `stock_outs`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `stock_outs_transaction_number_unique` (`transaction_number`),
  ADD KEY `stock_outs_user_id_foreign` (`user_id`);

--
-- Indeks untuk tabel `stock_out_details`
--
ALTER TABLE `stock_out_details`
  ADD PRIMARY KEY (`id`),
  ADD KEY `stock_out_details_stock_out_id_foreign` (`stock_out_id`),
  ADD KEY `stock_out_details_product_id_foreign` (`product_id`),
  ADD KEY `stock_out_details_warehouse_id_foreign` (`warehouse_id`),
  ADD KEY `stock_out_details_batch_id_foreign` (`batch_id`),
  ADD KEY `stock_out_details_unit_id_foreign` (`unit_id`);

--
-- Indeks untuk tabel `units`
--
ALTER TABLE `units`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `units_name_unique` (`name`),
  ADD UNIQUE KEY `units_symbol_unique` (`symbol`);

--
-- Indeks untuk tabel `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `users_email_unique` (`email`),
  ADD KEY `users_role_id_foreign` (`role_id`);

--
-- Indeks untuk tabel `warehouses`
--
ALTER TABLE `warehouses`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `warehouses_code_unique` (`code`);

--
-- AUTO_INCREMENT untuk tabel yang dibuang
--

--
-- AUTO_INCREMENT untuk tabel `batches`
--
ALTER TABLE `batches`
  MODIFY `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=14;

--
-- AUTO_INCREMENT untuk tabel `failed_jobs`
--
ALTER TABLE `failed_jobs`
  MODIFY `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT untuk tabel `jobs`
--
ALTER TABLE `jobs`
  MODIFY `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT untuk tabel `migrations`
--
ALTER TABLE `migrations`
  MODIFY `id` int UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=27;

--
-- AUTO_INCREMENT untuk tabel `personal_access_tokens`
--
ALTER TABLE `personal_access_tokens`
  MODIFY `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=274;

--
-- AUTO_INCREMENT untuk tabel `products`
--
ALTER TABLE `products`
  MODIFY `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- AUTO_INCREMENT untuk tabel `product_categories`
--
ALTER TABLE `product_categories`
  MODIFY `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=12;

--
-- AUTO_INCREMENT untuk tabel `product_unit_conversions`
--
ALTER TABLE `product_unit_conversions`
  MODIFY `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT untuk tabel `qc_inspections`
--
ALTER TABLE `qc_inspections`
  MODIFY `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=14;

--
-- AUTO_INCREMENT untuk tabel `roles`
--
ALTER TABLE `roles`
  MODIFY `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT untuk tabel `stock_adjustments`
--
ALTER TABLE `stock_adjustments`
  MODIFY `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT untuk tabel `stock_adjustment_details`
--
ALTER TABLE `stock_adjustment_details`
  MODIFY `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT untuk tabel `stock_balances`
--
ALTER TABLE `stock_balances`
  MODIFY `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=13;

--
-- AUTO_INCREMENT untuk tabel `stock_ins`
--
ALTER TABLE `stock_ins`
  MODIFY `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=14;

--
-- AUTO_INCREMENT untuk tabel `stock_in_details`
--
ALTER TABLE `stock_in_details`
  MODIFY `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=14;

--
-- AUTO_INCREMENT untuk tabel `stock_movements`
--
ALTER TABLE `stock_movements`
  MODIFY `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=17;

--
-- AUTO_INCREMENT untuk tabel `stock_outs`
--
ALTER TABLE `stock_outs`
  MODIFY `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=10;

--
-- AUTO_INCREMENT untuk tabel `stock_out_details`
--
ALTER TABLE `stock_out_details`
  MODIFY `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT untuk tabel `units`
--
ALTER TABLE `units`
  MODIFY `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=20;

--
-- AUTO_INCREMENT untuk tabel `users`
--
ALTER TABLE `users`
  MODIFY `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT untuk tabel `warehouses`
--
ALTER TABLE `warehouses`
  MODIFY `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- Ketidakleluasaan untuk tabel pelimpahan (Dumped Tables)
--

--
-- Ketidakleluasaan untuk tabel `batches`
--
ALTER TABLE `batches`
  ADD CONSTRAINT `batches_product_id_foreign` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`) ON DELETE RESTRICT,
  ADD CONSTRAINT `batches_stock_in_detail_id_foreign` FOREIGN KEY (`stock_in_detail_id`) REFERENCES `stock_in_details` (`id`) ON DELETE RESTRICT;

--
-- Ketidakleluasaan untuk tabel `products`
--
ALTER TABLE `products`
  ADD CONSTRAINT `products_category_id_foreign` FOREIGN KEY (`category_id`) REFERENCES `product_categories` (`id`) ON DELETE RESTRICT,
  ADD CONSTRAINT `products_unit_id_foreign` FOREIGN KEY (`unit_id`) REFERENCES `units` (`id`) ON DELETE RESTRICT;

--
-- Ketidakleluasaan untuk tabel `product_unit_conversions`
--
ALTER TABLE `product_unit_conversions`
  ADD CONSTRAINT `product_unit_conversions_product_id_foreign` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `product_unit_conversions_unit_id_foreign` FOREIGN KEY (`unit_id`) REFERENCES `units` (`id`) ON DELETE RESTRICT;

--
-- Ketidakleluasaan untuk tabel `qc_inspections`
--
ALTER TABLE `qc_inspections`
  ADD CONSTRAINT `qc_inspections_batch_id_foreign` FOREIGN KEY (`batch_id`) REFERENCES `batches` (`id`) ON DELETE RESTRICT,
  ADD CONSTRAINT `qc_inspections_user_id_foreign` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT;

--
-- Ketidakleluasaan untuk tabel `stock_adjustments`
--
ALTER TABLE `stock_adjustments`
  ADD CONSTRAINT `stock_adjustments_user_id_foreign` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT;

--
-- Ketidakleluasaan untuk tabel `stock_adjustment_details`
--
ALTER TABLE `stock_adjustment_details`
  ADD CONSTRAINT `stock_adjustment_details_batch_id_foreign` FOREIGN KEY (`batch_id`) REFERENCES `batches` (`id`) ON DELETE RESTRICT,
  ADD CONSTRAINT `stock_adjustment_details_product_id_foreign` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`) ON DELETE RESTRICT,
  ADD CONSTRAINT `stock_adjustment_details_stock_adjustment_id_foreign` FOREIGN KEY (`stock_adjustment_id`) REFERENCES `stock_adjustments` (`id`) ON DELETE RESTRICT,
  ADD CONSTRAINT `stock_adjustment_details_unit_id_foreign` FOREIGN KEY (`unit_id`) REFERENCES `units` (`id`) ON DELETE RESTRICT,
  ADD CONSTRAINT `stock_adjustment_details_warehouse_id_foreign` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouses` (`id`) ON DELETE RESTRICT;

--
-- Ketidakleluasaan untuk tabel `stock_balances`
--
ALTER TABLE `stock_balances`
  ADD CONSTRAINT `stock_balances_batch_id_foreign` FOREIGN KEY (`batch_id`) REFERENCES `batches` (`id`) ON DELETE RESTRICT,
  ADD CONSTRAINT `stock_balances_product_id_foreign` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`) ON DELETE RESTRICT,
  ADD CONSTRAINT `stock_balances_warehouse_id_foreign` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouses` (`id`) ON DELETE RESTRICT;

--
-- Ketidakleluasaan untuk tabel `stock_ins`
--
ALTER TABLE `stock_ins`
  ADD CONSTRAINT `stock_ins_user_id_foreign` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT;

--
-- Ketidakleluasaan untuk tabel `stock_in_details`
--
ALTER TABLE `stock_in_details`
  ADD CONSTRAINT `stock_in_details_product_id_foreign` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`) ON DELETE RESTRICT,
  ADD CONSTRAINT `stock_in_details_stock_in_id_foreign` FOREIGN KEY (`stock_in_id`) REFERENCES `stock_ins` (`id`) ON DELETE RESTRICT,
  ADD CONSTRAINT `stock_in_details_unit_id_foreign` FOREIGN KEY (`unit_id`) REFERENCES `units` (`id`) ON DELETE RESTRICT,
  ADD CONSTRAINT `stock_in_details_warehouse_id_foreign` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouses` (`id`) ON DELETE RESTRICT;

--
-- Ketidakleluasaan untuk tabel `stock_movements`
--
ALTER TABLE `stock_movements`
  ADD CONSTRAINT `stock_movements_batch_id_foreign` FOREIGN KEY (`batch_id`) REFERENCES `batches` (`id`) ON DELETE RESTRICT,
  ADD CONSTRAINT `stock_movements_product_id_foreign` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`) ON DELETE RESTRICT,
  ADD CONSTRAINT `stock_movements_qc_inspection_id_foreign` FOREIGN KEY (`qc_inspection_id`) REFERENCES `qc_inspections` (`id`) ON DELETE RESTRICT,
  ADD CONSTRAINT `stock_movements_stock_adjustment_detail_id_foreign` FOREIGN KEY (`stock_adjustment_detail_id`) REFERENCES `stock_adjustment_details` (`id`) ON DELETE RESTRICT,
  ADD CONSTRAINT `stock_movements_stock_in_detail_id_foreign` FOREIGN KEY (`stock_in_detail_id`) REFERENCES `stock_in_details` (`id`) ON DELETE RESTRICT,
  ADD CONSTRAINT `stock_movements_stock_out_detail_id_foreign` FOREIGN KEY (`stock_out_detail_id`) REFERENCES `stock_out_details` (`id`) ON DELETE RESTRICT,
  ADD CONSTRAINT `stock_movements_warehouse_id_foreign` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouses` (`id`) ON DELETE RESTRICT;

--
-- Ketidakleluasaan untuk tabel `stock_outs`
--
ALTER TABLE `stock_outs`
  ADD CONSTRAINT `stock_outs_user_id_foreign` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT;

--
-- Ketidakleluasaan untuk tabel `stock_out_details`
--
ALTER TABLE `stock_out_details`
  ADD CONSTRAINT `stock_out_details_batch_id_foreign` FOREIGN KEY (`batch_id`) REFERENCES `batches` (`id`) ON DELETE RESTRICT,
  ADD CONSTRAINT `stock_out_details_product_id_foreign` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`) ON DELETE RESTRICT,
  ADD CONSTRAINT `stock_out_details_stock_out_id_foreign` FOREIGN KEY (`stock_out_id`) REFERENCES `stock_outs` (`id`) ON DELETE RESTRICT,
  ADD CONSTRAINT `stock_out_details_unit_id_foreign` FOREIGN KEY (`unit_id`) REFERENCES `units` (`id`) ON DELETE RESTRICT,
  ADD CONSTRAINT `stock_out_details_warehouse_id_foreign` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouses` (`id`) ON DELETE RESTRICT;

--
-- Ketidakleluasaan untuk tabel `users`
--
ALTER TABLE `users`
  ADD CONSTRAINT `users_role_id_foreign` FOREIGN KEY (`role_id`) REFERENCES `roles` (`id`) ON DELETE RESTRICT;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;

