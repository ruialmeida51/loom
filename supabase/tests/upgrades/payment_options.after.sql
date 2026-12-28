do $$
begin
    assert (select options from public.payment_handles where user_id = '00000000-0000-4000-8000-000000000e71')
        = '[{"id":"mbway","kind":"mbway","value":"+351912345678"},
            {"id":"revolut","kind":"revolut","value":"alex.s"},
            {"id":"iban","kind":"iban","value":"PT50000201231234567890154"}]'::jsonb,
        'What people had already typed is the start of their list';
    assert (select options from public.payment_handles where user_id = '00000000-0000-4000-8000-000000000e72')
        = '[{"id":"paypal","kind":"paypal","value":"AlexS"}]'::jsonb, 'One way makes a list of one';
end;
$$;
delete from public.payment_handles where user_id in ('00000000-0000-4000-8000-000000000e71', '00000000-0000-4000-8000-000000000e72');
