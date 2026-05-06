INSERT INTO notification_logs (
    request_id,
    user_id,
    user_name,
    category_code,
    channel_code,
    message,
    created_at,
    success,
    failure_reason
) VALUES
(
    'seed-dev-sports-001',
    1,
    'Moises Aguilar',
    'SPORTS',
    'EMAIL',
    'Sports update sent by email.',
    TIMESTAMP WITH TIME ZONE '2026-05-05 09:00:00+00',
    TRUE,
    NULL
),
(
    'seed-dev-sports-001',
    1,
    'Moises Aguilar',
    'SPORTS',
    'SMS',
    'Sports update sent by SMS.',
    TIMESTAMP WITH TIME ZONE '2026-05-05 09:00:01+00',
    TRUE,
    NULL
),
(
    'seed-dev-finance-001',
    2,
    'Marco Juarez',
    'FINANCE',
    'EMAIL',
    'Finance alert sent by email.',
    TIMESTAMP WITH TIME ZONE '2026-05-05 09:01:00+00',
    TRUE,
    NULL
),
(
    'seed-dev-movies-001',
    4,
    'Carmen Rosas',
    'MOVIES',
    'PUSH',
    'Movie premiere push notification.',
    TIMESTAMP WITH TIME ZONE '2026-05-05 09:02:00+00',
    TRUE,
    NULL
),
(
    'seed-dev-sports-fail-001',
    3,
    'Carla Gomez',
    'SPORTS',
    'SMS',
    'Sports update failed by SMS.',
    TIMESTAMP WITH TIME ZONE '2026-05-05 09:03:00+00',
    FALSE,
    'SMS provider timeout'
),
(
    'seed-dev-finance-fail-001',
    2,
    'Marco Juarez',
    'FINANCE',
    'PUSH',
    'Finance alert failed by push notification.',
    TIMESTAMP WITH TIME ZONE '2026-05-05 09:04:00+00',
    FALSE,
    'Push token is no longer valid'
),
(
    'seed-dev-movies-fail-001',
    4,
    'Carmen Rosas',
    'MOVIES',
    'PUSH',
    'Movie premiere notification failed by push.',
    TIMESTAMP WITH TIME ZONE '2026-05-05 09:05:00+00',
    FALSE,
    'Device is offline'
);
