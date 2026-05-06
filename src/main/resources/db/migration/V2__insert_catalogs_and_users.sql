INSERT INTO categories (code, name) VALUES
('SPORTS', 'Sports'),
('FINANCE', 'Finance'),
('MOVIES', 'Movies');

INSERT INTO notification_channels (code, name) VALUES
('EMAIL', 'Email'),
('SMS', 'SMS'),
('PUSH', 'Push');

INSERT INTO users (id, name, email, phone, active) VALUES
(1, 'Moises Aguilar', 'moises.aguilar@example.com', '+15550001001', TRUE),
(2, 'Marco Juarez', 'marco.juarez@example.com', '+15550001002', TRUE),
(3, 'Carla Gomez', 'carla.gomez@example.com', '+15550001003', TRUE),
(4, 'Carmen Rosas', 'carmen.rosas@example.com', '+15550001004', TRUE);

INSERT INTO user_categories (user_id, category_code) VALUES
(1, 'SPORTS'),
(1, 'MOVIES'),
(2, 'FINANCE'),
(3, 'SPORTS'),
(3, 'FINANCE'),
(4, 'MOVIES');

INSERT INTO user_notification_channels (user_id, channel_code) VALUES
(1, 'EMAIL'),
(1, 'SMS'),
(2, 'EMAIL'),
(2, 'PUSH'),
(3, 'SMS'),
(3, 'PUSH'),
(4, 'PUSH');
