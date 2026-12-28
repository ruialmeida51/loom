insert into auth.users(id, email) values
    ('00000000-0000-4000-8000-000000000e71', 'pay-upgrade@example.test'),
    ('00000000-0000-4000-8000-000000000e72', 'pay-upgrade-one@example.test');
insert into public.payment_handles(user_id, mbway_phone, revolut_username, paypal_username, iban) values
    ('00000000-0000-4000-8000-000000000e71', '+351912345678', 'alex.s', null, 'PT50000201231234567890154'),
    ('00000000-0000-4000-8000-000000000e72', null, null, 'AlexS', null);
