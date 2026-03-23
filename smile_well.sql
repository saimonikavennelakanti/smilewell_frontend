-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Mar 19, 2026 at 05:30 AM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.0.30

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `smile_well`
--

-- --------------------------------------------------------

--
-- Table structure for table `clinic_visits`
--

CREATE TABLE `clinic_visits` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `doctor_name` varchar(255) NOT NULL,
  `clinic_hospital` varchar(255) DEFAULT NULL,
  `date` varchar(100) DEFAULT NULL,
  `time` varchar(100) DEFAULT NULL,
  `notes` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `status` varchar(20) DEFAULT 'pending'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `clinic_visits`
--

INSERT INTO `clinic_visits` (`id`, `user_id`, `doctor_name`, `clinic_hospital`, `date`, `time`, `notes`, `created_at`, `status`) VALUES
(9, 44, 'Dr. smith', 'city hospital', '03/23/2026', '09:45 AM', '', '2026-03-15 15:19:13', 'pending'),
(10, 41, 'Dr. MMM', 'city hospital', '03/17/2026', '09:31 AM', '', '2026-03-17 03:01:44', 'pending');

-- --------------------------------------------------------

--
-- Table structure for table `daily_results`
--

CREATE TABLE `daily_results` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `oral_score` int(11) NOT NULL,
  `mental_score` int(11) NOT NULL,
  `submission_date` timestamp NOT NULL DEFAULT current_timestamp(),
  `date` varchar(100) DEFAULT NULL,
  `time` varchar(100) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `daily_results`
--

INSERT INTO `daily_results` (`id`, `user_id`, `oral_score`, `mental_score`, `submission_date`, `date`, `time`) VALUES
(1, 1, 80, 60, '2026-02-27 15:56:54', NULL, NULL),
(2, 2, 70, 30, '2026-02-27 16:06:41', NULL, NULL),
(3, 3, 50, 50, '2026-03-02 03:28:12', NULL, NULL),
(4, -1, 70, 0, '2026-03-15 07:01:23', NULL, NULL),
(5, -1, 60, 0, '2026-03-15 12:41:19', NULL, NULL),
(6, -1, 40, 0, '2026-03-16 08:47:37', NULL, NULL),
(7, -1, 50, 50, '2026-03-16 10:07:49', NULL, NULL),
(8, -1, 50, 50, '2026-03-16 10:10:13', NULL, NULL),
(9, -1, 90, 60, '2026-03-16 16:46:37', NULL, NULL),
(10, -1, 80, 60, '2026-03-16 17:31:41', 'Mar 16, 2026', '11:01 pm'),
(11, 41, 100, 80, '2026-03-16 17:49:52', 'Mar 16, 2026', '11:19 pm'),
(12, 41, 70, 30, '2026-03-16 18:25:30', 'Mar 16, 2026', '11:55 pm'),
(13, 41, 80, 70, '2026-03-17 03:24:42', 'Mar 17, 2026', '08:54 am'),
(14, 41, 80, 20, '2026-03-17 03:25:06', 'Mar 17, 2026', '08:55 am'),
(15, 41, 70, 20, '2026-03-17 04:11:45', 'Mar 17, 2026', '09:41 am'),
(16, 41, 70, 40, '2026-03-17 07:29:28', 'Mar 17, 2026', '12:59 pm'),
(17, 41, 80, 60, '2026-03-17 07:30:43', 'Mar 17, 2026', '01:00 pm');

-- --------------------------------------------------------

--
-- Table structure for table `emergency_contacts`
--

CREATE TABLE `emergency_contacts` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `full_name` varchar(100) NOT NULL,
  `phone_number` varchar(20) NOT NULL,
  `relationship` varchar(100) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `emergency_contacts`
--

INSERT INTO `emergency_contacts` (`id`, `user_id`, `full_name`, `phone_number`, `relationship`, `created_at`) VALUES
(4, 41, 'Murali', '8919561059', 'Family Member', '2026-03-15 12:56:49'),
(5, 41, 'Moni', '9652593505', 'Dentist', '2026-03-17 03:25:32');

-- --------------------------------------------------------

--
-- Table structure for table `helplines`
--

CREATE TABLE `helplines` (
  `id` int(11) NOT NULL,
  `service_name` varchar(150) NOT NULL,
  `phone_number` varchar(20) NOT NULL,
  `description` text DEFAULT NULL,
  `available_24_7` tinyint(1) DEFAULT 1,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `helplines`
--

INSERT INTO `helplines` (`id`, `service_name`, `phone_number`, `description`, `available_24_7`, `created_at`) VALUES
(1, 'National Emergency Number', '112', 'All-in-one emergency helpline', 1, '2026-02-25 08:00:11'),
(2, 'Ambulance', '108', 'Emergency ambulance service', 1, '2026-02-25 08:00:11'),
(3, 'Women Helpline', '181', 'Women safety support', 1, '2026-02-25 08:00:11'),
(4, 'Senior Citizen Helpline', '14567', 'Support for elderly citizens', 1, '2026-02-25 08:00:11');

-- --------------------------------------------------------

--
-- Table structure for table `medications`
--

CREATE TABLE `medications` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `medication_name` varchar(100) NOT NULL,
  `dosage` varchar(50) DEFAULT NULL,
  `frequency` varchar(50) DEFAULT NULL,
  `time` varchar(50) DEFAULT NULL,
  `start_date` date DEFAULT NULL,
  `end_date` date DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `is_taken_today` tinyint(1) DEFAULT 0,
  `instructions` text DEFAULT NULL,
  `name` varchar(255) NOT NULL,
  `last_notified_day` varchar(100) DEFAULT ''
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `medications`
--

INSERT INTO `medications` (`id`, `user_id`, `medication_name`, `dosage`, `frequency`, `time`, `start_date`, `end_date`, `created_at`, `is_taken_today`, `instructions`, `name`, `last_notified_day`) VALUES
(17, 44, 'Aspirin', '100mg', 'Twice a day', '08:50 PM', '0000-00-00', '0000-00-00', '2026-03-15 15:18:26', 0, NULL, '', ''),
(20, 41, 'Paracetamol', '50mg', 'Every 6 hours', '08:12 AM', '0000-00-00', '0000-00-00', '2026-03-17 02:40:25', 0, NULL, '', ''),
(22, 41, 'Aspirin', '50mg', 'Every 6 hours', '01:30 PM', '0000-00-00', '0000-00-00', '2026-03-17 07:31:52', 0, NULL, '', '');

-- --------------------------------------------------------

--
-- Table structure for table `notifications`
--

CREATE TABLE `notifications` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `title` varchar(255) NOT NULL,
  `message` text NOT NULL,
  `type` varchar(50) DEFAULT 'general',
  `is_read` tinyint(1) DEFAULT 0,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `oral_scans`
--

CREATE TABLE `oral_scans` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `status` varchar(50) DEFAULT NULL,
  `problem_detected` text DEFAULT NULL,
  `severity` varchar(50) DEFAULT NULL,
  `confidence_percentage` varchar(20) DEFAULT NULL,
  `risk_level` varchar(50) DEFAULT NULL,
  `recommendation` text DEFAULT NULL,
  `visit_dentist` varchar(50) DEFAULT NULL,
  `image_url` varchar(255) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `questions`
--

CREATE TABLE `questions` (
  `id` int(11) NOT NULL,
  `category` enum('oral','mental') NOT NULL,
  `question_text` text NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `questions`
--

INSERT INTO `questions` (`id`, `category`, `question_text`) VALUES
(1, 'oral', 'Did you brush your teeth twice today?'),
(2, 'oral', 'Did you use dental floss today?'),
(3, 'oral', 'Are you experiencing any tooth sensitivity?'),
(4, 'oral', 'Did you consume high-sugar foods or drinks?'),
(5, 'oral', 'Do your gums look red or swollen?'),
(6, 'mental', 'Did you feel overwhelmed by your tasks today?'),
(7, 'mental', 'Did you get at least 7 hours of restful sleep?'),
(8, 'mental', 'Did you engage in any physical activity?'),
(9, 'mental', 'Did you feel a sense of accomplishment today?'),
(10, 'mental', 'Did you spend quality time with friends or family?');

-- --------------------------------------------------------

--
-- Table structure for table `task_completions`
--

CREATE TABLE `task_completions` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `task_label` varchar(255) NOT NULL,
  `task_date` varchar(100) NOT NULL,
  `is_completed` tinyint(1) DEFAULT 0,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `task_completions`
--

INSERT INTO `task_completions` (`id`, `user_id`, `task_label`, `task_date`, `is_completed`, `created_at`) VALUES
(1, 41, 'Morning Brushing', '03/15/2026', 1, '2026-03-15 15:06:59'),
(2, 41, 'Evening Brushing', '03/15/2026', 1, '2026-03-15 15:07:02'),
(3, 41, 'Paracetamol (50mg)', '03/15/2026', 1, '2026-03-15 15:07:04'),
(4, 41, 'Visit: rsvv', '03/15/2026', 1, '2026-03-15 15:07:06'),
(5, 41, 'Visit: Dr. MM', '03/15/2026', 1, '2026-03-15 15:07:08'),
(6, 41, 'Visit: rsvv', '03/16/2026', 1, '2026-03-16 07:05:16'),
(7, 41, 'Morning Brushing', '03/16/2026', 1, '2026-03-16 14:56:40'),
(8, 41, 'Evening Brushing', '03/16/2026', 1, '2026-03-16 14:56:44'),
(9, 41, 'Paracetamol (50mg)', '03/16/2026', 1, '2026-03-16 14:56:47'),
(10, 41, 'aspirin (50mg)', '03/16/2026', 1, '2026-03-16 18:24:02'),
(11, 41, 'Paracetamol (50mg)', '03/17/2026', 1, '2026-03-17 02:40:47'),
(12, 41, 'Visit: Dr. MMM', '03/17/2026', 1, '2026-03-17 07:27:48');

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id` int(11) NOT NULL,
  `full_name` varchar(100) NOT NULL,
  `email` varchar(100) NOT NULL,
  `password` varchar(100) NOT NULL,
  `is_verified` tinyint(1) DEFAULT 0,
  `otp` varchar(10) DEFAULT NULL,
  `otp_expiry` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `phone_number` varchar(20) DEFAULT NULL,
  `profile_image` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id`, `full_name`, `email`, `password`, `is_verified`, `otp`, `otp_expiry`, `created_at`, `phone_number`, `profile_image`) VALUES
(36, 'Divya Darshini', 'madivyadharshini12@gmail.com', '12345', 1, NULL, NULL, '2026-03-13 13:11:35', NULL, NULL),
(41, 'Vennelakanti Sai Monika', 'saimonikavennelakanti@gmail.com', '12345', 1, NULL, NULL, '2026-03-15 06:44:09', '9652593505', 'uploads/profiles/user_41_temp_image.jpg'),
(42, 'Murali Reddy', 'bb2051307@gmail.com', '112233', 1, NULL, NULL, '2026-03-15 06:46:04', '', 'uploads/profiles/user_42_temp_image.jpg'),
(43, 'Murali Reddy', 'muralidharreddyputluru@gmail.com', '112233', 1, NULL, NULL, '2026-03-15 07:31:59', NULL, NULL),
(44, 'Vennelakanti Sai Monika', 'saimonikavennelakanti26@gmail.com', '12345', 1, NULL, NULL, '2026-03-15 15:05:55', '', 'uploads/profiles/user_44_temp_image.jpg'),
(45, 'Pragna Sree', 'pragnasreebalijapelly@gmail.com', '123', 1, NULL, NULL, '2026-03-16 07:54:51', NULL, NULL);

-- --------------------------------------------------------

--
-- Table structure for table `user_answers`
--

CREATE TABLE `user_answers` (
  `id` int(11) NOT NULL,
  `result_id` int(11) NOT NULL,
  `question_id` int(11) NOT NULL,
  `user_choice` enum('Yes','No','Sometimes') NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `user_answers`
--

INSERT INTO `user_answers` (`id`, `result_id`, `question_id`, `user_choice`) VALUES
(1, 1, 1, 'Yes'),
(2, 1, 2, 'No'),
(3, 1, 3, 'Sometimes'),
(4, 1, 4, 'Yes'),
(5, 1, 5, 'No'),
(6, 1, 6, 'No'),
(7, 1, 7, 'Yes'),
(8, 1, 8, 'Sometimes'),
(9, 1, 9, 'Yes'),
(10, 1, 10, 'No'),
(11, 2, 1, 'Yes'),
(12, 2, 2, 'Sometimes'),
(13, 2, 3, 'No'),
(14, 2, 4, 'Yes'),
(15, 2, 5, 'Yes'),
(16, 2, 6, 'No'),
(17, 2, 7, 'No'),
(18, 2, 8, 'Sometimes'),
(19, 2, 9, 'Yes'),
(20, 2, 10, 'No'),
(21, 3, 1, 'Yes'),
(22, 3, 2, 'No'),
(23, 3, 3, 'Sometimes'),
(24, 3, 4, 'Yes'),
(25, 3, 5, 'No'),
(26, 3, 6, 'No'),
(27, 3, 7, 'Yes'),
(28, 3, 8, 'Sometimes'),
(29, 3, 9, 'Yes'),
(30, 3, 10, 'No'),
(31, 4, 1, 'Sometimes'),
(32, 4, 2, 'Sometimes'),
(33, 4, 3, 'Sometimes'),
(34, 4, 4, 'No'),
(35, 4, 5, 'No'),
(36, 4, 6, ''),
(37, 4, 7, ''),
(38, 4, 8, ''),
(39, 4, 9, ''),
(40, 4, 10, ''),
(41, 5, 1, 'No'),
(42, 5, 2, 'No'),
(43, 5, 3, 'No'),
(44, 5, 4, 'No'),
(45, 5, 5, 'No'),
(46, 5, 6, ''),
(47, 5, 7, ''),
(48, 5, 8, ''),
(49, 5, 9, ''),
(50, 5, 10, ''),
(51, 6, 1, 'No'),
(52, 6, 2, 'No'),
(53, 6, 3, 'Sometimes'),
(54, 6, 4, 'No'),
(55, 6, 5, 'Sometimes'),
(56, 6, 6, ''),
(57, 6, 7, ''),
(58, 6, 8, ''),
(59, 6, 9, ''),
(60, 6, 10, ''),
(61, 7, 1, 'Yes'),
(62, 7, 2, 'No'),
(63, 7, 3, 'Sometimes'),
(64, 7, 4, 'Yes'),
(65, 7, 5, 'No'),
(66, 7, 6, ''),
(67, 7, 7, ''),
(68, 7, 8, ''),
(69, 7, 9, ''),
(70, 7, 10, ''),
(71, 8, 1, 'Yes'),
(72, 8, 2, 'No'),
(73, 8, 3, 'Sometimes'),
(74, 8, 4, 'No'),
(75, 8, 5, 'Yes'),
(76, 8, 6, ''),
(77, 8, 7, ''),
(78, 8, 8, ''),
(79, 8, 9, ''),
(80, 8, 10, ''),
(81, 9, 1, 'No'),
(82, 9, 2, 'No'),
(83, 9, 3, 'Sometimes'),
(84, 9, 4, 'No'),
(85, 9, 5, 'No'),
(86, 9, 6, 'Sometimes'),
(87, 9, 7, 'Sometimes'),
(88, 9, 8, 'No'),
(89, 9, 9, 'Yes'),
(90, 9, 10, 'No'),
(91, 10, 1, 'No'),
(92, 10, 2, 'Yes'),
(93, 10, 3, 'No'),
(94, 10, 4, 'No'),
(95, 10, 5, 'No'),
(96, 10, 6, 'No'),
(97, 10, 7, 'Yes'),
(98, 10, 8, 'No'),
(99, 10, 9, 'No'),
(100, 10, 10, 'Yes'),
(101, 11, 1, 'No'),
(102, 11, 2, 'No'),
(103, 11, 3, 'No'),
(104, 11, 4, 'No'),
(105, 11, 5, 'No'),
(106, 11, 6, 'No'),
(107, 11, 7, 'Sometimes'),
(108, 11, 8, 'No'),
(109, 11, 9, 'No'),
(110, 11, 10, 'Sometimes'),
(111, 12, 1, 'No'),
(112, 12, 2, 'No'),
(113, 12, 3, 'Yes'),
(114, 12, 4, 'No'),
(115, 12, 5, 'Sometimes'),
(116, 12, 6, 'Yes'),
(117, 12, 7, 'Sometimes'),
(118, 12, 8, 'Sometimes'),
(119, 12, 9, 'Yes'),
(120, 12, 10, 'Sometimes');

-- --------------------------------------------------------

--
-- Table structure for table `user_notifications`
--

CREATE TABLE `user_notifications` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `title` varchar(255) NOT NULL,
  `message` text DEFAULT NULL,
  `type` varchar(50) DEFAULT NULL,
  `is_read` tinyint(1) DEFAULT 0,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `user_notifications`
--

INSERT INTO `user_notifications` (`id`, `user_id`, `title`, `message`, `type`, `is_read`, `created_at`) VALUES
(1, 41, 'Missed: aspirin', 'Hi Vennelakanti Sai Monika, you missed your medication: aspirin scheduled for 08:29 PM.', 'missed', 1, '2026-03-16 16:39:25'),
(2, 41, 'Visit Reminder: Dr. rsvv', 'Reminder: You have a visit scheduled with Dr. rsvv on 03/16/2026 at 09:03 PM.', 'visit', 1, '2026-03-16 16:39:30');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `clinic_visits`
--
ALTER TABLE `clinic_visits`
  ADD PRIMARY KEY (`id`),
  ADD KEY `user_id` (`user_id`);

--
-- Indexes for table `daily_results`
--
ALTER TABLE `daily_results`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `emergency_contacts`
--
ALTER TABLE `emergency_contacts`
  ADD PRIMARY KEY (`id`),
  ADD KEY `user_id` (`user_id`);

--
-- Indexes for table `helplines`
--
ALTER TABLE `helplines`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `medications`
--
ALTER TABLE `medications`
  ADD PRIMARY KEY (`id`),
  ADD KEY `user_id` (`user_id`);

--
-- Indexes for table `notifications`
--
ALTER TABLE `notifications`
  ADD PRIMARY KEY (`id`),
  ADD KEY `user_id` (`user_id`);

--
-- Indexes for table `oral_scans`
--
ALTER TABLE `oral_scans`
  ADD PRIMARY KEY (`id`),
  ADD KEY `user_id` (`user_id`);

--
-- Indexes for table `questions`
--
ALTER TABLE `questions`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `task_completions`
--
ALTER TABLE `task_completions`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `unique_task` (`user_id`,`task_label`,`task_date`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `email` (`email`);

--
-- Indexes for table `user_answers`
--
ALTER TABLE `user_answers`
  ADD PRIMARY KEY (`id`),
  ADD KEY `result_id` (`result_id`),
  ADD KEY `question_id` (`question_id`);

--
-- Indexes for table `user_notifications`
--
ALTER TABLE `user_notifications`
  ADD PRIMARY KEY (`id`),
  ADD KEY `user_id` (`user_id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `clinic_visits`
--
ALTER TABLE `clinic_visits`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- AUTO_INCREMENT for table `daily_results`
--
ALTER TABLE `daily_results`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=18;

--
-- AUTO_INCREMENT for table `emergency_contacts`
--
ALTER TABLE `emergency_contacts`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `helplines`
--
ALTER TABLE `helplines`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `medications`
--
ALTER TABLE `medications`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=23;

--
-- AUTO_INCREMENT for table `notifications`
--
ALTER TABLE `notifications`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `oral_scans`
--
ALTER TABLE `oral_scans`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `questions`
--
ALTER TABLE `questions`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- AUTO_INCREMENT for table `task_completions`
--
ALTER TABLE `task_completions`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=13;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=46;

--
-- AUTO_INCREMENT for table `user_answers`
--
ALTER TABLE `user_answers`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=121;

--
-- AUTO_INCREMENT for table `user_notifications`
--
ALTER TABLE `user_notifications`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `clinic_visits`
--
ALTER TABLE `clinic_visits`
  ADD CONSTRAINT `clinic_visits_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `emergency_contacts`
--
ALTER TABLE `emergency_contacts`
  ADD CONSTRAINT `emergency_contacts_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `medications`
--
ALTER TABLE `medications`
  ADD CONSTRAINT `medications_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `notifications`
--
ALTER TABLE `notifications`
  ADD CONSTRAINT `notifications_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `oral_scans`
--
ALTER TABLE `oral_scans`
  ADD CONSTRAINT `oral_scans_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `task_completions`
--
ALTER TABLE `task_completions`
  ADD CONSTRAINT `task_completions_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `user_answers`
--
ALTER TABLE `user_answers`
  ADD CONSTRAINT `user_answers_ibfk_1` FOREIGN KEY (`result_id`) REFERENCES `daily_results` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `user_answers_ibfk_2` FOREIGN KEY (`question_id`) REFERENCES `questions` (`id`);

--
-- Constraints for table `user_notifications`
--
ALTER TABLE `user_notifications`
  ADD CONSTRAINT `user_notifications_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
