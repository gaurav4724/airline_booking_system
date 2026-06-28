-- ============================================================
-- SEATS TABLE FIX — Run this in MySQL Workbench
-- Yeh stored procedure ki jagah directly seats insert karta hai
-- ============================================================

USE airbooker_pro;

-- Pehle seats table clear karo
DELETE FROM seats;

-- ============================================================
-- Flight 1 (AI-101)
-- ============================================================
INSERT INTO seats (flight_id, seat_number, seat_class) VALUES
(1,'1A','Business'),(1,'1B','Business'),(1,'1C','Business'),(1,'1D','Business'),
(1,'2A','Business'),(1,'2B','Business'),(1,'2C','Business'),(1,'2D','Business'),
(1,'3A','Business'),(1,'3B','Business'),(1,'3C','Business'),(1,'3D','Business'),
(1,'4A','Business'),(1,'4B','Business'),(1,'4C','Business'),(1,'4D','Business'),
(1,'5A','Business'),(1,'5B','Business'),(1,'5C','Business'),(1,'5D','Business'),
(1,'6A','Economy'),(1,'6B','Economy'),(1,'6C','Economy'),(1,'6D','Economy'),(1,'6E','Economy'),(1,'6F','Economy'),
(1,'7A','Economy'),(1,'7B','Economy'),(1,'7C','Economy'),(1,'7D','Economy'),(1,'7E','Economy'),(1,'7F','Economy'),
(1,'8A','Economy'),(1,'8B','Economy'),(1,'8C','Economy'),(1,'8D','Economy'),(1,'8E','Economy'),(1,'8F','Economy'),
(1,'9A','Economy'),(1,'9B','Economy'),(1,'9C','Economy'),(1,'9D','Economy'),(1,'9E','Economy'),(1,'9F','Economy'),
(1,'10A','Economy'),(1,'10B','Economy'),(1,'10C','Economy'),(1,'10D','Economy'),(1,'10E','Economy'),(1,'10F','Economy'),
(1,'11A','Economy'),(1,'11B','Economy'),(1,'11C','Economy'),(1,'11D','Economy'),(1,'11E','Economy'),(1,'11F','Economy'),
(1,'12A','Economy'),(1,'12B','Economy'),(1,'12C','Economy'),(1,'12D','Economy'),(1,'12E','Economy'),(1,'12F','Economy'),
(1,'13A','Economy'),(1,'13B','Economy'),(1,'13C','Economy'),(1,'13D','Economy'),(1,'13E','Economy'),(1,'13F','Economy'),
(1,'14A','Economy'),(1,'14B','Economy'),(1,'14C','Economy'),(1,'14D','Economy'),(1,'14E','Economy'),(1,'14F','Economy'),
(1,'15A','Economy'),(1,'15B','Economy'),(1,'15C','Economy'),(1,'15D','Economy'),(1,'15E','Economy'),(1,'15F','Economy'),
(1,'16A','Economy'),(1,'16B','Economy'),(1,'16C','Economy'),(1,'16D','Economy'),(1,'16E','Economy'),(1,'16F','Economy'),
(1,'17A','Economy'),(1,'17B','Economy'),(1,'17C','Economy'),(1,'17D','Economy'),(1,'17E','Economy'),(1,'17F','Economy'),
(1,'18A','Economy'),(1,'18B','Economy'),(1,'18C','Economy'),(1,'18D','Economy'),(1,'18E','Economy'),(1,'18F','Economy'),
(1,'19A','Economy'),(1,'19B','Economy'),(1,'19C','Economy'),(1,'19D','Economy'),(1,'19E','Economy'),(1,'19F','Economy'),
(1,'20A','Economy'),(1,'20B','Economy'),(1,'20C','Economy'),(1,'20D','Economy'),(1,'20E','Economy'),(1,'20F','Economy');

-- ============================================================
-- Flight 2 (AI-202)
-- ============================================================
INSERT INTO seats (flight_id, seat_number, seat_class) VALUES
(2,'1A','Business'),(2,'1B','Business'),(2,'1C','Business'),(2,'1D','Business'),
(2,'2A','Business'),(2,'2B','Business'),(2,'2C','Business'),(2,'2D','Business'),
(2,'3A','Business'),(2,'3B','Business'),(2,'3C','Business'),(2,'3D','Business'),
(2,'4A','Business'),(2,'4B','Business'),(2,'4C','Business'),(2,'4D','Business'),
(2,'5A','Business'),(2,'5B','Business'),(2,'5C','Business'),(2,'5D','Business'),
(2,'6A','Economy'),(2,'6B','Economy'),(2,'6C','Economy'),(2,'6D','Economy'),(2,'6E','Economy'),(2,'6F','Economy'),
(2,'7A','Economy'),(2,'7B','Economy'),(2,'7C','Economy'),(2,'7D','Economy'),(2,'7E','Economy'),(2,'7F','Economy'),
(2,'8A','Economy'),(2,'8B','Economy'),(2,'8C','Economy'),(2,'8D','Economy'),(2,'8E','Economy'),(2,'8F','Economy'),
(2,'9A','Economy'),(2,'9B','Economy'),(2,'9C','Economy'),(2,'9D','Economy'),(2,'9E','Economy'),(2,'9F','Economy'),
(2,'10A','Economy'),(2,'10B','Economy'),(2,'10C','Economy'),(2,'10D','Economy'),(2,'10E','Economy'),(2,'10F','Economy'),
(2,'11A','Economy'),(2,'11B','Economy'),(2,'11C','Economy'),(2,'11D','Economy'),(2,'11E','Economy'),(2,'11F','Economy'),
(2,'12A','Economy'),(2,'12B','Economy'),(2,'12C','Economy'),(2,'12D','Economy'),(2,'12E','Economy'),(2,'12F','Economy'),
(2,'13A','Economy'),(2,'13B','Economy'),(2,'13C','Economy'),(2,'13D','Economy'),(2,'13E','Economy'),(2,'13F','Economy'),
(2,'14A','Economy'),(2,'14B','Economy'),(2,'14C','Economy'),(2,'14D','Economy'),(2,'14E','Economy'),(2,'14F','Economy'),
(2,'15A','Economy'),(2,'15B','Economy'),(2,'15C','Economy'),(2,'15D','Economy'),(2,'15E','Economy'),(2,'15F','Economy'),
(2,'16A','Economy'),(2,'16B','Economy'),(2,'16C','Economy'),(2,'16D','Economy'),(2,'16E','Economy'),(2,'16F','Economy'),
(2,'17A','Economy'),(2,'17B','Economy'),(2,'17C','Economy'),(2,'17D','Economy'),(2,'17E','Economy'),(2,'17F','Economy'),
(2,'18A','Economy'),(2,'18B','Economy'),(2,'18C','Economy'),(2,'18D','Economy'),(2,'18E','Economy'),(2,'18F','Economy'),
(2,'19A','Economy'),(2,'19B','Economy'),(2,'19C','Economy'),(2,'19D','Economy'),(2,'19E','Economy'),(2,'19F','Economy'),
(2,'20A','Economy'),(2,'20B','Economy'),(2,'20C','Economy'),(2,'20D','Economy'),(2,'20E','Economy'),(2,'20F','Economy');

-- ============================================================
-- Flight 3 (AI-303)
-- ============================================================
INSERT INTO seats (flight_id, seat_number, seat_class) VALUES
(3,'1A','Business'),(3,'1B','Business'),(3,'1C','Business'),(3,'1D','Business'),
(3,'2A','Business'),(3,'2B','Business'),(3,'2C','Business'),(3,'2D','Business'),
(3,'3A','Business'),(3,'3B','Business'),(3,'3C','Business'),(3,'3D','Business'),
(3,'4A','Business'),(3,'4B','Business'),(3,'4C','Business'),(3,'4D','Business'),
(3,'5A','Business'),(3,'5B','Business'),(3,'5C','Business'),(3,'5D','Business'),
(3,'6A','Economy'),(3,'6B','Economy'),(3,'6C','Economy'),(3,'6D','Economy'),(3,'6E','Economy'),(3,'6F','Economy'),
(3,'7A','Economy'),(3,'7B','Economy'),(3,'7C','Economy'),(3,'7D','Economy'),(3,'7E','Economy'),(3,'7F','Economy'),
(3,'8A','Economy'),(3,'8B','Economy'),(3,'8C','Economy'),(3,'8D','Economy'),(3,'8E','Economy'),(3,'8F','Economy'),
(3,'9A','Economy'),(3,'9B','Economy'),(3,'9C','Economy'),(3,'9D','Economy'),(3,'9E','Economy'),(3,'9F','Economy'),
(3,'10A','Economy'),(3,'10B','Economy'),(3,'10C','Economy'),(3,'10D','Economy'),(3,'10E','Economy'),(3,'10F','Economy'),
(3,'11A','Economy'),(3,'11B','Economy'),(3,'11C','Economy'),(3,'11D','Economy'),(3,'11E','Economy'),(3,'11F','Economy'),
(3,'12A','Economy'),(3,'12B','Economy'),(3,'12C','Economy'),(3,'12D','Economy'),(3,'12E','Economy'),(3,'12F','Economy'),
(3,'13A','Economy'),(3,'13B','Economy'),(3,'13C','Economy'),(3,'13D','Economy'),(3,'13E','Economy'),(3,'13F','Economy'),
(3,'14A','Economy'),(3,'14B','Economy'),(3,'14C','Economy'),(3,'14D','Economy'),(3,'14E','Economy'),(3,'14F','Economy'),
(3,'15A','Economy'),(3,'15B','Economy'),(3,'15C','Economy'),(3,'15D','Economy'),(3,'15E','Economy'),(3,'15F','Economy'),
(3,'16A','Economy'),(3,'16B','Economy'),(3,'16C','Economy'),(3,'16D','Economy'),(3,'16E','Economy'),(3,'16F','Economy'),
(3,'17A','Economy'),(3,'17B','Economy'),(3,'17C','Economy'),(3,'17D','Economy'),(3,'17E','Economy'),(3,'17F','Economy'),
(3,'18A','Economy'),(3,'18B','Economy'),(3,'18C','Economy'),(3,'18D','Economy'),(3,'18E','Economy'),(3,'18F','Economy'),
(3,'19A','Economy'),(3,'19B','Economy'),(3,'19C','Economy'),(3,'19D','Economy'),(3,'19E','Economy'),(3,'19F','Economy'),
(3,'20A','Economy'),(3,'20B','Economy'),(3,'20C','Economy'),(3,'20D','Economy'),(3,'20E','Economy'),(3,'20F','Economy');

-- ============================================================
-- Flight 4 (6E-201)
-- ============================================================
INSERT INTO seats (flight_id, seat_number, seat_class) VALUES
(4,'1A','Business'),(4,'1B','Business'),(4,'1C','Business'),(4,'1D','Business'),
(4,'2A','Business'),(4,'2B','Business'),(4,'2C','Business'),(4,'2D','Business'),
(4,'3A','Business'),(4,'3B','Business'),(4,'3C','Business'),(4,'3D','Business'),
(4,'4A','Business'),(4,'4B','Business'),(4,'4C','Business'),(4,'4D','Business'),
(4,'5A','Business'),(4,'5B','Business'),(4,'5C','Business'),(4,'5D','Business'),
(4,'6A','Economy'),(4,'6B','Economy'),(4,'6C','Economy'),(4,'6D','Economy'),(4,'6E','Economy'),(4,'6F','Economy'),
(4,'7A','Economy'),(4,'7B','Economy'),(4,'7C','Economy'),(4,'7D','Economy'),(4,'7E','Economy'),(4,'7F','Economy'),
(4,'8A','Economy'),(4,'8B','Economy'),(4,'8C','Economy'),(4,'8D','Economy'),(4,'8E','Economy'),(4,'8F','Economy'),
(4,'9A','Economy'),(4,'9B','Economy'),(4,'9C','Economy'),(4,'9D','Economy'),(4,'9E','Economy'),(4,'9F','Economy'),
(4,'10A','Economy'),(4,'10B','Economy'),(4,'10C','Economy'),(4,'10D','Economy'),(4,'10E','Economy'),(4,'10F','Economy'),
(4,'11A','Economy'),(4,'11B','Economy'),(4,'11C','Economy'),(4,'11D','Economy'),(4,'11E','Economy'),(4,'11F','Economy'),
(4,'12A','Economy'),(4,'12B','Economy'),(4,'12C','Economy'),(4,'12D','Economy'),(4,'12E','Economy'),(4,'12F','Economy'),
(4,'13A','Economy'),(4,'13B','Economy'),(4,'13C','Economy'),(4,'13D','Economy'),(4,'13E','Economy'),(4,'13F','Economy'),
(4,'14A','Economy'),(4,'14B','Economy'),(4,'14C','Economy'),(4,'14D','Economy'),(4,'14E','Economy'),(4,'14F','Economy'),
(4,'15A','Economy'),(4,'15B','Economy'),(4,'15C','Economy'),(4,'15D','Economy'),(4,'15E','Economy'),(4,'15F','Economy'),
(4,'16A','Economy'),(4,'16B','Economy'),(4,'16C','Economy'),(4,'16D','Economy'),(4,'16E','Economy'),(4,'16F','Economy'),
(4,'17A','Economy'),(4,'17B','Economy'),(4,'17C','Economy'),(4,'17D','Economy'),(4,'17E','Economy'),(4,'17F','Economy'),
(4,'18A','Economy'),(4,'18B','Economy'),(4,'18C','Economy'),(4,'18D','Economy'),(4,'18E','Economy'),(4,'18F','Economy'),
(4,'19A','Economy'),(4,'19B','Economy'),(4,'19C','Economy'),(4,'19D','Economy'),(4,'19E','Economy'),(4,'19F','Economy'),
(4,'20A','Economy'),(4,'20B','Economy'),(4,'20C','Economy'),(4,'20D','Economy'),(4,'20E','Economy'),(4,'20F','Economy');

-- ============================================================
-- Flight 5 (6E-302)
-- ============================================================
INSERT INTO seats (flight_id, seat_number, seat_class) VALUES
(5,'1A','Business'),(5,'1B','Business'),(5,'1C','Business'),(5,'1D','Business'),
(5,'2A','Business'),(5,'2B','Business'),(5,'2C','Business'),(5,'2D','Business'),
(5,'3A','Business'),(5,'3B','Business'),(5,'3C','Business'),(5,'3D','Business'),
(5,'4A','Business'),(5,'4B','Business'),(5,'4C','Business'),(5,'4D','Business'),
(5,'5A','Business'),(5,'5B','Business'),(5,'5C','Business'),(5,'5D','Business'),
(5,'6A','Economy'),(5,'6B','Economy'),(5,'6C','Economy'),(5,'6D','Economy'),(5,'6E','Economy'),(5,'6F','Economy'),
(5,'7A','Economy'),(5,'7B','Economy'),(5,'7C','Economy'),(5,'7D','Economy'),(5,'7E','Economy'),(5,'7F','Economy'),
(5,'8A','Economy'),(5,'8B','Economy'),(5,'8C','Economy'),(5,'8D','Economy'),(5,'8E','Economy'),(5,'8F','Economy'),
(5,'9A','Economy'),(5,'9B','Economy'),(5,'9C','Economy'),(5,'9D','Economy'),(5,'9E','Economy'),(5,'9F','Economy'),
(5,'10A','Economy'),(5,'10B','Economy'),(5,'10C','Economy'),(5,'10D','Economy'),(5,'10E','Economy'),(5,'10F','Economy'),
(5,'11A','Economy'),(5,'11B','Economy'),(5,'11C','Economy'),(5,'11D','Economy'),(5,'11E','Economy'),(5,'11F','Economy'),
(5,'12A','Economy'),(5,'12B','Economy'),(5,'12C','Economy'),(5,'12D','Economy'),(5,'12E','Economy'),(5,'12F','Economy'),
(5,'13A','Economy'),(5,'13B','Economy'),(5,'13C','Economy'),(5,'13D','Economy'),(5,'13E','Economy'),(5,'13F','Economy'),
(5,'14A','Economy'),(5,'14B','Economy'),(5,'14C','Economy'),(5,'14D','Economy'),(5,'14E','Economy'),(5,'14F','Economy'),
(5,'15A','Economy'),(5,'15B','Economy'),(5,'15C','Economy'),(5,'15D','Economy'),(5,'15E','Economy'),(5,'15F','Economy'),
(5,'16A','Economy'),(5,'16B','Economy'),(5,'16C','Economy'),(5,'16D','Economy'),(5,'16E','Economy'),(5,'16F','Economy'),
(5,'17A','Economy'),(5,'17B','Economy'),(5,'17C','Economy'),(5,'17D','Economy'),(5,'17E','Economy'),(5,'17F','Economy'),
(5,'18A','Economy'),(5,'18B','Economy'),(5,'18C','Economy'),(5,'18D','Economy'),(5,'18E','Economy'),(5,'18F','Economy'),
(5,'19A','Economy'),(5,'19B','Economy'),(5,'19C','Economy'),(5,'19D','Economy'),(5,'19E','Economy'),(5,'19F','Economy'),
(5,'20A','Economy'),(5,'20B','Economy'),(5,'20C','Economy'),(5,'20D','Economy'),(5,'20E','Economy'),(5,'20F','Economy');

-- ============================================================
-- Flight 6 (SG-401)
-- ============================================================
INSERT INTO seats (flight_id, seat_number, seat_class) VALUES
(6,'1A','Business'),(6,'1B','Business'),(6,'1C','Business'),(6,'1D','Business'),
(6,'2A','Business'),(6,'2B','Business'),(6,'2C','Business'),(6,'2D','Business'),
(6,'3A','Business'),(6,'3B','Business'),(6,'3C','Business'),(6,'3D','Business'),
(6,'4A','Business'),(6,'4B','Business'),(6,'4C','Business'),(6,'4D','Business'),
(6,'5A','Business'),(6,'5B','Business'),(6,'5C','Business'),(6,'5D','Business'),
(6,'6A','Economy'),(6,'6B','Economy'),(6,'6C','Economy'),(6,'6D','Economy'),(6,'6E','Economy'),(6,'6F','Economy'),
(6,'7A','Economy'),(6,'7B','Economy'),(6,'7C','Economy'),(6,'7D','Economy'),(6,'7E','Economy'),(6,'7F','Economy'),
(6,'8A','Economy'),(6,'8B','Economy'),(6,'8C','Economy'),(6,'8D','Economy'),(6,'8E','Economy'),(6,'8F','Economy'),
(6,'9A','Economy'),(6,'9B','Economy'),(6,'9C','Economy'),(6,'9D','Economy'),(6,'9E','Economy'),(6,'9F','Economy'),
(6,'10A','Economy'),(6,'10B','Economy'),(6,'10C','Economy'),(6,'10D','Economy'),(6,'10E','Economy'),(6,'10F','Economy'),
(6,'11A','Economy'),(6,'11B','Economy'),(6,'11C','Economy'),(6,'11D','Economy'),(6,'11E','Economy'),(6,'11F','Economy'),
(6,'12A','Economy'),(6,'12B','Economy'),(6,'12C','Economy'),(6,'12D','Economy'),(6,'12E','Economy'),(6,'12F','Economy'),
(6,'13A','Economy'),(6,'13B','Economy'),(6,'13C','Economy'),(6,'13D','Economy'),(6,'13E','Economy'),(6,'13F','Economy'),
(6,'14A','Economy'),(6,'14B','Economy'),(6,'14C','Economy'),(6,'14D','Economy'),(6,'14E','Economy'),(6,'14F','Economy'),
(6,'15A','Economy'),(6,'15B','Economy'),(6,'15C','Economy'),(6,'15D','Economy'),(6,'15E','Economy'),(6,'15F','Economy'),
(6,'16A','Economy'),(6,'16B','Economy'),(6,'16C','Economy'),(6,'16D','Economy'),(6,'16E','Economy'),(6,'16F','Economy'),
(6,'17A','Economy'),(6,'17B','Economy'),(6,'17C','Economy'),(6,'17D','Economy'),(6,'17E','Economy'),(6,'17F','Economy'),
(6,'18A','Economy'),(6,'18B','Economy'),(6,'18C','Economy'),(6,'18D','Economy'),(6,'18E','Economy'),(6,'18F','Economy'),
(6,'19A','Economy'),(6,'19B','Economy'),(6,'19C','Economy'),(6,'19D','Economy'),(6,'19E','Economy'),(6,'19F','Economy'),
(6,'20A','Economy'),(6,'20B','Economy'),(6,'20C','Economy'),(6,'20D','Economy'),(6,'20E','Economy'),(6,'20F','Economy');

-- ============================================================
-- Flight 7 (UK-502)
-- ============================================================
INSERT INTO seats (flight_id, seat_number, seat_class) VALUES
(7,'1A','Business'),(7,'1B','Business'),(7,'1C','Business'),(7,'1D','Business'),
(7,'2A','Business'),(7,'2B','Business'),(7,'2C','Business'),(7,'2D','Business'),
(7,'3A','Business'),(7,'3B','Business'),(7,'3C','Business'),(7,'3D','Business'),
(7,'4A','Business'),(7,'4B','Business'),(7,'4C','Business'),(7,'4D','Business'),
(7,'5A','Business'),(7,'5B','Business'),(7,'5C','Business'),(7,'5D','Business'),
(7,'6A','Economy'),(7,'6B','Economy'),(7,'6C','Economy'),(7,'6D','Economy'),(7,'6E','Economy'),(7,'6F','Economy'),
(7,'7A','Economy'),(7,'7B','Economy'),(7,'7C','Economy'),(7,'7D','Economy'),(7,'7E','Economy'),(7,'7F','Economy'),
(7,'8A','Economy'),(7,'8B','Economy'),(7,'8C','Economy'),(7,'8D','Economy'),(7,'8E','Economy'),(7,'8F','Economy'),
(7,'9A','Economy'),(7,'9B','Economy'),(7,'9C','Economy'),(7,'9D','Economy'),(7,'9E','Economy'),(7,'9F','Economy'),
(7,'10A','Economy'),(7,'10B','Economy'),(7,'10C','Economy'),(7,'10D','Economy'),(7,'10E','Economy'),(7,'10F','Economy'),
(7,'11A','Economy'),(7,'11B','Economy'),(7,'11C','Economy'),(7,'11D','Economy'),(7,'11E','Economy'),(7,'11F','Economy'),
(7,'12A','Economy'),(7,'12B','Economy'),(7,'12C','Economy'),(7,'12D','Economy'),(7,'12E','Economy'),(7,'12F','Economy'),
(7,'13A','Economy'),(7,'13B','Economy'),(7,'13C','Economy'),(7,'13D','Economy'),(7,'13E','Economy'),(7,'13F','Economy'),
(7,'14A','Economy'),(7,'14B','Economy'),(7,'14C','Economy'),(7,'14D','Economy'),(7,'14E','Economy'),(7,'14F','Economy'),
(7,'15A','Economy'),(7,'15B','Economy'),(7,'15C','Economy'),(7,'15D','Economy'),(7,'15E','Economy'),(7,'15F','Economy'),
(7,'16A','Economy'),(7,'16B','Economy'),(7,'16C','Economy'),(7,'16D','Economy'),(7,'16E','Economy'),(7,'16F','Economy'),
(7,'17A','Economy'),(7,'17B','Economy'),(7,'17C','Economy'),(7,'17D','Economy'),(7,'17E','Economy'),(7,'17F','Economy'),
(7,'18A','Economy'),(7,'18B','Economy'),(7,'18C','Economy'),(7,'18D','Economy'),(7,'18E','Economy'),(7,'18F','Economy'),
(7,'19A','Economy'),(7,'19B','Economy'),(7,'19C','Economy'),(7,'19D','Economy'),(7,'19E','Economy'),(7,'19F','Economy'),
(7,'20A','Economy'),(7,'20B','Economy'),(7,'20C','Economy'),(7,'20D','Economy'),(7,'20E','Economy'),(7,'20F','Economy');

-- ============================================================
-- Flight 8 (AI-601)
-- ============================================================
INSERT INTO seats (flight_id, seat_number, seat_class) VALUES
(8,'1A','Business'),(8,'1B','Business'),(8,'1C','Business'),(8,'1D','Business'),
(8,'2A','Business'),(8,'2B','Business'),(8,'2C','Business'),(8,'2D','Business'),
(8,'3A','Business'),(8,'3B','Business'),(8,'3C','Business'),(8,'3D','Business'),
(8,'4A','Business'),(8,'4B','Business'),(8,'4C','Business'),(8,'4D','Business'),
(8,'5A','Business'),(8,'5B','Business'),(8,'5C','Business'),(8,'5D','Business'),
(8,'6A','Economy'),(8,'6B','Economy'),(8,'6C','Economy'),(8,'6D','Economy'),(8,'6E','Economy'),(8,'6F','Economy'),
(8,'7A','Economy'),(8,'7B','Economy'),(8,'7C','Economy'),(8,'7D','Economy'),(8,'7E','Economy'),(8,'7F','Economy'),
(8,'8A','Economy'),(8,'8B','Economy'),(8,'8C','Economy'),(8,'8D','Economy'),(8,'8E','Economy'),(8,'8F','Economy'),
(8,'9A','Economy'),(8,'9B','Economy'),(8,'9C','Economy'),(8,'9D','Economy'),(8,'9E','Economy'),(8,'9F','Economy'),
(8,'10A','Economy'),(8,'10B','Economy'),(8,'10C','Economy'),(8,'10D','Economy'),(8,'10E','Economy'),(8,'10F','Economy'),
(8,'11A','Economy'),(8,'11B','Economy'),(8,'11C','Economy'),(8,'11D','Economy'),(8,'11E','Economy'),(8,'11F','Economy'),
(8,'12A','Economy'),(8,'12B','Economy'),(8,'12C','Economy'),(8,'12D','Economy'),(8,'12E','Economy'),(8,'12F','Economy'),
(8,'13A','Economy'),(8,'13B','Economy'),(8,'13C','Economy'),(8,'13D','Economy'),(8,'13E','Economy'),(8,'13F','Economy'),
(8,'14A','Economy'),(8,'14B','Economy'),(8,'14C','Economy'),(8,'14D','Economy'),(8,'14E','Economy'),(8,'14F','Economy'),
(8,'15A','Economy'),(8,'15B','Economy'),(8,'15C','Economy'),(8,'15D','Economy'),(8,'15E','Economy'),(8,'15F','Economy'),
(8,'16A','Economy'),(8,'16B','Economy'),(8,'16C','Economy'),(8,'16D','Economy'),(8,'16E','Economy'),(8,'16F','Economy'),
(8,'17A','Economy'),(8,'17B','Economy'),(8,'17C','Economy'),(8,'17D','Economy'),(8,'17E','Economy'),(8,'17F','Economy'),
(8,'18A','Economy'),(8,'18B','Economy'),(8,'18C','Economy'),(8,'18D','Economy'),(8,'18E','Economy'),(8,'18F','Economy'),
(8,'19A','Economy'),(8,'19B','Economy'),(8,'19C','Economy'),(8,'19D','Economy'),(8,'19E','Economy'),(8,'19F','Economy'),
(8,'20A','Economy'),(8,'20B','Economy'),(8,'20C','Economy'),(8,'20D','Economy'),(8,'20E','Economy'),(8,'20F','Economy');

-- ============================================================
-- Flight 9 (AI-702)
-- ============================================================
INSERT INTO seats (flight_id, seat_number, seat_class) VALUES
(9,'1A','Business'),(9,'1B','Business'),(9,'1C','Business'),(9,'1D','Business'),
(9,'2A','Business'),(9,'2B','Business'),(9,'2C','Business'),(9,'2D','Business'),
(9,'3A','Business'),(9,'3B','Business'),(9,'3C','Business'),(9,'3D','Business'),
(9,'4A','Business'),(9,'4B','Business'),(9,'4C','Business'),(9,'4D','Business'),
(9,'5A','Business'),(9,'5B','Business'),(9,'5C','Business'),(9,'5D','Business'),
(9,'6A','Economy'),(9,'6B','Economy'),(9,'6C','Economy'),(9,'6D','Economy'),(9,'6E','Economy'),(9,'6F','Economy'),
(9,'7A','Economy'),(9,'7B','Economy'),(9,'7C','Economy'),(9,'7D','Economy'),(9,'7E','Economy'),(9,'7F','Economy'),
(9,'8A','Economy'),(9,'8B','Economy'),(9,'8C','Economy'),(9,'8D','Economy'),(9,'8E','Economy'),(9,'8F','Economy'),
(9,'9A','Economy'),(9,'9B','Economy'),(9,'9C','Economy'),(9,'9D','Economy'),(9,'9E','Economy'),(9,'9F','Economy'),
(9,'10A','Economy'),(9,'10B','Economy'),(9,'10C','Economy'),(9,'10D','Economy'),(9,'10E','Economy'),(9,'10F','Economy'),
(9,'11A','Economy'),(9,'11B','Economy'),(9,'11C','Economy'),(9,'11D','Economy'),(9,'11E','Economy'),(9,'11F','Economy'),
(9,'12A','Economy'),(9,'12B','Economy'),(9,'12C','Economy'),(9,'12D','Economy'),(9,'12E','Economy'),(9,'12F','Economy'),
(9,'13A','Economy'),(9,'13B','Economy'),(9,'13C','Economy'),(9,'13D','Economy'),(9,'13E','Economy'),(9,'13F','Economy'),
(9,'14A','Economy'),(9,'14B','Economy'),(9,'14C','Economy'),(9,'14D','Economy'),(9,'14E','Economy'),(9,'14F','Economy'),
(9,'15A','Economy'),(9,'15B','Economy'),(9,'15C','Economy'),(9,'15D','Economy'),(9,'15E','Economy'),(9,'15F','Economy'),
(9,'16A','Economy'),(9,'16B','Economy'),(9,'16C','Economy'),(9,'16D','Economy'),(9,'16E','Economy'),(9,'16F','Economy'),
(9,'17A','Economy'),(9,'17B','Economy'),(9,'17C','Economy'),(9,'17D','Economy'),(9,'17E','Economy'),(9,'17F','Economy'),
(9,'18A','Economy'),(9,'18B','Economy'),(9,'18C','Economy'),(9,'18D','Economy'),(9,'18E','Economy'),(9,'18F','Economy'),
(9,'19A','Economy'),(9,'19B','Economy'),(9,'19C','Economy'),(9,'19D','Economy'),(9,'19E','Economy'),(9,'19F','Economy'),
(9,'20A','Economy'),(9,'20B','Economy'),(9,'20C','Economy'),(9,'20D','Economy'),(9,'20E','Economy'),(9,'20F','Economy');

-- ============================================================
-- Flight 10 (6E-803)
-- ============================================================
INSERT INTO seats (flight_id, seat_number, seat_class) VALUES
(10,'1A','Business'),(10,'1B','Business'),(10,'1C','Business'),(10,'1D','Business'),
(10,'2A','Business'),(10,'2B','Business'),(10,'2C','Business'),(10,'2D','Business'),
(10,'3A','Business'),(10,'3B','Business'),(10,'3C','Business'),(10,'3D','Business'),
(10,'4A','Business'),(10,'4B','Business'),(10,'4C','Business'),(10,'4D','Business'),
(10,'5A','Business'),(10,'5B','Business'),(10,'5C','Business'),(10,'5D','Business'),
(10,'6A','Economy'),(10,'6B','Economy'),(10,'6C','Economy'),(10,'6D','Economy'),(10,'6E','Economy'),(10,'6F','Economy'),
(10,'7A','Economy'),(10,'7B','Economy'),(10,'7C','Economy'),(10,'7D','Economy'),(10,'7E','Economy'),(10,'7F','Economy'),
(10,'8A','Economy'),(10,'8B','Economy'),(10,'8C','Economy'),(10,'8D','Economy'),(10,'8E','Economy'),(10,'8F','Economy'),
(10,'9A','Economy'),(10,'9B','Economy'),(10,'9C','Economy'),(10,'9D','Economy'),(10,'9E','Economy'),(10,'9F','Economy'),
(10,'10A','Economy'),(10,'10B','Economy'),(10,'10C','Economy'),(10,'10D','Economy'),(10,'10E','Economy'),(10,'10F','Economy'),
(10,'11A','Economy'),(10,'11B','Economy'),(10,'11C','Economy'),(10,'11D','Economy'),(10,'11E','Economy'),(10,'11F','Economy'),
(10,'12A','Economy'),(10,'12B','Economy'),(10,'12C','Economy'),(10,'12D','Economy'),(10,'12E','Economy'),(10,'12F','Economy'),
(10,'13A','Economy'),(10,'13B','Economy'),(10,'13C','Economy'),(10,'13D','Economy'),(10,'13E','Economy'),(10,'13F','Economy'),
(10,'14A','Economy'),(10,'14B','Economy'),(10,'14C','Economy'),(10,'14D','Economy'),(10,'14E','Economy'),(10,'14F','Economy'),
(10,'15A','Economy'),(10,'15B','Economy'),(10,'15C','Economy'),(10,'15D','Economy'),(10,'15E','Economy'),(10,'15F','Economy'),
(10,'16A','Economy'),(10,'16B','Economy'),(10,'16C','Economy'),(10,'16D','Economy'),(10,'16E','Economy'),(10,'16F','Economy'),
(10,'17A','Economy'),(10,'17B','Economy'),(10,'17C','Economy'),(10,'17D','Economy'),(10,'17E','Economy'),(10,'17F','Economy'),
(10,'18A','Economy'),(10,'18B','Economy'),(10,'18C','Economy'),(10,'18D','Economy'),(10,'18E','Economy'),(10,'18F','Economy'),
(10,'19A','Economy'),(10,'19B','Economy'),(10,'19C','Economy'),(10,'19D','Economy'),(10,'19E','Economy'),(10,'19F','Economy'),
(10,'20A','Economy'),(10,'20B','Economy'),(10,'20C','Economy'),(10,'20D','Economy'),(10,'20E','Economy'),(10,'20F','Economy');

-- ============================================================
-- Flight 11 (AI-404)
-- ============================================================
INSERT INTO seats (flight_id, seat_number, seat_class) VALUES
(11,'1A','Business'),(11,'1B','Business'),(11,'1C','Business'),(11,'1D','Business'),
(11,'2A','Business'),(11,'2B','Business'),(11,'2C','Business'),(11,'2D','Business'),
(11,'3A','Business'),(11,'3B','Business'),(11,'3C','Business'),(11,'3D','Business'),
(11,'4A','Business'),(11,'4B','Business'),(11,'4C','Business'),(11,'4D','Business'),
(11,'5A','Business'),(11,'5B','Business'),(11,'5C','Business'),(11,'5D','Business'),
(11,'6A','Economy'),(11,'6B','Economy'),(11,'6C','Economy'),(11,'6D','Economy'),(11,'6E','Economy'),(11,'6F','Economy'),
(11,'7A','Economy'),(11,'7B','Economy'),(11,'7C','Economy'),(11,'7D','Economy'),(11,'7E','Economy'),(11,'7F','Economy'),
(11,'8A','Economy'),(11,'8B','Economy'),(11,'8C','Economy'),(11,'8D','Economy'),(11,'8E','Economy'),(11,'8F','Economy'),
(11,'9A','Economy'),(11,'9B','Economy'),(11,'9C','Economy'),(11,'9D','Economy'),(11,'9E','Economy'),(11,'9F','Economy'),
(11,'10A','Economy'),(11,'10B','Economy'),(11,'10C','Economy'),(11,'10D','Economy'),(11,'10E','Economy'),(11,'10F','Economy'),
(11,'11A','Economy'),(11,'11B','Economy'),(11,'11C','Economy'),(11,'11D','Economy'),(11,'11E','Economy'),(11,'11F','Economy'),
(11,'12A','Economy'),(11,'12B','Economy'),(11,'12C','Economy'),(11,'12D','Economy'),(11,'12E','Economy'),(11,'12F','Economy'),
(11,'13A','Economy'),(11,'13B','Economy'),(11,'13C','Economy'),(11,'13D','Economy'),(11,'13E','Economy'),(11,'13F','Economy'),
(11,'14A','Economy'),(11,'14B','Economy'),(11,'14C','Economy'),(11,'14D','Economy'),(11,'14E','Economy'),(11,'14F','Economy'),
(11,'15A','Economy'),(11,'15B','Economy'),(11,'15C','Economy'),(11,'15D','Economy'),(11,'15E','Economy'),(11,'15F','Economy'),
(11,'16A','Economy'),(11,'16B','Economy'),(11,'16C','Economy'),(11,'16D','Economy'),(11,'16E','Economy'),(11,'16F','Economy'),
(11,'17A','Economy'),(11,'17B','Economy'),(11,'17C','Economy'),(11,'17D','Economy'),(11,'17E','Economy'),(11,'17F','Economy'),
(11,'18A','Economy'),(11,'18B','Economy'),(11,'18C','Economy'),(11,'18D','Economy'),(11,'18E','Economy'),(11,'18F','Economy'),
(11,'19A','Economy'),(11,'19B','Economy'),(11,'19C','Economy'),(11,'19D','Economy'),(11,'19E','Economy'),(11,'19F','Economy'),
(11,'20A','Economy'),(11,'20B','Economy'),(11,'20C','Economy'),(11,'20D','Economy'),(11,'20E','Economy'),(11,'20F','Economy');

-- ============================================================
-- Flight 12 (AI-505)
-- ============================================================
INSERT INTO seats (flight_id, seat_number, seat_class) VALUES
(12,'1A','Business'),(12,'1B','Business'),(12,'1C','Business'),(12,'1D','Business'),
(12,'2A','Business'),(12,'2B','Business'),(12,'2C','Business'),(12,'2D','Business'),
(12,'3A','Business'),(12,'3B','Business'),(12,'3C','Business'),(12,'3D','Business'),
(12,'4A','Business'),(12,'4B','Business'),(12,'4C','Business'),(12,'4D','Business'),
(12,'5A','Business'),(12,'5B','Business'),(12,'5C','Business'),(12,'5D','Business'),
(12,'6A','Economy'),(12,'6B','Economy'),(12,'6C','Economy'),(12,'6D','Economy'),(12,'6E','Economy'),(12,'6F','Economy'),
(12,'7A','Economy'),(12,'7B','Economy'),(12,'7C','Economy'),(12,'7D','Economy'),(12,'7E','Economy'),(12,'7F','Economy'),
(12,'8A','Economy'),(12,'8B','Economy'),(12,'8C','Economy'),(12,'8D','Economy'),(12,'8E','Economy'),(12,'8F','Economy'),
(12,'9A','Economy'),(12,'9B','Economy'),(12,'9C','Economy'),(12,'9D','Economy'),(12,'9E','Economy'),(12,'9F','Economy'),
(12,'10A','Economy'),(12,'10B','Economy'),(12,'10C','Economy'),(12,'10D','Economy'),(12,'10E','Economy'),(12,'10F','Economy'),
(12,'11A','Economy'),(12,'11B','Economy'),(12,'11C','Economy'),(12,'11D','Economy'),(12,'11E','Economy'),(12,'11F','Economy'),
(12,'12A','Economy'),(12,'12B','Economy'),(12,'12C','Economy'),(12,'12D','Economy'),(12,'12E','Economy'),(12,'12F','Economy'),
(12,'13A','Economy'),(12,'13B','Economy'),(12,'13C','Economy'),(12,'13D','Economy'),(12,'13E','Economy'),(12,'13F','Economy'),
(12,'14A','Economy'),(12,'14B','Economy'),(12,'14C','Economy'),(12,'14D','Economy'),(12,'14E','Economy'),(12,'14F','Economy'),
(12,'15A','Economy'),(12,'15B','Economy'),(12,'15C','Economy'),(12,'15D','Economy'),(12,'15E','Economy'),(12,'15F','Economy'),
(12,'16A','Economy'),(12,'16B','Economy'),(12,'16C','Economy'),(12,'16D','Economy'),(12,'16E','Economy'),(12,'16F','Economy'),
(12,'17A','Economy'),(12,'17B','Economy'),(12,'17C','Economy'),(12,'17D','Economy'),(12,'17E','Economy'),(12,'17F','Economy'),
(12,'18A','Economy'),(12,'18B','Economy'),(12,'18C','Economy'),(12,'18D','Economy'),(12,'18E','Economy'),(12,'18F','Economy'),
(12,'19A','Economy'),(12,'19B','Economy'),(12,'19C','Economy'),(12,'19D','Economy'),(12,'19E','Economy'),(12,'19F','Economy'),
(12,'20A','Economy'),(12,'20B','Economy'),(12,'20C','Economy'),(12,'20D','Economy'),(12,'20E','Economy'),(12,'20F','Economy');

-- ============================================================
-- Verify karo kitni seats insert hui
-- ============================================================
SELECT flight_id, seat_class, COUNT(*) as seats_count 
FROM seats 
GROUP BY flight_id, seat_class 
ORDER BY flight_id;
