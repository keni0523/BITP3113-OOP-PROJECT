-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 24, 2026 at 10:56 AM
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
-- Database: `wattage_estimator_db`
--

-- --------------------------------------------------------

--
-- Table structure for table `appliances`
--

CREATE TABLE `appliances` (
  `appliance_id` varchar(10) NOT NULL,
  `user_id` varchar(10) NOT NULL,
  `room_id` varchar(10) NOT NULL,
  `appliance_name` varchar(100) NOT NULL,
  `wattage` double NOT NULL,
  `daily_hours` double NOT NULL,
  `quantity` int(11) DEFAULT 1,
  `is_deleted` tinyint(1) DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `appliances`
--

INSERT INTO `appliances` (`appliance_id`, `user_id`, `room_id`, `appliance_name`, `wattage`, `daily_hours`, `quantity`, `is_deleted`) VALUES
('A001', 'C001', 'R001', 'Inverter Air Conditioner (1.0 HP)', 900, 6, 1, 0),
('A002', 'C001', 'R002', '2-Door Refrigerator', 150, 24, 1, 0),
('A003', 'C001', 'R003', 'Standing Fan', 55, 10, 2, 0),
('A004', 'C001', 'R001', 'Gaming Laptop', 180, 5, 1, 0),
('A005', 'C006', 'R004', 'Air Conditioner', 1200, 7, 1, 0),
('A006', 'C006', 'R004', 'Bedroom 2', 1100, 6, 1, 1),
('A007', 'C006', 'R005', 'Standing Fans', 60, 8, 1, 0),
('A008', 'C006', 'R005', 'Laptop Charger', 65, 5, 1, 0);

-- --------------------------------------------------------

--
-- Table structure for table `monthly_readings`
--

CREATE TABLE `monthly_readings` (
  `reading_id` varchar(10) NOT NULL,
  `user_id` varchar(10) NOT NULL,
  `billing_month` varchar(20) NOT NULL,
  `total_kwh` double NOT NULL,
  `estimated_cost_rm` double NOT NULL,
  `potential_savings_rm` double NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `monthly_readings`
--

INSERT INTO `monthly_readings` (`reading_id`, `user_id`, `billing_month`, `total_kwh`, `estimated_cost_rm`, `potential_savings_rm`) VALUES
('M001', 'C006', '2026-12', 252, 111.96, 23.99);

-- --------------------------------------------------------

--
-- Table structure for table `rooms`
--

CREATE TABLE `rooms` (
  `room_id` varchar(10) NOT NULL,
  `room_name` varchar(50) NOT NULL,
  `description` varchar(150) DEFAULT NULL,
  `user_id` varchar(10) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `rooms`
--

INSERT INTO `rooms` (`room_id`, `room_name`, `description`, `user_id`) VALUES
('R001', 'Bedroom 1', 'Air conditioner, study lamp, laptop charger', NULL),
('R002', 'Kitchen', 'Refrigerator, rice cooker, electric kettle', NULL),
('R003', 'Living Area', 'Standing fan, Wi-Fi router, TV', NULL),
('R004', 'Store Room', 'Table， fan\r\n', 'C006'),
('R005', 'Bedroom 2', 'Laptop Charger, Standing Fans', 'C006');

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `user_id` varchar(10) NOT NULL,
  `username` varchar(50) NOT NULL,
  `password` varchar(100) NOT NULL,
  `household_name` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`user_id`, `username`, `password`, `household_name`) VALUES
('C001', 'keni0523', 'keni0523_', 'Kolej Kediaman Unit A-12'),
('C002', 'aisyah_h', 'Aisyah#88', 'Taman Bukit Beruang Lot 14'),
('C003', 'weiming99', 'WeiMing$9', 'Pangsapuri Ayer Keroh B-05'),
('C004', 'kavitha_r', 'Kavitha@1', 'Kolej Kediaman Satria Blok C'),
('C005', 'danial_m', 'Danial!24', 'Taman Tasik Utama No. 22'),
('C006', 'xinyan', 'xinyan1011=', 'xinyan');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `appliances`
--
ALTER TABLE `appliances`
  ADD PRIMARY KEY (`appliance_id`),
  ADD KEY `user_id` (`user_id`),
  ADD KEY `room_id` (`room_id`);

--
-- Indexes for table `monthly_readings`
--
ALTER TABLE `monthly_readings`
  ADD PRIMARY KEY (`reading_id`),
  ADD KEY `user_id` (`user_id`);

--
-- Indexes for table `rooms`
--
ALTER TABLE `rooms`
  ADD PRIMARY KEY (`room_id`),
  ADD KEY `fk_rooms_user` (`user_id`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`user_id`),
  ADD UNIQUE KEY `username` (`username`);

--
-- Constraints for dumped tables
--

--
-- Constraints for table `appliances`
--
ALTER TABLE `appliances`
  ADD CONSTRAINT `appliances_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  ADD CONSTRAINT `appliances_ibfk_2` FOREIGN KEY (`room_id`) REFERENCES `rooms` (`room_id`);

--
-- Constraints for table `monthly_readings`
--
ALTER TABLE `monthly_readings`
  ADD CONSTRAINT `monthly_readings_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`);

--
-- Constraints for table `rooms`
--
ALTER TABLE `rooms`
  ADD CONSTRAINT `fk_rooms_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
